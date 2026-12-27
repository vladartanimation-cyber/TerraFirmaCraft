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
import net.minecraft.util.Mth;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.common.entities.GenderedRenderAnimal;
import net.dries007.tfc.common.entities.livestock.ProducingAnimal;
import net.dries007.tfc.common.entities.livestock.TFCAnimal;

/** Render-state based renderer for TFC livestock. */
public class AnimalRenderer<T extends TFCAnimal, M extends EntityModel<? super TFCAnimalRenderState>> extends MobRenderer<T, TFCAnimalRenderState, M>
{
    private final Identifier young;
    private final Identifier old;

    public AnimalRenderer(EntityRendererProvider.Context ctx, M model, String name) { this(ctx, model, name, 0.3F); }

    public AnimalRenderer(EntityRendererProvider.Context ctx, M model, String name, float shadow)
    {
        super(ctx, model, shadow);
        this.young = RenderHelpers.animalTexture(name + "_young");
        this.old = RenderHelpers.animalTexture(name + "_old");
    }

    @Override public TFCAnimalRenderState createRenderState() { return new TFCAnimalRenderState(); }

    @Override
    public void extractRenderState(T animal, TFCAnimalRenderState state, float partialTick)
    {
        super.extractRenderState(animal, state, partialTick);
        state.texture = getTexture(animal);
        state.isOnGround = animal.onGround();
        state.isInWaterOrBubble = animal.isInWaterOrBubble();
        state.landSpeed = (float) animal.getDeltaMovement().lengthSqr() * 80F;
        state.geneticScale = Mth.clampedMap(animal.getGeneticSize(), 1F, 32F, 0.9F, 1.1F);
        if (animal instanceof ProducingAnimal producing) state.hasProduct = producing.hasProduct();
        if (animal instanceof GenderedRenderAnimal gendered)
        {
            state.displayMaleCharacteristics = gendered.displayMaleCharacteristics();
            state.displayFemaleCharacteristics = gendered.displayFemaleCharacteristics();
        }
    }

    protected Identifier getTexture(T animal) { return RenderHelpers.getTextureForAge(animal, young, old); }

    @Override public Identifier getTextureLocation(TFCAnimalRenderState state) { return state.texture != null ? state.texture : young; }

    @Override
    protected void scale(TFCAnimalRenderState state, PoseStack poseStack)
    {
        poseStack.scale(state.geneticScale, state.geneticScale, state.geneticScale);
        super.scale(state, poseStack);
    }
}
