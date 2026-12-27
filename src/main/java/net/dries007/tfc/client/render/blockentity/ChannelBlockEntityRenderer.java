/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.extensions.FluidRendererExtension;
import net.dries007.tfc.common.blockentities.ChannelBlockEntity;
import net.dries007.tfc.common.blocks.devices.ChannelBlock;

public class ChannelBlockEntityRenderer implements BlockEntityRenderer<ChannelBlockEntity, ChannelBlockEntityRenderer.RenderState>
{
    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(ChannelBlockEntity channel, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(channel, state, partialTick, cameraPosition, breakProgress);
        state.flowTexture = null;
        state.flowColor = 0xFFFFFFFF;
        state.flowing = channel.hasFlow();
        if (!state.flowing)
        {
            return;
        }

        final Fluid fluid = BuiltInRegistries.FLUID.get(channel.getFluid());
        state.flowTexture = FluidRendererExtension.of(fluid).stillTexture();
        state.flowColor = RenderHelpers.getFluidColor(fluid);
        final var source = channel.getFlowSource();
        state.sourceDirection = source.getLeft();
        state.sourceDistance = source.getRight();
        state.renderFlowSource = channel.isConnectedToAnotherChannel();
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.flowing || state.flowTexture == null)
        {
            return;
        }

        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(state.flowTexture);
        collector.submitCustomGeometry(poseStack, RenderType.cutout(), (pose, buffer) -> {
            drawCuboid(pose, buffer, sprite, state.flowColor, state.lightCoords, ChannelBlock.CHANNEL_FLOW_CENTER_SHAPE.bounds(), new Matrix4f());

            final Direction direction = state.sourceDirection;
            final AABB sourceBounds;
            final Matrix4f sourceTransform = new Matrix4f();
            if (direction == Direction.UP)
            {
                sourceBounds = ChannelBlock.CHANNEL_FLOW_UP_SHAPE.bounds();
            }
            else
            {
                sourceBounds = (state.renderFlowSource ? ChannelBlock.CHANNEL_FLOW_EAST_SHAPE_LONG : ChannelBlock.CHANNEL_FLOW_EAST_SHAPE).bounds();
                sourceTransform.translate(0.5F, 0F, 0.5F);
                final float angle = switch (direction)
                {
                    case EAST -> 0F;
                    case NORTH -> (float) (Math.PI / 2);
                    case WEST -> (float) Math.PI;
                    case SOUTH -> (float) (Math.PI * 1.5);
                    default -> 0F;
                };
                sourceTransform.rotateY(angle);
                sourceTransform.translate(-0.5F, 0F, -0.5F);
            }
            drawCuboid(pose, buffer, sprite, state.flowColor, state.lightCoords, sourceBounds, sourceTransform);

            if (direction == Direction.UP)
            {
                for (int offset = 1; offset < state.sourceDistance; offset++)
                {
                    final Matrix4f dropTransform = new Matrix4f().translate(0F, offset, 0F);
                    drawCuboid(pose, buffer, sprite, state.flowColor, state.lightCoords, ChannelBlock.CHANNEL_FLOW_LONG_FALL_SHAPE.bounds(), dropTransform);
                }
            }
        });
    }

    private static void drawCuboid(PoseStack.Pose pose, net.minecraft.client.renderer.SubmitNodeCollector.VertexConsumer buffer,
        TextureAtlasSprite sprite, int color, int light, AABB bounds, Matrix4f transform)
    {
        final float minX = (float) bounds.minX;
        final float minY = (float) bounds.minY;
        final float minZ = (float) bounds.minZ;
        final float maxX = (float) bounds.maxX;
        final float maxY = (float) bounds.maxY;
        final float maxZ = (float) bounds.maxZ;
        final float xPixels = 16F * (maxX - minX);
        final float yPixels = 16F * (maxY - minY);
        final float zPixels = 16F * (maxZ - minZ);
        final Matrix3f normalTransform = new Matrix3f(transform).invert().transpose();

        drawFace(pose, buffer, sprite, color, light, transform, normalTransform,
            RenderHelpers.getXVertices(minX, minY, minZ, maxX, maxY, maxZ), zPixels, yPixels, 1F, 0F, 0F);
        drawFace(pose, buffer, sprite, color, light, transform, normalTransform,
            RenderHelpers.getYVertices(minX, minY, minZ, maxX, maxY, maxZ), zPixels, xPixels, 0F, 1F, 0F);
        drawFace(pose, buffer, sprite, color, light, transform, normalTransform,
            RenderHelpers.getZVertices(minX, minY, minZ, maxX, maxY, maxZ), xPixels, yPixels, 0F, 0F, 1F);
    }

    private static void drawFace(PoseStack.Pose pose, net.minecraft.client.renderer.SubmitNodeCollector.VertexConsumer buffer,
        TextureAtlasSprite sprite, int color, int light, Matrix4f transform, Matrix3f normalTransform,
        float[][] vertices, float uSize, float vSize, float normalX, float normalY, float normalZ)
    {
        final Vector3f position = new Vector3f();
        final Vector3f normal = new Vector3f();
        for (float[] vertex : vertices)
        {
            transform.transformPosition(vertex[0], vertex[1], vertex[2], position);
            normal.set(vertex[5] * normalX, vertex[5] * normalY, vertex[5] * normalZ);
            normalTransform.transform(normal);
            buffer.addVertex(pose, position.x, position.y, position.z)
                .setColor(color)
                .setUv(sprite.getU(vertex[3] * uSize / 16F), sprite.getV(vertex[4] * vSize / 16F))
                .setLight(light)
                .setOverlay(0)
                .setNormal(pose, normal.x, normal.y, normal.z);
        }
    }

    @Override
    public AABB getRenderBoundingBox(ChannelBlockEntity channel)
    {
        if (channel.hasFlow())
        {
            final Vec3 worldPosition = channel.getBlockPos().getCenter();
            if (channel.getFlowSource().getLeft() == Direction.UP)
            {
                final int height = 1 + channel.getFlowSource().getRight();
                return new AABB(worldPosition.add(-1.5, -0.5, -1.5), worldPosition.add(1.5, height, 1.5));
            }
            return new AABB(worldPosition.add(-1.5, -0.5, -1.5), worldPosition.add(1.5, 1.5, 1.5));
        }
        return new AABB(channel.getBlockPos());
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable public Identifier flowTexture;
        public Direction sourceDirection = Direction.UP;
        public int flowColor = 0xFFFFFFFF;
        public int sourceDistance;
        public boolean renderFlowSource;
        public boolean flowing;
    }
}
