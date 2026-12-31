/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities;

import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.Test;

import net.dries007.tfc.common.fluids.TFCFluids;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AquaticMobSpawnTest
{
    @Test
    void freshwaterRuleAcceptsOnlyVanillaAndTfcRiverSources()
    {
        assertTrue(AquaticMob.isFreshWaterSource(Fluids.WATER));
        assertTrue(AquaticMob.isFreshWaterSource(TFCFluids.RIVER_WATER.get()));

        assertFalse(AquaticMob.isFreshWaterSource(Fluids.FLOWING_WATER));
        assertFalse(AquaticMob.isFreshWaterSource(TFCFluids.SALT_WATER.getSource()));
    }
}
