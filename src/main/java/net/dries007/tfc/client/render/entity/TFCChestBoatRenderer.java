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
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.resources.Identifier;

import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.util.Helpers;

public class TFCChestBoatRenderer extends TFCBoatRenderer
{
    public static ModelLayerLocation chestBoatName(String name)
    {
        return RenderHelpers.layerId("chest_boat/" + name);
    }

    public TFCChestBoatRenderer(EntityRendererProvider.Context context, String name)
    {
        super(
            context,
            Helpers.identifier("textures/entity/chest_boat/" + name + ".png"),
            name.equals("palm")
                ? new RaftModel(context.bakeLayer(chestBoatName(name)))
                : new BoatModel(context.bakeLayer(chestBoatName(name)))
        );
    }
}
