/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.feature;

import java.util.Objects;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Stores a feature's configuration on the feature instance, as required by the 26.4 Feature API,
 * while keeping the former context-based TFC placement implementation isolated behind an adapter.
 */
public abstract class TFCFeature<C> implements Feature
{
    private final C config;
    private MapCodec<? extends Feature> featureCodec;

    protected TFCFeature(C config)
    {
        this.config = Objects.requireNonNull(config);
    }

    public final C config()
    {
        return config;
    }

    /**
     * The feature registry codec is installed by TFCFeatures when its feature type is registered.
     */
    public final void setFeatureCodec(MapCodec<? extends Feature> codec)
    {
        if (featureCodec != null && featureCodec != codec)
        {
            throw new IllegalStateException("Feature codec was already assigned");
        }
        featureCodec = Objects.requireNonNull(codec);
    }

    @Override
    public final MapCodec<? extends Feature> codec()
    {
        return Objects.requireNonNull(featureCodec, "TFC feature codec has not been assigned");
    }

    @Override
    public final boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin)
    {
        return place(new TFCFeaturePlaceContext<>(level, chunkGenerator, random, origin, config));
    }

    public abstract boolean place(TFCFeaturePlaceContext<C> context);
}
