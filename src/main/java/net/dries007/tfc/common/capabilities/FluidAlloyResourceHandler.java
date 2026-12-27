/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.capabilities;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import net.dries007.tfc.common.component.fluid.FluidContainerInfo;
import net.dries007.tfc.util.FluidAlloy;

/**
 * Transactional ResourceHandler view over a multi-fluid TFC alloy.
 *
 * The alloy itself remains the source of truth: partial drains preserve the ratios of input metals and
 * the resulting fluid is still selected through the current alloy recipe manager.
 */
public final class FluidAlloyResourceHandler extends SnapshotJournal<FluidAlloy> implements TFCFluidHandler
{
    private final Supplier<FluidAlloy> alloy;
    private final Consumer<FluidAlloy> restore;
    private final FluidContainerInfo containerInfo;
    private final Supplier<Level> level;
    private final BooleanSupplier canDrain;
    private final Runnable onChanged;

    public FluidAlloyResourceHandler(
        Supplier<FluidAlloy> alloy,
        Consumer<FluidAlloy> restore,
        FluidContainerInfo containerInfo,
        Supplier<Level> level,
        BooleanSupplier canDrain,
        Runnable onChanged
    )
    {
        this.alloy = Objects.requireNonNull(alloy);
        this.restore = Objects.requireNonNull(restore);
        this.containerInfo = Objects.requireNonNull(containerInfo);
        this.level = Objects.requireNonNull(level);
        this.canDrain = Objects.requireNonNull(canDrain);
        this.onChanged = Objects.requireNonNull(onChanged);
    }

    private FluidStack result()
    {
        final Level currentLevel = level.get();
        return currentLevel == null ? alloy.get().getResult() : alloy.get().getResult(currentLevel);
    }

    @Override
    public int size()
    {
        return 1;
    }

    @Override
    public FluidResource getResource(int index)
    {
        return index == 0 ? FluidResource.of(result()) : FluidResource.EMPTY;
    }

    @Override
    public long getAmountAsLong(int index)
    {
        return index == 0 ? alloy.get().getAmount() : 0;
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource)
    {
        return index == 0 && (resource.isEmpty() || isValid(index, resource)) ? containerInfo.fluidCapacity() : 0;
    }

    @Override
    public boolean isValid(int index, FluidResource resource)
    {
        return index == 0 && (resource.isEmpty() || containerInfo.canContainFluid(resource.toStack(1)));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        if (index != 0 || amount <= 0 || !isValid(index, resource))
        {
            return 0;
        }

        final FluidStack incoming = resource.toStack(amount);
        final int accepted = alloy.get().fill(incoming, FluidAction.SIMULATE, containerInfo);
        if (accepted <= 0)
        {
            return 0;
        }

        updateSnapshots(transaction);
        return alloy.get().fill(resource.toStack(accepted), FluidAction.EXECUTE, containerInfo);
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        if (index != 0 || amount <= 0 || !canDrain.getAsBoolean())
        {
            return 0;
        }

        if (!resource.equals(FluidResource.of(result())))
        {
            return 0;
        }

        final FluidStack simulated = drain(amount, FluidAction.SIMULATE);
        if (simulated.isEmpty())
        {
            return 0;
        }

        updateSnapshots(transaction);
        return drain(simulated.getAmount(), FluidAction.EXECUTE).getAmount();
    }

    @Override
    public FluidStack drain(int amount, FluidAction action)
    {
        final Level currentLevel = level.get();
        return currentLevel == null
            ? alloy.get().drain(amount, action)
            : alloy.get().drain(currentLevel, amount, action);
    }

    @Override
    protected FluidAlloy createSnapshot()
    {
        return alloy.get().copy();
    }

    @Override
    protected void revertToSnapshot(FluidAlloy snapshot)
    {
        restore.accept(snapshot);
    }

    @Override
    protected void onRootCommit(FluidAlloy originalState)
    {
        onChanged.run();
    }
}
