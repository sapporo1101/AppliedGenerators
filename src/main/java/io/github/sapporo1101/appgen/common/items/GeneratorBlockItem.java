package io.github.sapporo1101.appgen.common.items;

import appeng.block.AEBaseBlockItem;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.util.InteractionUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class GeneratorBlockItem extends AEBaseBlockItem {
    public GeneratorBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        if (InteractionUtil.isInAlternateUseMode(player)) {
            ItemStack stack = player.getItemInHand(hand);
            if (level instanceof ServerLevel serverLevel) {
                var disassembledStacks = StorageCellDisassemblyRecipe.getDisassemblyResult(serverLevel, stack.getItem());
                if (disassembledStacks.isEmpty()) {
                    return super.use(level, player, hand);
                }

                int count = stack.getCount();
                player.setItemInHand(hand, ItemStack.EMPTY);

                var playerInventory = player.getInventory();
                for (var disassembledStack : disassembledStacks) {
                    int remaining = disassembledStack.getCount() * count;
                    int maxStack = disassembledStack.getMaxStackSize();
                    while (remaining > 0) {
                        int give = Math.min(remaining, maxStack);
                        playerInventory.placeItemBackInInventory(disassembledStack.copyWithCount(give));
                        remaining -= give;
                    }
                }
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
        }
        return super.use(level, player, hand);
    }
}
