/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.recipes;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class RecipeSerializerImpl
{
    private RecipeSerializerImpl() {}

    public static <R extends Recipe<?>> RecipeSerializer<R> create(R singleInstance)
    {
        return new RecipeSerializer<>(MapCodec.unit(singleInstance), StreamCodec.unit(singleInstance));
    }

    public static <R extends Recipe<?>> RecipeSerializer<R> create(MapCodec<R> codec, StreamCodec<RegistryFriendlyByteBuf, R> streamCodec)
    {
        return new RecipeSerializer<>(codec, streamCodec);
    }
}
