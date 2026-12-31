/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.compat.emi.handlers;

import java.util.ArrayList;
import java.util.List;
import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.fluids.FluidStack;

import net.dries007.tfc.common.blockentities.BarrelBlockEntity;
import net.dries007.tfc.common.container.BarrelContainer;
import net.dries007.tfc.common.fluids.FluidHelpers;
import net.dries007.tfc.compat.emi.recipe.EmiInstantBarrelRecipe;
import net.dries007.tfc.compat.emi.recipe.EmiInstantFluidBarrelRecipe;
import net.dries007.tfc.compat.emi.recipe.EmiSealedBarrelRecipe;
import net.dries007.tfc.network.EmiBarrelTransferPacket;

public class EmiBarrelHandler implements StandardRecipeHandler<BarrelContainer>
{
    @Override
    public boolean supportsRecipe(EmiRecipe recipe)
    {
        return recipe instanceof EmiSealedBarrelRecipe
            || recipe instanceof EmiInstantBarrelRecipe
            || recipe instanceof EmiInstantFluidBarrelRecipe;
    }

    @Override
    public List<Slot> getInputSources(BarrelContainer handler)
    {
        List<Slot> slots = new ArrayList<>();
        int offset = BarrelBlockEntity.SLOTS;
        for (int i = offset; i < 36 + offset; i++)
        {
            slots.add(handler.getSlot(i));
        }
        return slots;
    }

    @Override
    public EmiPlayerInventory getInventory(AbstractContainerScreen<BarrelContainer> screen)
    {
        BarrelContainer barrel = screen.getMenu();
        List<EmiStack> stacks = new ArrayList<>();

        for (Slot slot : getInputSources(barrel))
        {
            ItemStack item = slot.getItem();
            stacks.add(EmiStack.of(item));
            addContainedFluid(stacks, item);
        }

        // Existing barrel inputs and tank contents count toward recipe availability, but the output container slot does not.
        for (int slot : List.of(BarrelBlockEntity.SLOT_FLUID_CONTAINER_IN, BarrelBlockEntity.SLOT_ITEM))
        {
            ItemStack item = barrel.getSlot(slot).getItem();
            stacks.add(EmiStack.of(item));
            addContainedFluid(stacks, item);
        }

        FluidStack fluid = barrel.getBlockEntity().getInventory().getFluidInTank(0);
        if (!fluid.isEmpty())
        {
            stacks.add(EmiStack.of(fluid.getFluid(), fluid.getAmount()));
        }
        return new EmiPlayerInventory(stacks);
    }

    private static void addContainedFluid(List<EmiStack> stacks, ItemStack item)
    {
        FluidStack fluid = FluidHelpers.getContainedFluid(item.copyWithCount(1));
        if (!fluid.isEmpty())
        {
            stacks.add(EmiStack.of(fluid.getFluid(), fluid.getAmount()));
        }
    }

    @Override
    public List<Slot> getCraftingSlots(BarrelContainer handler)
    {
        return List.of(
            handler.getSlot(BarrelBlockEntity.SLOT_ITEM),
            handler.getSlot(BarrelBlockEntity.SLOT_FLUID_CONTAINER_IN)
        );
    }

    @Override
    public boolean craft(EmiRecipe recipe, EmiCraftContext<BarrelContainer> context)
    {
        if (!supportsRecipe(recipe) || recipe.getId() == null)
        {
            return false;
        }
        ClientPacketDistributor.sendToServer(new EmiBarrelTransferPacket(recipe.getId()));
        return true;
    }
}
