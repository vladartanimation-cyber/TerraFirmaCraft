/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/** Empty data payload for TFC features which require no configuration values. */
public record TFCEmptyFeatureConfig()
{
    public static final Codec<TFCEmptyFeatureConfig> CODEC = MapCodec.unit(new TFCEmptyFeatureConfig()).codec();
}
