/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.test.block;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.junit.jupiter.api.Test;

import net.dries007.tfc.common.capabilities.ConditionalFluidHandler;
import net.dries007.tfc.common.capabilities.FluidTankCallback;
import net.dries007.tfc.common.capabilities.InventoryFluidTank;

import static org.junit.jupiter.api.Assertions.*;

public class ConditionalFluidHandlerTest
{
    @Test
    public void testInsertAndExtractPermissionsAreCheckedForEachTransaction()
    {
        final AtomicBoolean allowInsert = new AtomicBoolean(false);
        final AtomicBoolean allowExtract = new AtomicBoolean(false);
        final InventoryFluidTank tank = new InventoryFluidTank(1000, new FluidTankCallback() {});
        final ConditionalFluidHandler handler = new ConditionalFluidHandler(tank, allowInsert::get, allowExtract::get);
        final FluidResource water = FluidResource.of(new FluidStack(Fluids.WATER, 100));

        try (Transaction transaction = Transaction.openRoot())
        {
            assertEquals(0, handler.insert(0, water, 100, transaction));
        }
        assertEquals(0, tank.getFluidAmount(), "Denied insertion must not change the tank");

        allowInsert.set(true);
        try (Transaction transaction = Transaction.openRoot())
        {
            assertEquals(100, handler.insert(0, water, 100, transaction));
            transaction.commit();
        }
        assertEquals(100, tank.getFluidAmount());

        try (Transaction transaction = Transaction.openRoot())
        {
            assertEquals(0, handler.extract(0, water, 25, transaction));
        }
        assertEquals(100, tank.getFluidAmount(), "Denied extraction must leave the tank unchanged");

        allowExtract.set(true);
        try (Transaction transaction = Transaction.openRoot())
        {
            assertEquals(25, handler.extract(0, water, 25, transaction));
            transaction.commit();
        }
        assertEquals(75, tank.getFluidAmount());
    }
}
