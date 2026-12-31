/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import net.dries007.tfc.common.blockentities.InventoryBlockEntity;
import net.dries007.tfc.common.container.BlockEntityContainer;

public class BlockEntityScreen<T extends InventoryBlockEntity<?>, C extends BlockEntityContainer<T>> extends TFCContainerScreen<C>
{
    protected final T blockEntity;

    public BlockEntityScreen(C container, Inventory playerInventory, Component name, Identifier texture)
    {
        this(container, playerInventory, name, texture, 166);
    }

    public BlockEntityScreen(C container, Inventory playerInventory, Component name, Identifier texture, int imageHeight)
    {
        super(container, playerInventory, name, texture, imageHeight);
        this.blockEntity = container.getBlockEntity();
    }

    public void drawDisabled(GuiGraphicsExtractor graphics, int start, int end)
    {
        // Dim slots which cannot be interacted with while the inventory is sealed.
        menu.slots.stream()
            .filter(slot -> slot.index <= end && slot.index >= start)
            .forEach(slot -> graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x80000000));
    }
}
