/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TropicalFishRenderer;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;

public class TFCTropicalFishRenderer extends TropicalFishRenderer
{
    public TFCTropicalFishRenderer(EntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    protected void setupRotations(TropicalFishRenderState state, PoseStack poseStack, float bodyRot, float entityScale)
    {
        // handle patchouli
        if (Math.abs(state.x) < 0.01f && Math.abs(state.y) < 0.01f && Math.abs(state.z) < 0.01f)
            return;
        super.setupRotations(state, poseStack, bodyRot, entityScale);
    }
}
