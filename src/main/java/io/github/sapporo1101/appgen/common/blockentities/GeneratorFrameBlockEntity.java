package io.github.sapporo1101.appgen.common.blockentities;

import appeng.api.networking.GridFlags;
import appeng.api.orientation.BlockOrientation;
import appeng.api.orientation.RelativeSide;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import com.glodblock.github.glodium.util.GlodUtil;
import io.github.sapporo1101.appgen.common.AGSingletons;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.Set;

public abstract class GeneratorFrameBlockEntity extends AENetworkedBlockEntity {
    public GeneratorFrameBlockEntity(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
        super(blockEntityType, pos, blockState);
        this.getMainNode().setIdlePowerUsage(0F).setFlags(GridFlags.REQUIRE_CHANNEL);
    }

    public static class Singularity extends GeneratorFrameBlockEntity {
        public Singularity(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(Singularity.class, Singularity::new, AGSingletons.SINGULARITY_GENERATOR_FRAME), pos, blockState);
        }
    }

    public static class Flux extends GeneratorFrameBlockEntity {
        public Flux(BlockPos pos, BlockState blockState) {
            super(GlodUtil.getTileType(Flux.class, Flux::new, AGSingletons.FLUX_GENERATOR_FRAME), pos, blockState);
        }

        @Override
        public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
            return EnumSet.complementOf(EnumSet.of(orientation.getSide(RelativeSide.TOP)));
        }
    }
}
