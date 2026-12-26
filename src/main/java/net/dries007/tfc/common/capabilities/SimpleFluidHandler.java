/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

/** A single-tank convenience view over a TFC fluid resource handler. */
public interface SimpleFluidHandler extends TFCFluidHandler
{
    default net.neoforged.neoforge.fluids.FluidStack getFluidInTank()
    {
        return getFluidInTank(0);
    }
}
