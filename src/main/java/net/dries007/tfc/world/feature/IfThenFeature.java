/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;

import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class IfThenFeature extends TFCFeature<IfThenConfig>
{
    private static boolean place(TFCFeaturePlaceContext<IfThenConfig> context, Holder<PlacedFeature> feature)
    {
        return new FeaturePlacer(context.level(), context.chunkGenerator()).placeWithBiomeCheck(feature.value(), context.random(), context.origin());
    }

    public IfThenFeature(IfThenConfig config)
    {
        super(config);
    }

    @Override
    public boolean place(TFCFeaturePlaceContext<IfThenConfig> context)
    {
        return place(context, context.config().ifFeature()) && place(context, context.config().thenFeature());
    }
}
