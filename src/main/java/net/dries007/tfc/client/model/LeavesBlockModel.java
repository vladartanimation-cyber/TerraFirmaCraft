/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.ClientHelpers;
import net.dries007.tfc.client.ClimateRenderCache;
import net.dries007.tfc.client.overworld.SolarCalculator;
import net.dries007.tfc.common.blocks.wood.TFCLeavesBlock;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.climate.Climate;

import static net.dries007.tfc.world.TFCChunkGenerator.*;

/**
 * Selects the correct foliage model for the current season and local climate.
 */
public record LeavesBlockModel(
    BlockStateModelPart denseLeaves,
    BlockStateModelPart sparseLeaves,
    BlockStateModelPart bare,
    BlockStateModelPart blooming
) implements DynamicBlockStateModel
{
    private BlockStateModelPart getModelFromBlockState(@Nullable BlockState state, @Nullable BlockPos pos)
    {
        if (!ClientHelpers.useFancyGraphics())
        {
            return denseLeaves;
        }
        if (pos == null)
        {
            pos = BlockPos.ZERO;
        }
        if (state == null || !(state.getBlock() instanceof TFCLeavesBlock leaves))
        {
            return denseLeaves;
        }

        final float flowerOffset = leaves.getFlowerOffset();
        final boolean isConifer = leaves.isConifer();
        final Level level = ClientHelpers.getLevel();
        if (level == null)
        {
            return denseLeaves;
        }

        // Calculate seasonal transitions from average temperature and rainfall variance.
        final BlockPos seaLevelPos = new BlockPos(pos.getX(), SEA_LEVEL_Y, pos.getZ());
        float temp = Climate.getAverageTemperature(level, seaLevelPos);
        float rainVar = Climate.getRainfallVariance(level, pos);
        if ((temp > 11.7 && temp < 12.8) || (rainVar > 0.38 && rainVar < 0.42))
        {
            final int positionClimateHash = (Helpers.hash(912381187503828153L, pos) & 127);
            temp += (float) (positionClimateHash - 63) / 4_000f;
            rainVar += (float) (positionClimateHash - 63) / 60_000f;
        }
        final float rainVarAbs = Math.abs(rainVar);

        float timeOfYear = Calendars.CLIENT.getCalendarFractionOfYear();

        final float x;
        final boolean inEvergreenClimate;
        final boolean inNorthernHemisphere = SolarCalculator.getInNorthernHemisphere(pos.getZ(), ClimateRenderCache.INSTANCE.getHemisphereScale());
        float seasonOffset = 0;
        if (temp <= 12f)
        {
            // Colder climates have shorter summers.
            x = 1.25f * Math.max(temp, -20f) + 7.6f;
            inEvergreenClimate = false;
            if (!inNorthernHemisphere)
            {
                seasonOffset = 0.5f;
            }
        }
        else
        {
            final float avgRain = Climate.getAverageRainfall(level, seaLevelPos);
            final float minRain = avgRain * (1 - rainVarAbs);
            if (rainVarAbs > 0.4 && temp > 12.5f && minRain <= 120)
            {
                if (rainVar < 0)
                {
                    seasonOffset = 0.5f;
                }
                x = -.2604f * (0.4f - rainVarAbs) * (120f - minRain) + 18.75f + 5.3f;
                inEvergreenClimate = false;
            }
            else
            {
                if (!inNorthernHemisphere)
                {
                    seasonOffset = 0.5f;
                }
                x = 24.05f;
                inEvergreenClimate = true;
            }
        }

        final float cubedTerm = x * x * x / 4096;
        final float squaredTerm = x * x / 256;

        final int positionDeltaHash = (Helpers.hash(836494187578334123L, pos) & 127);
        timeOfYear = (1 + timeOfYear + seasonOffset + ((positionDeltaHash - 63) / 4096f)) % 1;

        final float autumnEnd = (cubedTerm - squaredTerm + 10.5f) / 12f;
        final float springStart = 1f - autumnEnd;
        final float warmSeasonLength = autumnEnd - springStart;
        final float bloomStart = springStart + flowerOffset * warmSeasonLength;

        if (timeOfYear > bloomStart)
        {
            final float bloomEnd = bloomStart + Math.min(0.167f * warmSeasonLength, 0.125f);
            if (timeOfYear < bloomEnd)
            {
                return blooming;
            }
        }

        if (inEvergreenClimate || isConifer)
        {
            return denseLeaves;
        }

        if (timeOfYear > autumnEnd)
        {
            return bare;
        }
        final float autumnStart = (cubedTerm - squaredTerm + 8.5f) / 12f;
        final float autumnMid = 0.5f * (autumnEnd + autumnStart);
        if (timeOfYear > autumnMid)
        {
            return sparseLeaves;
        }
        final float springMid = 1f - autumnMid;
        if (timeOfYear > springMid)
        {
            return denseLeaves;
        }
        if (timeOfYear > springStart)
        {
            return sparseLeaves;
        }
        return bare;
    }

    @Override
    public Material.Baked particleMaterial()
    {
        return blooming.particleMaterial();
    }

    @Override
    public int materialFlags()
    {
        return blooming.materialFlags();
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random)
    {
        return getModelFromBlockState(state, pos);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts)
    {
        parts.add(getModelFromBlockState(state, pos));
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return getModelFromBlockState(state, pos).particleMaterial();
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return getModelFromBlockState(state, pos).materialFlags();
    }

    public record Unbaked(Identifier denseLeaves, Identifier sparseLeaves, Identifier bare, Identifier blooming) implements CustomUnbakedBlockStateModel
    {
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("dense_leaves").forGetter(Unbaked::denseLeaves),
            Identifier.CODEC.fieldOf("sparse_leaves").forGetter(Unbaked::sparseLeaves),
            Identifier.CODEC.fieldOf("bare").forGetter(Unbaked::bare),
            Identifier.CODEC.fieldOf("blooming").forGetter(Unbaked::blooming)
        ).apply(instance, Unbaked::new));

        @Override
        public void resolveDependencies(Resolver resolver)
        {
            resolver.markDependency(denseLeaves);
            resolver.markDependency(sparseLeaves);
            resolver.markDependency(bare);
            resolver.markDependency(blooming);
        }

        @Override
        public BlockStateModel bake(ModelBaker baker)
        {
            return new LeavesBlockModel(
                SimpleModelWrapper.bake(baker, denseLeaves, BlockModelRotation.IDENTITY),
                SimpleModelWrapper.bake(baker, sparseLeaves, BlockModelRotation.IDENTITY),
                SimpleModelWrapper.bake(baker, bare, BlockModelRotation.IDENTITY),
                SimpleModelWrapper.bake(baker, blooming, BlockModelRotation.IDENTITY)
            );
        }

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec()
        {
            return CODEC;
        }
    }
}
