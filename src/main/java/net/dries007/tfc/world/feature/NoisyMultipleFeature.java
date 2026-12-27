/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature;

import net.minecraft.world.level.levelgen.feature.SimpleRandomSelectorFeature;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;


import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import net.dries007.tfc.world.chunkdata.ChunkData;

public class NoisyMultipleFeature extends TFCFeature<SimpleRandomSelectorFeature>
{
    public NoisyMultipleFeature(SimpleRandomSelectorFeature config)
    {
        super(config);
    }

    @Override
    public boolean place(TFCFeaturePlaceContext<SimpleRandomSelectorFeature> context)
    {
        final BlockPos pos = context.origin();
        final ChunkData data = ChunkData.get(context.level(), pos);
        // todo 1.21: rip this out maybe
        final int rotation = (int) Math.ceil(data.getAverageSeaLevelTemp(pos) * 10 * context.config().features()().size());

        List<Holder<PlacedFeature>> features = context.config().features()().stream().collect(Collectors.toList());
        Collections.rotate(features, rotation);

        int placed = 0;
        for (Holder<PlacedFeature> feature : features)
        {
            if (new FeaturePlacer(context.level(), context.chunkGenerator()).placeWithBiomeCheck(feature.value(), context.random(), pos))
            {
                placed++;
                if (placed > 1)
                {
                    return true;
                }
            }
        }
        return placed > 0;
    }
}
