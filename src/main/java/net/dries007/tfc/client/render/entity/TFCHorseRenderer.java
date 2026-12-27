/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.client.model.animal.equine.EquineSaddleModel;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.entity.layers.HorseMarkingLayer;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Variant;

import net.dries007.tfc.util.Helpers;

public class TFCHorseRenderer extends AbstractHorseRenderer<Horse, HorseRenderState, HorseModel>
{
    private static final Map<Variant, Identifier> LOCATION_BY_VARIANT = createTextures();

    private static Map<Variant, Identifier> createTextures()
    {
        final Map<Variant, Identifier> textures = new EnumMap<>(Variant.class);
        textures.put(Variant.WHITE, Helpers.identifierMC("textures/entity/horse/horse_white.png"));
        textures.put(Variant.CREAMY, Helpers.identifierMC("textures/entity/horse/horse_creamy.png"));
        textures.put(Variant.CHESTNUT, Helpers.identifierMC("textures/entity/horse/horse_chestnut.png"));
        textures.put(Variant.BROWN, Helpers.identifierMC("textures/entity/horse/horse_brown.png"));
        textures.put(Variant.BLACK, Helpers.identifierMC("textures/entity/horse/horse_black.png"));
        textures.put(Variant.GRAY, Helpers.identifierMC("textures/entity/horse/horse_gray.png"));
        textures.put(Variant.DARK_BROWN, Helpers.identifierMC("textures/entity/horse/horse_darkbrown.png"));
        return Map.copyOf(textures);
    }

    public TFCHorseRenderer(EntityRendererProvider.Context context)
    {
        super(
            context,
            new HorseModel(context.bakeLayer(ModelLayers.HORSE)),
            new HorseModel(context.bakeLayer(ModelLayers.HORSE_BABY))
        );
        this.addLayer(new HorseMarkingLayer(this));
        this.addLayer(new SimpleEquipmentLayer<>(
            this,
            context.getEquipmentRenderer(),
            EquipmentClientInfo.LayerType.HORSE_BODY,
            state -> state.bodyArmorItem,
            new HorseModel(context.bakeLayer(ModelLayers.HORSE_ARMOR)),
            null,
            2
        ));
        this.addLayer(new SimpleEquipmentLayer<>(
            this,
            context.getEquipmentRenderer(),
            EquipmentClientInfo.LayerType.HORSE_SADDLE,
            state -> state.saddle,
            new EquineSaddleModel(context.bakeLayer(ModelLayers.HORSE_SADDLE)),
            null,
            2
        ));
    }

    @Override
    public HorseRenderState createRenderState()
    {
        return new HorseRenderState();
    }

    @Override
    public void extractRenderState(Horse horse, HorseRenderState state, float partialTick)
    {
        super.extractRenderState(horse, state, partialTick);
        state.variant = horse.getVariant();
        state.markings = horse.getMarkings();
        state.bodyArmorItem = horse.getBodyArmorItem().copy();
    }

    @Override
    public Identifier getTextureLocation(HorseRenderState state)
    {
        return LOCATION_BY_VARIANT.getOrDefault(state.variant, LOCATION_BY_VARIANT.get(Variant.WHITE));
    }
}
