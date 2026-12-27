/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;

import net.dries007.tfc.world.Codecs;

/** TFC's replacement for the removed vanilla BlockStateConfiguration payload. */
public record TFCBlockStateConfig(BlockState state)
{
    public static final Codec<TFCBlockStateConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codecs.BLOCK_STATE.fieldOf("state").forGetter(TFCBlockStateConfig::state)
    ).apply(instance, TFCBlockStateConfig::new));
}
