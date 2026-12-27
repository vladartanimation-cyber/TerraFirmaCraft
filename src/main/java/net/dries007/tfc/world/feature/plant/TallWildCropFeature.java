/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature.plant;

import net.dries007.tfc.world.feature.TFCFeaturePlaceContext;

import net.dries007.tfc.world.feature.TFCFeature;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.Feature;


import net.dries007.tfc.common.blocks.crop.WildDoubleCropBlock;
import net.dries007.tfc.world.feature.BlockConfig;

public class TallWildCropFeature extends TFCFeature<BlockConfig<WildDoubleCropBlock>>
{
    public static final Codec<BlockConfig<WildDoubleCropBlock>> CODEC = BlockConfig.codec(b -> b instanceof WildDoubleCropBlock t ? t : null, "Must be a " + WildDoubleCropBlock.class.getSimpleName());

    public TallWildCropFeature(BlockConfig<WildDoubleCropBlock> config)
    {
        super(config);
    }

    @Override
    public boolean place(TFCFeaturePlaceContext<BlockConfig<WildDoubleCropBlock>> context)
    {
        context.config().block().placeTwoHalves(context.level(), context.origin(), 2);
        return true;
    }
}
