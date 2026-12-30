package io.github.sapporo1101.appgen.common.blocks;

import appeng.api.orientation.BlockOrientation;
import appeng.api.orientation.IOrientationStrategy;
import appeng.api.orientation.OrientationStrategies;
import appeng.api.orientation.RelativeSide;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import io.github.sapporo1101.appgen.common.blockentities.SpatialCollapseGeneratorBlockEntity;
import io.github.sapporo1101.appgen.menu.SpatialCollapseGeneratorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class SpatialCollapseGeneratorBlock extends BlockBaseGui<SpatialCollapseGeneratorBlockEntity> {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final Map<Direction.Axis, VoxelShape> SHAPES = Map.of(
            Direction.Axis.X, Shapes.or(
                    Block.box(0, 0, 0, 4, 16, 16),
                    Block.box(4, 1, 1, 12, 15, 15),
                    Block.box(12, 0, 0, 16, 16, 16)
            ),
            Direction.Axis.Y, Shapes.or(
                    Block.box(0, 0, 0, 16, 4, 16),
                    Block.box(1, 4, 1, 15, 12, 15),
                    Block.box(0, 12, 0, 16, 16, 16)
            ),
            Direction.Axis.Z, Shapes.or(
                    Block.box(0, 0, 0, 16, 16, 4),
                    Block.box(1, 1, 4, 15, 15, 12),
                    Block.box(0, 0, 12, 16, 16, 16)
            )
    );

    public SpatialCollapseGeneratorBlock() {
        super(metalProps().strength(4.2F).noOcclusion());
        this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }

    @Override
    protected BlockState updateBlockStateFromBlockEntity(BlockState currentState, SpatialCollapseGeneratorBlockEntity be) {
        be.isOn = be.isGenerating();
        return currentState.setValue(ACTIVE, be.isOn);
    }

    @Override
    protected void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos fromPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, fromPos, movedByPiston);
        final SpatialCollapseGeneratorBlockEntity be = this.getBlockEntity(level, pos);
        if (be != null) be.updateRedstoneState();
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPES.get(BlockOrientation.get(state).getSide(RelativeSide.TOP).getAxis());
    }

    @Override
    public IOrientationStrategy getOrientationStrategy() {
        return OrientationStrategies.full();
    }

    @Override
    public void openGui(SpatialCollapseGeneratorBlockEntity tile, Player p) {
        MenuOpener.open(SpatialCollapseGeneratorMenu.TYPE, p, MenuLocators.forBlockEntity(tile));
    }
}
