/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.mixin.client;

import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import net.dries007.tfc.common.fluids.FluidHelpers;

@Mixin(FluidRenderer.class)
public abstract class LiquidBlockRendererMixin
{
    /**
     * Mixable TFC fluids share a rendered surface, in addition to identical fluids.
     */
    @Overwrite
    private static boolean isNeighborSameFluid(FluidState fluidState, FluidState neighborFluidState)
    {
        final var fluid = fluidState.getType();
        final var neighbor = neighborFluidState.getType();
        return fluid == neighbor || FluidHelpers.canMixFluids(fluid, neighbor);
    }
}
