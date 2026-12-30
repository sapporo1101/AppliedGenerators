package io.github.sapporo1101.appgen.common.items;

import appeng.api.ids.AETags;
import appeng.api.implementations.items.ISpatialStorageCell;
import appeng.core.localization.GuiText;
import appeng.core.localization.PlayerMessages;
import appeng.core.localization.Tooltips;
import appeng.items.AEBaseItem;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.util.InteractionUtil;
import appeng.util.ReadableNumberConverter;
import io.github.sapporo1101.appgen.api.AGComponents;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.common.blockentities.SpatialCollapseGeneratorBlockEntity;
import io.github.sapporo1101.appgen.common.blocks.DegenerateCoreBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class SpatialCollapseCellItem extends AEBaseItem implements ISpatialStorageCell {
    public final int maxDim;

    public SpatialCollapseCellItem(int maxDim) {
        super(new Item.Properties().stacksTo(1));
        this.maxDim = maxDim;
    }

    @Override
    public boolean isSpatialStorage(ItemStack is) {
        return true;
    }

    @Override
    public int getMaxStoredDim(ItemStack is) {
        return maxDim;
    }

    @Override
    public int getAllocatedPlotId(ItemStack is) {
        return -1;
    }

    public void appendTooltipLines(ItemStack stack, Consumer<Component> lines) {
        SpatialCollapseData data = stack.get(AGComponents.SPATIAL_COLLAPSE_DATA);
        if (data == null) {
            lines.accept(Tooltips.of(GuiText.SpatialCapacity, this.maxDim, this.maxDim, this.maxDim));
            return;
        }

        BlockPos size = data.size();
        SpatialCollapseData.Counts counts = data.countBlocks();
        lines.accept(Tooltips.of(GuiText.StoredSize, size.getX(), size.getY(), size.getZ()));
        lines.accept(Component.translatable(
                "tooltip.appgen.spatial_collapse_cell.blocks",
                Component.literal(String.valueOf(counts.total())).withStyle(Tooltips.NUMBER_TEXT)
        ).withStyle(Tooltips.NORMAL_TOOLTIP_TEXT));

        addCoreCountLine(lines, AGSingletons.ELECTRON_DEGENERATE_CORE, counts.electron());
        addCoreCountLine(lines, AGSingletons.NEUTRON_DEGENERATE_CORE, counts.neutron());
        addCoreCountLine(lines, AGSingletons.QUARK_DEGENERATE_CORE, counts.quark());

        long baseTotalFE = SpatialCollapseGeneratorBlockEntity.calculateBaseTotalFE(data);
        if (baseTotalFE > 0) {
            long baseFePerTick = SpatialCollapseGeneratorBlockEntity.calculateBaseFePerTick(baseTotalFE);
            lines.accept(Component.translatable(
                    "tooltip.appgen.spatial_collapse_cell.energy",
                    Component.literal(ReadableNumberConverter.format(baseTotalFE, 4)).withStyle(Tooltips.NUMBER_TEXT),
                    Component.literal(ReadableNumberConverter.format(baseFePerTick, 4)).withStyle(Tooltips.NUMBER_TEXT)
            ).withStyle(Tooltips.NORMAL_TOOLTIP_TEXT));
        }
    }

    private static void addCoreCountLine(Consumer<Component> lines, DegenerateCoreBlock core, int count) {
        if (count <= 0) return;
        lines.accept(Component.literal("  ")
                .append(core.getName().withStyle(Style.EMPTY.withColor(core.getAccentColor())))
                .append(Component.literal(": ").withStyle(Tooltips.NORMAL_TOOLTIP_TEXT))
                .append(Component.literal(String.valueOf(count)).withStyle(Tooltips.NUMBER_TEXT)));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!InteractionUtil.isInAlternateUseMode(player)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel serverLevel) {
            this.disassembleCell(stack, serverLevel, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public @NotNull InteractionResult onItemUseFirst(@NotNull ItemStack stack, UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel serverLevel
                && context.getPlayer() != null
                && this.disassembleCell(stack, serverLevel, context.getPlayer())) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private boolean disassembleCell(ItemStack stack, ServerLevel level, Player player) {
        if (!InteractionUtil.isInAlternateUseMode(player)) {
            return false;
        }

        var disassembledStacks = StorageCellDisassemblyRecipe.getDisassemblyResult(level, stack.getItem());
        if (disassembledStacks.isEmpty()) {
            return false;
        }

        var playerInventory = player.getInventory();
        if (playerInventory.getSelected() != stack) {
            return false;
        }

        if (stack.has(AGComponents.SPATIAL_COLLAPSE_DATA)) {
            player.displayClientMessage(PlayerMessages.OnlyEmptyCellsCanBeDisassembled.text(), true);
            return false;
        }

        playerInventory.setItem(playerInventory.selected, ItemStack.EMPTY);

        for (var disassembledStack : disassembledStacks) {
            playerInventory.placeItemBackInInventory(disassembledStack.copy());
        }

        return true;
    }

    @Override
    public boolean doSpatialTransition(ItemStack is, ServerLevel level, BlockPos min, BlockPos max, int playerId) {
        int sizeX = max.getX() - min.getX() - 1;
        int sizeY = max.getY() - min.getY() - 1;
        int sizeZ = max.getZ() - min.getZ() - 1;
        if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0 || sizeX > maxDim || sizeY > maxDim || sizeZ > maxDim) {
            return false;
        }

        BlockPos targetSize = new BlockPos(sizeX, sizeY, sizeZ);
        int volume = sizeX * sizeY * sizeZ;
        SpatialCollapseData existing = is.get(AGComponents.SPATIAL_COLLAPSE_DATA);
        if (existing != null && (!existing.size().equals(targetSize) || existing.blocks().size() != volume)) {
            return false;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        List<BlockState> newStored = new ArrayList<>(volume);
        List<BlockPos> swapPositions = new ArrayList<>(volume);
        List<BlockState> toPlaceList = new ArrayList<>(volume);
        boolean hasNewNonAir = false;

        int idx = 0;
        for (int y = 0; y < sizeY; y++) {
            for (int z = 0; z < sizeZ; z++) {
                for (int x = 0; x < sizeX; x++) {
                    BlockPos worldPos = new BlockPos(min.getX() + 1 + x, min.getY() + 1 + y, min.getZ() + 1 + z);
                    BlockState worldState = level.getBlockState(worldPos);
                    BlockState storedState = existing != null ? existing.blocks().get(idx) : air;
                    idx++;

                    if (isLiquid(worldState) && !worldState.getFluidState().isSource()) {
                        newStored.add(air);
                        if (!storedState.isAir()) {
                            swapPositions.add(worldPos);
                            toPlaceList.add(storedState);
                        }
                        continue;
                    }

                    if (!isMovable(level, worldPos, worldState)) {
                        if (!storedState.isAir()) {
                            return false;
                        }
                        newStored.add(air);
                        continue;
                    }

                    newStored.add(worldState);
                    if (!worldState.isAir()) hasNewNonAir = true;
                    if (!worldState.equals(storedState)) {
                        swapPositions.add(worldPos);
                        toPlaceList.add(storedState);
                    }
                }
            }
        }

        if (existing == null && !hasNewNonAir) {
            return false;
        }

        int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
        for (int i = 0; i < swapPositions.size(); i++) {
            level.setBlock(swapPositions.get(i), toPlaceList.get(i), flags);
        }

        for (int i = 0; i < swapPositions.size(); i++) {
            level.updateNeighborsAt(swapPositions.get(i), toPlaceList.get(i).getBlock());
            toPlaceList.get(i).updateNeighbourShapes(level, swapPositions.get(i), Block.UPDATE_CLIENTS);
        }

        if (hasNewNonAir) {
            is.set(AGComponents.SPATIAL_COLLAPSE_DATA, new SpatialCollapseData(targetSize, newStored));
        } else {
            is.remove(AGComponents.SPATIAL_COLLAPSE_DATA);
        }
        return true;
    }

    private static boolean isMovable(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.isAir()) return true;
        if (isLiquid(state)) return false;
        if (state.hasBlockEntity()) return false;
        if (state.getDestroySpeed(level, pos) < 0.0F) return false;
        return !state.is(AETags.SPATIAL_BLACKLIST);
    }

    private static boolean isLiquid(BlockState state) {
        return !state.getFluidState().isEmpty() && state.canBeReplaced();
    }

    public static class One extends SpatialCollapseCellItem {
        public One() {
            super(1);
        }
    }

    public static class Two extends SpatialCollapseCellItem {
        public Two() {
            super(2);
        }
    }

    public static class Four extends SpatialCollapseCellItem {
        public Four() {
            super(4);
        }
    }
}
