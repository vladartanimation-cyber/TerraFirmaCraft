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

public record Spaghetti3D(
    DensityFunction rarityModulator,
    DensityFunction thicknessModulator,
    Holder<NormalNoise> noise1,
    Holder<NormalNoise> noise2
) implements DensityFunction
{
    public static final MapCodec<Spaghetti3D> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        DensityFunction.CODEC.fieldOf("rarity").forGetter(c -> c.rarityModulator),
        DensityFunction.CODEC.fieldOf("thickness").forGetter(c -> c.thicknessModulator),
        NormalNoise.CODEC.fieldOf("noise1").forGetter(c -> c.noise1),
        NormalNoise.CODEC.fieldOf("noise2").forGetter(c -> c.noise2)
    ).apply(instance, Spaghetti3D::new));

    @Override
    public DensitySampler compileSampler(DensityFunction.CompileContext context)
    {
        return new Sampler(
            rarityModulator.compileSampler(context),
            thicknessModulator.compileSampler(context),
            context.createNoiseSampler(noise1),
            context.createNoiseSampler(noise2)
        );
    }

    @Override
    public MapCodec<Spaghetti3D> codec()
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
        return rarity == rarityModulator && thickness == thicknessModulator
            ? this
            : new Spaghetti3D(rarity, thickness, noise1, noise2);
    }

    public record Sampler(DensitySampler rarity, DensitySampler thickness, Noise noise1, Noise noise2) implements DensitySampler
    {
        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ)
        {
            final double rarityScale = getRarity(rarity.sampleValue(context, blockX, blockY, blockZ));
            final double thicknessValue = thickness.sampleValue(context, blockX, blockY, blockZ);
            final double value1 = noise1.get(blockX / rarityScale, blockY / rarityScale, blockZ / rarityScale);
            final double value2 = noise2.get(blockX / rarityScale, blockY / rarityScale, blockZ / rarityScale);
            return (float) Math.clamp(Math.max(Math.abs(rarityScale * value1), Math.abs(rarityScale * value2)) - thicknessValue, -1.0, 1.0);
        }

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume)
        {
            DensitySampler.sampleVolumeNaive(context, outputBuffer, volume, this);
        }

        private static double getRarity(double value)
        {
            if (value < -0.5)
            {
                return 0.75;
            }
            else if (value < 0)
            {
                return 1;
            }
            else
            {
                return value < 0.5 ? 1.5 : 2;
            }
        }
    }
}
