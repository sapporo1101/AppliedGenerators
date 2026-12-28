package io.github.sapporo1101.appgen.client.render;

import appeng.api.orientation.BlockOrientation;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

public class SpatialCollapseGeneratorRenderState extends BlockEntityRenderState {
    public final BlockModelRenderState block = new BlockModelRenderState();
    public BlockOrientation orientation = BlockOrientation.NORTH_UP;
    public boolean running;
    public float progress;
}
