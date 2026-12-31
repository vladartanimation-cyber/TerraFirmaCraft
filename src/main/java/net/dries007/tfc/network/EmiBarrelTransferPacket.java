/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.blockentities.BarrelBlockEntity;
import net.dries007.tfc.common.capabilities.TFCFluidHandler;
import net.dries007.tfc.common.capabilities.TFCFluidHandler.FluidAction;
import net.dries007.tfc.common.capabilities.TFCFluidHandlerItem;
import net.dries007.tfc.common.container.BarrelContainer;
import net.dries007.tfc.common.fluids.FluidHelpers;
import net.dries007.tfc.common.recipes.BarrelRecipe;
import net.dries007.tfc.common.recipes.InstantFluidBarrelRecipe;
import net.dries007.tfc.common.recipes.RecipeHelpers;
import net.dries007.tfc.common.recipes.SealedBarrelRecipe;
import net.dries007.tfc.common.recipes.TFCRecipeTypes;

public record EmiBarrelTransferPacket(Identifier recipeId) implements CustomPacketPayload
{
    public static final Type<EmiBarrelTransferPacket> TYPE = PacketHandler.type("emi_barrel_transfer");
    public static final StreamCodec<RegistryFriendlyByteBuf, EmiBarrelTransferPacket> CODEC = StreamCodec.composite(
        Identifier.STREAM_CODEC, c -> c.recipeId,
        EmiBarrelTransferPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    void handle(@Nullable ServerPlayer player)
    {
        if (player == null || !(player.level() instanceof ServerLevel level)
            || !(player.containerMenu instanceof BarrelContainer container)
            || !container.stillValid(player))
        {
            return;
        }

        final BarrelBlockEntity barrel = container.getBlockEntity();
        if (!barrel.canModify())
        {
            return;
        }

        final @Nullable BarrelRecipe recipe = findRecipe(level, recipeId);
        if (recipe == null)
        {
            return;
        }

        if (recipe instanceof InstantFluidBarrelRecipe fluidRecipe)
        {
            fillInstantFluidInput(player, barrel, fluidRecipe);
        }
        else
        {
            fillItemAndFluidInputs(player, barrel, recipe);
        }
    }

    private static @Nullable BarrelRecipe findRecipe(ServerLevel level, Identifier id)
    {
        for (RecipeHolder<SealedBarrelRecipe> holder : RecipeHelpers.getRecipes(level, TFCRecipeTypes.BARREL_SEALED))
        {
            if (holder.id().identifier().equals(id))
            {
                return holder.value();
            }
        }
        for (RecipeHolder<net.dries007.tfc.common.recipes.InstantBarrelRecipe> holder : RecipeHelpers.getRecipes(level, TFCRecipeTypes.BARREL_INSTANT))
        {
            if (holder.id().identifier().equals(id))
            {
                return holder.value();
            }
        }
        for (RecipeHolder<InstantFluidBarrelRecipe> holder : RecipeHelpers.getRecipes(level, TFCRecipeTypes.BARREL_INSTANT_FLUID))
        {
            if (holder.id().identifier().equals(id))
            {
                return holder.value();
            }
        }
        return null;
    }

    private static void fillItemAndFluidInputs(ServerPlayer player, BarrelBlockEntity barrel, BarrelRecipe recipe)
    {
        final BarrelBlockEntity.BarrelInventory inventory = barrel.getInventory();
        final ItemStack existingItem = inventory.getStackInSlot(BarrelBlockEntity.SLOT_ITEM);
        final var itemIngredient = recipe.getInputItem();
        if (!itemIngredient.ingredient().isEmpty() && !existingItem.isEmpty() && !itemIngredient.ingredient().test(existingItem))
        {
            return;
        }

        final int missingItems = itemIngredient.ingredient().isEmpty()
            ? 0
            : Math.max(0, itemIngredient.count() - existingItem.getCount());
        int itemSourceSlot = -1;
        if (missingItems > 0)
        {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++)
            {
                final ItemStack stack = player.getInventory().getItem(i);
                if (!stack.isEmpty() && stack.getCount() >= missingItems && itemIngredient.ingredient().test(stack))
                {
                    final ItemStack probe = stack.copyWithCount(missingItems);
                    if (inventory.insertItem(BarrelBlockEntity.SLOT_ITEM, probe, true).isEmpty())
                    {
                        itemSourceSlot = i;
                        break;
                    }
                }
            }
            if (itemSourceSlot < 0)
            {
                return;
            }
        }

        final FluidStack existingFluid = inventory.getFluidInTank(0);
        final var fluidIngredient = recipe.getInputFluid();
        if (!existingFluid.isEmpty() && !fluidIngredient.ingredient().test(existingFluid))
        {
            return;
        }

        final int missingFluid = Math.max(0, fluidIngredient.amount() - existingFluid.getAmount());
        int fluidSourceSlot = -1;
        if (missingFluid > 0)
        {
            if (inventory.getTankCapacity(0) - existingFluid.getAmount() < missingFluid)
            {
                return;
            }
            for (int i = 0; i < player.getInventory().getContainerSize(); i++)
            {
                if (i == itemSourceSlot)
                {
                    continue;
                }
                final ItemStack stack = player.getInventory().getItem(i);
                if (stack.isEmpty())
                {
                    continue;
                }
                final FluidStack contained = FluidHelpers.getContainedFluid(stack.copyWithCount(1));
                if (!contained.isEmpty() && contained.getAmount() >= missingFluid && fluidIngredient.ingredient().test(contained))
                {
                    final @Nullable TFCFluidHandlerItem handler = FluidHelpers.getItemFluidHandler(stack.copyWithCount(1));
                    if (handler == null)
                    {
                        continue;
                    }
                    final FluidStack requested = contained.copy();
                    requested.setAmount(missingFluid);
                    final FluidStack drained = handler.drain(requested, FluidAction.SIMULATE);
                    if (drained.getAmount() == missingFluid && inventory.getFluidHandler().fill(drained, FluidAction.SIMULATE) == missingFluid)
                    {
                        fluidSourceSlot = i;
                        break;
                    }
                }
            }
            if (fluidSourceSlot < 0)
            {
                return;
            }
        }

        // All required inputs have been found and simulated before changing either inventory.
        if (missingItems > 0)
        {
            final ItemStack source = player.getInventory().getItem(itemSourceSlot);
            final ItemStack inserted = source.copyWithCount(missingItems);
            if (!inventory.insertItem(BarrelBlockEntity.SLOT_ITEM, inserted, false).isEmpty())
            {
                return;
            }
            source.shrink(missingItems);
            player.getInventory().setItem(itemSourceSlot, source);
        }

        if (missingFluid > 0)
        {
            final ItemStack source = player.getInventory().getItem(fluidSourceSlot);
            final @Nullable TFCFluidHandlerItem handler = FluidHelpers.getItemFluidHandler(source.copyWithCount(1));
            if (handler == null)
            {
                return;
            }
            final FluidStack contained = FluidHelpers.getContainedFluid(source.copyWithCount(1));
            final FluidStack requested = contained.copy();
            requested.setAmount(missingFluid);
            final FluidStack drained = handler.drain(requested, FluidAction.EXECUTE);
            if (drained.getAmount() != missingFluid)
            {
                return;
            }
            final int filled = inventory.getFluidHandler().fill(drained, FluidAction.EXECUTE);
            if (filled > 0)
            {
                FluidHelpers.playTransferSound(player.level(), barrel.getBlockPos(), drained, FluidHelpers.Transfer.DRAIN);
            }
            if (filled < drained.getAmount())
            {
                final FluidStack excess = drained.copy();
                excess.setAmount(drained.getAmount() - filled);
                handler.fill(excess, FluidAction.EXECUTE);
            }
            final int sourceSlot = fluidSourceSlot;
            FluidHelpers.updateContainerItem(source, handler, (newOriginalStack, newContainerStack) -> {
                player.getInventory().setItem(sourceSlot, newOriginalStack);
                if (!newContainerStack.isEmpty())
                {
                    player.getInventory().placeItemBackInInventory(newContainerStack, Prediction.SERVER_ONLY);
                }
            });
        }
        barrel.markForSync();
    }

    private static void fillInstantFluidInput(ServerPlayer player, BarrelBlockEntity barrel, InstantFluidBarrelRecipe recipe)
    {
        final BarrelBlockEntity.BarrelInventory inventory = barrel.getInventory();
        final FluidStack existingFluid = inventory.getFluidInTank(0);
        if (!recipe.getInputFluid().test(existingFluid)
            || !inventory.getStackInSlot(BarrelBlockEntity.SLOT_FLUID_CONTAINER_IN).isEmpty())
        {
            return;
        }

        for (int i = 0; i < player.getInventory().getContainerSize(); i++)
        {
            final ItemStack source = player.getInventory().getItem(i);
            if (source.isEmpty())
            {
                continue;
            }
            final FluidStack contained = FluidHelpers.getContainedFluid(source.copyWithCount(1));
            if (!recipe.getAddedFluid().test(contained))
            {
                continue;
            }

            final ItemStack oneContainer = source.copyWithCount(1);
            if (!inventory.insertItem(BarrelBlockEntity.SLOT_FLUID_CONTAINER_IN, oneContainer, true).isEmpty())
            {
                continue;
            }
            if (!inventory.insertItem(BarrelBlockEntity.SLOT_FLUID_CONTAINER_IN, oneContainer, false).isEmpty())
            {
                return;
            }
            source.shrink(1);
            player.getInventory().setItem(i, source);
            barrel.markForSync();
            return;
        }
    }
}
