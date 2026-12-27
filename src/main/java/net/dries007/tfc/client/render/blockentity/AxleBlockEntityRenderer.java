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
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.rotation.AxleBlockEntity;
import net.dries007.tfc.common.blocks.rotation.AxleBlock;

public class AxleBlockEntityRenderer implements BlockEntityRenderer<AxleBlockEntity, AxleBlockEntityRenderer.RenderState>
{
    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(AxleBlockEntity axle, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(axle, state, partialTick, cameraPosition, breakProgress);
        state.texture = null;
        final var blockState = axle.getBlockState();
        if (axle.getLevel() != null && blockState.getBlock() instanceof AxleBlock axleBlock)
        {
            state.texture = axleBlock.getAxleTextureLocation();
            state.axis = blockState.getValue(AxleBlock.AXIS);
            state.rotationAngle = -axle.getRotationAngle(partialTick);
        }
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.texture == null)
        {
            return;
        }

        final var sprite = RenderHelpers.blockTexture(state.texture);
        stack.pushPose();
        applyRotation(stack, state.axis, state.rotationAngle);
        collector.submitCustomGeometry(stack, RenderType.cutout(), (pose, buffer) ->
            RenderHelpers.renderTexturedCuboid(pose, buffer, sprite, state.lightCoords, 0,
                6F / 16F, 6F / 16F, 0F, 10F / 16F, 10F / 16F, 1F, false));
        stack.popPose();
    }

    public static void applyRotation(PoseStack stack, Direction.Axis axis, float rotationAngle)
    {
        stack.translate(0.5F, 0.5F, 0.5F);

        switch (axis)
        {
            case X -> stack.mulPose(Axis.YP.rotationDegrees(90F));
            case Y -> stack.mulPose(Axis.XP.rotationDegrees(-90F));
            case Z -> { }
        }

        stack.mulPose(Axis.ZP.rotation(rotationAngle));
        stack.translate(-0.5F, -0.5F, -0.5F);
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable public Identifier texture;
        public Direction.Axis axis = Direction.Axis.Y;
        public float rotationAngle;
    }
}
