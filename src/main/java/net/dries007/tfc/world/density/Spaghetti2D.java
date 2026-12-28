/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.world.density;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import net.minecraft.core.Holder;

public record Spaghetti2D(
    DensityFunction rarityModulator,
    DensityFunction thicknessModulator,
    DensityFunction elevationModulator,
    Holder<NormalNoise> noise
) implements DensityFunction
{
    public static final MapCodec<Spaghetti2D> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        DensityFunction.CODEC.fieldOf("rarity").forGetter(c -> c.rarityModulator),
        DensityFunction.CODEC.fieldOf("thickness").forGetter(c -> c.thicknessModulator),
        DensityFunction.CODEC.fieldOf("elevation").forGetter(c -> c.elevationModulator),
        NormalNoise.CODEC.fieldOf("noise").forGetter(c -> c.noise)
    ).apply(instance, Spaghetti2D::new));

    @Override
    public DensitySampler compileSampler(DensityFunction.CompileContext context)
    {
        return new Sampler(
            rarityModulator.compileSampler(context),
            thicknessModulator.compileSampler(context),
            elevationModulator.compileSampler(context),
            context.createNoiseSampler(noise)
        );
    }

    @Override
    public MapCodec<Spaghetti2D> codec()
    {
        return CODEC;
    }

    @Override
    public Interval range()
    {
        return Interval.of(-1.0F, 1.0F);
    }

    @Override
    public int domainAxes()
    {
        return DensityFunction.ALL_AXES;
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule)
    {
        final DensityFunction rarity = rule.rewrite(rarityModulator);
        final DensityFunction thickness = rule.rewrite(thicknessModulator);
        final DensityFunction elevation = rule.rewrite(elevationModulator);
        return rarity == rarityModulator && thickness == thicknessModulator && elevation == elevationModulator
            ? this
            : new Spaghetti2D(rarity, thickness, elevation, noise);
    }

    public record Sampler(DensitySampler rarity, DensitySampler thickness, DensitySampler elevation, Noise noise) implements DensitySampler
    {
        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ)
        {
            final double rarityScale = getRarity(rarity.sampleValue(context, blockX, blockY, blockZ));
            final double rarityNoise = noise.get(blockX / rarityScale, blockY / rarityScale, blockZ / rarityScale);
            final double thicknessValue = thickness.sampleValue(context, blockX, blockY, blockZ);
            final double elevationValue = elevation.sampleValue(context, blockX, blockY, blockZ);
            final double left = Math.abs(elevationValue - blockY / 8.0) - thicknessValue;
            final double right = Math.abs(rarityScale * rarityNoise) - 0.083D * thicknessValue;
            return (float) Math.clamp(Math.max(left * left * left, right), -1.0, 1.0);
        }

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume)
        {
            DensitySampler.sampleVolumeNaive(context, outputBuffer, volume, this);
        }

        private static double getRarity(double value)
        {
            if (value < -0.75)
            {
                return 0.5;
            }
            else if (value < -0.5)
            {
                return 0.75;
            }
            else if (value < 0.5)
            {
                return 1;
            }
            else
            {
                return value < 0.75 ? 2 : 3;
            }
        }
    }
}
