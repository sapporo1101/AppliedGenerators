package io.github.sapporo1101.appgen.common.blockentities;

import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.orientation.BlockOrientation;
import appeng.api.orientation.RelativeSide;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.AECableType;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.blockentity.grid.AENetworkedInvBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.settings.TickRates;
import appeng.me.helpers.MachineSource;
import appeng.util.Platform;
import appeng.util.SettingsFrom;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;
import com.glodblock.github.glodium.util.GlodUtil;
import com.mojang.serialization.Codec;
import io.github.sapporo1101.appgen.api.AGComponents;
import io.github.sapporo1101.appgen.api.AGSettings;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.common.blockentities.interfaces.IEnergyExtractor;
import io.github.sapporo1101.appgen.common.blocks.SpatialCollapseGeneratorBlock;
import io.github.sapporo1101.appgen.common.items.SpatialCollapseCellItem;
import io.github.sapporo1101.appgen.common.items.SpatialCollapseData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class SpatialCollapseGeneratorBlockEntity extends AENetworkedInvBlockEntity implements IGridTickable, IUpgradeableObject, IConfigurableObject, IEnergyExtractor {
    public static final long BURN_TICKS = 2400L;
    public static final long BASE_FE_PER_NORMAL_BLOCK = 500_000L;
    public static final long BASE_FE_PER_CORE_BLOCK = 1_000_000L;
    public static final double EARLY_RELEASE_PER_SPEED_CARD = 0.05;
    private static final Codec<List<BlockState>> BURNING_BLOCKS_CODEC = BlockState.CODEC.listOf();

    private final InternalInventory inv = new AppEngInternalInventory(this, 2, 1, new InternalCellFilter());
    private final InternalInventory invExt = new FilteredInternalInventory(this.inv, new ExternalCellFilter());
    private final IUpgradeInventory upgrades;
    private final IConfigManager configManager;
    private final MachineSource source = new MachineSource(this);
    private final Set<Direction> outputSides = EnumSet.noneOf(Direction.class);

    private boolean processing = false;
    private long generatableFE = 0L;
    private long maxGeneratableFE = 0L;
    private long baseFePerTick = 0L;
    private long storedFE = 0L;
    private double lastGeneratePerTick = 0.0;
    public boolean isOn = false;
    private YesNo lastRedstoneState = YesNo.UNDECIDED;
    private List<BlockState> burningBlocks = List.of();
    private long burnAnimationStart = -1L;
    private long lastActiveTick = -1L;

    public SpatialCollapseGeneratorBlockEntity(BlockPos pos, BlockState blockState) {
        super(GlodUtil.getTileType(SpatialCollapseGeneratorBlockEntity.class, SpatialCollapseGeneratorBlockEntity::new, AGSingletons.SPATIAL_COLLAPSE_GENERATOR), pos, blockState);
        this.isOn = blockState.hasProperty(SpatialCollapseGeneratorBlock.ACTIVE) && blockState.getValue(SpatialCollapseGeneratorBlock.ACTIVE);
        this.getMainNode().setIdlePowerUsage(0F).setFlags(GridFlags.REQUIRE_CHANNEL).addService(IGridTickable.class, this);
        this.upgrades = UpgradeInventories.forMachine(AGSingletons.SPATIAL_COLLAPSE_GENERATOR, 3, this::upgradeSetChanged);
        this.configManager = IConfigManager.builder(this::onConfigChanged)
                .registerSetting(AGSettings.ME_EXPORT, YesNo.YES)
                .registerSetting(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE)
                .build();
    }

    @Override
    public void onReady() {
        super.onReady();
        this.updateBlockEntity(this.shouldUpdateIsOn());
    }

    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        return orientation.getSides(EnumSet.of(RelativeSide.TOP, RelativeSide.BOTTOM));
    }

    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.SMART;
    }

    @Override
    public void importSettings(SettingsFrom mode, DataComponentMap input, @Nullable Player player) {
        super.importSettings(mode, input, player);
        var nbt = input.get(AGSingletons.EXTRA_SETTING);
        if (nbt != null) {
            this.outputSides.clear();
            for (var side : nbt.getList("output_side", CompoundTag.TAG_STRING)) {
                var dir = Direction.byName(side.getAsString());
                if (dir != null) {
                    this.outputSides.add(dir);
                }
            }
        }
    }

    @Override
    public void exportSettings(SettingsFrom mode, DataComponentMap.Builder output, @Nullable Player player) {
        super.exportSettings(mode, output, player);
        if (mode == SettingsFrom.MEMORY_CARD) {
            var nbt = new CompoundTag();
            var sides = new ListTag();
            for (var side : this.outputSides) {
                sides.add(StringTag.valueOf(side.getName()));
            }
            nbt.put("output_side", sides);
            output.set(AGSingletons.EXTRA_SETTING, nbt);
        }
    }

    @Override
    public void saveAdditional(CompoundTag data, HolderLookup.Provider registries) {
        super.saveAdditional(data, registries);
        this.upgrades.writeToNBT(data, "upgrades", registries);
        this.configManager.writeToNBT(data, registries);
        var sides = new ListTag();
        for (var side : this.outputSides) {
            sides.add(StringTag.valueOf(side.getName()));
        }
        data.put("output_side", sides);
        data.putLong("generatableFE", this.generatableFE);
        data.putLong("maxGeneratableFE", this.maxGeneratableFE);
        data.putLong("baseFePerTick", this.baseFePerTick);
        data.putLong("storedFE", this.storedFE);
        data.putBoolean("processing", this.processing);
        if (!this.burningBlocks.isEmpty()) {
            BURNING_BLOCKS_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.burningBlocks)
                    .result()
                    .ifPresent(tag -> data.put("burningBlocks", tag));
        }
    }

    @Override
    public void loadTag(CompoundTag data, HolderLookup.Provider registries) {
        super.loadTag(data, registries);
        this.upgrades.readFromNBT(data, "upgrades", registries);
        this.configManager.readFromNBT(data, registries);
        this.outputSides.clear();
        if (data.contains("output_side")) {
            var list = data.getList("output_side", CompoundTag.TAG_STRING);
            for (var name : list) {
                var dir = Direction.byName(name.getAsString());
                if (dir != null) {
                    this.outputSides.add(dir);
                }
            }
        }
        this.generatableFE = data.getLong("generatableFE");
        this.maxGeneratableFE = data.getLong("maxGeneratableFE");
        this.baseFePerTick = data.getLong("baseFePerTick");
        this.storedFE = data.getLong("storedFE");
        this.processing = data.getBoolean("processing");
        if (data.contains("burningBlocks")) {
            this.burningBlocks = BURNING_BLOCKS_CODEC
                    .parse(registries.createSerializationContext(NbtOps.INSTANCE), data.get("burningBlocks"))
                    .result()
                    .orElse(List.of());
        } else {
            this.burningBlocks = List.of();
        }
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        SpatialCollapseData.BLOCKS_STREAM_CODEC.encode(data, this.isGenerating() ? this.burningBlocks : List.of());
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        boolean changed = super.readFromStream(data);
        List<BlockState> newBlocks = SpatialCollapseData.BLOCKS_STREAM_CODEC.decode(data);
        if (!this.burningBlocks.equals(newBlocks)) {
            this.burningBlocks = newBlocks;
            this.burnAnimationStart = -1L;
        }
        return changed;
    }

    @Nullable
    @Override
    public InternalInventory getSubInventory(ResourceLocation id) {
        if (id.equals(ISegmentedInventory.STORAGE)) {
            return this.getInternalInventory();
        } else if (id.equals(ISegmentedInventory.UPGRADES)) {
            return this.upgrades;
        }
        return super.getSubInventory(id);
    }

    @Override
    public InternalInventory getInternalInventory() {
        return this.inv;
    }

    @Override
    protected InternalInventory getExposedInventoryForSide(Direction facing) {
        return this.invExt;
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        this.updateBlockEntity(this.shouldUpdateIsOn());
        if (this.canWork()) {
            this.getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
        }
    }

    private void upgradeSetChanged() {
        this.syncRunningState();
        this.saveChanges();
    }

    private void onConfigChanged() {
        this.syncRunningState();
        this.saveChanges();
    }

    private void syncRunningState() {
        if (!this.isEnabledByRedstone()) {
            this.lastGeneratePerTick = 0.0;
            this.lastActiveTick = -1L;
        }
        this.updateBlockEntity(this.shouldUpdateIsOn());
        this.getMainNode().ifPresent((grid, node) -> {
            if (this.canWork()) {
                grid.getTickManager().wakeDevice(node);
            } else {
                grid.getTickManager().sleepDevice(node);
            }
        });
    }

    public void updateRedstoneState() {
        if (this.level == null) return;

        final YesNo currentState = this.level.getBestNeighborSignal(this.worldPosition) != 0 ? YesNo.YES : YesNo.NO;
        if (this.lastRedstoneState != currentState) {
            this.lastRedstoneState = currentState;
            this.onRedstoneChanged(currentState == YesNo.YES);
        }
    }

    private boolean getRedstoneState() {
        if (this.lastRedstoneState == YesNo.UNDECIDED) {
            this.updateRedstoneState();
        }
        return this.lastRedstoneState == YesNo.YES;
    }

    private void onRedstoneChanged(boolean redstoneState) {
        if (redstoneState && this.isPulseMode()) {
            this.tryCompleteAndStart(true);
        }
        this.syncRunningState();
    }

    public boolean isPulseMode() {
        return this.upgrades.isInstalled(AEItems.REDSTONE_CARD)
                && this.configManager.getSetting(Settings.REDSTONE_CONTROLLED) == RedstoneMode.SIGNAL_PULSE;
    }

    public boolean isEnabledByRedstone() {
        if (!this.upgrades.isInstalled(AEItems.REDSTONE_CARD)) return true;

        final RedstoneMode rs = this.configManager.getSetting(Settings.REDSTONE_CONTROLLED);
        if (rs == RedstoneMode.LOW_SIGNAL) return !this.getRedstoneState();
        if (rs == RedstoneMode.HIGH_SIGNAL) return this.getRedstoneState();
        return true;
    }

    public boolean isGenerating() {
        return this.generatableFE > 0 && this.isEnabledByRedstone();
    }

    public boolean canEatFuel() {
        return isFilledCell(this.inv.getStackInSlot(0));
    }

    private boolean canWork() {
        if (!this.isEnabledByRedstone()) {
            return false;
        }
        return this.generatableFE > 0
                || this.storedFE > 0
                || (this.processing && this.inv.getStackInSlot(1).isEmpty())
                || (!this.processing && !this.isPulseMode() && this.canEatFuel());
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (int index = 0; index < this.inv.size(); index++) {
            ItemStack stack = this.inv.getStackInSlot(index);
            if (!stack.isEmpty()) drops.add(stack);
        }
        for (ItemStack upgrade : this.upgrades) drops.add(upgrade);
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.inv.clear();
        this.upgrades.clear();
        this.processing = false;
        this.burningBlocks = List.of();
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        if (this.generatableFE <= 0) {
            this.tryCompleteAndStart(false);
        }
        return new TickingRequest(TickRates.VibrationChamber, !this.canWork());
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (!this.isEnabledByRedstone()) {
            this.lastGeneratePerTick = 0.0;
            this.lastActiveTick = -1L;
            this.updateBlockEntity(this.shouldUpdateIsOn());
            return TickRateModulation.SLEEP;
        }

        int effectiveTicks = this.computeEffectiveTicks(ticksSinceLastCall);
        long generated = this.generate(effectiveTicks);
        long sent = this.sendStoredFE();
        boolean changed = generated > 0 || sent > 0;

        if (this.processing && this.generatableFE <= this.getEarlyReleaseThreshold()) {
            changed |= this.tryReleaseEmptyCell();
        }

        if (changed) {
            this.saveChanges();
        }

        if (this.generatableFE <= 0) {
            this.lastActiveTick = -1L;
            this.tryCompleteAndStart(false);
        }

        if (this.generatableFE > 0) return TickRateModulation.URGENT;
        this.lastGeneratePerTick = 0.0;
        if (this.storedFE > 0) return sent > 0 ? TickRateModulation.FASTER : TickRateModulation.SLOWER;
        return TickRateModulation.SLEEP;
    }

    private int computeEffectiveTicks(int ticksSinceLastCall) {
        if (this.generatableFE <= 0) {
            this.lastActiveTick = -1L;
            return Math.max(1, ticksSinceLastCall);
        }
        long now = this.level != null ? this.level.getGameTime() : -1L;
        if (now < 0L || this.lastActiveTick < 0L || now <= this.lastActiveTick) {
            this.lastActiveTick = now;
            return 1;
        }
        long elapsed = now - this.lastActiveTick;
        this.lastActiveTick = now;
        return (int) Math.min(elapsed, TickRates.VibrationChamber.getMax());
    }

    private long generate(int ticks) {
        if (this.generatableFE <= 0) return 0L;
        long generated = Math.min(ticks * this.getGeneratePerTick(), this.generatableFE);
        this.generatableFE -= generated;
        this.storedFE += generated;
        this.lastGeneratePerTick = generated / (double) ticks;
        return generated;
    }

    private long sendStoredFE() {
        if (this.storedFE <= 0) return 0L;
        return this.configManager.getSetting(AGSettings.ME_EXPORT) == YesNo.YES
                ? this.sendFEToNetwork(this.storedFE)
                : this.sendFEToAdjacentBlock(this.storedFE);
    }

    private boolean tryReleaseEmptyCell() {
        if (!this.processing || !this.inv.getStackInSlot(1).isEmpty()) {
            return false;
        }
        ItemStack emptyCell = this.inv.getStackInSlot(0);
        if (!emptyCell.isEmpty()) {
            this.inv.setItemDirect(1, emptyCell);
            this.inv.setItemDirect(0, ItemStack.EMPTY);
        }
        this.processing = false;
        return true;
    }

    public long getEarlyReleaseThreshold() {
        if (this.maxGeneratableFE <= 0 || this.upgrades == null) return 0L;
        double earlyFraction = this.upgrades.getInstalledUpgrades(AEItems.SPEED_CARD) * EARLY_RELEASE_PER_SPEED_CARD;
        return Math.round(this.maxGeneratableFE * earlyFraction);
    }

    private void tryCompleteAndStart(boolean fromPulse) {
        boolean changed = false;
        boolean started = false;

        if (this.generatableFE <= 0) {
            if (this.baseFePerTick > 0L || !this.burningBlocks.isEmpty()) {
                this.baseFePerTick = 0L;
                this.burningBlocks = List.of();
                changed = true;
            }
            if (this.processing) {
                if (this.tryReleaseEmptyCell()) {
                    changed = true;
                } else {
                    if (changed) {
                        this.saveChanges();
                    }
                    this.updateBlockEntity(this.shouldUpdateIsOn());
                    return;
                }
            }
        }

        boolean allowedToStart = this.isPulseMode() ? fromPulse : this.isEnabledByRedstone();
        if (allowedToStart && !this.processing && this.generatableFE <= 0 && this.storedFE <= 0) {
            this.maxGeneratableFE = 0L;
            ItemStack input = this.inv.getStackInSlot(0);
            if (isFilledCell(input)) {
                SpatialCollapseData data = input.get(AGComponents.SPATIAL_COLLAPSE_DATA);
                if (data != null) {
                    long totalFE = calculateBaseTotalFE(data);
                    if (totalFE > 0) {
                        this.maxGeneratableFE = totalFE;
                        this.generatableFE = totalFE;
                        this.baseFePerTick = calculateBaseFePerTick(totalFE);
                        this.burningBlocks = data.blocks().stream().filter(state -> !state.isAir()).toList();

                        ItemStack emptyCell = input.copy();
                        emptyCell.remove(AGComponents.SPATIAL_COLLAPSE_DATA);
                        this.inv.setItemDirect(0, emptyCell);

                        this.processing = true;
                        this.lastActiveTick = -1L;
                        changed = true;
                        started = true;
                    }
                }
            }
        }

        if (changed) {
            this.saveChanges();
            if (this.canWork()) {
                this.getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
            }
            this.updateBlockEntity(started || this.shouldUpdateIsOn());
        }
    }

    public static long calculateBaseTotalFE(SpatialCollapseData data) {
        SpatialCollapseData.Counts counts = data.countBlocks();
        int total = counts.total();
        if (total <= 0) return 0L;

        int cores = counts.electron() + counts.neutron() + counts.quark();
        long baseFE = counts.normal() * BASE_FE_PER_NORMAL_BLOCK + cores * BASE_FE_PER_CORE_BLOCK;

        double coreMultiplier = Math.pow(AGSingletons.ELECTRON_DEGENERATE_CORE.getExponent(), counts.electron())
                * Math.pow(AGSingletons.NEUTRON_DEGENERATE_CORE.getExponent(), counts.neutron())
                * Math.pow(AGSingletons.QUARK_DEGENERATE_CORE.getExponent(), counts.quark());

        return Math.round((double) baseFE * coreMultiplier);
    }

    public static long calculateBaseFePerTick(long baseTotalFE) {
        return baseTotalFE > 0 ? Math.ceilDiv(baseTotalFE, BURN_TICKS) : 0L;
    }

    public boolean shouldUpdateIsOn() {
        boolean active = this.isGenerating();
        boolean stateMatches = this.getBlockState().hasProperty(SpatialCollapseGeneratorBlock.ACTIVE)
                && this.getBlockState().getValue(SpatialCollapseGeneratorBlock.ACTIVE) == active;
        return this.isOn != active || !stateMatches;
    }

    public void updateBlockEntity(boolean condition) {
        if (!condition) return;
        this.markForUpdate();
        if (this.hasLevel()) {
            Platform.notifyBlocksOfNeighbors(this.level, this.worldPosition);
        }
    }

    public long getGeneratableFE() {
        return this.generatableFE;
    }

    public long getMaxGeneratableFE() {
        return this.maxGeneratableFE;
    }

    public long getStoredFE() {
        return this.storedFE;
    }

    public long getGeneratePerTick() {
        return Math.max(0L, this.baseFePerTick);
    }

    public long sendFEToNetwork(long amount) {
        long inserted = this.sendFEToNetwork(amount, this.getGridNode(), this.source);
        this.storedFE = Math.max(0L, this.storedFE - inserted);
        return inserted;
    }

    private long sendFEToAdjacentBlock(long amount) {
        long inserted = this.sendFEToAdjacentBlock(amount, this.outputSides, this.worldPosition, this.level);
        this.storedFE = Math.max(0L, this.storedFE - inserted);
        return inserted;
    }

    public double getLastGeneratePerTick() {
        return this.lastGeneratePerTick;
    }

    public Set<Direction> getOutputSides() {
        return this.outputSides;
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.configManager;
    }

    public boolean isProcessing() {
        return this.processing;
    }

    public List<BlockState> getBurningBlocks() {
        return this.burningBlocks;
    }

    public float getBurnAnimationTicks(float partialTicks) {
        long now = this.level != null ? this.level.getGameTime() : 0L;
        if (this.burnAnimationStart < 0L || now < this.burnAnimationStart) {
            this.burnAnimationStart = now;
        }
        return now - this.burnAnimationStart + partialTicks;
    }

    private static boolean isFilledCell(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() instanceof SpatialCollapseCellItem
                && stack.has(AGComponents.SPATIAL_COLLAPSE_DATA);
    }

    private class InternalCellFilter implements IAEItemFilter {

        @Override
        public boolean allowExtract(InternalInventory inv, int slot, int amount) {
            return !(slot == 0 && SpatialCollapseGeneratorBlockEntity.this.processing);
        }

        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return slot == 0 && !SpatialCollapseGeneratorBlockEntity.this.processing && isFilledCell(stack);
        }
    }

    private static class ExternalCellFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(InternalInventory inv, int slot, int amount) {
            return slot == 1;
        }

        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return slot == 0 && isFilledCell(stack);
        }
    }
}
