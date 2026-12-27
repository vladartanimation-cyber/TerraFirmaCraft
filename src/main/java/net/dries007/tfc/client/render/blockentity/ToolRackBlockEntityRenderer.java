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
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.blockentities.ToolRackBlockEntity;
import net.dries007.tfc.common.blocks.wood.ToolRackBlock;

public class ToolRackBlockEntityRenderer implements BlockEntityRenderer<ToolRackBlockEntity, ToolRackBlockEntityRenderer.RenderState>
{
    // Direction, slot, axis: fixed item positions from the original renderer.
    private static final float[][][] ITEM_LOCATION = new float[4][4][3];
    private static final float[] META_TO_ANGLE = new float[] {180F, 90F, 0F, 270F};
    private static final float ITEM_SCALE = 0.5F;

    static
    {
        final float heightLow = 0.28125F;
        final float heightHigh = 0.78125F;
        final float column1 = 0.25F;
        final float column2 = 0.75F;
        final float offset = 0.09375F;
        final float offsetInv = 1F - offset;

        for (int dir = 0; dir < 4; dir++)
        {
            for (int slot = 0; slot < 4; slot++)
            {
                ITEM_LOCATION[dir][slot][1] = slot < 2 ? heightHigh : heightLow;
                if (dir % 2 == 0)
                {
                    ITEM_LOCATION[dir][slot][0] = slot % 2 == 0 ? column1 : column2;
                }
                else
                {
                    ITEM_LOCATION[dir][slot][2] = slot % 2 == 0 ? column1 : column2;
                }

                if (dir == 0) ITEM_LOCATION[dir][slot][2] = offset;
                else if (dir == 1) ITEM_LOCATION[dir][slot][0] = offsetInv;
                else if (dir == 2) ITEM_LOCATION[dir][slot][2] = offsetInv;
                else ITEM_LOCATION[dir][slot][0] = offset;
            }
        }
    }

    private final ItemModelResolver itemModelResolver;

    public ToolRackBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(ToolRackBlockEntity toolRack, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(toolRack, state, partialTick, cameraPosition, breakProgress);
        state.visible = toolRack.getLevel() != null;
        state.facing = toolRack.getBlockState().getValue(ToolRackBlock.FACING).get2DDataValue();

        for (int i = 0; i < state.items.length; i++)
        {
            final ItemStack stack = toolRack.getInventory().getStackInSlot(i);
            final ItemStackRenderState itemState = state.items[i];
            itemState.clear();
            if (state.visible && !stack.isEmpty())
            {
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, toolRack.getLevel(), null, 0);
            }
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (!state.visible)
        {
            return;
        }

        for (int i = 0; i < state.items.length; i++)
        {
            final ItemStackRenderState item = state.items[i];
            if (!item.isEmpty())
            {
                poseStack.pushPose();
                poseStack.translate(ITEM_LOCATION[state.facing][i][0], ITEM_LOCATION[state.facing][i][1], ITEM_LOCATION[state.facing][i][2]);
                poseStack.mulPose(Axis.YP.rotationDegrees(META_TO_ANGLE[state.facing]));
                poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
                item.submit(poseStack, collector, state.lightCoords, 0, 0);
                poseStack.popPose();
            }
        }
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public final ItemStackRenderState[] items = createItemStates();
        public boolean visible;
        public int facing;

        private static ItemStackRenderState[] createItemStates()
        {
            final ItemStackRenderState[] states = new ItemStackRenderState[4];
            for (int i = 0; i < states.length; i++)
            {
                states[i] = new ItemStackRenderState();
            }
            return states;
        }
    }
}
