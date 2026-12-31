/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;

import net.dries007.tfc.common.blockentities.PitKilnBlockEntity;
import net.dries007.tfc.common.blocks.devices.PitKilnBlock;

public class PitKilnBlockEntityRenderer extends PlacedItemBlockEntityRenderer<PitKilnBlockEntity>
{
    public PitKilnBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    public PlacedItemBlockEntityRenderer.RenderState createRenderState()
    {
        return new PlacedItemBlockEntityRenderer.RenderState();
    }

    @Override
    public void extractRenderState(PitKilnBlockEntity pitKiln, PlacedItemBlockEntityRenderer.RenderState state, float partialTick,
        net.minecraft.world.phys.Vec3 cameraPosition,
        @org.jetbrains.annotations.Nullable net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderState.extractBase(pitKiln, state, breakProgress);
        state.shouldRender = pitKiln.getBlockState().getValue(PitKilnBlock.STAGE) <= 9;
    }

    @Override
    public void submit(PlacedItemBlockEntityRenderer.RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.shouldRender)
        {
            super.submit(state, poseStack, collector, camera);
        }
    }

}
