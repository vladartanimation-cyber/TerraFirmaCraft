/*
 * Licensed under the EUPL, Version 1.2.
 * You may not use this work except in compliance with the Licence.
 */

package net.dries007.tfc.common.capabilities;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

import net.dries007.tfc.common.container.ISlotCallback;

public class InventoryItemHandler extends ItemStacksResourceHandler implements TFCItemHandler, ISlotCallback
{
    private final ISlotCallback callback;

    public InventoryItemHandler(ISlotCallback callback, int slots)
    {
        super(slots);
        this.callback = callback;
    }

    /**
     * Provide access to the internal stacks, when direct mutation is acceptable.
     */
    public NonNullList<ItemStack> getInternalStacks()
    {
        return copyToList();
    }

    @Override
    public int getSlotLimit(int slot)
    {
        return callback.getSlotStackLimit(slot);
    }

    @Override
    public int getSlotStackLimit(int slot)
    {
        return callback.getSlotStackLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack)
    {
        return callback.isItemValid(slot, stack);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource)
    {
        return resource.isEmpty() || callback.isItemValid(slot, resource.toStack());
    }

    @Override
    protected int getCapacity(int slot, ItemResource resource)
    {
        final int slotLimit = callback.getSlotStackLimit(slot);
        return resource.isEmpty() ? slotLimit : Math.min(slotLimit, resource.getMaxStackSize());
    }

    @Override
    protected void onContentsChanged(int slot, ItemStack previousContents)
    {
        callback.setAndUpdateSlots(slot);
    }

    @Override
    public void setAndUpdateSlots(int slot)
    {
        callback.setAndUpdateSlots(slot);
    }

    @Override
    public void onSlotTake(Player player, int slot, ItemStack stack)
    {
        callback.onSlotTake(player, slot, stack);
    }
}
