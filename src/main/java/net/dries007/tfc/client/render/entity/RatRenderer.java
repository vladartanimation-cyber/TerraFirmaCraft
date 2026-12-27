/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.model.entity.RatModel;
import net.dries007.tfc.common.entities.prey.Pest;

public class RatRenderer extends SimpleMobRenderer<Pest, RatModel>
{
    public RatRenderer(EntityRendererProvider.Context ctx)
    {
        super(ctx, new RatModel(RenderHelpers.bakeSimple(ctx, "rat")), "rat", 0.2f, false, 1f, true, true, null);
    }

    @Override
    @Override
    protected void setupRotations(TFCAnimalRenderState state, PoseStack poseStack, float bodyRot, float entityScale)
    {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        if (state.isClimbing)
        {
            poseStack.mulPose(Axis.ZP.rotationDegrees(90f));
        }
        if (state.draggingAnimation.isStarted())
        {
            poseStack.mulPose(Axis.YP.rotationDegrees(180f));
        }
    }
}
