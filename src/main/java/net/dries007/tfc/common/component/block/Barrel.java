/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.component.block;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import net.dries007.tfc.common.blockentities.BarrelBlockEntity;
import net.dries007.tfc.common.blockentities.BarrelBlockEntity.BarrelInventory;
import net.dries007.tfc.common.capabilities.TFCFluidHandlerItem;
import net.dries007.tfc.common.component.ComponentView;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.fluid.FluidContainer;
import net.dries007.tfc.common.component.fluid.FluidContainerInfo;
import net.dries007.tfc.common.recipes.RecipeHelpers;
import net.dries007.tfc.common.recipes.SealedBarrelRecipe;
import net.dries007.tfc.common.recipes.TFCRecipeTypes;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.Calendars;

/**
 * A simple merged fluid handler for barrels, that respects the barrels {@link BarrelComponent#hasActiveRecipe()} - no modifications are
 * possible while that is present.
 */
public class Barrel extends ComponentView<BarrelComponent> implements FluidContainer, TFCFluidHandlerItem
{
    private final BarrelFluidHandler fluidHandler;

    public Barrel(ItemStack stack)
    {
        super(stack, TFCComponents.BARREL, BarrelComponent.EMPTY);
        this.fluidHandler = new BarrelFluidHandler();
    }

    @Override
    public ItemStack getContainer()
    {
        return stack;
    }

    @Override
    public FluidContainerInfo containerInfo()
    {
        return BarrelBlockEntity.BarrelInventory.INFO;
    }

    @Override
    public ResourceHandler<FluidResource> getResourceHandler()
    {
        return fluidHandler;
    }

    @Override
    public int size()
    {
        return fluidHandler.size();
    }

    @Override
    public FluidResource getResource(int index)
    {
        return fluidHandler.getResource(index);
    }

    @Override
    public long getAmountAsLong(int index)
    {
        return fluidHandler.getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource)
    {
        return fluidHandler.getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, FluidResource resource)
    {
        return fluidHandler.isValid(index, resource);
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        return component.hasActiveRecipe() ? 0 : fluidHandler.insert(index, resource, amount, transaction);
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        return component.hasActiveRecipe() ? 0 : fluidHandler.extract(index, resource, amount, transaction);
    }

    private final class BarrelFluidHandler extends FluidStacksResourceHandler
    {
        private BarrelFluidHandler()
        {
            super(1, Barrel.this.containerInfo().fluidCapacity());
            // Initialize the transactional backing store without triggering a component update.
            stacks.set(0, Barrel.this.component.fluidContent().copy());
        }

        @Override
        protected int getCapacity(int index, FluidResource resource)
        {
            return Barrel.this.containerInfo().fluidCapacity();
        }

        @Override
        public boolean isValid(int index, FluidResource resource)
        {
            return !Barrel.this.component.hasActiveRecipe()
                && (resource.isEmpty() || Barrel.this.containerInfo().canContainFluid(resource.toStack(1)));
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents)
        {
            super.onContentsChanged(index, previousContents);

            final FluidStack newContents = getFluidInTank(index).copy();
            final BarrelComponent previous = Barrel.this.component;

            if (newContents.getAmount() > previousContents.getAmount())
            {
                // Inserting fluid may activate a sealed barrel recipe.
                final BarrelInventory fakeInventory = new BarrelInventory(() -> false);
                fakeInventory.getItemHandler().setStackInSlot(BarrelBlockEntity.SLOT_ITEM, previous.itemContent().getFirst());
                fakeInventory.getFluidHandler().fill(newContents, TFCFluidHandlerItem.FluidAction.EXECUTE);

                final RecipeManager manager = Helpers.getUnsafeRecipeManager();
                final RecipeHolder<SealedBarrelRecipe> recipe = RecipeHelpers.getHolder(manager, TFCRecipeTypes.BARREL_SEALED, fakeInventory);
                final long ticks = Calendars.get().getTicks();

                Barrel.this.apply(new BarrelComponent(
                    previous.itemContent(),
                    newContents,
                    ticks,
                    recipe != null ? ticks : previous.recipeTick()
                ));
            }
            else
            {
                Barrel.this.apply(previous.with(newContents));
            }
        }
    }
}
