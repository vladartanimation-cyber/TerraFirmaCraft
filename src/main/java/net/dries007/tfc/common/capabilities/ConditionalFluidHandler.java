/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A fluid handler that evaluates insertion and extraction permissions for every transactional transfer.
 *
 * This is used when access rules depend on live block-entity state, such as a sealed barrel or a pot
 * whose recipe has started. Keeping the guards at the ResourceHandler layer ensures they also apply
 * to sided capabilities and automation, not only to TFC's convenience fill/drain methods.
 */
public final class ConditionalFluidHandler extends DelegatingResourceHandler<FluidResource> implements DelegateFluidHandler
{
    private final TFCFluidHandler internal;
    private final BooleanSupplier canInsert;
    private final BooleanSupplier canExtract;

    public ConditionalFluidHandler(TFCFluidHandler internal, BooleanSupplier canInsert, BooleanSupplier canExtract)
    {
        super(internal.getFluidResourceHandler());
        this.internal = Objects.requireNonNull(internal);
        this.canInsert = Objects.requireNonNull(canInsert);
        this.canExtract = Objects.requireNonNull(canExtract);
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
        return canInsert.getAsBoolean() ? super.insert(index, resource, amount, transaction) : 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        return canExtract.getAsBoolean() ? super.extract(index, resource, amount, transaction) : 0;
    }
}
