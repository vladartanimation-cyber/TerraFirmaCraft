/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.component.fluid;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

import net.dries007.tfc.common.capabilities.TFCFluidHandlerItem;
import net.dries007.tfc.common.component.TFCComponents;

/**
 * Fluid ResourceHandler implementation for item stacks that store their contents in TFCComponents.FLUID.
 */
public class FluidContainerHandler extends FluidStacksResourceHandler implements TFCFluidHandlerItem, FluidContainer
{
    private final ItemStack stack;
    private final FluidContainerInfo containerInfo;

    public FluidContainerHandler(ItemStack stack, FluidContainerInfo containerInfo)
    {
        super(1, containerInfo.fluidCapacity());
        this.stack = stack;
        this.containerInfo = containerInfo;
        final FluidStack contents = stack.getOrDefault(TFCComponents.FLUID, FluidComponent.EMPTY).content();
        stacks.set(0, contents.copy());
    }

    @Override
    public FluidContainerInfo containerInfo()
    {
        return containerInfo;
    }

    @Override
    public ItemStack getContainer()
    {
        return stack;
    }

    @Override
    protected int getCapacity(int index, FluidResource resource)
    {
        return containerInfo.fluidCapacity();
    }

    @Override
    public boolean isValid(int index, FluidResource resource)
    {
        return resource.isEmpty() || containerInfo.canContainFluid(resource.toStack(1));
    }

    @Override
    protected void onContentsChanged(int index, FluidStack previousContents)
    {
        stack.set(TFCComponents.FLUID, new FluidComponent(stacks.get(index).copy()));
    }
}
