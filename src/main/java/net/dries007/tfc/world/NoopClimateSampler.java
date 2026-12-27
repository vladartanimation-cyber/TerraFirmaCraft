/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world;

import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/**
 * A climate sampler that returns zero for every climate parameter.
 *
 * The 26.4 API stores compiled density samplers bound to a sampling context rather than
 * the density functions used by the previous Climate.Sampler implementation.
 */
public final class NoopClimateSampler
{
    private static final DensitySampler ZERO = new DensitySampler()
    {
        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ)
        {
            return 0.0F;
        }

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume)
        {
            DensitySampler.sampleVolumeNaive(context, outputBuffer, volume, this);
        }
    };

    private static DensitySampler.Bound zero()
    {
        return ZERO.bind(SamplerContext.EMPTY_UNCACHED);
    }

    public static final Climate.Sampler INSTANCE = new Climate.Sampler(zero(), zero(), zero(), zero(), zero(), zero());
}
