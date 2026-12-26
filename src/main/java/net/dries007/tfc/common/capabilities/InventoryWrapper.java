/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.dries007.tfc.common.container.ISlotCallback;

/**
 * TFC callback-aware view of a vanilla container using NeoForge's transactional item transfer API.
 */
public final class InventoryWrapper implements TFCItemHandler
{
    private final Container container;
    private final ISlotCallback callback;
    private final ResourceHandler<ItemResource> delegate;

    public InventoryWrapper(Container container, ISlotCallback callback)
    {
        this.container = container;
        this.callback = callback;
        this.delegate = VanillaContainerWrapper.of(container);
    }

    @Override
    public void serialize(ValueOutput output)
    {
        // This wrapper is a live view of a vanilla-owned Container; its owner serializes the contents.
    }

    @Override
    public void deserialize(ValueInput input)
    {
        // This wrapper is a live view of a vanilla-owned Container; its owner deserializes the contents.
    }

    @Override
    public ResourceHandler<ItemResource> getResourceHandler()
    {
        return delegate;
    }

    @Override
    public int size()
    {
        return delegate.size();
    }

    @Override
    public ItemResource getResource(int slot)
    {
        return delegate.getResource(slot);
    }

    @Override
    public long getAmountAsLong(int slot)
    {
        return delegate.getAmountAsLong(slot);
    }

    @Override
    public long getCapacityAsLong(int slot, ItemResource resource)
    {
        final int slotLimit = callback.getSlotStackLimit(slot);
        return resource.isEmpty() ? slotLimit : Math.min(slotLimit, resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(int slot, ItemResource resource)
    {
        return resource.isEmpty() || callback.isItemValid(slot, resource.toStack());
    }

    @Override
    public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction)
    {
        return isValid(slot, resource) ? delegate.insert(slot, resource, amount, transaction) : 0;
    }

    @Override
    public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction)
    {
        return delegate.extract(slot, resource, amount, transaction);
    }

    @Override
    public void set(int slot, ItemResource resource, int amount)
    {
        container.setItem(slot, resource.toStack(amount));
        callback.setAndUpdateSlots(slot);
    }
}
