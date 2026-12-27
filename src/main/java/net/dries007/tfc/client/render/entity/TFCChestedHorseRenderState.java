/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.render.entity;

import net.minecraft.client.renderer.entity.state.DonkeyRenderState;
import net.minecraft.resources.Identifier;

/**
 * Render data for TFC's chested equines. Keeps the item-selected chest texture
 * outside the entity so rendering only reads immutable extracted state.
 */
public class TFCChestedHorseRenderState extends DonkeyRenderState
{
    public Identifier texture;
    public Identifier chestTexture;
}
