/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.component.fluid;

import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.dries007.tfc.common.capabilities.SimpleFluidHandler;

/**
 * A single-tank fluid container with a type predicate and capacity defined by its FluidContainerInfo.
 */
public interface FluidContainer extends SimpleFluidHandler
{
    FluidContainerInfo containerInfo();

    @Override
    default long getCapacityAsLong(int index, FluidResource resource)
    {
        return resource.isEmpty() || isValid(index, resource) ? containerInfo().fluidCapacity() : 0;
    }

    @Override
    default boolean isValid(int index, FluidResource resource)
    {
        return resource.isEmpty() || containerInfo().canContainFluid(resource.toStack(1));
    }
}
