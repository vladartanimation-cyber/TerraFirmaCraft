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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.GlassBasinBlockEntity;
import net.dries007.tfc.util.Helpers;

public class GlassBasinBlockEntityRenderer implements BlockEntityRenderer<GlassBasinBlockEntity, GlassBasinBlockEntityRenderer.RenderState>
{
    private static final Identifier TEXTURE = Helpers.identifier("block/glass/3");

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(GlassBasinBlockEntity glass, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(glass, state, partialTick, cameraPosition, breakProgress);
        state.visible = glass.getAnimationTicks() > -1;
        if (state.visible)
        {
            state.fillHeight = Math.min(glass.getAnimationTicks(), 60) / 60f;
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(TEXTURE);
        collector.submitCustomGeometry(poseStack, RenderType.solid(), (pose, buffer) -> renderFace(pose, buffer, sprite, state.lightCoords, state.fillHeight));
    }

    private static void renderFace(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int light, float height)
    {
        buffer.addVertex(pose, 0f, height, 0f).setColor(0xFFFFFF).setUv(sprite.getU(0f), sprite.getV(0f)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
        buffer.addVertex(pose, 0f, height, 1f).setColor(0xFFFFFF).setUv(sprite.getU(0f), sprite.getV(1f)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
        buffer.addVertex(pose, 1f, height, 1f).setColor(0xFFFFFF).setUv(sprite.getU(1f), sprite.getV(1f)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
        buffer.addVertex(pose, 1f, height, 0f).setColor(0xFFFFFF).setUv(sprite.getU(1f), sprite.getV(0f)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public boolean visible;
        public float fillHeight;
    }
}
