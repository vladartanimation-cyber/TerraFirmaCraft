/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
import net.dries007.tfc.common.blockentities.LoomBlockEntity;
import net.dries007.tfc.common.blocks.wood.TFCLoomBlock;
import net.dries007.tfc.common.recipes.LoomRecipe;

public class LoomBlockEntityRenderer implements BlockEntityRenderer<LoomBlockEntity, LoomBlockEntityRenderer.RenderState>
{
    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(LoomBlockEntity loom, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(loom, state, partialTick, cameraPosition, breakProgress);

        state.planksTexture = loom.getBlockState().getBlock() instanceof TFCLoomBlock block ? block.getTextureLocation() : null;
        state.facing = loom.getBlockState().getValue(TFCLoomBlock.FACING).get2DDataValue();
        state.currentBoolean = loom.currentBoolean();
        state.tileZ = (float) loom.getAnimPos();

        final LoomRecipe recipe = loom.getRecipe();
        state.hasRecipe = recipe != null;
        state.texture = recipe != null ? recipe.getInProgressTexture() : loom.getLastTexture();
        state.progress = recipe != null && recipe.getStepCount() > 0 ? loom.getProgress() / (float) recipe.getStepCount() : 1f;
        state.count = recipe != null ? loom.getCount() : 0;
        state.inputCount = recipe != null ? recipe.getInputCount() : 1;
        state.stepCount = recipe != null ? recipe.getStepCount() : 1;
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (state.planksTexture == null && state.texture == null)
        {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - 90.0F * state.facing));
        poseStack.translate(-0.5D, 0.0D, -0.5D);

        if (state.planksTexture != null)
        {
            final TextureAtlasSprite planks = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(state.planksTexture);
            collector.submitCustomGeometry(poseStack, RenderType.cutout(), (pose, buffer) -> {
                final float upperOffset = state.currentBoolean ? state.tileZ : 0;
                RenderHelpers.renderTexturedCuboid(pose, buffer, planks, state.lightCoords, 0,
                    0.0625F, 0.3125F, 0.5626F - upperOffset, 0.9375F, 0.375F, 0.625F - upperOffset);
                final float lowerOffset = state.currentBoolean ? 0 : state.tileZ;
                RenderHelpers.renderTexturedCuboid(pose, buffer, planks, state.lightCoords, 0,
                    0.0625F, 0.09375F, 0.5626F - lowerOffset, 0.9375F, 0.15625F, 0.625F - lowerOffset);
            });
        }

        if (state.texture != null)
        {
            final TextureAtlasSprite progressSprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(state.texture);
            collector.submitCustomGeometry(poseStack, RenderType.cutout(), (pose, buffer) -> {
                if (state.hasRecipe)
                {
                    drawMaterial(pose, buffer, progressSprite, state, state.tileZ * 2F / 3F);
                    drawProduct(pose, buffer, progressSprite, state.progress, state.lightCoords);
                }
                else
                {
                    drawProduct(pose, buffer, progressSprite, 1f, state.lightCoords);
                }
            });
        }

        poseStack.popPose();
    }

    private static void drawProduct(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, float progress, int light)
    {
        for (float[] vertex : RenderHelpers.getDiagonalPlaneVertices(
            0.1875F, 0.9375F, 0.749F,
            0.8125F, 0.9375F - 0.625F * progress, 0.749F,
            0F, 0F, 1F, progress))
        {
            submitVertex(pose, buffer, sprite, light, vertex);
        }
    }

    private static void drawMaterial(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, RenderState state, float tileZ)
    {
        final int maxPieces = Math.max(1, state.inputCount);
        final float upperOffset = state.currentBoolean ? tileZ : 0;
        final float lowerOffset = state.currentBoolean ? 0 : tileZ;
        final float y1 = 0.9375F - 0.625F / Math.max(1, state.stepCount) * state.progress * state.stepCount;
        final float z1 = 0.75F;

        for (int i = 0; i < state.count; i++)
        {
            final boolean upper = i % 2 == 0;
            final float texX1 = upper ? 0F : 0.125F;
            final float texY1 = 0F;
            final float texX2 = upper ? 0.0625F : 0.1875F;
            final float texY2 = upper ? 0.125F : 0.1875F;
            final float z2 = upper ? 0.75F - upperOffset : 0.75F - lowerOffset;
            final float y2 = upper ? 0.34375F : 0.125F;

            final float x1 = 0.1875F + 0.625F / maxPieces * i;
            final float x2 = 0.1875F + 0.625F / maxPieces * (i + 1F);
            for (float[] vertex : RenderHelpers.getDiagonalPlaneVertices(x1, y1, z1 - 0.001F, x2, y2, z2 - 0.001F, texX1, texY1, texX2, texY2))
            {
                submitVertex(pose, buffer, sprite, state.lightCoords, vertex);
            }

            final float bottomTexX1 = upper ? 0F : texX1;
            final float bottomTexY1 = 0.5F;
            final float bottomTexY2 = 0.5625F;
            for (float[] vertex : RenderHelpers.getDiagonalPlaneVertices(x1, 0F, z1 - 0.001F, x2, y2, z2 - 0.001F, bottomTexX1, bottomTexY1, texX2, bottomTexY2))
            {
                submitVertex(pose, buffer, sprite, state.lightCoords, vertex);
            }
        }
    }

    private static void submitVertex(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int light, float[] vertex)
    {
        buffer.addVertex(pose, vertex[0], vertex[1], vertex[2])
            .setColor(0xFFFFFFFF)
            .setUv(sprite.getU(vertex[3]), sprite.getV(vertex[4]))
            .setOverlay(0)
            .setLight(light)
            .setNormal(pose, 0, 1, 0);
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable public Identifier planksTexture;
        @Nullable public Identifier texture;
        public float tileZ;
        public float progress;
        public int facing;
        public int count;
        public int inputCount;
        public int stepCount;
        public boolean currentBoolean;
        public boolean hasRecipe;
    }
}
