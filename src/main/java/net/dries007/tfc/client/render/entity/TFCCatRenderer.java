/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.animal.feline.AbstractFelineModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.Identifier;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.model.entity.TFCCatModel;
import net.dries007.tfc.common.entities.livestock.pet.TFCCat;

/**
 * Render-state based renderer for TFC's tamable cat.
 */
public class TFCCatRenderer extends MobRenderer<TFCCat, CatRenderState, AbstractFelineModel<CatRenderState>>
{
    public TFCCatRenderer(EntityRendererProvider.Context ctx)
    {
        super(ctx, new TFCCatModel(RenderHelpers.bakeSimple(ctx, "cat")), 0.4f);
        addLayer(new CatCollarLayer(this, ctx.getModelSet()));
    }

    @Override
    public CatRenderState createRenderState()
    {
        return new CatRenderState();
    }

    @Override
    public void extractRenderState(TFCCat cat, CatRenderState state, float partialTick)
    {
        super.extractRenderState(cat, state, partialTick);
        state.texture = cat.getTextureLocation();
        state.collarColor = cat.getOwnerUUID() != null ? cat.getCollarColor() : null;
        state.isSitting = cat.isSitting();
        state.lieDownAmount = cat.isSleeping() ? 1f : 0f;
        state.lieDownAmountTail = cat.isSleeping() ? 1f : 0f;
    }

    @Override
    public Identifier getTextureLocation(CatRenderState state)
    {
        return state.texture;
    }

    @Override
    protected void setupRotations(CatRenderState state, PoseStack poseStack, float bodyRot, float entityScale)
    {
        super.setupRotations(state, poseStack, bodyRot, entityScale);
        if (state.lieDownAmount > 0f)
        {
            poseStack.translate(0.4f, 0.15f, 0.15f);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90f));
        }
    }
}
