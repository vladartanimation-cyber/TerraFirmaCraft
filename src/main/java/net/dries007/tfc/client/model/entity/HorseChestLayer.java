/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model.entity;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.animal.equine.DonkeyModel;
import net.minecraft.client.model.animal.equine.BabyDonkeyModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import net.dries007.tfc.client.render.entity.TFCChestedHorseRenderState;
import net.dries007.tfc.util.Helpers;

/**
 * Submits the chest geometry using the texture belonging to the equipped chest item.
 */
public class HorseChestLayer extends RenderLayer<TFCChestedHorseRenderState, DonkeyModel>
{
    private static final Map<Item, Identifier> TEXTURES = new HashMap<>();
    private static final Identifier DEFAULT_CHEST_TEXTURE = Helpers.identifier("textures/entity/chest/horse/oak.png");

    private final DonkeyModel adultModel;
    private final BabyDonkeyModel babyModel;

    public static void registerChest(Item item, Identifier texture)
    {
        TEXTURES.put(item, texture);
    }

    public static Identifier getTexture(Item item)
    {
        return TEXTURES.getOrDefault(item, DEFAULT_CHEST_TEXTURE);
    }

    public HorseChestLayer(RenderLayerParent<TFCChestedHorseRenderState, DonkeyModel> parent, DonkeyModel adultModel, BabyDonkeyModel babyModel)
    {
        super(parent);
        this.adultModel = adultModel;
        this.babyModel = babyModel;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, TFCChestedHorseRenderState state, float yRot, float xRot)
    {
        if (!state.hasChest || state.chestTexture == null)
        {
            return;
        }

        final DonkeyModel model = state.isBaby ? babyModel : adultModel;
        model.setupAnim(state);
        submitNodeCollector.submitModel(model, state, poseStack, state.chestTexture, lightCoords, OverlayTexture.NO_OVERLAY, 0);
    }
}
