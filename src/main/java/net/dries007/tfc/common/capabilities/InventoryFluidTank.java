/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import java.util.function.Predicate;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

public class InventoryFluidTank extends FluidStacksResourceHandler implements TFCFluidHandler
{
    private final Predicate<FluidStack> validator;
    private final FluidTankCallback callback;

    public InventoryFluidTank(int capacity, FluidTankCallback callback)
    {
        this(capacity, stack -> true, callback);
    }

    public InventoryFluidTank(int capacity, Predicate<FluidStack> validator, FluidTankCallback callback)
    {
        super(1, capacity);
        this.validator = validator;
        this.callback = callback;
    }

    @Override
    public boolean isValid(int index, FluidResource resource)
    {
        return resource.isEmpty() || validator.test(resource.toStack(1));
    }

    @Override
    protected void onContentsChanged(int index, FluidStack previousContents)
    {
        callback.fluidTankChanged();
    }

    public FluidStack getFluid()
    {
        return getFluidInTank(0);
    }

    public int getFluidAmount()
    {
        return getAmountAsInt(0);
    }

    public boolean isEmpty()
    {
        return getFluidAmount() == 0;
    }

    public void setFluid(FluidStack stack)
    {
        set(0, FluidResource.of(stack), stack.getAmount());
    }
}
