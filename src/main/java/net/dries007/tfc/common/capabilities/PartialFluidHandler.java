/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A partial implementation of a TFC fluid handler which exposes insertion, extraction, or both on selected operations.
 *
 * @see SidedHandler
 */
public final class PartialFluidHandler extends DelegatingResourceHandler<FluidResource> implements DelegateFluidHandler
{
    public static PartialFluidHandler extractOnly(TFCFluidHandler handler)
    {
        return new PartialFluidHandler(handler, false);
    }

    public static PartialFluidHandler insertOnly(TFCFluidHandler handler)
    {
        return new PartialFluidHandler(handler, true);
    }

    private final TFCFluidHandler internal;
    private final boolean allowInsert;

    private PartialFluidHandler(TFCFluidHandler internal, boolean allowInsert)
    {
        super(internal.getFluidResourceHandler());
        this.internal = internal;
        this.allowInsert = allowInsert;
    }

    @Override
    public TFCFluidHandler getFluidHandler()
    {
        return internal;
    }

    @Override
    public ResourceHandler<FluidResource> getFluidResourceHandler()
    {
        return this;
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        return allowInsert ? super.insert(index, resource, amount, transaction) : 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        return !allowInsert ? super.extract(index, resource, amount, transaction) : 0;
    }
}
