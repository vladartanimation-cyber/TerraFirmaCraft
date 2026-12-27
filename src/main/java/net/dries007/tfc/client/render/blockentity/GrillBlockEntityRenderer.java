/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.dries007.tfc.common.blockentities.GrillBlockEntity;
import net.dries007.tfc.common.blocks.devices.GrillBlock;

import static net.dries007.tfc.common.blockentities.GrillBlockEntity.*;

public class GrillBlockEntityRenderer extends FirepitBlockEntityRenderer<GrillBlockEntity>
{
    public GrillBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    protected void extractAdditional(GrillBlockEntity grill, RenderState state)
    {
        for (int slot = SLOT_EXTRA_INPUT_START; slot <= SLOT_EXTRA_INPUT_END; slot++)
        {
            final int index = slot - SLOT_EXTRA_INPUT_START;
            final ItemStack stack = grill.getInventory().getStackInSlot(slot);
            final ItemStackRenderState itemState = state.additionalItems[index];
            itemState.clear();
            if (!stack.isEmpty())
            {
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, grill.getLevel(), null, 0);
            }
        }
    }

    @Override
    protected void submitAdditional(RenderState state, PoseStack poseStack, SubmitNodeCollector collector)
    {
        for (int slot = SLOT_EXTRA_INPUT_START; slot <= SLOT_EXTRA_INPUT_END; slot++)
        {
            final ItemStackRenderState item = state.additionalItems[slot - SLOT_EXTRA_INPUT_START];
            if (!item.isEmpty())
            {
                final Vec3 pos = GrillBlock.SLOT_CENTERS.get(slot);
                poseStack.pushPose();
                poseStack.translate(pos.x, 0.003125D + pos.y, pos.z);
                poseStack.scale(0.3f, 0.3f, 0.3f);
                poseStack.mulPose(Axis.XP.rotationDegrees(90F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(180F));
                item.submit(poseStack, collector, state.lightCoords, 0, 0);
                poseStack.popPose();
            }
        }
    }
}
