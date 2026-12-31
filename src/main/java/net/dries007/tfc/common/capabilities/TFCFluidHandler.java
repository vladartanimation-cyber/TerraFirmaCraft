/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * TFC's fluid-handler convenience API backed by NeoForge's transactional ResourceHandler.
 *
 * The old tank-oriented operations remain available to TFC's machines while external integrations
 * can use the resource handler returned by {@link #getFluidResourceHandler()}.
 */
public interface TFCFluidHandler extends ResourceHandler<FluidResource>
{
    /**
     * Wraps any NeoForge fluid resource handler in TFC's tank-oriented convenience API.
     * Mutations are still delegated to the wrapped handler's transaction implementation.
     */
    static TFCFluidHandler wrap(ResourceHandler<FluidResource> handler)
    {
        if (handler instanceof TFCFluidHandler tfc)
        {
            return tfc;
        }
        return new TFCFluidHandler()
        {
            @Override
            public int size()
            {
                return handler.size();
            }

            @Override
            public FluidResource getResource(int index)
            {
                return handler.getResource(index);
            }

            @Override
            public long getAmountAsLong(int index)
            {
                return handler.getAmountAsLong(index);
            }

            @Override
            public long getCapacityAsLong(int index, FluidResource resource)
            {
                return handler.getCapacityAsLong(index, resource);
            }

            @Override
            public boolean isValid(int index, FluidResource resource)
            {
                return handler.isValid(index, resource);
            }

            @Override
            public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
            {
                return handler.insert(index, resource, amount, transaction);
            }

            @Override
            public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
            {
                return handler.extract(index, resource, amount, transaction);
            }

            @Override
            public ResourceHandler<FluidResource> getFluidResourceHandler()
            {
                return handler;
            }
        };
    }

    enum FluidAction
    {
        EXECUTE,
        SIMULATE;

        public boolean execute()
        {
            return this == EXECUTE;
        }

        public boolean simulate()
        {
            return this == SIMULATE;
        }
    }

    default ResourceHandler<FluidResource> getFluidResourceHandler()
    {
        return this;
    }

    default int getTanks()
    {
        return size();
    }

    default FluidStack getFluidInTank(int tank)
    {
        return getResource(tank).toStack(getAmountAsInt(tank));
    }

    default int getTankCapacity(int tank)
    {
        return getCapacityAsInt(tank, FluidResource.EMPTY);
    }

    default boolean isFluidValid(int tank, FluidStack stack)
    {
        return !stack.isEmpty() && isValid(tank, FluidResource.of(stack));
    }

    default int fill(FluidStack resource, FluidAction action)
    {
        if (resource.isEmpty())
        {
            return 0;
        }
        final int filled;
        try (Transaction transaction = Transaction.openRoot())
        {
            filled = insert(FluidResource.of(resource), resource.getAmount(), transaction);
            if (action.execute())
            {
                transaction.commit();
            }
        }
        return filled;
    }

    default FluidStack drain(int maxDrain, FluidAction action)
    {
        if (maxDrain <= 0)
        {
            return FluidStack.EMPTY;
        }
        for (int tank = 0; tank < size(); tank++)
        {
            final FluidResource resource = getResource(tank);
            if (resource.isEmpty())
            {
                continue;
            }
            final int drained;
            try (Transaction transaction = Transaction.openRoot())
            {
                drained = extract(tank, resource, maxDrain, transaction);
                if (action.execute())
                {
                    transaction.commit();
                }
            }
            return resource.toStack(drained);
        }
        return FluidStack.EMPTY;
    }

    default FluidStack drain(FluidStack requested, FluidAction action)
    {
        if (requested.isEmpty())
        {
            return FluidStack.EMPTY;
        }
        final FluidResource resource = FluidResource.of(requested);
        int remaining = requested.getAmount();
        int drained = 0;
        try (Transaction transaction = Transaction.openRoot())
        {
            for (int tank = 0; tank < size() && remaining > 0; tank++)
            {
                if (resource.equals(getResource(tank)))
                {
                    final int extracted = extract(tank, resource, remaining, transaction);
                    drained += extracted;
                    remaining -= extracted;
                }
            }
            if (action.execute())
            {
                transaction.commit();
            }
        }
        return resource.toStack(drained);
    }
}
