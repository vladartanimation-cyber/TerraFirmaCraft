/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.blockentities;

import net.neoforged.neoforge.fluids.FluidStack;
import net.dries007.tfc.common.capabilities.TFCFluidHandler;
import net.dries007.tfc.common.capabilities.DelegateItemHandler;
import net.dries007.tfc.common.recipes.input.NonEmptyInput;

public interface IPotInventory extends NonEmptyInput, DelegateItemHandler
{
    @Override
    default int size()
    {
        return 0;
    }

    @Override
    default boolean isEmpty()
    {
        return false;
    }

    TFCFluidHandler getFluidHandler();

    default FluidStack getFluidInTank(int tank)
    {
        return getFluidHandler().getFluidInTank(tank);
    }

    default int getTankCapacity(int tank)
    {
        return getFluidHandler().getTankCapacity(tank);
    }

    default int fill(FluidStack resource, TFCFluidHandler.FluidAction action)
    {
        return getFluidHandler().fill(resource, action);
    }

    default FluidStack drain(int amount, TFCFluidHandler.FluidAction action)
    {
        return getFluidHandler().drain(amount, action);
    }

    default FluidStack drain(FluidStack resource, TFCFluidHandler.FluidAction action)
    {
        return getFluidHandler().drain(resource, action);
    }

    void clearFluid();

    int inputStart();

    int inputEnd();
}
