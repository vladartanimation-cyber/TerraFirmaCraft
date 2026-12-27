/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import net.minecraft.client.model.animal.equine.BabyDonkeyModel;
import net.minecraft.client.model.animal.equine.DonkeyModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.model.entity.HorseChestLayer;
import net.dries007.tfc.client.model.entity.TFCBabyChestedHorseModel;
import net.dries007.tfc.client.model.entity.TFCChestedHorseModel;
import net.dries007.tfc.common.entities.livestock.horse.TFCChestedHorse;
import net.dries007.tfc.util.Helpers;

/**
 * Render-state based renderer for TFC mules and donkeys.
 */
public class TFCChestedHorseRenderer<T extends TFCChestedHorse> extends AbstractHorseRenderer<T, TFCChestedHorseRenderState, DonkeyModel>
{
    private final Identifier texture;

    public TFCChestedHorseRenderer(EntityRendererProvider.Context ctx, float shadowSize, ModelLayerLocation layer, String name)
    {
        this(ctx, shadowSize, layer, Helpers.identifierMC("textures/entity/horse/" + name + ".png"), RenderHelpers.layerId(name + "_baby"));
    }

    public TFCChestedHorseRenderer(EntityRendererProvider.Context ctx, float shadowSize, ModelLayerLocation layer, Identifier texture, ModelLayerLocation babyLayer)
    {
        super(ctx,
            new TFCChestedHorseModel(ctx.bakeLayer(layer), false),
            new TFCBabyChestedHorseModel(ctx.bakeLayer(babyLayer), false));
        this.texture = texture;
        this.shadowRadius = shadowSize;
        addLayer(new HorseChestLayer(this,
            new TFCChestedHorseModel(ctx.bakeLayer(RenderHelpers.layerId("horse_chest")), true),
            new TFCBabyChestedHorseModel(ctx.bakeLayer(RenderHelpers.layerId("horse_chest_baby")), true)));
    }

    @Override
    public TFCChestedHorseRenderState createRenderState()
    {
        return new TFCChestedHorseRenderState();
    }

    @Override
    public void extractRenderState(T horse, TFCChestedHorseRenderState state, float partialTicks)
    {
        super.extractRenderState(horse, state, partialTicks);
        state.texture = texture;
        state.hasChest = !horse.getChestItem().isEmpty();
        state.chestTexture = HorseChestLayer.getTexture(horse.getChestItem().getItem());
    }

    @Override
    public Identifier getTextureLocation(TFCChestedHorseRenderState state)
    {
        return state.texture;
    }
}
