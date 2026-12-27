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
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.TFCColors;
import net.dries007.tfc.client.extensions.FluidRendererExtension;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.SluiceBlockEntity;
import net.dries007.tfc.common.blocks.devices.SluiceBlock;
import net.dries007.tfc.util.Helpers;

public class SluiceBlockEntityRenderer implements BlockEntityRenderer<SluiceBlockEntity, SluiceBlockEntityRenderer.RenderState>
{
    private final ItemModelResolver itemModelResolver;

    public SluiceBlockEntityRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(SluiceBlockEntity sluice, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(sluice, state, partialTick, cameraPosition, breakProgress);

        final var blockState = sluice.getBlockState();
        state.visible = blockState.getValue(SluiceBlock.UPPER);
        state.facing = blockState.getValue(SluiceBlock.FACING);
        state.itemRotation = RenderHelpers.itemTimeRotation();

        for (int slot = 0; slot < SluiceBlockEntity.MAX_SOIL; slot++)
        {
            final ItemStack stack = sluice.getInventory().getStackInSlot(slot);
            final ItemStackRenderState itemState = state.items[slot];
            itemState.clear();
            if (state.visible && !stack.isEmpty())
            {
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, sluice.getLevel(), null, 0);
            }
        }

        final Fluid fluid = state.visible ? sluice.getFlow() : null;
        state.flowTexture = null;
        state.flowColor = 0xFFFFFFFF;
        if (fluid != null)
        {
            state.flowTexture = FluidRendererExtension.of(fluid).stillTexture();
            state.flowColor = Helpers.isFluid(fluid, TFCTags.Fluids.ANY_INFINITE_WATER)
                ? TFCColors.getWaterColor(sluice.getBlockPos())
                : RenderHelpers.getFluidColor(fluid);
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        poseStack.pushPose();
        switch (state.facing)
        {
            case NORTH -> poseStack.translate(1F, 0F, 1F);
            case WEST ->
            {
                poseStack.translate(1F, 0F, 0F);
                poseStack.mulPose(Axis.YP.rotationDegrees(180F));
            }
            case EAST ->
            {
                poseStack.translate(0F, 0F, 1F);
                poseStack.mulPose(Axis.YP.rotationDegrees(180F));
            }
            case SOUTH, UP, DOWN -> { }
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(state.facing.get2DDataValue() * 90F));

        for (int slot = 0; slot < state.items.length; slot++)
        {
            final ItemStackRenderState item = state.items[slot];
            if (!item.isEmpty())
            {
                final int step = slot / 4;
                final int across = slot % 4;
                final float x = 0.125F + (0.25F * across);
                final float y = 0.96875F - 0.0125F - (0.125F * step);
                final float z = 0.15625F - 0.0125F + (0.25F * step);

                poseStack.pushPose();
                poseStack.translate(x, y, z);
                poseStack.scale(0.3F, 0.3F, 0.3F);
                poseStack.mulPose(Axis.YP.rotationDegrees(state.itemRotation));
                item.submit(poseStack, collector, state.lightCoords, 0, 0);
                poseStack.popPose();
            }
        }

        if (state.flowTexture != null)
        {
            final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(state.flowTexture);
            collector.submitCustomGeometry(poseStack, RenderType.entityTranslucentCull(RenderHelpers.BLOCKS_ATLAS),
                (pose, buffer) -> renderFluidFlow(pose, buffer, sprite, state.flowColor, state.lightCoords));
        }

        poseStack.popPose();
    }

    private static void renderFluidFlow(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int color, int light)
    {
        // Top
        vertex(pose, buffer, 0.05F, 1.033F, 0F, color, sprite.getU(0F), sprite.getV(0F), light);
        vertex(pose, buffer, 0.05F, -0.15F, 2.45F, color, sprite.getU(0F), sprite.getV(1F), light);
        vertex(pose, buffer, 0.95F, -0.15F, 2.45F, color, sprite.getU(1F), sprite.getV(1F), light);
        vertex(pose, buffer, 0.95F, 1.033F, 0F, color, sprite.getU(1F), sprite.getV(0F), light);

        // Bottom
        vertex(pose, buffer, 0.05F, 0.833F, 0F, color, sprite.getU(0F), sprite.getV(0F), light);
        vertex(pose, buffer, 0.05F, -0.3F, 2.45F, color, sprite.getU(0F), sprite.getV(1F), light);
        vertex(pose, buffer, 0.95F, -0.3F, 2.45F, color, sprite.getU(1F), sprite.getV(1F), light);
        vertex(pose, buffer, 0.95F, 0.833F, 0F, color, sprite.getU(1F), sprite.getV(0F), light);

        // Left side
        vertex(pose, buffer, 0.05F, -0.15F, 2.45F, color, sprite.getU(0F), sprite.getV(0F), light);
        vertex(pose, buffer, 0.05F, 1.033F, 0F, color, sprite.getU(0F), sprite.getV(1F), light);
        vertex(pose, buffer, 0.05F, 0.833F, 0F, color, sprite.getU(1F), sprite.getV(1F), light);
        vertex(pose, buffer, 0.05F, -0.3F, 2.45F, color, sprite.getU(1F), sprite.getV(0F), light);

        // Right side
        vertex(pose, buffer, 0.95F, 1.033F, 0F, color, sprite.getU(0F), sprite.getV(0F), light);
        vertex(pose, buffer, 0.95F, -0.15F, 2.45F, color, sprite.getU(0F), sprite.getV(1F), light);
        vertex(pose, buffer, 0.95F, -0.3F, 2.45F, color, sprite.getU(1F), sprite.getV(1F), light);
        vertex(pose, buffer, 0.95F, 0.833F, 0F, color, sprite.getU(1F), sprite.getV(0F), light);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, int color, float u, float v, int light)
    {
        buffer.addVertex(pose, x, y, z)
            .setColor(color)
            .setUv(u, v)
            .setOverlay(0)
            .setLight(light)
            .setNormal(pose, 0, 0, 1);
    }

    public static class RenderState extends BlockEntityRenderState
    {
        private final ItemStackRenderState[] items = createItemStates();
        @Nullable public Identifier flowTexture;
        public Direction facing = Direction.NORTH;
        public int flowColor;
        public float itemRotation;
        public boolean visible;

        private static ItemStackRenderState[] createItemStates()
        {
            final ItemStackRenderState[] states = new ItemStackRenderState[SluiceBlockEntity.MAX_SOIL];
            for (int i = 0; i < states.length; i++)
            {
                states[i] = new ItemStackRenderState();
            }
            return states;
        }
    }
}
