/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.recipes.outputs;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.component.food.FoodCapability;
import net.minecraft.util.Prediction;
import net.dries007.tfc.common.recipes.RecipeHelpers;

/**
 * Must be used on the remainder as that is where the crafting player is set nowadays...
 * This is still very brittle.
 * @param stack the extra product.
 */
public record ExtraProductModifier(ItemStack stack) implements ItemStackModifier
{
    public static final MapCodec<ExtraProductModifier> CODEC = ItemStack.CODEC.fieldOf("stack").xmap(ExtraProductModifier::of, ExtraProductModifier::stack);
    public static final StreamCodec<RegistryFriendlyByteBuf, ExtraProductModifier> STREAM_CODEC = ItemStack.STREAM_CODEC.map(ExtraProductModifier::of, ExtraProductModifier::stack);

    public static ExtraProductModifier of(ItemStack stack)
    {
        return new ExtraProductModifier(FoodCapability.setTransientNonDecaying(stack));
    }

    @Override
    public ItemStack apply(ItemStack stack, ItemStack input, Context context)
    {
        final @Nullable Player player = RecipeHelpers.getCraftingPlayer();
        if (player != null && context == Context.DEFAULT)
        {
            final ItemStack extra = stack().copy();
            if (!player.getInventory().add(extra) && !extra.isEmpty())
            {
                player.drop(extra, false, Prediction.PREDICTED);
            }
        }
        return stack;
    }

    @Override
    public ItemStackModifierType<?> type()
    {
        return ItemStackModifiers.EXTRA_PRODUCT.get();
    }
}
