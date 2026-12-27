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
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.rotation.PowerLoomBlockEntity;
import net.dries007.tfc.common.blocks.devices.PowerLoomBlock;
import net.dries007.tfc.common.recipes.LoomRecipe;
import net.dries007.tfc.util.Helpers;

public class PowerLoomBlockEntityRenderer implements BlockEntityRenderer<PowerLoomBlockEntity, PowerLoomBlockEntityRenderer.RenderState>
{
    private static final Identifier STEEL = Helpers.identifier("block/metal/block/steel");
    private static final Identifier BAR = Helpers.identifier("block/devices/power_loom/bar");
    private static final float ANIM_SPEED_MULTIPLIER = 16f;

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(PowerLoomBlockEntity loom, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(loom, state, partialTick, cameraPosition, breakProgress);
        state.visible = loom.getLevel() != null;
        if (!state.visible)
        {
            state.texture = null;
            return;
        }

        final Direction facing = loom.getBlockState().getValue(PowerLoomBlock.FACING);
        state.facing = facing;
        state.axleAxis = facing.getCounterClockWise().getAxis();
        state.rotationAngle = loom.getRotationAngle(partialTick);

        final LoomRecipe recipe = loom.getRecipe();
        state.hasRecipe = recipe != null;
        state.texture = recipe != null ? recipe.getInProgressTexture() : loom.getLastTexture();
        state.count = recipe != null ? loom.getCount() : 0;
        state.inputCount = recipe != null ? recipe.getInputCount() : 1;
        state.stepCount = recipe != null ? recipe.getStepCount() : 1;
        state.progress = recipe != null && recipe.getStepCount() > 0 ? loom.getProgress() / (float) recipe.getStepCount() : 1f;
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        final TextureAtlasSprite steel = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(STEEL);
        stack.pushPose();
        AxleBlockEntityRenderer.applyRotation(stack, state.axleAxis, -state.rotationAngle);
        collector.submitCustomGeometry(stack, RenderType.cutout(), (pose, buffer) ->
            RenderHelpers.renderTexturedCuboid(pose, buffer, steel, state.lightCoords, 0,
                7 / 16f, 7f / 16f, 1f / 16f, 9f / 16f, 9f / 16f, 15f / 16f, false));
        stack.popPose();

        stack.pushPose();
        final int meta = state.facing.get2DDataValue();
        stack.translate(0.5D, 0.0D, 0.5D);
        stack.mulPose(Axis.YP.rotationDegrees(180.0F - 90.0F * meta));
        stack.translate(-0.5D, 0.0D, -0.5D);

        final TextureAtlasSprite barSprite = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(BAR);
        final TextureAtlasSprite fabricSprite = state.texture == null ? null : Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS).apply(state.texture);
        collector.submitCustomGeometry(stack, RenderType.cutout(), (pose, buffer) -> {
            final float animAngle = state.rotationAngle * ANIM_SPEED_MULTIPLIER;
            final float sinAngle = Mth.sin(animAngle);
            final float baseY = 10.25f / 16f;

            if (fabricSprite != null)
            {
                if (state.hasRecipe)
                {
                    final int maxPieces = Math.max(1, state.inputCount);
                    final float stripWidth = 12f / 16f / maxPieces;
                    final float maxPeakHeight = 3f / 16f;
                    final float peakOffset = Math.abs(sinAngle) * maxPeakHeight;
                    final int completedStrips = state.stepCount > 0
                        ? (int) (state.progress * state.count)
                        : 0;

                    for (int i = 0; i < state.count; i++)
                    {
                        final float stripMinX = 2f / 16f + i * stripWidth;
                        final float stripMaxX = 2f / 16f + (i + 1) * stripWidth;
                        final float vAtMinX;
                        final float vAtMaxX;
                        if (i < completedStrips)
                        {
                            vAtMinX = (float) (maxPieces - i) / maxPieces * 12f / 16f;
                            vAtMaxX = (float) (maxPieces - i - 1) / maxPieces * 12f / 16f;
                        }
                        else
                        {
                            vAtMinX = 12f / 16f / maxPieces;
                            vAtMaxX = 0f;
                        }

                        final boolean raised = (i % 2 == 0) == (sinAngle > 0);
                        final float peakY = baseY + (raised ? peakOffset : 0);
                        final float apexZ = (i % 2 == 0) ? 6f / 16f : 8f / 16f;

                        if (raised && peakOffset > 0)
                        {
                            renderStripSegment(pose, buffer, fabricSprite, state.lightCoords, 0, stripMinX, stripMaxX, baseY, 0f, baseY, apexZ - 4f / 16f, vAtMinX, vAtMaxX);
                            renderStripSegment(pose, buffer, fabricSprite, state.lightCoords, 0, stripMinX, stripMaxX, baseY, apexZ - 4f / 16f, peakY, apexZ, vAtMinX, vAtMaxX);
                            renderStripSegment(pose, buffer, fabricSprite, state.lightCoords, 0, stripMinX, stripMaxX, peakY, apexZ, baseY, apexZ + 4f / 16f, vAtMinX, vAtMaxX);
                            renderStripSegment(pose, buffer, fabricSprite, state.lightCoords, 0, stripMinX, stripMaxX, baseY, apexZ + 4f / 16f, baseY, 1f, vAtMinX, vAtMaxX);
                        }
                        else
                        {
                            renderStripSegment(pose, buffer, fabricSprite, state.lightCoords, 0, stripMinX, stripMaxX, baseY, 0f, baseY, 1f, vAtMinX, vAtMaxX);
                        }
                    }
                }
                else
                {
                    renderStripSegment(pose, buffer, fabricSprite, state.lightCoords, 0,
                        2f / 16f, 14f / 16f, baseY, 0f, baseY, 1f, 12f / 16f, 0f);
                }
            }

            final boolean weaving = state.hasRecipe;
            final float barCenterY = baseY + 2f / 16f;
            final float bar1Y = weaving ? barCenterY + sinAngle * 1.5f / 16f : barCenterY;
            final float bar2Y = weaving ? barCenterY - sinAngle * 1.5f / 16f : barCenterY;

            RenderHelpers.renderTexturedCuboid(pose, buffer, barSprite, state.lightCoords, 0,
                1f / 16f, bar1Y - 1f / 16f, 5.5f / 16f, 15f / 16f, bar1Y + 1f / 16f, 6.5f / 16f);
            RenderHelpers.renderTexturedCuboid(pose, buffer, barSprite, state.lightCoords, 0,
                1f / 16f, bar2Y - 1f / 16f, 7.5f / 16f, 15f / 16f, bar2Y + 1f / 16f, 8.5f / 16f);

            final float shuttleZ = weaving ? 11f / 16f + Mth.sin(2f * animAngle) / 16f : 11f / 16f;
            RenderHelpers.renderTexturedCuboid(pose, buffer, barSprite, state.lightCoords, 0,
                0, baseY + 1f / 16f, shuttleZ - 0.5f / 16f, 1f, baseY + 3f / 16f, shuttleZ + 0.5f / 16f);

            if (weaving)
            {
                final float weftX = 8f / 16f - Mth.cos(animAngle) * 6f / 16f;
                RenderHelpers.renderTexturedCuboid(pose, buffer, barSprite, state.lightCoords, 0,
                    weftX - 1f / 16f, baseY, 9.5f / 16f, weftX + 1f / 16f, baseY + 1f / 16f, 10.5f / 16f);
            }
        });

        stack.popPose();
    }

    private static void renderStripSegment(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite,
        int light, int overlay, float x1, float x2, float yFront, float zFront, float yBack, float zBack, float vAtX1, float vAtX2)
    {
        final float uFront = sprite.getU(zFront);
        final float uBack = sprite.getU(zBack);
        final float v1 = sprite.getV(vAtX1);
        final float v2 = sprite.getV(vAtX2);

        submitVertex(pose, buffer, x1, yFront, zFront, uFront, v1, light, overlay, 0, 1, 0);
        submitVertex(pose, buffer, x1, yBack, zBack, uBack, v1, light, overlay, 0, 1, 0);
        submitVertex(pose, buffer, x2, yBack, zBack, uBack, v2, light, overlay, 0, 1, 0);
        submitVertex(pose, buffer, x2, yFront, zFront, uFront, v2, light, overlay, 0, 1, 0);

        submitVertex(pose, buffer, x1, yBack, zBack, uBack, v1, light, overlay, 0, -1, 0);
        submitVertex(pose, buffer, x1, yFront, zFront, uFront, v1, light, overlay, 0, -1, 0);
        submitVertex(pose, buffer, x2, yFront, zFront, uFront, v2, light, overlay, 0, -1, 0);
        submitVertex(pose, buffer, x2, yBack, zBack, uBack, v2, light, overlay, 0, -1, 0);
    }

    private static void submitVertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z,
                                     float u, float v, int light, int overlay, float nx, float ny, float nz)
    {
        buffer.addVertex(pose, x, y, z)
            .setColor(0xFFFFFFFF)
            .setUv(u, v)
            .setOverlay(overlay)
            .setLight(light)
            .setNormal(pose, nx, ny, nz);
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable public Identifier texture;
        public Direction facing = Direction.NORTH;
        public Direction.Axis axleAxis = Direction.Axis.Z;
        public float rotationAngle;
        public float progress;
        public int count;
        public int inputCount;
        public int stepCount;
        public boolean hasRecipe;
        public boolean visible;
    }
}
