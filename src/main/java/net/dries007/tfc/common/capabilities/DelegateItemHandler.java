/*
 * Licensed under the EUPL, Version 1.2.
 * You may not use this work except in compliance with the Licence.
 */

package net.dries007.tfc.common.capabilities;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A delegate interface for TFC's internal slot-oriented item inventory API. */
public interface DelegateItemHandler extends TFCItemHandler
{
    TFCItemHandler getItemHandler();

    @Override
    default void serialize(ValueOutput output)
    {
        getItemHandler().serialize(output);
    }

    @Override
    default void deserialize(ValueInput input)
    {
        getItemHandler().deserialize(input);
    }

    @Override
    default void serialize(ValueOutput output)
    {
        getItemHandler().serialize(output);
    }

    @Override
    default void deserialize(ValueInput input)
    {
        getItemHandler().deserialize(input);
    }

    @Override
    default ResourceHandler<ItemResource> getResourceHandler()
    {
        return getItemHandler().getResourceHandler();
    }

    @Override
    default void set(int slot, ItemResource resource, int amount)
    {
        getItemHandler().set(slot, resource, amount);
    }

    @Override
    default int size()
    {
        return getItemHandler().size();
    }

    @Override
    default ItemResource getResource(int slot)
    {
        return getItemHandler().getResource(slot);
    }

    @Override
    default long getAmountAsLong(int slot)
    {
        return getItemHandler().getAmountAsLong(slot);
    }

    @Override
    default long getCapacityAsLong(int slot, ItemResource resource)
    {
        return getItemHandler().getCapacityAsLong(slot, resource);
    }

    @Override
    default boolean isValid(int slot, ItemResource resource)
    {
        return getItemHandler().isValid(slot, resource);
    }

    @Override
    default int insert(int slot, ItemResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction)
    {
        return getItemHandler().insert(slot, resource, amount, transaction);
    }

    @Override
    default int extract(int slot, ItemResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction)
    {
        return getItemHandler().extract(slot, resource, amount, transaction);
    }
}
