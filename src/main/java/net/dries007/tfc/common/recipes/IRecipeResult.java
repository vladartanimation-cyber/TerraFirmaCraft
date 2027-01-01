/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Exposes a recipe's static item output when the vanilla Recipe API does not provide one.
 * Input-dependent recipes may return an empty stack.
 */
public interface IRecipeResult
{
    ItemStack getResultItem(HolderLookup.Provider registries);

    /**
     * Returns the static output item without constructing an ItemStack. This is safe during
     * registry bootstrap, before item data components have been bound.
     */
    default Item getResultItemForName()
    {
        return getResultItem(null).getItem();
    }
}
