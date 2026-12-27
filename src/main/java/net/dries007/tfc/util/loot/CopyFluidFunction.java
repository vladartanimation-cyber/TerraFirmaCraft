/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util.loot;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.ValidationContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.util.Helpers;

public class CopyFluidFunction extends LootItemConditionalFunction
{
    public static final MapCodec<CopyFluidFunction> CODEC = RecordCodecBuilder.mapCodec(i -> commonFields(i).apply(i, CopyFluidFunction::new));

    /**
     * Copies the fluid contained in {@code entity} into the {@code stack}. This does not mutate the block entity's content.
     * @return The {@code stack} but with the fluid contained within the block entity
     */
    public static ItemStack copyToItem(ItemStack stack, @Nullable BlockEntity entity)
    {
        if (entity != null && !stack.isEmpty())
        {
            final ResourceHandler<FluidResource> itemHandler = ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);
            final ResourceHandler<FluidResource> blockHandler = Helpers.getCapability(Capabilities.Fluid.BLOCK, entity);
            if (itemHandler != null && blockHandler != null)
            {
                for (int tank = 0; tank < blockHandler.size(); tank++)
                {
                    final FluidResource resource = blockHandler.getResource(tank);
                    final int amount = blockHandler.getAmountAsInt(tank);
                    if (!resource.isEmpty() && amount > 0)
                    {
                        try (Transaction transaction = Transaction.openRoot())
                        {
                            if (itemHandler.insert(resource, amount, transaction) > 0)
                            {
                                transaction.commit();
                            }
                        }
                        break;
                    }
                }
            }
        }
        return stack;
    }

    /**
     * Copies the fluid contained in {@code stack} into the {@code entity}. This does not modify the stack, only the block entity.
     */
    public static void copyFromItem(ItemStack stack, @Nullable BlockEntity entity)
    {
        if (entity != null && !stack.isEmpty())
        {
            final ResourceHandler<FluidResource> itemHandler = ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);
            final ResourceHandler<FluidResource> blockHandler = Helpers.getCapability(Capabilities.Fluid.BLOCK, entity);
            if (itemHandler != null && blockHandler != null)
            {
                for (int tank = 0; tank < itemHandler.size(); tank++)
                {
                    final FluidResource resource = itemHandler.getResource(tank);
                    final int amount = itemHandler.getAmountAsInt(tank);
                    if (!resource.isEmpty() && amount > 0)
                    {
                        try (Transaction transaction = Transaction.openRoot())
                        {
                            if (blockHandler.insert(resource, amount, transaction) > 0)
                            {
                                transaction.commit();
                            }
                        }
                        break;
                    }
                }
            }
        }
    }

    public CopyFluidFunction(Optional<Holder<LootItemCondition>> condition)
    {
        super(conditions);
    }

    @Override
    public MapCodec<CopyFluidFunction> codec()
    {
        return CODEC;
    }

    @Override
    protected void validateCustom(ValidationContext context) {}

    @Override
    protected ItemStack run(ItemStack stack, LootContext context)
    {
        if (context.getOptional(LootContextParams.BLOCK_ENTITY) instanceof BlockEntity entity)
        {
            return copyToItem(stack, entity);
        }
        return stack;
    }
}
