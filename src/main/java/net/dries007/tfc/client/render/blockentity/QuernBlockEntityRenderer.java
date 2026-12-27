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
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.QuernBlockEntity;
import net.dries007.tfc.common.blocks.rotation.ConnectedAxleBlock;

public class QuernBlockEntityRenderer implements BlockEntityRenderer<QuernBlockEntity, QuernBlockEntityRenderer.RenderState>
{
    private final ItemModelResolver itemModelResolver;

    public QuernBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(QuernBlockEntity quern, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(quern, state, partialTick, cameraPosition, breakProgress);

        final Level level = quern.getLevel();
        state.visible = level != null;
        state.output.clear();
        state.handstone.clear();
        state.input.clear();
        state.outputCount = 0;
        state.axleTexture = null;

        if (level == null)
        {
            return;
        }

        final ItemStack output = quern.getInventory().getStackInSlot(QuernBlockEntity.SLOT_OUTPUT);
        final ItemStack handstone = quern.getInventory().getStackInSlot(QuernBlockEntity.SLOT_HANDSTONE);
        final ItemStack input = quern.getInventory().getStackInSlot(QuernBlockEntity.SLOT_INPUT);

        if (!output.isEmpty())
        {
            itemModelResolver.updateForTopItem(state.output, output, ItemDisplayContext.FIXED, level, null, 0);
            state.outputCount = output.getCount();
        }
        if (!handstone.isEmpty())
        {
            itemModelResolver.updateForTopItem(state.handstone, handstone, ItemDisplayContext.FIXED, level, null, 0);
        }
        if (!input.isEmpty())
        {
            itemModelResolver.updateForTopItem(state.input, input, ItemDisplayContext.FIXED, level, null, 0);
        }

        state.connectedToNetwork = quern.isConnectedToNetwork();
        state.rotationAngle = quern.getRotationAngle(partialTick);
        state.fallbackRotation = (level.getGameTime() + partialTick) * 4F;
        state.handstoneCenter = !state.connectedToNetwork ? 0.498F + (level.random.nextFloat() * 0.004F) : 0.5F;
        state.inputHeight = handstone.isEmpty() ? 0.75F : 0.875F;

        if (state.connectedToNetwork && getBlockAboveQuern(level, quern) instanceof ConnectedAxleBlock axleBlock)
        {
            state.axleTexture = axleBlock.getAxleTextureLocation();
        }
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        if (!state.output.isEmpty())
        {
            for (int i = 0; i < state.outputCount; i++)
            {
                stack.pushPose();
                switch (Math.floorDiv(i, 16))
                {
                    case 0 ->
                    {
                        stack.translate(0.125D, 0.625D, 0.125D + (0.046875D * i));
                        stack.mulPose(Axis.XP.rotationDegrees(75F));
                    }
                    case 1 ->
                    {
                        stack.translate(0.125D + (0.046875D * (i - 16)), 0.625D, 0.875D);
                        stack.mulPose(Axis.YP.rotationDegrees(90F));
                        stack.mulPose(Axis.XP.rotationDegrees(75F));
                    }
                    case 2 ->
                    {
                        stack.translate(0.875D, 0.625D, 0.875D - (0.046875D * (i - 32)));
                        stack.mulPose(Axis.YP.rotationDegrees(180F));
                        stack.mulPose(Axis.XP.rotationDegrees(75F));
                    }
                    case 3 ->
                    {
                        stack.translate(0.875D - (0.046875D * (i - 48)), 0.625D, 0.125D);
                        stack.mulPose(Axis.YP.rotationDegrees(270F));
                        stack.mulPose(Axis.XP.rotationDegrees(75F));
                    }
                    default ->
                    {
                        stack.translate(0.5D, 1.0D, 0.5D);
                        stack.mulPose(Axis.YP.rotationDegrees(state.fallbackRotation));
                    }
                }
                stack.scale(0.125F, 0.125F, 0.125F);
                state.output.submit(stack, collector, state.lightCoords, 0, 0);
                stack.popPose();
            }
        }

        if (state.axleTexture != null)
        {
            final var axleSprite = RenderHelpers.blockTexture(state.axleTexture);
            stack.pushPose();
            stack.translate(0.5F, 0.5F, 0.5F);
            stack.mulPose(Axis.XN.rotationDegrees(90F));
            stack.mulPose(Axis.ZN.rotation(state.rotationAngle));
            stack.translate(-0.5F, -0.5F, -0.5F);
            collector.submitCustomGeometry(stack, RenderType.cutout(), (pose, buffer) ->
                RenderHelpers.renderTexturedCuboid(pose, buffer, axleSprite, state.lightCoords, 0,
                    6F / 16F, 6F / 16F, 0.5F, 10F / 16F, 10F / 16F, 1F, false));
            stack.popPose();
        }

        if (!state.handstone.isEmpty())
        {
            stack.pushPose();
            stack.translate(state.handstoneCenter, 0.705D, state.handstoneCenter);
            stack.mulPose(Axis.YN.rotation(state.rotationAngle));
            stack.translate(0.5F - state.handstoneCenter, 0, 0.5F - state.handstoneCenter);
            stack.scale(1.25F, 1.25F, 1.25F);
            state.handstone.submit(stack, collector, state.lightCoords, 0, 0);
            stack.popPose();
        }

        if (!state.input.isEmpty())
        {
            stack.pushPose();
            stack.translate(0.5F, state.inputHeight, 0.5F);
            if (state.connectedToNetwork)
            {
                stack.mulPose(Axis.ZP.rotationDegrees(90F));
                stack.scale(0.8F, 0.8F, 0.8F);
            }
            else
            {
                stack.mulPose(Axis.YP.rotationDegrees(45F));
                stack.scale(0.5F, 0.5F, 0.5F);
            }
            state.input.submit(stack, collector, state.lightCoords, 0, 0);
            stack.popPose();
        }
    }

    @Nullable
    private Block getBlockAboveQuern(Level level, QuernBlockEntity quern)
    {
        final Block blockAbove = quern.getAxleAboveOverride();
        return blockAbove != null ? blockAbove : level.getBlockState(quern.getBlockPos().above()).getBlock();
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public final ItemStackRenderState output = new ItemStackRenderState();
        public final ItemStackRenderState handstone = new ItemStackRenderState();
        public final ItemStackRenderState input = new ItemStackRenderState();
        @Nullable public Identifier axleTexture;
        public boolean visible;
        public boolean connectedToNetwork;
        public int outputCount;
        public float rotationAngle;
        public float fallbackRotation;
        public float handstoneCenter;
        public float inputHeight;
    }
}
