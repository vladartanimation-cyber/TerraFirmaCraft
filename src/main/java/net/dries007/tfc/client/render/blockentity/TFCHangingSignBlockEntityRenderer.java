/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.blockentity;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;

/**
 * Uses Minecraft's 26.4 hanging-sign render-state pipeline.
 */
public class TFCHangingSignBlockEntityRenderer extends HangingSignRenderer
{
    public TFCHangingSignBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        super(context);
    }
}
