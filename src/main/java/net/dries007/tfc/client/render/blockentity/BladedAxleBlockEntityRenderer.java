/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.rotation.BladedAxleBlockEntity;
import net.dries007.tfc.common.blocks.rotation.BladedAxleBlock;
import net.dries007.tfc.util.Helpers;

public class BladedAxleBlockEntityRenderer implements BlockEntityRenderer<BladedAxleBlockEntity, BladedAxleBlockEntityRenderer.RenderState>
{
    private static final Identifier BLADE_TEXTURE = Helpers.identifier("block/metal/block/steel");

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(BladedAxleBlockEntity axle, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(axle, state, partialTick, cameraPosition, breakProgress);
        state.axleTexture = null;
        if (axle.getLevel() != null && axle.getBlockState().getBlock() instanceof BladedAxleBlock block)
        {
            state.axleTexture = block.getAxleTextureLocation();
            state.axis = axle.getBlockState().getValue(BladedAxleBlock.AXIS);
            state.rotationAngle = -axle.getRotationAngle(partialTick);
        }
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.axleTexture == null)
        {
            return;
        }

        final var axleSprite = RenderHelpers.blockTexture(state.axleTexture);
        final var bladeSprite = RenderHelpers.blockTexture(BLADE_TEXTURE);
        stack.pushPose();
        AxleBlockEntityRenderer.applyRotation(stack, state.axis, state.rotationAngle);
        collector.submitCustomGeometry(stack, RenderType.cutout(), (pose, buffer) -> {
            RenderHelpers.renderTexturedCuboid(pose, buffer, axleSprite, state.lightCoords, 0,
                6F / 16F, 6F / 16F, 0F, 10F / 16F, 10F / 16F, 1F, false);
            RenderHelpers.renderTexturedCuboid(pose, buffer, bladeSprite, state.lightCoords, 0,
                7F / 16F, 10F / 16F, 6F / 16F, 9F / 16F, 17.5F / 16F, 10F / 16F, false);
        });
        stack.popPose();
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable public Identifier axleTexture;
        public Direction.Axis axis = Direction.Axis.Y;
        public float rotationAngle;
    }
}
