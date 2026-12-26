/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** TFC's dynamic-density variant of the legacy random-patch feature payload. */
public record TFCRandomPatchConfig(int tries, int xzSpread, int ySpread, Holder<PlacedFeature> feature)
{
    public static final Codec<TFCRandomPatchConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(1, 4096).fieldOf("tries").forGetter(TFCRandomPatchConfig::tries),
        Codec.intRange(0, 256).fieldOf("xz_spread").forGetter(TFCRandomPatchConfig::xzSpread),
        Codec.intRange(0, 256).fieldOf("y_spread").forGetter(TFCRandomPatchConfig::ySpread),
        PlacedFeature.CODEC.fieldOf("feature").forGetter(TFCRandomPatchConfig::feature)
    ).apply(instance, TFCRandomPatchConfig::new));
}
