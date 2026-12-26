/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * TFC's internal, slot-oriented item inventory view, backed by NeoForge's transactional ResourceHandler API.
 *
 * The convenience methods preserve the semantics used by TFC's menus and recipes. External mod integrations
 * should expose {@link #getResourceHandler()} through NeoForge capabilities.
 */
public interface TFCItemHandler extends ResourceHandler<ItemResource>, ValueIOSerializable
{
    /** Directly replace a slot. This is intended for internal inventory operations. */
    void set(int slot, ItemResource resource, int amount);

    default ResourceHandler<ItemResource> getResourceHandler()
    {
        return this;
    }

    default int getSlots()
    {
        return size();
    }

    default ItemStack getStackInSlot(int slot)
    {
        return getResource(slot).toStack(getAmountAsInt(slot));
    }

    default void setStackInSlot(int slot, ItemStack stack)
    {
        set(slot, ItemResource.of(stack), stack.getCount());
    }

    default ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
    {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        final int inserted;
        try (Transaction transaction = Transaction.openRoot())
        {
            inserted = insert(slot, ItemResource.of(stack), stack.getCount(), transaction);
            if (!simulate) transaction.commit();
        }
        return inserted >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
    }

    default ItemStack extractItem(int slot, int amount, boolean simulate)
    {
        if (amount <= 0) return ItemStack.EMPTY;
        final ItemResource resource = getResource(slot);
        if (resource.isEmpty()) return ItemStack.EMPTY;
        final int extracted;
        try (Transaction transaction = Transaction.openRoot())
        {
            extracted = extract(slot, resource, amount, transaction);
            if (!simulate) transaction.commit();
        }
        return resource.toStack(extracted);
    }

    default int getSlotLimit(int slot)
    {
        return getCapacityAsInt(slot, ItemResource.EMPTY);
    }

    default int getSlotStackLimit(int slot)
    {
        return getSlotLimit(slot);
    }

    default boolean isItemValid(int slot, ItemStack stack)
    {
        return stack.isEmpty() || isValid(slot, ItemResource.of(stack));
    }
}
