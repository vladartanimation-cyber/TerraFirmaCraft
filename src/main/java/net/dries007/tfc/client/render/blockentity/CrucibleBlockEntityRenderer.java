/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.client.extensions.common.FluidRendererExtension;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.CrucibleBlockEntity;
import net.dries007.tfc.config.TFCConfig;

public class CrucibleBlockEntityRenderer implements BlockEntityRenderer<CrucibleBlockEntity, CrucibleBlockEntityRenderer.RenderState>
{
    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(CrucibleBlockEntity crucible, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(crucible, state, partialTick, cameraPosition, breakProgress);

        final var fluidStack = crucible.getAlloyResult();
        if (!fluidStack.isEmpty())
        {
            state.texture = FluidRendererExtension.of(fluidStack.getFluid()).stillTexture();
            state.color = RenderHelpers.getFluidColor(fluidStack);
            state.height = ((float) fluidStack.getAmount() / TFCConfig.SERVER.crucibleCapacity.get() * 13f + 2f) / 16f;
            state.hasFluid = true;
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.hasFluid || state.texture == null)
        {
            return;
        }

        collector.submitCustomGeometry(
            poseStack,
            RenderType.entityTranslucentCull(RenderHelpers.BLOCKS_ATLAS),
            (pose, buffer) -> RenderHelpers.renderTexturedFace(
                pose, buffer, state.color,
                3f / 16, 3f / 16, 13f / 16, 13f / 16,
                state.height, 0, state.lightCoords, state.texture
            )
        );
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public boolean hasFluid;
        public @Nullable Identifier texture;
        public int color;
        public float height;
    }
}
