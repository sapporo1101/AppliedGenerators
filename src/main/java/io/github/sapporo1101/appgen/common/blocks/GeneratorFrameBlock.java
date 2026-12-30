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
import net.minecraft.world.ItemInteractionResult;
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

    public GeneratorFrameBlock() {
        super(metalProps().strength(4.2F));
    }

    @Override
    public IOrientationStrategy getOrientationStrategy() {
        return OrientationStrategies.full();
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(
            @NotNull ItemStack heldItem, @NotNull BlockState state, @NotNull Level level,
            @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand,
            @NotNull BlockHitResult hit) {
        var result = tryAttachOrSwapComponent(heldItem, state, level, pos, player);
        if (result != null) {
            return result;
        }
        return super.useItemOn(heldItem, state, level, pos, player, hand, hit);
    }

    public static @Nullable ItemInteractionResult tryAttachOrSwapComponent(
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
            return ItemInteractionResult.SUCCESS;
        }

        BlockState targetState = copyOrientation(state, targetBlock);
        Item oldComponent = getInstalledComponent(state.getBlock());
        if (!transform(level, pos, targetState)) {
            return ItemInteractionResult.FAIL;
        }
        if (oldComponent != null) {
            player.getInventory().placeItemBackInInventory(new ItemStack(oldComponent));
        }
        heldItem.consume(1, player);
        return ItemInteractionResult.SUCCESS;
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
        return InteractionResult.CONSUME;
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
            case SINGULARITY -> AGSingletons.SINGULARITY_GENERATOR_FRAME;
            case FLUX -> AGSingletons.FLUX_GENERATOR_FRAME;
        };
    }

    private static @Nullable Block getTargetBlock(Family family, Item item) {
        if (item == AGSingletons.COMPONENT_1K) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_1K : AGSingletons.FLUX_GENERATOR_1K;
        } else if (item == AGSingletons.COMPONENT_4K) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_4K : AGSingletons.FLUX_GENERATOR_4K;
        } else if (item == AGSingletons.COMPONENT_16K) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_16K : AGSingletons.FLUX_GENERATOR_16K;
        } else if (item == AGSingletons.COMPONENT_64K) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_64K : AGSingletons.FLUX_GENERATOR_64K;
        } else if (item == AGSingletons.COMPONENT_256K) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_256K : AGSingletons.FLUX_GENERATOR_256K;
        } else if (item == AGSingletons.COMPONENT_1M) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_1M : AGSingletons.FLUX_GENERATOR_1M;
        } else if (item == AGSingletons.COMPONENT_4M) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_4M : AGSingletons.FLUX_GENERATOR_4M;
        } else if (item == AGSingletons.COMPONENT_16M) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_16M : AGSingletons.FLUX_GENERATOR_16M;
        } else if (item == AGSingletons.COMPONENT_64M) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_64M : AGSingletons.FLUX_GENERATOR_64M;
        } else if (item == AGSingletons.COMPONENT_256M) {
            return family == Family.SINGULARITY ? AGSingletons.SINGULARITY_GENERATOR_256M : AGSingletons.FLUX_GENERATOR_256M;
        }
        return null;
    }

    private static @Nullable Item getInstalledComponent(Block block) {
        if (block == AGSingletons.SINGULARITY_GENERATOR_1K || block == AGSingletons.FLUX_GENERATOR_1K) {
            return AGSingletons.COMPONENT_1K;
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_4K || block == AGSingletons.FLUX_GENERATOR_4K) {
            return AGSingletons.COMPONENT_4K;
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_16K || block == AGSingletons.FLUX_GENERATOR_16K) {
            return AGSingletons.COMPONENT_16K;
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_64K || block == AGSingletons.FLUX_GENERATOR_64K) {
            return AGSingletons.COMPONENT_64K;
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_256K || block == AGSingletons.FLUX_GENERATOR_256K) {
            return AGSingletons.COMPONENT_256K;
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_1M || block == AGSingletons.FLUX_GENERATOR_1M) {
            return AGSingletons.COMPONENT_1M;
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_4M || block == AGSingletons.FLUX_GENERATOR_4M) {
            return AGSingletons.COMPONENT_4M;
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_16M || block == AGSingletons.FLUX_GENERATOR_16M) {
            return AGSingletons.COMPONENT_16M;
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_64M || block == AGSingletons.FLUX_GENERATOR_64M) {
            return AGSingletons.COMPONENT_64M;
        } else if (block == AGSingletons.SINGULARITY_GENERATOR_256M || block == AGSingletons.FLUX_GENERATOR_256M) {
            return AGSingletons.COMPONENT_256M;
        }
        return null;
    }

    public static class Singularity extends GeneratorFrameBlock<GeneratorFrameBlockEntity.Singularity> {
    }

    public static class Flux extends GeneratorFrameBlock<GeneratorFrameBlockEntity.Flux> {
    }
}
