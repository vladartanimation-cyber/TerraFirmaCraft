/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.component.item;

import net.minecraft.world.item.ItemStack;

/**
 * TFC's internal mutable item-container view used by pottery and container components.
 * External mod integrations use NeoForge's ResourceHandler item capability instead.
 */
public interface IItemHandlerInteractable
{
    int getSlots();

    ItemStack getStackInSlot(int slot);

    void setStackInSlot(int slot, ItemStack stack);

    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

    ItemStack extractItem(int slot, int amount, boolean simulate);

    int getSlotLimit(int slot);

    boolean isItemValid(int slot, ItemStack stack);

    /**
     * Called by slots or containers that want to report slot modifications back to the underlying container.
     * @param stack A stack that has been taken from the container, and no longer belongs to the container. Mutable.
     */
    default void onTake(ItemStack stack) {}
}
