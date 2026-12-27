/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.object.boat.RaftModel;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.resources.Identifier;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.util.Helpers;

public class TFCBoatRenderer extends AbstractBoatRenderer
{
    private final EntityModel<BoatRenderState> model;

    public static ModelLayerLocation boatName(String name)
    {
        return RenderHelpers.layerId("boat/" + name);
    }

    protected static ModelLayerLocation chestBoatName(String name)
    {
        return RenderHelpers.layerId("chest_boat/" + name);
    }

    public TFCBoatRenderer(EntityRendererProvider.Context context, String name)
    {
        this(context,
            Helpers.identifier("textures/entity/boat/" + name + ".png"),
            name.equals("palm")
                ? new RaftModel(context.bakeLayer(boatName(name)))
                : new BoatModel(context.bakeLayer(boatName(name)))
        );
    }

    protected TFCBoatRenderer(EntityRendererProvider.Context context, Identifier texture, EntityModel<BoatRenderState> model)
    {
        super(context, texture);
        this.model = model;
    }

    @Override
    protected EntityModel<BoatRenderState> model()
    {
        return model;
    }
}
