/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemDisplayContext;

import net.dries007.tfc.common.entities.misc.TFCFishingHook;

public class TFCFishingHookRenderer extends FishingHookRenderer
{
    private final ItemModelResolver itemModelResolver;

    public TFCFishingHookRenderer(EntityRendererProvider.Context context)
    {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public FishingHookRenderState createRenderState()
    {
        return new TFCFishingHookRenderState();
    }

    @Override
    public void extractRenderState(FishingHook entity, FishingHookRenderState state, float partialTicks)
    {
        super.extractRenderState(entity, state, partialTicks);
        if (state instanceof TFCFishingHookRenderState tfcState)
        {
            tfcState.bait.clear();
            if (entity instanceof TFCFishingHook hook && entity.getPlayerOwner() != null && !hook.getBait().isEmpty())
            {
                itemModelResolver.updateForTopItem(tfcState.bait, hook.getBait(), ItemDisplayContext.FIXED, entity.level(), null, 0);
            }
        }
    }

    @Override
    public void submit(FishingHookRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if (state instanceof TFCFishingHookRenderState tfcState && !tfcState.bait.isEmpty())
        {
            poseStack.pushPose();
            poseStack.translate(0f, -0.05f, 0f);
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(camera.orientation);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            tfcState.bait.submit(poseStack, collector, state.lightCoords, 0, 0);
            poseStack.popPose();
        }

        super.submit(state, poseStack, collector, camera);
    }

    private static class TFCFishingHookRenderState extends FishingHookRenderState
    {
        private final ItemStackRenderState bait = new ItemStackRenderState();
    }
}
