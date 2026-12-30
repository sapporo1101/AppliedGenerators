package io.github.sapporo1101.appgen.common.blocks;

import appeng.api.orientation.IOrientationStrategy;
import appeng.api.orientation.OrientationStrategies;
import appeng.block.AEBaseEntityBlock;
import io.github.sapporo1101.appgen.common.AGSingletons;
import io.github.sapporo1101.appgen.common.blockentities.GeneratorFrameBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class GeneratorFrameBlock<T extends GeneratorFrameBlockEntity> extends AEBaseEntityBlock<T> {
    public enum Family {
        SINGULARITY,
        FLUX
    }

    public GeneratorFrameBlock(Properties props) {
        super(metalProps(props).strength(4.2F));
    }

    @Override
    public IOrientationStrategy getOrientationStrategy() {
        return OrientationStrategies.full();
    }

    @Override
    protected @NotNull InteractionResult useItemOn(
            @NotNull ItemStack heldItem, @NotNull BlockState state, @NotNull Level level,
            @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand,
            @NotNull BlockHitResult hit) {
        var result = tryAttachOrSwapComponent(heldItem, state, level, pos, player);
        if (result != null) {
            return result;
        }
        return super.useItemOn(heldItem, state, level, pos, player, hand, hit);
    }

    public static @Nullable InteractionResult tryAttachOrSwapComponent(
            ItemStack heldItem, BlockState state, Level level, BlockPos pos, Player player) {
        if (heldItem.isEmpty()) {
            return null;
        }
        Family family = getFamily(state.getBlock());
        if (family == null) {
            return null;
        }
        Block targetBlock = getTargetBlock(family, heldItem.getItem());
        if (targetBlock == null || targetBlock == state.getBlock()) {
            return null;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockState targetState = copyOrientation(state, targetBlock);
        Item oldComponent = getInstalledComponent(state.getBlock());
        if (!transform(level, pos, targetState)) {
            return InteractionResult.FAIL;
        }
        if (oldComponent != null) {
            player.getInventory().placeItemBackInInventory(new ItemStack(oldComponent));
        }
        heldItem.consume(1, player);
        return InteractionResult.SUCCESS_SERVER;
    }

    public static @Nullable InteractionResult tryDetachComponent(
            BlockState state, Level level, BlockPos pos, Player player) {
        Family family = getFamily(state.getBlock());
        Item oldComponent = getInstalledComponent(state.getBlock());
        if (family == null || oldComponent == null) {
            return null;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockState frameState = copyOrientation(state, getFrameBlock(family));
        if (!transform(level, pos, frameState)) {
            return InteractionResult.FAIL;
        }
        player.getInventory().placeItemBackInInventory(new ItemStack(oldComponent));
        return InteractionResult.SUCCESS_SERVER;
    }

    private static BlockState copyOrientation(BlockState sourceState, Block targetBlock) {
        var strategy = OrientationStrategies.full();
        return strategy.setOrientation(
                targetBlock.defaultBlockState(),
                strategy.getFacing(sourceState),
                strategy.getSpin(sourceState)
        );
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private static boolean transform(Level level, BlockPos pos, BlockState targetState) {
        if (level.isClientSide() || !level.removeBlock(pos, false) || !level.setBlock(pos, targetState, 3)) {
            return false;
        }
        level.playSound(null, pos.getX(), pos.getY(), pos.getZ(),
                SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.5F, 1.0F);
        return true;
    }

    private static @Nullable Family getFamily(Block block) {
        if (block instanceof Singularity || block instanceof SingularityGeneratorBlock<?>) {
            return Family.SINGULARITY;
        }
        if (block instanceof Flux || block instanceof FluxGeneratorBlock<?>) {
            return Family.FLUX;
        }
        return null;
    }

    private static Block getFrameBlock(Family family) {
        return switch (family) {
            case SINGULARITY -> AGSingletons.SINGULARITY_GENERATOR_FRAME.get();
            case FLUX -> AGSingletons.FLUX_GENERATOR_FRAME.get();
        };
    }

    private static @Nullable Block getTargetBlock(Family family, Item item) {
        if (item == AGSingletons.COMPONENT_1K.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_1K.get() : AGSingletons.FLUX_GENERATOR_1K.get();
        } else if (item == AGSingletons.COMPONENT_4K.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_4K.get() : AGSingletons.FLUX_GENERATOR_4K.get();
        } else if (item == AGSingletons.COMPONENT_16K.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_16K.get() : AGSingletons.FLUX_GENERATOR_16K.get();
        } else if (item == AGSingletons.COMPONENT_64K.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_64K.get() : AGSingletons.FLUX_GENERATOR_64K.get();
        } else if (item == AGSingletons.COMPONENT_256K.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_256K.get() : AGSingletons.FLUX_GENERATOR_256K.get();
        } else if (item == AGSingletons.COMPONENT_1M.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_1M.get() : AGSingletons.FLUX_GENERATOR_1M.get();
        } else if (item == AGSingletons.COMPONENT_4M.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_4M.get() : AGSingletons.FLUX_GENERATOR_4M.get();
        } else if (item == AGSingletons.COMPONENT_16M.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_16M.get() : AGSingletons.FLUX_GENERATOR_16M.get();
        } else if (item == AGSingletons.COMPONENT_64M.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_64M.get() : AGSingletons.FLUX_GENERATOR_64M.get();
        } else if (item == AGSingletons.COMPONENT_256M.get()) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_256M.get() : AGSingletons.FLUX_GENERATOR_256M.get();
        }
        return null;
    }

    private static @Nullable Item getInstalledComponent(Block block) {
        if (block == AGSingletons.SINGULARITY_GENERATOR_1K.get() || block == AGSingletons.FLUX_GENERATOR_1K.get()) {
            return AGSingletons.COMPONENT_1K.get();
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_4K.get() || block == AGSingletons.FLUX_GENERATOR_4K.get()) {
            return AGSingletons.COMPONENT_4K.get();
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_16K.get() || block == AGSingletons.FLUX_GENERATOR_16K.get()) {
            return AGSingletons.COMPONENT_16K.get();
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_64K.get() || block == AGSingletons.FLUX_GENERATOR_64K.get()) {
            return AGSingletons.COMPONENT_64K.get();
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_256K.get() || block == AGSingletons.FLUX_GENERATOR_256K.get()) {
            return AGSingletons.COMPONENT_256K.get();
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_1M.get() || block == AGSingletons.FLUX_GENERATOR_1M.get()) {
            return AGSingletons.COMPONENT_1M.get();
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_4M.get() || block == AGSingletons.FLUX_GENERATOR_4M.get()) {
            return AGSingletons.COMPONENT_4M.get();
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_16M.get() || block == AGSingletons.FLUX_GENERATOR_16M.get()) {
            return AGSingletons.COMPONENT_16M.get();
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_64M.get() || block == AGSingletons.FLUX_GENERATOR_64M.get()) {
            return AGSingletons.COMPONENT_64M.get();
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_256M.get() || block == AGSingletons.FLUX_GENERATOR_256M.get()) {
            return AGSingletons.COMPONENT_256M.get();
        }
        return null;
    }

    public static class Singularity extends GeneratorFrameBlock<GeneratorFrameBlockEntity.Singularity> {
        public Singularity(Properties props) {
            super(props);
        }
    }

    public static class Flux extends GeneratorFrameBlock<GeneratorFrameBlockEntity.Flux> {
        public Flux(Properties props) {
            super(props);
        }
    }
}
