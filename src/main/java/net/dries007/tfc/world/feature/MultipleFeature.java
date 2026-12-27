/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature;

import net.minecraft.world.level.levelgen.feature.SimpleRandomSelectorFeature;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;


import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class MultipleFeature extends TFCFeature<SimpleRandomSelectorFeature>
{
    public MultipleFeature(SimpleRandomSelectorFeature config)
    {
        super(config);
    }

    @Override
    public boolean place(TFCFeaturePlaceContext<SimpleRandomSelectorFeature> context)
    {
        boolean result = false;
        for (Holder<PlacedFeature> feature : context.config().features())
        {
            result |= new FeaturePlacer(context.level(), context.chunkGenerator()).placeWithBiomeCheck(feature.value(), context.random(), context.origin());
        }
        return result;
    }
}
