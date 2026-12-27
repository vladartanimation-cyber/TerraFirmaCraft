/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.model.entity.HierarchicalAnimatedModel;
import net.dries007.tfc.common.entities.livestock.Age;
import net.dries007.tfc.common.entities.livestock.camel.AbstractCamel;
import net.dries007.tfc.common.entities.livestock.camel.BactrianCamel;

public class BactrianCamelRenderer<T extends net.minecraft.world.entity.animal.camel.Camel, M extends HierarchicalAnimatedModel<T>>
    extends MobRenderer<T, TFCAnimalRenderState, M>
{
    private final Identifier young;
    private final Identifier old;
    private final Identifier saddled;
    private final Identifier oldSaddled;

    public BactrianCamelRenderer(EntityRendererProvider.Context context, M model, float shadow)
    {
        super(context, model, shadow);
        this.young = RenderHelpers.animalTexture("bactrian_camel_young");
        this.old = RenderHelpers.animalTexture("bactrian_camel_old");
        this.saddled = RenderHelpers.animalTexture("bactrian_camel_saddle");
        this.oldSaddled = RenderHelpers.animalTexture("bactrian_camel_old_saddle");
    }

    @Override
    public TFCAnimalRenderState createRenderState()
    {
        return new TFCAnimalRenderState();
    }

    @Override
    public void extractRenderState(T entity, TFCAnimalRenderState state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.texture = getTexture(entity);
        if (entity instanceof BactrianCamel camel)
        {
            state.hasProduct = camel.hasProduct();
            state.sitAnimationState.copyFrom(camel.sitAnimationState);
            state.sitPoseAnimationState.copyFrom(camel.sitPoseAnimationState);
            state.sitUpAnimationState.copyFrom(camel.sitUpAnimationState);
            state.idleAnimationState.copyFrom(camel.idleAnimationState);
            state.dashAnimationState.copyFrom(camel.dashAnimationState);
        }
    }

    private Identifier getTexture(T entity)
    {
        if (entity instanceof AbstractCamel camel)
        {
            if (camel.isSaddled())
            {
                return camel.getAgeType() == Age.OLD ? oldSaddled : saddled;
            }
            return camel.getAgeType() == Age.OLD ? old : young;
        }
        return young;
    }

    @Override
    public Identifier getTextureLocation(TFCAnimalRenderState state)
    {
        return state.texture != null ? state.texture : young;
    }

    @Override
    protected void scale(TFCAnimalRenderState state, PoseStack poseStack)
    {
        if (state.isBaby)
        {
            poseStack.scale(0.45F, 0.45F, 0.45F);
            poseStack.translate(0.0F, 1.834375F, 0.0F);
        }
        super.scale(state, poseStack);
    }
}
