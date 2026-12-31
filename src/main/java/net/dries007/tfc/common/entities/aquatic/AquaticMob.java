/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.entities.aquatic;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import net.dries007.tfc.common.fluids.TFCFluids;

/**
 * Marks aquatic TFC entities with their fluid-specific spawning rule.
 *
 * In Minecraft 26.4, swimming compatibility is driven by fluid tags rather than
 * NeoForge's removed FluidType / ILivingEntityExtension hooks.
 */
public interface AquaticMob
{
    boolean canSpawnIn(Fluid fluid);

    /**
     * Allows still vanilla water and TFC river water, while keeping the original source-only rule.
     */
    static boolean isFreshWaterSource(Fluid fluid)
    {
        return fluid == Fluids.WATER || fluid == TFCFluids.RIVER_WATER.get();
    }
}
