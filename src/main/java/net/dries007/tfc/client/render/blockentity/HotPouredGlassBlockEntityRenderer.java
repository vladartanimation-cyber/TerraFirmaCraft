/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.HotPouredGlassBlockEntity;
import net.dries007.tfc.util.Helpers;

public class HotPouredGlassBlockEntityRenderer implements BlockEntityRenderer<HotPouredGlassBlockEntity, HotPouredGlassBlockEntityRenderer.RenderState>
{
    private static final Identifier VERY_VERY_HOT = Helpers.identifier("block/glass/3");
    private static final Identifier HOT = Helpers.identifier("block/glass/1");

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(HotPouredGlassBlockEntity glass, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(glass, state, partialTick, cameraPosition, breakProgress);

        final float ticks = (40f - glass.getAnimationTicks()) / 40f;
        state.visible = false;
        state.texture = null;

        if (glass.isInitialTransition())
        {
            state.texture = VERY_VERY_HOT;
            final float progress = !glass.isInitialized() ? 0f : ticks;
            final float inset = Mth.lerp(progress, 4f, 0f) / 16f;
            final float height = Mth.lerp(progress, 8f, 1f) / 16f;
            state.minX = inset;
            state.minY = 0f;
            state.minZ = inset;
            state.maxX = 1f - inset;
            state.maxY = height;
            state.maxZ = 1f - inset;
            state.visible = true;
        }
        else if (ticks > 0f)
        {
            state.texture = HOT;
            state.minX = 0f;
            state.minY = 0f;
            state.minZ = 0f;
            state.maxX = 1f;
            state.maxY = Mth.lerp(ticks, 0.025f, 1f / 16f);
            state.maxZ = 1f;
            state.visible = true;
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (!state.visible || state.texture == null)
        {
            return;
        }

        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(state.texture);
        collector.submitCustomGeometry(poseStack, RenderType.cutout(), (pose, buffer) ->
            renderCuboid(pose, buffer, sprite, state.lightCoords, 0,
                state.minX, state.minY, state.minZ, state.maxX, state.maxY, state.maxZ)
        );
    }

    private static void renderCuboid(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int light, int overlay,
                                     float minX, float minY, float minZ, float maxX, float maxY, float maxZ)
    {
        renderQuads(pose, buffer, sprite, light, overlay,
            RenderHelpers.getXVertices(minX, minY, minZ, maxX, maxY, maxZ),
            16f * (maxZ - minZ), 16f * (maxY - minY), 1f, 0f, 0f);
        renderQuads(pose, buffer, sprite, light, overlay,
            RenderHelpers.getYVertices(minX, minY, minZ, maxX, maxY, maxZ),
            16f * (maxZ - minZ), 16f * (maxX - minX), 0f, 1f, 0f);
        renderQuads(pose, buffer, sprite, light, overlay,
            RenderHelpers.getZVertices(minX, minY, minZ, maxX, maxY, maxZ),
            16f * (maxX - minX), 16f * (maxY - minY), 0f, 0f, 1f);
    }

    private static void renderQuads(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int light, int overlay,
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
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
        }
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable
        public Identifier texture;
        public boolean visible;
        public float minX;
        public float minY;
        public float minZ;
        public float maxX;
        public float maxY;
        public float maxZ;
    }
}
