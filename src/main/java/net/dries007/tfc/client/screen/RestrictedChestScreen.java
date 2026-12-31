/*
 * Licensed under the EUPL, Version 1.2.
 * You may not use this file except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.screen;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import net.dries007.tfc.common.container.RestrictedChestContainer;

/**
 * Chest UI for TFC's restricted chest menus.
 *
 * The vanilla ContainerScreen is bound to ChestMenu exactly, while these menus
 * subclass ChestMenu to enforce TFC's item placement rules. This preserves the
 * standard generic chest texture and dimensions without erasing that subtype.
 */
public class RestrictedChestScreen extends TFCContainerScreen<RestrictedChestContainer>
{
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    public RestrictedChestScreen(RestrictedChestContainer container, Inventory inventory, Component name)
    {
        super(container, inventory, name, TEXTURE, 114 + container.getRowCount() * 18);
    }
}
