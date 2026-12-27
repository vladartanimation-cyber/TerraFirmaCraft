/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util.loot;

import java.util.function.BiFunction;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;

public abstract class MinMaxProvider implements ContextFloatProvider
{
    public static <T extends MinMaxProvider> MapCodec<T> codec(BiFunction<ContextFloatProvider, ContextFloatProvider, T> factory)
    {
        return RecordCodecBuilder.<T>mapCodec(i -> i.group(
            ContextFloatProviders.DIRECT_CODEC.fieldOf("min").forGetter(c -> c.min),
            ContextFloatProviders.DIRECT_CODEC.fieldOf("max").forGetter(c -> c.max)
        ).apply(i, factory));
    }

    protected final ContextFloatProvider min, max;

    protected MinMaxProvider(ContextFloatProvider min, ContextFloatProvider max)
    {
        this.min = min;
        this.max = max;
    }
}
