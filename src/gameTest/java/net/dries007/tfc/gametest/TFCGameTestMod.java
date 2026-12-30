/*
 * Licensed under the EUPL, Version 1.2.
 * You may not use this file except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.gametest;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.testframework.conf.FrameworkConfiguration;
import net.neoforged.testframework.impl.MutableTestFramework;

/**
 * Test-only mod entry point. This source set is loaded only by the GameTestServer run.
 */
@Mod("tfc_gametests")
public final class TFCGameTestMod
{
    public TFCGameTestMod(ModContainer container, IEventBus modBus)
    {
        final MutableTestFramework framework = FrameworkConfiguration
            .builder(Identifier.parse("tfc_gametests:pack_ai"))
            .build()
            .create();
        framework.init(modBus, container);
    }
}
