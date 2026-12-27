/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;

/**
 * Uses Minecraft's 26.4 sign render-state pipeline. TFC wood types provide the
 * associated sign materials through the registered WoodType definitions.
 */
public class TFCSignBlockEntityRenderer extends StandingSignRenderer
{
    public TFCSignBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        super(context);
    }
}
