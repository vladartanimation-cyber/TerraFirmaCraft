/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.fluids;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Compatibility handle for a 26.4 fluid, where source and flowing states belong to one registry entry.
 */
public record FluidHolder<F extends FlowingFluid>(DeferredHolder<Fluid, F> fluid)
{
    public DeferredHolder<Fluid, F> source()
    {
        return fluid;
    }

    public DeferredHolder<Fluid, F> flowing()
    {
        return fluid;
    }

    public DeferredHolder<Fluid, F> type()
    {
        return fluid;
    }

    public F getFlowing()
    {
        return fluid.get();
    }

    public F getSource()
    {
        return fluid.get();
    }

    public F getType()
    {
        return fluid.get();
    }

    public BlockState createSourceBlock()
    {
        return fluid.get().getSource().createLegacyBlock();
    }
}
