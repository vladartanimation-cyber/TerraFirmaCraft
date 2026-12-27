/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import java.util.Map;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.rotation.TripHammerBlockEntity;
import net.dries007.tfc.common.blocks.TripHammerBlock;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.Metal;
import net.dries007.tfc.util.rotation.Rotation;

public class TripHammerBlockEntityRenderer implements BlockEntityRenderer<TripHammerBlockEntity, TripHammerBlockEntityRenderer.RenderState>
{
    public static final Identifier ROD_TEXTURE = Helpers.identifier("block/wood/planks/oak");
    public static final Map<Item, Identifier> HAMMER_TEXTURES = RenderHelpers.mapOf(map -> TFCItems.METAL_ITEMS.entrySet()
        .stream()
        .filter(e -> e.getValue().containsKey(Metal.ItemType.HAMMER))
        .forEach(e -> map.accept(e.getValue().get(Metal.ItemType.HAMMER), Helpers.identifier("block/metal/smooth/" + e.getKey().getSerializedName()))));

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(TripHammerBlockEntity hammer, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(hammer, state, partialTick, cameraPosition, breakProgress);

        final var blockState = hammer.getBlockState();
        state.hammerTexture = null;
        state.applyPivot = false;

        if (hammer.getLevel() == null || !(blockState.getBlock() instanceof TripHammerBlock))
        {
            return;
        }

        final ItemStack item = hammer.getInventory().getStackInSlot(0);
        state.hammerTexture = item.isEmpty() ? null : HAMMER_TEXTURES.get(item.getItem());
        if (state.hammerTexture == null)
        {
            return;
        }

        final Rotation rotation = hammer.getRotation();
        state.facing = blockState.getValue(TripHammerBlock.FACING).get2DDataValue();
        state.angle = rotation == null ? 0F : hammer.getRealRotationDegrees(rotation, partialTick);

        final boolean isNegative = rotation != null && rotation.speed() != rotation.positiveSpeed();
        state.pivotAngle = getPivotAngle(isNegative, state.angle, 50, 180, 3);
        state.applyPivot = state.pivotAngle != 0F && rotation != null
            && rotation.positiveDirection() == blockState.getValue(TripHammerBlock.FACING).getClockWise();
        state.visible = true;
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.visible || state.hammerTexture == null)
        {
            return;
        }

        final float px = 1F / 16F;
        final var rodSprite = RenderHelpers.blockTexture(ROD_TEXTURE);
        final var hammerSprite = RenderHelpers.blockTexture(state.hammerTexture);

        stack.pushPose();
        stack.translate(0.5F, 0.5F, 0.5F);
        stack.mulPose(Axis.YP.rotationDegrees(180F - 90F * state.facing));
        stack.translate(-0.5F, -0.5F, -0.5F);

        final float pivotX = 8F * px;
        final float pivotY = 14F * px;
        final float pivotZ = 3F * px;
        if (state.applyPivot)
        {
            stack.translate(pivotX, pivotY, pivotZ);
            stack.mulPose(Axis.XN.rotationDegrees(-state.pivotAngle));
            stack.translate(-pivotX, -pivotY, -pivotZ);
        }

        collector.submitCustomGeometry(stack, RenderType.cutout(), (pose, buffer) -> {
            RenderHelpers.renderTexturedCuboid(pose, buffer, rodSprite, state.lightCoords, 0,
                6.5F * px, 12.5F * px, -6F * px, 9.5F * px, 15.5F * px, 10F * px, false);
            RenderHelpers.renderTexturedCuboid(pose, buffer, hammerSprite, state.lightCoords, 0,
                5.5F * px, 11F * px, -11F * px, 10.5F * px, 17F * px, -6F * px, false);
        });

        stack.popPose();
    }

    private static float getPivotAngle(boolean isNegative, float angle, float startAngleOffset, float apexAngle, float endAngleOffset)
    {
        if (isNegative)
        {
            final float pivotStart = apexAngle + startAngleOffset;
            final float pivotEnd = apexAngle - endAngleOffset;
            if (angle > apexAngle && angle < pivotStart)
            {
                return 45 - Mth.map(angle, apexAngle, pivotStart, 0F, 45F);
            }
            else if (angle > pivotEnd && angle < apexAngle)
            {
                return Mth.map(angle, pivotEnd, apexAngle, 0F, 45F);
            }
        }
        else
        {
            final float pivotStart = apexAngle - startAngleOffset;
            final float pivotEndPositive = apexAngle + endAngleOffset;
            if (angle > pivotStart && angle < apexAngle)
            {
                return Mth.map(angle, pivotStart, apexAngle, 0F, 45F);
            }
            else if (angle > apexAngle && angle < pivotEndPositive)
            {
                return 45F - Mth.map(angle, apexAngle, pivotEndPositive, 0F, 45F);
            }
        }
        return 0F;
    }

    public static class RenderState extends BlockEntityRenderState
    {
        @Nullable public Identifier hammerTexture;
        public boolean visible;
        public boolean applyPivot;
        public int facing;
        public float angle;
        public float pivotAngle;
    }
}
