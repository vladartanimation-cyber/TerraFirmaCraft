/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature;

import net.dries007.tfc.world.feature.TFCFeature;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.Feature;



public class IceAndSnowFeature extends TFCFeature<TFCEmptyFeatureConfig>
{
    public IceAndSnowFeature(TFCEmptyFeatureConfig config)
    {
        super(config);
    }

    @Override
    public boolean place(TFCFeaturePlaceContext<TFCEmptyFeatureConfig> context)
    {
        // todo: do something properly here
        return true;
    }
}
