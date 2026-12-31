/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.rotation.CrankshaftBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.rotation.ConnectedAxleBlock;
import net.dries007.tfc.common.blocks.rotation.CrankshaftBlock;
import net.dries007.tfc.common.blocks.rotation.FluidPumpBlock;
import net.dries007.tfc.util.Helpers;

public class CrankshaftBlockEntityRenderer implements BlockEntityRenderer<CrankshaftBlockEntity, CrankshaftBlockEntityRenderer.RenderState>
{
    public static final Identifier WHEEL_MODEL = RenderHelpers.modelId("block/crankshaft_wheel");
    public static final Identifier ROD_TEXTURE = Helpers.identifier("block/metal/block/steel");
    public static final Identifier PUMP_TEXTURE = Helpers.identifier("block/metal/smooth/brass");

    private static final StandaloneModelKey<BlockStateModelPart> WHEEL_MODEL_KEY = new StandaloneModelKey<>(WHEEL_MODEL::toString);

    public static void registerStandaloneModels(ModelEvent.RegisterStandalone event)
    {
        event.register(WHEEL_MODEL_KEY, SimpleUnbakedStandaloneModel.simpleModelWrapper(WHEEL_MODEL));
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(CrankshaftBlockEntity crankshaft, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderState.extractBase(crankshaft, state, breakProgress);

        state.part = crankshaft.getBlockState().getValue(CrankshaftBlock.PART);
        state.face = crankshaft.getBlockState().getValue(CrankshaftBlock.FACING);
        state.rotationAngle = 0f;
        state.connectedAxleTexture = null;
        state.hasPump = false;
        state.wheelModel.clear();

        if (crankshaft.getLevel() == null || !(crankshaft.getBlockState().getBlock() instanceof CrankshaftBlock))
        {
            return;
        }

        CrankshaftBlockEntity rotationSource = crankshaft;
        if (state.part == CrankshaftBlock.Part.SHAFT && crankshaft.getRotationNode().rotation() == null)
        {
            final BlockEntity mainPart = crankshaft.getLevel().getBlockEntity(crankshaft.getBlockPos().relative(state.face, -1));
            if (mainPart instanceof CrankshaftBlockEntity mainEntity)
            {
                rotationSource = mainEntity;
            }
            else
            {
                return;
            }
        }

        state.rotationAngle = CrankshaftBlockEntity.calculateRealRotationAngle(rotationSource, state.face, partialTick);

        if (state.part == CrankshaftBlock.Part.BASE)
        {
            final BlockStateModelPart wheelPart = Minecraft.getInstance().getModelManager().getStandaloneModel(WHEEL_MODEL_KEY);
            if (wheelPart != null)
            {
                state.wheelModel.setupModel(new Matrix4f(), false).add(wheelPart);
            }

            final var adjacentAxleState = crankshaft.getLevel().getBlockState(crankshaft.getBlockPos().relative(state.face.getCounterClockWise()));
            if (adjacentAxleState.getBlock() instanceof ConnectedAxleBlock axleBlock && crankshaft.getRotationNode().isConnectedToNetwork())
            {
                state.connectedAxleTexture = axleBlock.getAxleTextureLocation();
            }
        }
        else
        {
            final BlockPos pumpPos = crankshaft.getBlockPos().relative(state.face);
            final var pumpState = crankshaft.getLevel().getBlockState(pumpPos);
            state.hasPump = pumpState.getBlock() == TFCBlocks.STEEL_PUMP.get()
                && state.face == pumpState.getValue(FluidPumpBlock.FACING);

            final CrankshaftBlockEntity.ShaftMovement movement = CrankshaftBlockEntity.calculateShaftMovement(state.rotationAngle);
            state.pistonLength = CrankshaftBlockEntity.PISTON_LENGTH + 1f / 32f;
            state.armLength = CrankshaftBlockEntity.ARM_LENGTH;
            state.lengthEH = movement.lengthEH();
            state.raiseAngle = movement.raiseAngle();
        }
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state.breakProgress != null && state.wheelModel.isEmpty() && state.part == CrankshaftBlock.Part.BASE)
        {
            return;
        }

        stack.pushPose();
        stack.translate(0.5f, 0.5f, 0.5f);
        stack.rotate(Axis.YP.rotationDegrees(180f - 90f * state.face.get2DDataValue()));

        if (state.part == CrankshaftBlock.Part.BASE)
        {
            stack.rotate(Axis.XP.rotation(state.rotationAngle + (float) Math.PI));
            stack.translate(-0.5f, -0.5f, -0.5f);

            if (!state.wheelModel.isEmpty())
            {
                state.wheelModel.submitMultiLayer(stack, collector, state.lightCoords, 0, 0);
            }

            if (state.connectedAxleTexture != null)
            {
                final var axleSprite = RenderHelpers.blockTexture(state.connectedAxleTexture);
                collector.submitCustomGeometry(stack, RenderTypes.cutoutMovingBlock(), (pose, buffer) ->
                    RenderHelpers.renderTexturedCuboid(pose, buffer, axleSprite, state.lightCoords, 0,
                        0, 6f / 16f, 6f / 16f, 6f / 16f, 10f / 16f, 10f / 16f, false));
            }
        }
        else
        {
            stack.translate(-0.5f, -0.5f, -0.5f);
            final var rodSprite = RenderHelpers.blockTexture(ROD_TEXTURE);
            final var pumpSprite = RenderHelpers.blockTexture(PUMP_TEXTURE);

            final float armRadius = 1f / 16f;
            final float boxRadius = 2f / 16f;
            stack.translate(8f / 16f + armRadius, 8f / 16f, state.lengthEH);

            collector.submitCustomGeometry(stack, RenderTypes.cutoutMovingBlock(), (pose, buffer) -> {
                // Connecting box
                RenderHelpers.renderTexturedCuboid(pose, buffer, rodSprite, state.lightCoords, 0,
                    -boxRadius, -boxRadius, -boxRadius, boxRadius, boxRadius, boxRadius);

                // Piston
                RenderHelpers.renderTexturedCuboid(pose, buffer, rodSprite, state.lightCoords, 0,
                    -armRadius, -armRadius, -state.pistonLength, armRadius, armRadius, armRadius);

                // Pump connector
                if (state.hasPump)
                {
                    RenderHelpers.renderTexturedCuboid(pose, buffer, pumpSprite, state.lightCoords, 0,
                        -2f / 16f, -2f / 16f, -state.pistonLength - 3f / 32f,
                        2f / 16f, 2f / 16f, -state.pistonLength + 5f / 32f);
                }
            });

            stack.rotate(Axis.XP.rotation(state.raiseAngle));
            collector.submitCustomGeometry(stack, RenderTypes.cutoutMovingBlock(), (pose, buffer) ->
                RenderHelpers.renderTexturedCuboid(pose, buffer, rodSprite, state.lightCoords, 0,
                    -armRadius, -armRadius, -armRadius, armRadius, armRadius, state.armLength + armRadius));
        }

        stack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(CrankshaftBlockEntity blockEntity)
    {
        return AABB.INFINITE;
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public final BlockModelRenderState wheelModel = new BlockModelRenderState();
        public CrankshaftBlock.Part part = CrankshaftBlock.Part.BASE;
        public Direction face = Direction.NORTH;
        @Nullable public Identifier connectedAxleTexture;
        public float rotationAngle;
        public float pistonLength;
        public float armLength;
        public float lengthEH;
        public float raiseAngle;
        public boolean hasPump;
    }
}
