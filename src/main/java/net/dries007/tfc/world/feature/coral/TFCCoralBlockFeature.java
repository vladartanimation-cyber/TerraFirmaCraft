/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature.coral;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.world.feature.TFCEmptyFeatureConfig;
import net.dries007.tfc.world.feature.TFCFeature;
import net.dries007.tfc.world.feature.TFCFeaturePlaceContext;

/** Places one salt-water coral block and lets CoralHelpers add its associated reef details. */
public class TFCCoralBlockFeature extends TFCFeature<TFCEmptyFeatureConfig>
{
    public TFCCoralBlockFeature(TFCEmptyFeatureConfig config)
    {
        super(config);
    }

    @Override
    public boolean place(TFCFeaturePlaceContext<TFCEmptyFeatureConfig> context)
    {
        return Helpers.randomBlock(TFCTags.Blocks.SALT_WATER_CORALS, context.random())
            .map(block -> CoralHelpers.placeCoralBlock(context.level(), context.random(), context.origin(), block.defaultBlockState()))
            .orElse(false);
    }
}
