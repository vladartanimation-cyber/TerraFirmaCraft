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

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.NestBoxBlockEntity;

public class NestBoxBlockEntityRenderer implements BlockEntityRenderer<NestBoxBlockEntity, NestBoxBlockEntityRenderer.RenderState>
{
    private final ItemModelResolver itemModelResolver;

    public NestBoxBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(NestBoxBlockEntity nestBox, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(nestBox, state, partialTick, cameraPosition, breakProgress);
        final int slots = nestBox.getInventory().getSlots();
        if (state.items.length != slots)
        {
            state.items = createItemStates(slots);
        }

        state.rotation = RenderHelpers.itemTimeRotation();
        for (int i = 0; i < slots; i++)
        {
            final ItemStack stack = nestBox.getInventory().getStackInSlot(i);
            final ItemStackRenderState itemState = state.items[i];
            itemState.clear();
            if (!stack.isEmpty())
            {
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, nestBox.getLevel(), null, 0);
            }
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.25D, 0.5D);
        poseStack.scale(0.5F, 0.5F, 0.5F);
        for (int i = 0; i < state.items.length; i++)
        {
            final ItemStackRenderState item = state.items[i];
            if (item.isEmpty())
            {
                continue;
            }

            poseStack.pushPose();
            poseStack.translate((i % 2 == 0 ? -1 : 1) * 0.33F, 0, (i < 2 ? -1 : 1) * 0.33F);
            poseStack.mulPose(Axis.YP.rotationDegrees(state.rotation));
            item.submit(poseStack, collector, state.lightCoords, 0, 0);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static ItemStackRenderState[] createItemStates(int size)
    {
        final ItemStackRenderState[] states = new ItemStackRenderState[size];
        for (int i = 0; i < size; i++)
        {
            states[i] = new ItemStackRenderState();
        }
        return states;
    }

    public static class RenderState extends BlockEntityRenderState
    {
        public ItemStackRenderState[] items = new ItemStackRenderState[0];
        public float rotation;
    }
}
