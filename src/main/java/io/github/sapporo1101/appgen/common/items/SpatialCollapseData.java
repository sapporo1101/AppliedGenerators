package io.github.sapporo1101.appgen.common.items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.sapporo1101.appgen.common.blocks.DegenerateCoreBlock;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public record SpatialCollapseData(BlockPos size, List<BlockState> blocks) {

    public SpatialCollapseData {
        size = size.immutable();
        blocks = List.copyOf(blocks);
    }

    public static final Codec<SpatialCollapseData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BlockPos.CODEC.fieldOf("size").forGetter(SpatialCollapseData::size),
            BlockState.CODEC.listOf().fieldOf("blocks").forGetter(SpatialCollapseData::blocks)
    ).apply(inst, SpatialCollapseData::new));

    public static final StreamCodec<ByteBuf, List<BlockState>> BLOCKS_STREAM_CODEC =
            ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY).apply(ByteBufCodecs.list(64));

    public static final StreamCodec<ByteBuf, SpatialCollapseData> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SpatialCollapseData::size,
            BLOCKS_STREAM_CODEC, SpatialCollapseData::blocks,
            SpatialCollapseData::new
    );

    public record Counts(int normal, int electron, int neutron, int quark) {
        public int total() {
            return normal + electron + neutron + quark;
        }
    }

    public Counts countBlocks() {
        int normal = 0, electron = 0, neutron = 0, quark = 0;
        for (BlockState state : this.blocks) {
            if (state.isAir()) continue;
            Block block = state.getBlock();
            if (block instanceof DegenerateCoreBlock.Electron) {
                electron++;
            } else if (block instanceof DegenerateCoreBlock.Neutron) {
                neutron++;
            } else if (block instanceof DegenerateCoreBlock.Quark) {
                quark++;
            } else {
                normal++;
            }
        }
        return new Counts(normal, electron, neutron, quark);
    }
}
