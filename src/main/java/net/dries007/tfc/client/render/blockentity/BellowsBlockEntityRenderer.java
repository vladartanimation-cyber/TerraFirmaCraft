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
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.BellowsBlockEntity;
import net.dries007.tfc.common.blocks.devices.BellowsBlock;
import net.dries007.tfc.util.Helpers;

public class BellowsBlockEntityRenderer implements BlockEntityRenderer<BellowsBlockEntity, BellowsBlockEntityRenderer.RenderState>
{
    private static final Identifier BACK_TEXTURE = Helpers.identifier("block/devices/bellows/back");
    private static final Identifier SIDE_TEXTURE = Helpers.identifier("block/devices/bellows/side");
    private static final int PLANE_COUNT = 4;
    private static final float TEX_WIDTH = 16f / PLANE_COUNT;

    private static final float HEAD_WIDTH = 0.125f;
    private static final float BELLOWS_WIDTH_MIN = 0.125f;
    private static final float BELLOWS_WIDTH_MAX = 0.875f;
    private static final float INDENT_BASE = 0.0125f;
    private static final float INDENT_FACTOR = 1.8f;

    private static final float[][] QUAD_NORMALS = {{-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}};

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(BellowsBlockEntity bellows, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(bellows, state, partialTick, cameraPosition, breakProgress);
        state.facing = bellows.getBlockState().getValue(BellowsBlock.FACING);
        state.width = 1F - bellows.getExtensionLength(partialTick);
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        final var atlas = Minecraft.getInstance().getTextureAtlas(RenderHelpers.BLOCKS_ATLAS);
        final TextureAtlasSprite endSprite = atlas.apply(BACK_TEXTURE);
        final TextureAtlasSprite sideSprite = atlas.apply(SIDE_TEXTURE);
        final int meta = state.facing.get2DDataValue();

        poseStack.pushPose();
        poseStack.translate(0.5D, 0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180F - 90F * meta));
        poseStack.translate(-0.5D, 0D, -0.5D);

        collector.submitCustomGeometry(poseStack, RenderType.cutout(), (pose, buffer) -> {
            drawMiddle(buffer, pose, sideSprite, state.facing, state.width, state.lightCoords, 0);
            RenderHelpers.renderTexturedCuboid(
                pose, buffer, endSprite, state.lightCoords, 0,
                0F, 0F, state.width, 1F, 1F, 0.125F + state.width, false
            );
        });
        poseStack.popPose();
    }

    public static float[][] getVertices(float minX, float minY, float minZ, float maxX, float maxY, float maxZ, float changeX, float changeY)
    {
        return new float[][] {
            {minX, minY, minZ, 0, 1},
            {minX + changeX, minY - changeY, maxZ, 1, 1},
            {minX + changeX, maxY + changeY, maxZ, 1, 0},
            {minX, maxY, minZ, 0, 0},

            {maxX - changeX, minY - changeY, maxZ, 1, 0},
            {maxX, minY, minZ, 0, 0},
            {maxX, maxY, minZ, 0, 1},
            {maxX - changeX, maxY + changeY, maxZ, 1, 1},

            {minX, maxY, minZ, 0, 1},
            {minX + changeX, maxY + changeY, maxZ, 1, 1},
            {maxX - changeX, maxY + changeY, maxZ, 1, 0},
            {maxX, maxY, minZ, 0, 0},

            {minX + changeX, minY - changeY, maxZ, 1, 0},
            {minX, minY, minZ, 0, 0},
            {maxX, minY, minZ, 0, 1},
            {maxX - changeX, minY - changeY, maxZ, 1, 1}
        };
    }

    private static void drawMiddle(VertexConsumer buffer, PoseStack.Pose pose, TextureAtlasSprite sprite, Direction facing, float width, int packedLight, int packedOverlay)
    {
        final Direction side = facing.getClockWise();
        final int sideColor = shadeColor(side.getStepX(), 0, side.getStepZ());
        final int[] quadColors = {sideColor, sideColor, shadeColor(0, -1, 0), shadeColor(0, 1, 0)};

        final float widthPerSection = (width - HEAD_WIDTH) / PLANE_COUNT;
        float currentWidth = HEAD_WIDTH;
        float lastWidth = currentWidth;
        final float change = INDENT_BASE * (INDENT_FACTOR / width);
        for (int i = 0; i < PLANE_COUNT; i++)
        {
            final boolean indented = i % 2 == 0;
            currentWidth += widthPerSection;
            final float min = indented ? BELLOWS_WIDTH_MIN + change : BELLOWS_WIDTH_MIN;
            final float max = indented ? BELLOWS_WIDTH_MAX - change : BELLOWS_WIDTH_MAX;
            final float[][] vertices = getVertices(min, max, currentWidth, max, min, lastWidth,
                indented ? -change : change, indented ? -change : change);

            for (int quad = 0; quad < vertices.length / 4; quad++)
            {
                final float[] normal = QUAD_NORMALS[quad];
                final int color = quadColors[quad];
                for (int j = quad * 4; j < quad * 4 + 4; j++)
                {
                    final float[] vertex = vertices[j];
                    final float u = sprite.getU(((vertex[3] * -TEX_WIDTH) + (TEX_WIDTH * (i + 1))) / 16F);
                    final float v = sprite.getV(vertex[4]);
                    buffer.addVertex(pose, vertex[0], vertex[1], vertex[2])
                        .setColor(color)
                        .setUv(u, v)
                        .setLight(packedLight)
                        .setOverlay(packedOverlay)
                        .setNormal(pose, normal[0], normal[1], normal[2]);
                }
            }
            lastWidth = currentWidth;
        }
    }

    private static int shadeColor(int stepX, int stepY, int stepZ)
    {
        final float shade = RenderHelpers.getShadeForStep(stepX, stepY, stepZ);
        return ARGB.colorFromFloat(1F, shade, shade, shade);
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public Direction facing = Direction.NORTH;
        public float width = 1F;
    }
}
