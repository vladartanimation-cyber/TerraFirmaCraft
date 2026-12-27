/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.client.extensions.common.FluidRendererExtension;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.BarrelBlockEntity;
import net.dries007.tfc.common.blocks.devices.BarrelBlock;
import net.dries007.tfc.config.TFCConfig;

public class BarrelBlockEntityRenderer implements BlockEntityRenderer<BarrelBlockEntity, BarrelBlockEntityRenderer.RenderState>
{
    private final ItemModelResolver itemModelResolver;

    public BarrelBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(BarrelBlockEntity barrel, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(barrel, state, partialTick, cameraPosition, breakProgress);

        final var blockState = barrel.getBlockState();
        state.visible = !blockState.getValue(BarrelBlock.SEALED) && blockState.getValue(BarrelBlock.FACING) == Direction.UP;

        state.hasFluid = false;
        state.fluidTexture = null;
        final var fluidStack = barrel.getInventory().getFluidInTank(0);
        if (state.visible && !fluidStack.isEmpty())
        {
            final float fillPercent = (float) fluidStack.getAmount() / TFCConfig.SERVER.barrelCapacity.get();
            final float subtract = fillPercent > 0.03F ? 0F : (0.03F - fillPercent) * 7F;
            state.fluidMin = 0.1875F + subtract;
            state.fluidMax = 0.8125F - subtract;
            state.fluidHeight = 0.140625F + (0.75F - 0.015625F) * fillPercent;
            state.fluidTexture = FluidRendererExtension.of(fluidStack.getFluid()).stillTexture();
            state.fluidColor = RenderHelpers.getFluidColor(fluidStack);
            state.hasFluid = true;
        }

        final ItemStack itemStack = barrel.getInventory().getStackInSlot(BarrelBlockEntity.SLOT_ITEM);
        state.item.clear();
        if (state.visible && !itemStack.isEmpty())
        {
            itemModelResolver.updateForTopItem(state.item, itemStack, ItemDisplayContext.FIXED, barrel.getLevel(), null, 0);
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        if (state.hasFluid && state.fluidTexture != null)
        {
            collector.submitCustomGeometry(
                poseStack,
                RenderType.entityTranslucentCull(RenderHelpers.BLOCKS_ATLAS),
                (pose, buffer) -> RenderHelpers.renderTexturedFace(
                    pose, buffer, state.fluidColor,
                    state.fluidMin, state.fluidMin, state.fluidMax, state.fluidMax,
                    state.fluidHeight, 0, state.lightCoords, state.fluidTexture
                )
            );
        }

        if (!state.item.isEmpty())
        {
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.15625F, 0.5F);
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.XP.rotationDegrees(90F));
            state.item.submit(poseStack, collector, state.lightCoords, 0, 0);
            poseStack.popPose();
        }
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public boolean visible;
        public boolean hasFluid;
        @Nullable public Identifier fluidTexture;
        public int fluidColor;
        public float fluidMin;
        public float fluidMax;
        public float fluidHeight;
    }
}
