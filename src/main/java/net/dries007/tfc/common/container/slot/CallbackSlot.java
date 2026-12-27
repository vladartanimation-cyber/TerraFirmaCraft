/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.container.slot;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import net.dries007.tfc.common.capabilities.TFCItemHandler;
import net.dries007.tfc.common.container.ISlotCallback;

public class CallbackSlot extends Slot
{
    private final ISlotCallback callback;
    private final int inventorySlot;

    public CallbackSlot(net.dries007.tfc.common.blockentities.InventoryBlockEntity<?> inventory, int index, int x, int y)
    {
        this(inventory, inventory.getInventory(), index, x, y);
    }

    public CallbackSlot(ISlotCallback callback, TFCItemHandler inventory, int index, int x, int y)
    {
        super(new SingleSlotContainer(callback, inventory, index), 0, x, y, Slot.Section.CONTAINER);
        this.callback = callback;
        this.inventorySlot = index;
    }

    @Override
    public void onTake(Player player, ItemStack stack)
    {
        callback.onSlotTake(player, inventorySlot, stack);
        super.onTake(player, stack);
    }

    @Override
    public boolean mayPlace(ItemStack stack)
    {
        return callback.isItemValid(inventorySlot, stack);
    }

    @Override
    public int getMaxStackSize()
    {
        return callback.getSlotStackLimit(inventorySlot);
    }

    private static final class SingleSlotContainer implements Container
    {
        private final ISlotCallback callback;
        private final TFCItemHandler inventory;
        private final int inventorySlot;

        private SingleSlotContainer(ISlotCallback callback, TFCItemHandler inventory, int inventorySlot)
        {
            this.callback = callback;
            this.inventory = inventory;
            this.inventorySlot = inventorySlot;
        }

        @Override public int getContainerSize() { return 1; }
        @Override public boolean isEmpty() { return inventory.getStackInSlot(inventorySlot).isEmpty(); }
        @Override public ItemStack getItem(int slot) { return slot == 0 ? inventory.getStackInSlot(inventorySlot) : ItemStack.EMPTY; }
        @Override public ItemStack removeItem(int slot, int amount) { return slot == 0 ? inventory.extractItem(inventorySlot, amount, false) : ItemStack.EMPTY; }
        @Override public ItemStack removeItemNoUpdate(int slot) { return slot == 0 ? inventory.extractItem(inventorySlot, Integer.MAX_VALUE, false) : ItemStack.EMPTY; }

        @Override
        public void setItem(int slot, ItemStack stack)
        {
            if (slot == 0)
            {
                inventory.setStackInSlot(inventorySlot, stack);
            }
        }

        @Override public void setChanged() { callback.setAndUpdateSlots(inventorySlot); }
        @Override public boolean stillValid(Player player) { return true; }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) { return slot == 0 && callback.isItemValid(inventorySlot, stack); }
        @Override public int getMaxStackSize() { return callback.getSlotStackLimit(inventorySlot); }
        @Override public void clearContent() { inventory.setStackInSlot(inventorySlot, ItemStack.EMPTY); }
    }
}
