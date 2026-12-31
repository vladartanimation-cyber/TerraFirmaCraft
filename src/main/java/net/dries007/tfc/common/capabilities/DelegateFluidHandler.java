/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** A delegate interface for TFC's transactional fluid handler. */
public interface DelegateFluidHandler extends TFCFluidHandler
{
    TFCFluidHandler getFluidHandler();

    @Override
    default ResourceHandler<FluidResource> getFluidResourceHandler()
    {
        return getFluidHandler().getFluidResourceHandler();
    }

    @Override
    default int size()
    {
        return getFluidHandler().size();
    }

    @Override
    default FluidResource getResource(int index)
    {
        return getFluidHandler().getResource(index);
    }

    @Override
    default long getAmountAsLong(int index)
    {
        return getFluidHandler().getAmountAsLong(index);
    }

    @Override
    default long getCapacityAsLong(int index, FluidResource resource)
    {
        return getFluidHandler().getCapacityAsLong(index, resource);
    }

    @Override
    default boolean isValid(int index, FluidResource resource)
    {
        return getFluidHandler().isValid(index, resource);
    }

    @Override
    default int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        return getFluidHandler().insert(index, resource, amount, transaction);
    }

    @Override
    default int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        return getFluidHandler().extract(index, resource, amount, transaction);
    }
}
