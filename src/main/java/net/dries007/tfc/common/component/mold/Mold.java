/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.component.mold;

import java.util.Objects;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.fluid.FluidComponent;
import net.dries007.tfc.common.component.fluid.FluidContainer;
import net.dries007.tfc.common.component.fluid.FluidContainerInfo;
import net.dries007.tfc.common.component.heat.HeatCapability;
import net.dries007.tfc.common.component.heat.HeatContainer;
import net.dries007.tfc.common.component.heat.IHeat;
import net.dries007.tfc.util.data.FluidHeat;

public class Mold extends SnapshotJournal<FluidComponent> implements IMold, FluidContainer, HeatContainer
{
    private final ItemStack stack;
    private final FluidContainerInfo containerInfo;
    private final IHeat heat;
    private FluidComponent fluid;

    public Mold(ItemStack stack, FluidContainerInfo containerInfo)
    {
        this.stack = stack;
        this.containerInfo = containerInfo;
        this.heat = HeatCapability.mutableView(stack);
        this.fluid = Objects.requireNonNull(stack.get(TFCComponents.FLUID));
    }

    public boolean isMolten()
    {
        return heat.getTemperature() >= FluidHeat.getOrUnknown(fluid.content()).meltTemperature();
    }

    @Override
    public int size()
    {
        return 1;
    }

    @Override
    public FluidResource getResource(int index)
    {
        Objects.checkIndex(index, 1);
        return FluidResource.of(fluid.content());
    }

    @Override
    public long getAmountAsLong(int index)
    {
        Objects.checkIndex(index, 1);
        return fluid.content().getAmount();
    }

    @Override
    public FluidStack getFluidInTank(int tank)
    {
        return fluid.content();
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        Objects.checkIndex(index, 1);
        if (resource.isEmpty())
        {
            throw new IllegalArgumentException("Cannot insert an empty fluid resource");
        }
        if (amount < 0)
        {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
        if (amount == 0 || !isValid(index, resource))
        {
            return 0;
        }

        final FluidComponent.FillInfo result = FluidComponent.fill(fluid.content(), resource.toStack(amount), containerInfo);
        final int inserted = result.filled();
        if (inserted > 0)
        {
            updateSnapshots(transaction);
            updateFluid(result.content());
        }
        return inserted;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        Objects.checkIndex(index, 1);
        if (resource.isEmpty())
        {
            throw new IllegalArgumentException("Cannot extract an empty fluid resource");
        }
        if (amount < 0)
        {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
        if (amount == 0 || !isMolten() || !resource.equals(FluidResource.of(fluid.content())))
        {
            return 0;
        }

        final FluidComponent.DrainInfo result = FluidComponent.drain(fluid.content(), amount);
        final int extracted = result.drained().getAmount();
        if (extracted > 0)
        {
            updateSnapshots(transaction);
            updateFluid(result.content());
        }
        return extracted;
    }

    @Override
    protected FluidComponent createSnapshot()
    {
        return fluid;
    }

    @Override
    protected void revertToSnapshot(FluidComponent snapshot)
    {
        updateFluid(snapshot.content());
    }

    @Override
    public int fill(FluidStack resource, FluidAction action)
    {
        final var remainder = FluidComponent.fill(fluid.content(), resource, containerInfo);
        if (action.execute()) updateFluid(remainder.content());
        return remainder.filled();
    }

    @Override
    public FluidStack drainIgnoringTemperature(int maxDrain, FluidAction action)
    {
        final var remainder = FluidComponent.drain(fluid.content(), maxDrain);
        if (action.execute()) updateFluid(remainder.content());
        return remainder.drained();
    }

    @Override
    public ItemStack getContainer()
    {
        return stack;
    }

    @Override
    public FluidContainerInfo containerInfo()
    {
        return containerInfo;
    }

    @Override
    public IHeat heatContainer()
    {
        return heat;
    }

    private void updateFluid(FluidStack fluid)
    {
        // Update the heat capacity of the heat component at the same time
        final FluidHeat heat = FluidHeat.getOrUnknown(fluid);
        final float heatCapacity = HeatCapability.POTTERY_HEAT_CAPACITY + heat.heatCapacity(fluid.getAmount());

        this.stack.set(TFCComponents.FLUID, this.fluid = new FluidComponent(fluid));
        this.heat.setHeatCapacity(heatCapacity);
    }
}
