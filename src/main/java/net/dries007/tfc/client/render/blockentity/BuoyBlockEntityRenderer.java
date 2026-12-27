/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockDisplayContext;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.BuoyBlockEntity;
import net.dries007.tfc.util.Helpers;

public class BuoyBlockEntityRenderer implements BlockEntityRenderer<BuoyBlockEntity, BuoyBlockEntityRenderer.RenderState>
{
    private static final float BOB_SPEED = 0.06f;
    private static final float BOB_HEIGHT = 1 / 32f;
    private static final float ROCK_SPEED = 0.045f;
    private static final float ROCK_DEGREES = 6f;
    private static final float MAX_LEAN_DEGREES = 15f;
    private static final float SPIN_DEGREES_PER_TICK = 0.4f;
    private static final float PIVOT_Y = 3 / 16f;
    private static final float SINK_DEPTH = 5 / 16f;
    private static final float ROPE_MIN = 7.5f / 16f;
    private static final float ROPE_MAX = 8.5f / 16f;
    private static final Identifier ROPE_TEXTURE = Helpers.identifier("block/burlap");
    private static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

    private final net.minecraft.client.renderer.block.BlockModelResolver blockModelResolver;

    public BuoyBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.blockModelResolver = context.getBlockModelResolver();
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(BuoyBlockEntity buoy, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(buoy, state, partialTick, cameraPosition, breakProgress);

        final Level level = buoy.getLevel();
        if (level == null)
        {
            state.visible = false;
            state.ropeLights = new int[0];
            state.model.clear();
            return;
        }

        final BlockState blockState = buoy.getBlockState();
        blockModelResolver.update(state.model, blockState, BLOCK_DISPLAY_CONTEXT);
        state.visible = true;

        final BlockPos pos = buoy.getBlockPos();
        state.time = buoy.getPhase(partialTick) + (HashCommon.mix(pos.asLong()) & 0xFFFF);
        state.windStrength = buoy.getWindStrength();
        state.windX = buoy.getWindX();
        state.windZ = buoy.getWindZ();

        state.ropeCount = buoy.isTrapConnected() ? buoy.getRopes() : 0;
        state.ropeLights = new int[state.ropeCount];
        final BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int depth = 1; depth <= state.ropeCount; depth++)
        {
            state.ropeLights[depth - 1] = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, cursor.move(0, -1, 0));
        }
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        if (state.ropeCount > 0)
        {
            final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(ROPE_TEXTURE);
            collector.submitCustomGeometry(stack, RenderType.cutout(), (pose, buffer) -> renderRope(pose, buffer, sprite, state));
        }

        stack.pushPose();
        stack.translate(0.5f, PIVOT_Y - SINK_DEPTH, 0.5f);

        final float rockDegrees = ROCK_DEGREES * (1 + state.windStrength * 1.5f);
        stack.translate(0, Math.sin(state.time * BOB_SPEED) * BOB_HEIGHT * (1 + state.windStrength), 0);

        final float windLength = Mth.sqrt(state.windX * state.windX + state.windZ * state.windZ);
        if (windLength > 1e-4f)
        {
            stack.mulPose(new Quaternionf().rotationAxis(state.windStrength * MAX_LEAN_DEGREES * Mth.DEG_TO_RAD, state.windZ / windLength, 0, -state.windX / windLength));
        }

        stack.mulPose(Axis.XP.rotationDegrees((float) Math.sin(state.time * ROCK_SPEED) * rockDegrees));
        stack.mulPose(Axis.ZP.rotationDegrees((float) Math.cos(state.time * ROCK_SPEED * 0.7f) * rockDegrees));
        stack.mulPose(Axis.YP.rotationDegrees((float) ((state.time * SPIN_DEGREES_PER_TICK) % 360)));

        stack.translate(-0.5f, -PIVOT_Y, -0.5f);
        state.model.submit(stack, collector, state.lightCoords, 0, 0);
        stack.popPose();
    }

    private static void renderRope(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, RenderState state)
    {
        for (int index = 0; index < state.ropeCount; index++)
        {
            final int depth = index + 1;
            final float top = Math.min(1 - depth, -SINK_DEPTH);
            final float bottom = -depth;
            final float width = 16f * (ROPE_MAX - ROPE_MIN);
            final float height = 16f * (top - bottom);
            final int light = state.ropeLights[index];

            renderRopeQuads(pose, buffer, sprite, light,
                RenderHelpers.getXVertices(ROPE_MIN, bottom, ROPE_MIN, ROPE_MAX, top, ROPE_MAX),
                width, height, 1, 0, 0);
            renderRopeQuads(pose, buffer, sprite, light,
                RenderHelpers.getZVertices(ROPE_MIN, bottom, ROPE_MIN, ROPE_MAX, top, ROPE_MAX),
                width, height, 0, 0, 1);
        }
    }

    private static void renderRopeQuads(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int light,
                                        float[][] vertices, float uSize, float vSize, float normalX, float normalY, float normalZ)
    {
        for (float[] vertex : vertices)
        {
            final float nx = vertex[5] * normalX;
            final float ny = vertex[5] * normalY;
            final float nz = vertex[5] * normalZ;
            final float shade = RenderHelpers.getShade(nx, ny, nz);
            final int color = ARGB32.colorFromFloat(1f, shade, shade, shade);
            buffer.addVertex(pose, vertex[0], vertex[1], vertex[2])
                .setColor(color)
                .setUv(sprite.getU(vertex[3] * uSize / 16f), sprite.getV(vertex[4] * vSize / 16f))
                .setOverlay(0)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
        }
    }

    @Override
    public AABB getRenderBoundingBox(BuoyBlockEntity buoy)
    {
        final BlockPos pos = buoy.getBlockPos();
        return new AABB(pos.getX(), pos.getY() - buoy.getRopes() - 1, pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public final BlockModelRenderState model = new BlockModelRenderState();
        public int[] ropeLights = new int[0];
        public int ropeCount;
        public double time;
        public float windStrength;
        public float windX;
        public float windZ;
        public boolean visible;
    }
}
