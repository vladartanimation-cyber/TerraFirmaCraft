/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.recipes.outputs;

import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemStack;

public enum CraftingRemainderModifier implements ItemStackModifier
{
    INSTANCE;

    @Override
    public ItemStack apply(ItemStack stack, ItemStack input, Context context)
    {
        final ItemStackTemplate remainder = input.getCraftingRemainder();
        return remainder == null ? ItemStack.EMPTY : remainder.create();
    }

    @Override
    public ItemStackModifierType<?> type()
    {
        return ItemStackModifiers.CRAFTING_REMAINDER.get();
    }
}
