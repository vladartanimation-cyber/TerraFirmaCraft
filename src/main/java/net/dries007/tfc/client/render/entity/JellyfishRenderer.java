/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import java.util.Map;
import java.util.EnumMap;


import net.dries007.tfc.client.RenderHelpers;
import net.dries007.tfc.client.model.entity.JellyfishModel;
import net.dries007.tfc.common.entities.aquatic.Jellyfish;
import net.dries007.tfc.common.entities.aquatic.Jellyfish.Type;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class JellyfishRenderer extends SimpleMobRenderer<Jellyfish, JellyfishModel>
{
    private static final Map<Type, Identifier> LOCATION_BY_TYPE = new EnumMap<>(Type.class);

    static
    {
        LOCATION_BY_TYPE.put(Type.BLUE, RenderHelpers.animalTexture("jellyfish_blue"));
        LOCATION_BY_TYPE.put(Type.RED, RenderHelpers.animalTexture("jellyfish_red"));
        LOCATION_BY_TYPE.put(Type.YELLOW, RenderHelpers.animalTexture("jellyfish_yellow"));
        LOCATION_BY_TYPE.put(Type.PURPLE, RenderHelpers.animalTexture("jellyfish_purple"));
        LOCATION_BY_TYPE.put(Type.ORANGE, RenderHelpers.animalTexture("jellyfish_orange"));
    }

    public JellyfishRenderer(EntityRendererProvider.Context ctx)
    {
        super(ctx, new JellyfishModel(RenderHelpers.bakeSimple(ctx, "jellyfish")), "jellyfish", 0.3f, false, 1f, false, false, entity -> LOCATION_BY_TYPE.get(entity.getVariant()));
    }


}
