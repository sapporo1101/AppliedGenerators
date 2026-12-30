package io.github.sapporo1101.appgen.common.blocks;

import appeng.api.orientation.IOrientationStrategy;
import appeng.api.orientation.OrientationStrategies;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.InteractionUtil;
import io.github.sapporo1101.appgen.common.blockentities.SingularityGeneratorBlockEntity;
import io.github.sapporo1101.appgen.menu.SingularityGeneratorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class SingularityGeneratorBlock<T extends SingularityGeneratorBlockEntity> extends BlockBaseGui<T> {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public SingularityGeneratorBlock(Properties props) {
        super(metalProps(props).strength(4.2F));
        this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, @NotNull BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }

    protected BlockState updateBlockStateFromBlockEntity(BlockState currentState, SingularityGeneratorBlockEntity be) {
        return currentState.setValue(ACTIVE, be.isOn);
    }

    public IOrientationStrategy getOrientationStrategy() {
        return OrientationStrategies.full();
    }

    @Override
    public @NotNull InteractionResult useItemOn(ItemStack heldItem, BlockState state, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (heldItem.isEmpty() && InteractionUtil.isInAlternateUseMode(p)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        var result = GeneratorFrameBlock.tryAttachOrSwapComponent(heldItem, state, level, pos, p);
        if (result != null) {
            return result;
        }
        return super.useItemOn(heldItem, state, level, pos, p, hand, hit);
    }

    @Override
    public @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (InteractionUtil.isInAlternateUseMode(p)) {
            var result = GeneratorFrameBlock.tryDetachComponent(state, level, pos, p);
            if (result != null) {
                return result;
            }
        }
        return super.useWithoutItem(state, level, pos, p, hit);
    }

    @Override
    public void openGui(SingularityGeneratorBlockEntity tile, Player p) {
        MenuOpener.open(SingularityGeneratorMenu.TYPE, p, MenuLocators.forBlockEntity(tile));
    }

    public static class SG1k extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG1k> {
        public SG1k(Properties props) {
            super(props);
        }
    }

    public static class SG4k extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG4k> {
        public SG4k(Properties props) {
            super(props);
        }
    }

    public static class SG16k extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG16k> {
        public SG16k(Properties props) {
            super(props);
        }
    }

    public static class SG64k extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG64k> {
        public SG64k(Properties props) {
            super(props);
        }
    }

    public static class SG256k extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG256k> {
        public SG256k(Properties props) {
            super(props);
        }
    }

    public static class SG1m extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG1m> {
        public SG1m(Properties props) {
            super(props);
        }
    }

    public static class SG4m extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG4m> {
        public SG4m(Properties props) {
            super(props);
        }
    }

    public static class SG16m extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG16m> {
        public SG16m(Properties props) {
            super(props);
        }
    }

    public static class SG64m extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG64m> {
        public SG64m(Properties props) {
            super(props);
        }
    }

    public static class SG256m extends SingularityGeneratorBlock<SingularityGeneratorBlockEntity.SG256m> {
        public SG256m(Properties props) {
            super(props);
        }
    }
}
