package io.github.sapporo1101.appgen.client.render;

import appeng.api.orientation.BlockOrientation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.sapporo1101.appgen.common.blockentities.SpatialCollapseGeneratorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public class SpatialCollapseGeneratorRenderer implements BlockEntityRenderer<SpatialCollapseGeneratorBlockEntity> {
    private static final float PIXEL = 0.88F / 16F;
    private static final float HALF_BLOCK = 3F * PIXEL;
    private static final float WIRE_WIDTH = 0.36F * PIXEL;
    private static final float RING_WIDTH = 0.45F * PIXEL;
    private static final float HALF_BEAM_WIDTH = 0.5F * PIXEL;
    private static final float HALF_BEAM_CORE_WIDTH = 0.25F * PIXEL;
    private static final float HALF_BEAM_HEIGHT = 4.5F * PIXEL;
    private static final float GLOW_OFFSET = 0.003F;

    private static final int[] GLOW_COLORS = {0xA566E0, 0xD272DC, 0xFF7FD8, 0xFFB1E8, 0xFFE3F7};
    private static final float[][] GLOW_DITHER = {{0.125F, 0.625F}, {0.875F, 0.375F}};
    private static final int GLOW_DOTS = 8;
    private static final int PINK = 0xFF7FD8;
    private static final int RING = 0xFFC9EF;
    private static final int WHITE = 0xFFFFFF;

    private static final float AFTERIMAGE_DELAY = 1F / CollapseAnimation.CYCLE_TICKS;
    private static final float[] AFTERIMAGE_ALPHA = {0.75F, 0.45F, 0.25F};
    private static final float RING_DURATION = 0.13F;

    private final BlockRenderDispatcher blockRenderer;

    public SpatialCollapseGeneratorRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(@NotNull SpatialCollapseGeneratorBlockEntity be, float partialTicks, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        List<BlockState> blocks = be.getBurningBlocks();
        if (blocks.isEmpty()) return;

        float cycles = be.getBurnAnimationTicks(partialTicks) / CollapseAnimation.CYCLE_TICKS;
        int finished = Mth.floor(cycles);
        float progress = cycles - finished;
        BlockOrientation orientation = BlockOrientation.get(be);
        BlockState blockState = blocks.get(finished % blocks.size());

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(orientation.getQuaternion());

        renderBlock(blockState, progress, packedLight, poseStack, bufferSource);
        renderAfterimages(progress, poseStack, bufferSource);
        renderRing(progress, CollapseAnimation.FLATTENED_AT, 1, 1F, 1.75F, poseStack, bufferSource);
        renderRing(progress, CollapseAnimation.FOLDED_AT, 0, 0.2F, 1.15F, poseStack, bufferSource);
        renderBeam(progress, poseStack, bufferSource);

        poseStack.popPose();
    }

    private void renderBlock(BlockState blockState, float progress, int packedLight, PoseStack poseStack, MultiBufferSource bufferSource) {
        CollapseAnimation.Shape shape = CollapseAnimation.shape(progress);
        if (shape.isGone()) return;

        poseStack.pushPose();
        rotate(poseStack, shape);

        poseStack.pushPose();
        poseStack.scale(2F * HALF_BLOCK * shape.x(), 2F * HALF_BLOCK * shape.y(), 2F * HALF_BLOCK * shape.z());
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        this.blockRenderer.renderSingleBlock(blockState, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        float glow = CollapseAnimation.glow(progress);
        if (glow > 0F) {
            VertexConsumer buffer = bufferSource.getBuffer(RenderType.debugQuads());
            drawGlow(poseStack.last(), buffer, shape, glow);
        }
        poseStack.popPose();
    }

    private static void renderAfterimages(float progress, PoseStack poseStack, MultiBufferSource bufferSource) {
        float visibility = CollapseAnimation.afterimage(progress);
        if (visibility <= 0F) return;

        VertexConsumer buffer = bufferSource.getBuffer(RenderType.debugQuads());
        for (int i = 0; i < AFTERIMAGE_ALPHA.length; i++) {
            CollapseAnimation.Shape shape = CollapseAnimation.shape(progress - AFTERIMAGE_DELAY * (i + 1));
            if (shape.isGone()) continue;

            int color = argb(AFTERIMAGE_ALPHA[i] * visibility, PINK);
            poseStack.pushPose();
            rotate(poseStack, shape);
            drawWireframe(poseStack.last(), buffer, shape, color);
            poseStack.popPose();
        }
    }

    private static void renderRing(float progress, float start, int axis, float fromSize, float toSize, PoseStack poseStack, MultiBufferSource bufferSource) {
        float age = (progress - start) / RING_DURATION;
        if (age < 0F || age >= 1F) return;

        float spread = CollapseAnimation.SETTLE.apply(age);
        float size = Mth.lerp(spread, fromSize, toSize);
        int color = argb(1F - spread, RING);
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.debugQuads());
        drawOutline(poseStack.last(), buffer, axis, 0F, HALF_BLOCK * size, HALF_BLOCK * size, RING_WIDTH * size, RING_WIDTH * size, color);
    }

    private static void renderBeam(float progress, PoseStack poseStack, MultiBufferSource bufferSource) {
        float alpha = CollapseAnimation.beamAlpha(progress);
        if (alpha <= 0F) return;

        float width = CollapseAnimation.beamWidth(progress);
        float height = HALF_BEAM_HEIGHT * CollapseAnimation.beamHeight(progress);
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.debugQuads());
        drawBeam(poseStack.last(), buffer, width, height, alpha);
    }

    private static int argb(float alpha, int rgb) {
        return FastColor.ARGB32.color(Mth.floor(Mth.clamp(alpha, 0F, 1F) * 255F), rgb);
    }

    private static void rotate(PoseStack poseStack, CollapseAnimation.Shape shape) {
        poseStack.mulPose(Axis.YP.rotationDegrees(shape.turn()));
        poseStack.mulPose(Axis.XP.rotationDegrees(shape.rotX()));
        poseStack.mulPose(Axis.YP.rotationDegrees(shape.rotY()));
    }

    static void drawGlow(PoseStack.Pose pose, VertexConsumer buffer, CollapseAnimation.Shape shape, float alpha) {
        for (int axis = 0; axis < 3; axis++) {
            float u = halfU(shape, axis);
            float v = halfV(shape, axis);
            int dotsU = countDots(scaleU(shape, axis));
            int dotsV = countDots(scaleV(shape, axis));
            for (int side = -1; side <= 1; side += 2) {
                float depth = side * halfDepth(shape, axis);
                for (int i = 0; i < dotsU; i++) {
                    for (int j = 0; j < dotsV; j++) {
                        int color = argb(alpha, glowColor(i, dotsU, j, dotsV));
                        drawRect(pose, buffer, axis, depth, dotEdge(u, i, dotsU), dotEdge(v, j, dotsV), dotEdge(u, i + 1, dotsU), dotEdge(v, j + 1, dotsV), color);
                    }
                }
            }
        }
    }

    private static int countDots(float scale) {
        return Mth.clamp(Math.round(GLOW_DOTS * scale), 1, GLOW_DOTS);
    }

    private static float dotEdge(float half, int dot, int dots) {
        return half * (2F * dot / dots - 1F);
    }

    private static int glowColor(int i, int dotsU, int j, int dotsV) {
        float brightness = (1F - (i + 0.5F) / dotsU + (j + 0.5F) / dotsV) / 2F;
        return GLOW_COLORS[(int) (brightness * (GLOW_COLORS.length - 1) + GLOW_DITHER[i % 2][j % 2])];
    }

    static void drawWireframe(PoseStack.Pose pose, VertexConsumer buffer, CollapseAnimation.Shape shape, int color) {
        for (int axis = 0; axis < 3; axis++) {
            float widthU = WIRE_WIDTH * scaleU(shape, axis);
            float widthV = WIRE_WIDTH * scaleV(shape, axis);
            for (int side = -1; side <= 1; side += 2) {
                drawOutline(pose, buffer, axis, side * halfDepth(shape, axis), halfU(shape, axis), halfV(shape, axis), widthU, widthV, color);
            }
        }
    }

    static void drawOutline(PoseStack.Pose pose, VertexConsumer buffer, int axis, float depth, float u, float v, float widthU, float widthV, int color) {
        drawRect(pose, buffer, axis, depth, -u, -v, u, -v + widthV, color);
        drawRect(pose, buffer, axis, depth, -u, v - widthV, u, v, color);
        drawRect(pose, buffer, axis, depth, -u, -v + widthV, -u + widthU, v - widthV, color);
        drawRect(pose, buffer, axis, depth, u - widthU, -v + widthV, u, v - widthV, color);
    }

    private static void drawRect(PoseStack.Pose pose, VertexConsumer buffer, int axis, float depth, float u0, float v0, float u1, float v1, int color) {
        vertex(pose, buffer, axis, depth, u0, v0, color);
        vertex(pose, buffer, axis, depth, u1, v0, color);
        vertex(pose, buffer, axis, depth, u1, v1, color);
        vertex(pose, buffer, axis, depth, u0, v1, color);
    }

    static void drawBeam(PoseStack.Pose pose, VertexConsumer buffer, float width, float height, float alpha) {
        drawPillar(pose, buffer, HALF_BEAM_CORE_WIDTH * width, height, argb(alpha, WHITE));
        drawPillar(pose, buffer, HALF_BEAM_WIDTH * width, height, argb(0.5F * alpha, PINK));
    }

    private static void drawPillar(PoseStack.Pose pose, VertexConsumer buffer, float width, float height, int color) {
        for (int side = -1; side <= 1; side += 2) {
            drawRect(pose, buffer, 0, side * width, -height, -width, height, width, color);
            drawRect(pose, buffer, 2, side * width, -width, -height, width, height, color);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, int axis, float depth, float u, float v, int color) {
        switch (axis) {
            case 0 -> buffer.addVertex(pose, depth, u, v).setColor(color);
            case 1 -> buffer.addVertex(pose, u, depth, v).setColor(color);
            default -> buffer.addVertex(pose, u, v, depth).setColor(color);
        }
    }

    private static float halfDepth(CollapseAnimation.Shape shape, int axis) {
        return HALF_BLOCK * (axis == 0 ? shape.x() : axis == 1 ? shape.y() : shape.z()) + GLOW_OFFSET;
    }

    private static float halfU(CollapseAnimation.Shape shape, int axis) {
        return HALF_BLOCK * scaleU(shape, axis) + GLOW_OFFSET;
    }

    private static float halfV(CollapseAnimation.Shape shape, int axis) {
        return HALF_BLOCK * scaleV(shape, axis) + GLOW_OFFSET;
    }

    private static float scaleU(CollapseAnimation.Shape shape, int axis) {
        return axis == 0 ? shape.y() : shape.x();
    }

    private static float scaleV(CollapseAnimation.Shape shape, int axis) {
        return axis == 2 ? shape.y() : shape.z();
    }
}
