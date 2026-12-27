/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature.plant;

import net.dries007.tfc.world.feature.TFCBlockStateConfig;

import net.dries007.tfc.world.feature.TFCFeaturePlaceContext;

import net.dries007.tfc.world.feature.TFCFeature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;



import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.plant.fruit.Lifecycle;
import net.dries007.tfc.util.Helpers;

import static net.dries007.tfc.common.blocks.plant.fruit.SeasonalPlantBlock.*;

public class BananaFeature extends TFCFeature<TFCBlockStateConfig>
{
    public BananaFeature(TFCBlockStateConfig config)
    {
        super(config);
    }

    @Override
    public boolean place(TFCFeaturePlaceContext<TFCBlockStateConfig> context)
    {
        final WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        final var random = context.random();
        final TFCBlockStateConfig config = context.config();

        BlockState banana = config.state();

        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        mutablePos.set(pos);
        if (Helpers.isBlock(level.getBlockState(mutablePos.below()), TFCTags.Blocks.BUSH_PLANTABLE_ON))
        {
            for (int stage = 0; stage <= 2; stage++)
            {
                final int height = Mth.nextInt(random, 2, 3);
                for (int k = 1; k < height; k++)
                {
                    setBlock(level, mutablePos, banana.setValue(STAGE, stage).setValue(LIFECYCLE, Lifecycle.HEALTHY));
                    mutablePos.move(Direction.UP);
                    if (stage == 2) return true;
                }
            }
        }
        return false;
    }
}
