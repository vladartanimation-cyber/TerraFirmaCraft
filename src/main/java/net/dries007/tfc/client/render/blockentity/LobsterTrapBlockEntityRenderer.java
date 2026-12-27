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
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.blockentities.LobsterTrapBlockEntity;
import net.dries007.tfc.common.blocks.LobsterTrapBlock;

public class LobsterTrapBlockEntityRenderer implements BlockEntityRenderer<LobsterTrapBlockEntity, LobsterTrapBlockEntityRenderer.RenderState>
{
    // Slot positions on the floor of the trap, in pixels, for a trap with its opening facing north
    private static final float[][] SLOT_POSITIONS = {
        {4, 8}, {8, 8}, {12, 8},
        {4, 12}, {8, 12}, {12, 12}
    };

    private final ItemModelResolver itemModelResolver;

    public LobsterTrapBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(LobsterTrapBlockEntity trap, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(trap, state, partialTick, cameraPosition, breakProgress);
        state.facing = trap.getBlockState().getValue(LobsterTrapBlock.FACING);

        for (int slot = 0; slot < LobsterTrapBlockEntity.CATCH_SLOTS; slot++)
        {
            final ItemStack stack = trap.getInventory().getStackInSlot(slot);
            final ItemStackRenderState itemState = state.items[slot];
            itemState.clear();
            if (!stack.isEmpty())
            {
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, trap.getLevel(), null, 0);
            }
        }
    }

    @Override
    public void submit(RenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        stack.pushPose();
        stack.translate(0.5f, 0, 0.5f);
        stack.mulPose(Axis.YP.rotationDegrees(180f - state.facing.toYRot()));
        stack.translate(-0.5f, 0, -0.5f);

        for (int slot = 0; slot < state.items.length; slot++)
        {
            final ItemStackRenderState item = state.items[slot];
            if (!item.isEmpty())
            {
                stack.pushPose();
                stack.translate(SLOT_POSITIONS[slot][0] / 16f, 1.1f / 16f, SLOT_POSITIONS[slot][1] / 16f);
                stack.mulPose(Axis.XP.rotationDegrees(90f));
                stack.mulPose(Axis.ZP.rotationDegrees(slot * 47f));
                stack.scale(0.35f, 0.35f, 0.35f);
                item.submit(stack, collector, state.lightCoords, 0, 0);
                stack.popPose();
            }
        }

        stack.popPose();
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public final ItemStackRenderState[] items = createItemStates();
        public Direction facing = Direction.NORTH;

        private static ItemStackRenderState[] createItemStates()
        {
            final ItemStackRenderState[] states = new ItemStackRenderState[LobsterTrapBlockEntity.CATCH_SLOTS];
            for (int i = 0; i < states.length; i++)
            {
                states[i] = new ItemStackRenderState();
            }
            return states;
        }
    }
}
