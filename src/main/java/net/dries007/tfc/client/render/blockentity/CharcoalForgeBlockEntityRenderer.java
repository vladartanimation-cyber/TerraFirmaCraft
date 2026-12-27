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
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.blockentities.CharcoalForgeBlockEntity;

public class CharcoalForgeBlockEntityRenderer implements BlockEntityRenderer<CharcoalForgeBlockEntity, CharcoalForgeBlockEntityRenderer.RenderState>
{
    private static final Vec2[] POSITIONS = {
        new Vec2(0.25f, 0.25f),
        new Vec2(0.25f, 0.75f),
        new Vec2(0.75f, 0.25f),
        new Vec2(0.75f, 0.75f),
        new Vec2(0.5f, 0.5f),
        new Vec2(0.8f, 0.9f),
        new Vec2(0.6f, 0.9f),
        new Vec2(0.4f, 0.9f),
        new Vec2(0.2f, 0.9f),
    };

    private final ItemModelResolver itemModelResolver;

    public CharcoalForgeBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RenderState createRenderState()
    {
        return new RenderState();
    }

    @Override
    public void extractRenderState(CharcoalForgeBlockEntity forge, RenderState state, float partialTick, Vec3 cameraPosition, @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        super.extractRenderState(forge, state, partialTick, cameraPosition, breakProgress);
        state.rotation = RenderHelpers.itemTimeRotation();

        for (int slot = CharcoalForgeBlockEntity.SLOT_INPUT_MIN; slot <= CharcoalForgeBlockEntity.SLOT_EXTRA_MAX; slot++)
        {
            final int index = slot - CharcoalForgeBlockEntity.SLOT_INPUT_MIN;
            final ItemStack stack = forge.getInventory().getStackInSlot(slot);
            final ItemStackRenderState itemState = state.items[index];
            itemState.clear();
            state.itemLights[index] = state.lightCoords;
            if (!stack.isEmpty() && forge.getLevel() != null)
            {
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, forge.getLevel(), null, 0);
                state.itemLights[index] = RenderHelpers.getHeatedBrightness(stack, state.lightCoords);
            }
        }
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        for (int index = 0; index < state.items.length; index++)
        {
            final ItemStackRenderState item = state.items[index];
            if (item.isEmpty())
            {
                continue;
            }

            final Vec2 position = POSITIONS[index];
            poseStack.pushPose();
            poseStack.translate(position.x, 15f / 16f, position.y);
            poseStack.scale(0.33f, 0.33f, 0.33f);
            poseStack.mulPose(Axis.YP.rotationDegrees(state.rotation));
            item.submit(poseStack, collector, state.itemLights[index], 0, 0);
            poseStack.popPose();
        }
    }

    public static class RenderState extends BlockEntityRenderState
    {
        private final ItemStackRenderState[] items = createItemStates();
        private final int[] itemLights = new int[POSITIONS.length];
        public float rotation;

        private static ItemStackRenderState[] createItemStates()
        {
            final ItemStackRenderState[] states = new ItemStackRenderState[POSITIONS.length];
            for (int i = 0; i < states.length; i++)
            {
                states[i] = new ItemStackRenderState();
            }
            return states;
        }
    }
}
