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
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.extensions.FluidRendererExtension;
import net.dries007.tfc.common.blockentities.PotBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.fluids.FluidHelpers;
import net.dries007.tfc.common.recipes.outputs.PotOutput;

import static net.dries007.tfc.common.blockentities.PotBlockEntity.*;

public class PotBlockEntityRenderer extends FirepitBlockEntityRenderer<PotBlockEntity>
{
    public PotBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    protected void extractAdditional(PotBlockEntity pot, RenderState state)
    {
        state.hasFill = false;
        state.fillTexture = null;
        state.fillColor = 0xFFFFFFFF;
        state.fillIsFluid = false;
        state.fillHeight = 0f;
        state.potOnStove = pot.getBlockState().is(TFCBlocks.STOVE_POT.get());
        state.potFacing = pot.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);

        if (pot.getLevel() == null)
        {
            return;
        }

        final PotOutput output = pot.getOutput();
        if (output != null && output.getRenderTexture() != null)
        {
            state.hasFill = true;
            state.fillTexture = output.getRenderTexture();
            state.fillHeight = output.getFluidYLevel();
        }
        else
        {
            final boolean useDefaultFluid = output != null && output.getFluidColor() != -1;
            FluidStack fluidStack = pot.getInventory().getFluidInTank(0);
            if (fluidStack.isEmpty() && useDefaultFluid)
            {
                fluidStack = new FluidStack(Fluids.WATER, FluidHelpers.BUCKET_VOLUME);
            }
            if (!fluidStack.isEmpty())
            {
                state.hasFill = true;
                state.fillIsFluid = true;
                state.fillTexture = FluidRendererExtension.of(fluidStack.getFluid()).stillTexture();
                state.fillColor = useDefaultFluid ? output.getFluidColor() : RenderHelpers.getFluidColor(fluidStack);
                state.fillHeight = output == null ? 0.625F : output.getFluidYLevel();
            }
        }

        int index = 0;
        for (int slot = pot.getInventory().inputStart(); slot <= pot.getInventory().inputEnd() && index < state.additionalItems.length; slot++)
        {
            final ItemStack stack = pot.getInventory().getStackInSlot(slot);
            final ItemStackRenderState itemState = state.additionalItems[index++];
            itemState.clear();
            if (!stack.isEmpty())
            {
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, pot.getLevel(), null, 0);
            }
        }
    }

    @Override
    protected void submitAdditional(RenderState state, PoseStack poseStack, SubmitNodeCollector collector)
    {
        poseStack.pushPose();
        if (state.potOnStove)
        {
            poseStack.translate(0, 0.4375d, 0);
            switch (state.potFacing)
            {
                case NORTH -> poseStack.translate(0, 0, -0.0625d);
                case SOUTH -> poseStack.translate(0, 0, 0.0625d);
                case EAST -> poseStack.translate(0.0625d, 0, 0);
                case WEST -> poseStack.translate(-0.0625d, 0, 0);
                default -> { }
            }
        }

        if (state.hasFill && state.fillTexture != null)
        {
            final TextureAtlasSprite sprite = RenderHelpers.blockTexture(state.fillTexture);
            final RenderType renderType = state.fillIsFluid
                ? RenderTypes.entityTranslucentCull(RenderHelpers.BLOCKS_ATLAS)
                : RenderTypes.solidMovingBlock();
            collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) ->
                renderFillFace(pose, buffer, sprite, state.fillColor, state.lightCoords, state.fillHeight)
            );
        }

        int ordinal = 0;
        for (ItemStackRenderState item : state.additionalItems)
        {
            if (!item.isEmpty())
            {
                ordinal++;
                poseStack.pushPose();
                poseStack.translate(0.5, 0.003125D + 0.46f, 0.5);
                poseStack.scale(0.3f, 0.3f, 0.3f);
                poseStack.rotate(Axis.XP.rotationDegrees(90F));
                poseStack.rotate(Axis.ZP.rotationDegrees(180F));
                poseStack.translate(0, 0, -0.12F * ordinal);
                item.submit(poseStack, collector, state.lightCoords, 0, 0);
                poseStack.popPose();
            }
        }

        poseStack.popPose();
    }

    private static void renderFillFace(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int color, int light, float height)
    {
        final float min = 0.3125F;
        final float max = 0.6875F;
        buffer.addVertex(pose, min, height, min).setColor(color).setUv(sprite.getU(0), sprite.getV(0)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
        buffer.addVertex(pose, min, height, max).setColor(color).setUv(sprite.getU(0), sprite.getV(1)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
        buffer.addVertex(pose, max, height, max).setColor(color).setUv(sprite.getU(1), sprite.getV(1)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
        buffer.addVertex(pose, max, height, min).setColor(color).setUv(sprite.getU(1), sprite.getV(0)).setOverlay(0).setLight(light).setNormal(pose, 0, 1, 0);
    }
}
