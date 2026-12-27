/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import java.util.HashMap;
import java.util.Map;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.extensions.FluidRendererExtension;
import net.dries007.tfc.common.blockentities.MoldTableBlockEntity;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.fluid.FluidComponent;
import net.dries007.tfc.common.component.mold.IMold;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.recipes.CastingRecipe;
import net.dries007.tfc.common.recipes.HeatingRecipe;
import net.dries007.tfc.common.blocks.devices.ChannelBlock;
import net.dries007.tfc.util.MetalItem;

public class MoldBlockEntityRenderer implements BlockEntityRenderer<MoldTableBlockEntity, MoldBlockEntityRenderer.RenderState>
{
    private static final Map<Fluid, MetalItem> FLUID_TO_METAL_ITEM = new HashMap<>();

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(MoldTableBlockEntity mold, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(mold, state, partialTick, cameraPosition, breakProgress);

        state.hasFlow = mold.hasSource();
        state.flowTexture = null;
        state.flowDistance = 0;
        state.flowDirection = Direction.UP;
        if (state.hasFlow)
        {
            final FluidStack flowingFluid = mold.getFluidToRender();
            state.flowTexture = FluidRendererExtension.of(flowingFluid.getFluid()).stillTexture();
            state.flowColor = RenderHelpers.getFluidColor(flowingFluid);
            final Pair<Direction, Byte> flowSource = mold.getFlowSource();
            state.flowDirection = flowSource.getLeft();
            state.flowDistance = flowSource.getRight();
        }

        state.hasContent = false;
        state.contentTexture = null;
        state.contentColor = 0xFFFFFFFF;
        state.contentIsFluid = false;
        state.fillPercent = 0f;

        final ItemStack moldStack = mold.getMoldStack();
        final IMold moldItem = IMold.get(moldStack);
        if (moldItem != null)
        {
            final FluidStack fluidInTank = moldItem.getFluidInTank(0);
            MetalItem solidMetal = MetalItem.unknown();

            if (!mold.getOutputStack().isEmpty())
            {
                state.fillPercent = 1f;
                state.hasContent = true;

                final HeatingRecipe recipe = HeatingRecipe.getRecipe(mold.getOutputStack());
                if (recipe != null)
                {
                    solidMetal = getMetalItemFromFluidStack(recipe.getDisplayOutputFluid());
                }
            }
            else if (fluidInTank.getAmount() > 0)
            {
                state.fillPercent = (float) fluidInTank.getAmount() / moldItem.getTankCapacity(0);
                state.hasContent = true;
                if (moldItem.isMolten())
                {
                    state.contentIsFluid = true;
                    state.contentTexture = FluidRendererExtension.of(fluidInTank.getFluid()).stillTexture();
                    state.contentColor = RenderHelpers.getFluidColor(fluidInTank);
                }
                else
                {
                    solidMetal = getMetalItemFromFluidStack(fluidInTank);
                }
            }

            if (state.hasContent && !state.contentIsFluid)
            {
                state.contentTexture = solidMetal.softTextureId();
            }
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (state.hasFlow && state.flowTexture != null)
        {
            final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(state.flowTexture);
            collector.submitCustomGeometry(poseStack, RenderType.cutout(), (pose, buffer) -> {
                if (state.flowDirection == Direction.UP)
                {
                    renderShape(pose, buffer, sprite, state.flowColor, state.lightCoords, ChannelBlock.CHANNEL_FLOW_CENTER_SHAPE.bounds(), 0, 0);
                }

                final AABB sourceBounds = state.flowDirection == Direction.UP
                    ? ChannelBlock.CHANNEL_FLOW_UP_SHAPE.bounds()
                    : ChannelBlock.CHANNEL_FLOW_EAST_SHAPE_LONG.bounds();
                final int yaw = switch (state.flowDirection)
                {
                    case EAST, UP -> 0;
                    case NORTH -> 90;
                    case WEST -> 180;
                    case SOUTH -> 270;
                    case DOWN -> 0;
                };
                renderShape(pose, buffer, sprite, state.flowColor, state.lightCoords, sourceBounds, yaw, 0);

                for (int offset = 1; state.flowDirection == Direction.UP && offset < state.flowDistance; offset++)
                {
                    renderShape(pose, buffer, sprite, state.flowColor, state.lightCoords, ChannelBlock.CHANNEL_FLOW_LONG_FALL_SHAPE.bounds(), 0, offset);
                }
            });
        }

        if (state.hasContent && state.contentTexture != null)
        {
            final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(state.contentTexture);
            final RenderType renderType = state.contentIsFluid ? RenderType.entityTranslucentCull(RenderHelpers.BLOCKS_ATLAS) : RenderType.cutout();
            final float y = (1f + state.fillPercent * 0.95f) / 16f;
            collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) ->
                renderMoldFill(pose, buffer, sprite, state.contentColor, state.lightCoords, y)
            );
        }
    }

    private static void renderShape(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int color, int light, AABB bounds, int yaw, float offsetY)
    {
        renderCuboidQuads(pose, buffer, sprite, color, light,
            RenderHelpers.getXVertices((float) bounds.minX, (float) bounds.minY, (float) bounds.minZ, (float) bounds.maxX, (float) bounds.maxY, (float) bounds.maxZ),
            16f * (float) (bounds.maxZ - bounds.minZ), 16f * (float) (bounds.maxY - bounds.minY), 1f, 0f, 0f, yaw, offsetY);
        renderCuboidQuads(pose, buffer, sprite, color, light,
            RenderHelpers.getYVertices((float) bounds.minX, (float) bounds.minY, (float) bounds.minZ, (float) bounds.maxX, (float) bounds.maxY, (float) bounds.maxZ),
            16f * (float) (bounds.maxZ - bounds.minZ), 16f * (float) (bounds.maxX - bounds.minX), 0f, 1f, 0f, yaw, offsetY);
        renderCuboidQuads(pose, buffer, sprite, color, light,
            RenderHelpers.getZVertices((float) bounds.minX, (float) bounds.minY, (float) bounds.minZ, (float) bounds.maxX, (float) bounds.maxY, (float) bounds.maxZ),
            16f * (float) (bounds.maxX - bounds.minX), 16f * (float) (bounds.maxY - bounds.minY), 0f, 0f, 1f, yaw, offsetY);
    }

    private static void renderCuboidQuads(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int color, int light,
                                          float[][] vertices, float uSize, float vSize, float normalX, float normalY, float normalZ, int yaw, float offsetY)
    {
        for (float[] vertex : vertices)
        {
            float x = vertex[0] - 0.5f;
            float z = vertex[2] - 0.5f;
            float nx = vertex[5] * normalX;
            float nz = vertex[5] * normalZ;
            switch (yaw)
            {
                case 90 ->
                {
                    final float oldX = x;
                    x = z;
                    z = -oldX;
                    final float oldNormalX = nx;
                    nx = nz;
                    nz = -oldNormalX;
                }
                case 180 ->
                {
                    x = -x;
                    z = -z;
                    nx = -nx;
                    nz = -nz;
                }
                case 270 ->
                {
                    final float oldX = x;
                    x = -z;
                    z = oldX;
                    final float oldNormalX = nx;
                    nx = -nz;
                    nz = oldNormalX;
                }
                default -> { }
            }

            x += 0.5f;
            z += 0.5f;
            final float ny = vertex[5] * normalY;
            final float shade = RenderHelpers.getShade(nx, ny, nz);
            final int shadedColor = ARGB32.colorFromFloat(1f, shade, shade, shade);
            final int finalColor = ARGB32.multiply(color, shadedColor);
            buffer.addVertex(pose, x, vertex[1] + offsetY, z)
                .setColor(finalColor)
                .setUv(sprite.getU(vertex[3] * uSize / 16f), sprite.getV(vertex[4] * vSize / 16f))
                .setOverlay(0)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
        }
    }

    private static void renderMoldFill(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int color, int light, float height)
    {
        final float[][] vertices = RenderHelpers.getYVertices(2f / 16, 1f / 16, 2f / 16, 14f / 16, height, 14f / 16);
        final float uSize = 12f;
        final float vSize = 12f;
        for (int i = 0; i < 4; i++)
        {
            final float[] vertex = vertices[i];
            buffer.addVertex(pose, vertex[0], vertex[1], vertex[2])
                .setColor(color)
                .setUv(sprite.getU(vertex[3] * uSize / 16f), sprite.getV(vertex[4] * vSize / 16f))
                .setOverlay(0)
                .setLight(light)
                .setNormal(pose, 0, 1, 0);
        }
    }

    private static MetalItem getMetalItemFromFluidStack(FluidStack fluidStack)
    {
        return FLUID_TO_METAL_ITEM.computeIfAbsent(fluidStack.getFluid(), fluid -> {
            final ItemStack ingotMold = new ItemStack(TFCItems.FIRE_INGOT_MOLD);
            ingotMold.set(TFCComponents.FLUID, new FluidComponent(new FluidStack(fluid, 9999)));
            final CastingRecipe castingRecipe = CastingRecipe.get(IMold.get(ingotMold));
            if (castingRecipe == null)
            {
                return MetalItem.unknown();
            }
            return MetalItem.getOrUnknown(castingRecipe.getResultItem());
        });
    }

    @Override
    public AABB getRenderBoundingBox(MoldTableBlockEntity mold)
    {
        if (mold.hasSource())
        {
            final Vec3 worldPosition = mold.getBlockPos().getCenter();
            if (mold.getFlowSource().getLeft() == Direction.UP)
            {
                return new AABB(worldPosition.add(-1.5, -0.5, -1.5), worldPosition.add(1.5, 1 + mold.getFlowSource().getRight(), 1.5));
            }
            return new AABB(worldPosition.add(-1.5, -0.5, -1.5), worldPosition.add(1.5, 1.5, 1.5));
        }
        return new AABB(mold.getBlockPos());
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public boolean hasFlow;
        @Nullable public Identifier flowTexture;
        public int flowColor;
        public Direction flowDirection = Direction.UP;
        public int flowDistance;
        public boolean hasContent;
        public boolean contentIsFluid;
        @Nullable public Identifier contentTexture;
        public int contentColor;
        public float fillPercent;
    }
}
