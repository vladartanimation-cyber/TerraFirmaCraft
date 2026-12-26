/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import net.minecraft.world.item.ItemStack;

/** Fluid handler view for an item-backed TFC container. */
public interface TFCFluidHandlerItem extends TFCFluidHandler
{
    ItemStack getContainer();
}
