/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import java.util.Arrays;
import java.util.function.Function;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A partial implementation of an item inventory, exposing insertion and extraction only on selected slots.
 *
 * @see SidedHandler
 */
public class PartialItemHandler extends DelegatingResourceHandler<ItemResource> implements DelegateItemHandler
{
    public static Function<TFCItemHandler, PartialItemHandler> only(int... slots)
    {
        return handler -> new PartialItemHandler(handler).insert(slots).extract(slots);
    }

    public static Function<TFCItemHandler, PartialItemHandler> extractOnly(int... slots)
    {
        return handler -> new PartialItemHandler(handler).extract(slots);
    }

    public static Function<TFCItemHandler, PartialItemHandler> insertOnly(int... slots)
    {
        return handler -> new PartialItemHandler(handler).insert(slots);
    }

    private final TFCItemHandler internal;
    private final boolean[] insertSlots;
    private final boolean[] extractSlots;

    public PartialItemHandler(TFCItemHandler internal)
    {
        super(internal.getResourceHandler());
        this.internal = internal;
        this.insertSlots = new boolean[internal.getSlots()];
        this.extractSlots = new boolean[internal.getSlots()];
    }

    public PartialItemHandler insertAll()
    {
        Arrays.fill(insertSlots, true);
        return this;
    }

    public PartialItemHandler insert(int... slots)
    {
        for (int slot : slots) insertSlots[slot] = true;
        return this;
    }

    public PartialItemHandler extractAll()
    {
        Arrays.fill(extractSlots, true);
        return this;
    }

    public PartialItemHandler extract(int... slots)
    {
        for (int slot : slots) extractSlots[slot] = true;
        return this;
    }

    @Override
    public TFCItemHandler getItemHandler()
    {
        return internal;
    }

    @Override
    public ResourceHandler<ItemResource> getResourceHandler()
    {
        return this;
    }

    @Override
    public void set(int slot, ItemResource resource, int amount)
    {
        internal.set(slot, resource, amount);
    }

    @Override
    public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction)
    {
        return insertSlots[slot] ? super.insert(slot, resource, amount, transaction) : 0;
    }

    @Override
    public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction)
    {
        return extractSlots[slot] ? super.extract(slot, resource, amount, transaction) : 0;
    }
}
