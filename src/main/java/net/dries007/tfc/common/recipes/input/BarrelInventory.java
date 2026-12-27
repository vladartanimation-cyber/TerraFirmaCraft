/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.recipes.input;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.dries007.tfc.common.capabilities.TFCFluidHandler;
import net.dries007.tfc.common.capabilities.TFCItemHandler;

public interface BarrelInventory extends TFCItemHandler, RecipeInput
{
    @Override
    default ItemStack getItem(int index)
    {
        return getStackInSlot(index);
    }

    /**
     * Run an action while forcing the barrel's underlying state to be mutable, despite the sealed status. This should
     * only be used for updating the outputs on recipe completion, not for interacting with the barrel inventory via
     * external means - that should respect the sealed state.
     */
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

    void whileMutable(Runnable action);

    /**
     * Insert ItemStacks with overflow storage
     *
     * @param stack stack to insert
     */
    void insertItemWithOverflow(ItemStack stack);
}