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
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.model.entity.WaterWheelModel;
import net.dries007.tfc.common.blockentities.rotation.WaterWheelBlockEntity;
import net.dries007.tfc.common.blocks.rotation.WaterWheelBlock;

public class WaterWheelBlockEntityRenderer implements BlockEntityRenderer<WaterWheelBlockEntity, WaterWheelBlockEntityRenderer.RenderState>
{
    private final WaterWheelModel model;

    public WaterWheelBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.model = new WaterWheelModel(context.bakeLayer(RenderHelpers.layerId("water_wheel")));
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(WaterWheelBlockEntity wheel, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(wheel, state, partialTick, cameraPosition, breakProgress);
        if (wheel.getBlockState().getBlock() instanceof WaterWheelBlock block)
        {
            state.texture = block.getTextureLocation();
        }
        state.rotationAngle = wheel.getRotationAngle(partialTick);
        state.rotateAxisZ = wheel.getBlockState().getValue(WaterWheelBlock.AXIS) == Direction.Axis.Z;
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.texture == null)
        {
            return;
        }

        stack.pushPose();
        stack.translate(0.5f, -0.5f, 0.5f);

        if (state.rotateAxisZ)
        {
            stack.mulPose(Axis.YN.rotationDegrees(90f));
        }

        model.setupAnim(state);
        collector.submitModel(model, state, stack, state.texture, state.lightCoords, 0, 0);
        stack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(WaterWheelBlockEntity blockEntity)
    {
        return AABB.INFINITE;
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable
        public Identifier texture;
        public float rotationAngle;
        public boolean rotateAxisZ;
    }
}
