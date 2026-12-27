/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.model;

import java.util.List;
import java.util.Random;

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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.ClientHelpers;
import net.dries007.tfc.client.overworld.ClientSolarCalculatorBridge;
import net.dries007.tfc.common.blocks.plant.BodyPlantBlock;
import net.dries007.tfc.common.blocks.plant.PlantBlock;
import net.dries007.tfc.common.blocks.plant.TopPlantBlock;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.calendar.ICalendar;
import net.dries007.tfc.util.climate.Climate;
import net.dries007.tfc.util.registry.RegistryPlant;

/**
 * Selects the appropriate plant model for the current season and climate.
 */
public record PlantBlockModel(
    BlockStateModelPart dormant,
    BlockStateModelPart sprouting,
    BlockStateModelPart budding,
    BlockStateModelPart blooming,
    BlockStateModelPart seeding,
    BlockStateModelPart dying
) implements DynamicBlockStateModel
{
    private BlockStateModelPart getModelFromBlockState(@Nullable BlockState state, @Nullable BlockPos pos)
    {
        if (pos == null)
        {
            pos = BlockPos.ZERO;
        }
        if (state == null)
        {
            return getModelFromCalendar();
        }

        final Block block = state.getBlock();
        final RegistryPlant plant;
        switch (block)
        {
            case PlantBlock plantBlock -> plant = plantBlock.getPlant();
            case BodyPlantBlock bodyPlantBlock -> plant = bodyPlantBlock.getPlant();
            case TopPlantBlock topPlantBlock -> plant = topPlantBlock.getPlant();
            default ->
            {
                return getModelFromCalendar();
            }
        }

        float start = plant.getBloomOffset();
        final Random random = new Random();
        final Level level = ClientHelpers.getLevel();
        if (level == null)
        {
            return getModelFromCalendar();
        }

        final BlockPos posXZ = new BlockPos(pos.getX(), 0, pos.getZ());
        final float randomScale;
        random.setSeed(Helpers.hash(836494186029734123L, posXZ));
        if (plant.isWetSeasonBlooming())
        {
            final float rainVariance = Climate.getRainfallVariance(level, pos);
            randomScale = Mth.clampedMap(Math.abs(rainVariance), 0.0f, 0.3f, 0.5f, 0.03f);
            start = start + (rainVariance < 0f ? 1f : 1.5f);
        }
        else
        {
            randomScale = Mth.clampedMap(Climate.getAverageTemperature(level, pos), 16f, 26f, 0.03f, 0.5f);

            if (ClientHelpers.inNorthernHemisphere())
            {
                start = start + 1.5f;
            }
            else
            {
                start = start + 1f;
            }
        }

        start = (start + random.nextFloat(-randomScale, randomScale)) % 1;
        return getModelFromCalendar(start, start + plant.getBloomingEnd(), start + plant.getSeedingEnd(), start + plant.getDyingEnd(),
            start + plant.getDormantEnd(), start + plant.getSproutingEnd(), plant.getStartTime(), plant.getEndTime(), randomScale > 0.25f);
    }

    private BlockStateModelPart getModelFromCalendar()
    {
        return getModelFromCalendar(0.4f, 0.6f, 0.75f, 0.9f, 1.1f, 1.25f, 0, 0, false);
    }

    private BlockStateModelPart getModelFromCalendar(float bloomingStart, float bloomingEnd, float seedingEnd, float dyingEnd, float dormantEnd, float sproutingEnd, int startTime, int endTime, boolean nonDormant)
    {
        final float timeOfYear = Calendars.CLIENT.getCalendarFractionOfYear();
        final float adjustedTimeOfYear = timeOfYear < bloomingStart ? timeOfYear + 1f : timeOfYear;

        if (adjustedTimeOfYear < bloomingEnd)
        {
            if (startTime != endTime)
            {
                return getModelByDayTime(startTime, endTime);
            }
            return blooming;
        }
        else if (adjustedTimeOfYear < seedingEnd)
        {
            return seeding;
        }
        else if (adjustedTimeOfYear < dyingEnd)
        {
            return nonDormant ? budding : dying;
        }
        else if (adjustedTimeOfYear < dormantEnd)
        {
            if (nonDormant)
            {
                return startTime != endTime ? getModelByDayTime(startTime, endTime) : blooming;
            }
            return dormant;
        }
        else if (adjustedTimeOfYear < sproutingEnd)
        {
            return nonDormant ? seeding : sprouting;
        }
        else
        {
            return budding;
        }
    }

    private BlockStateModelPart getModelByDayTime(int startTime, int endTime)
    {
        final Level level = ClientHelpers.getLevel();
        if (level != null)
        {
            final long dayTime = ClientSolarCalculatorBridge.getDayTime(level) % ICalendar.CALENDAR_TICKS_IN_DAY;
            if ((endTime < dayTime && dayTime < startTime) || (startTime < endTime && (dayTime < startTime || endTime < dayTime)))
            {
                return budding;
            }
        }
        return blooming;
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

    public record Unbaked(
        Identifier dormant,
        Identifier sprouting,
        Identifier budding,
        Identifier blooming,
        Identifier seeding,
        Identifier dying
    ) implements CustomUnbakedBlockStateModel
    {
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("dormant").forGetter(Unbaked::dormant),
            Identifier.CODEC.fieldOf("sprouting").forGetter(Unbaked::sprouting),
            Identifier.CODEC.fieldOf("budding").forGetter(Unbaked::budding),
            Identifier.CODEC.fieldOf("blooming").forGetter(Unbaked::blooming),
            Identifier.CODEC.fieldOf("seeding").forGetter(Unbaked::seeding),
            Identifier.CODEC.fieldOf("dying").forGetter(Unbaked::dying)
        ).apply(instance, Unbaked::new));

        @Override
        public void resolveDependencies(Resolver resolver)
        {
            resolver.markDependency(dormant);
            resolver.markDependency(sprouting);
            resolver.markDependency(budding);
            resolver.markDependency(blooming);
            resolver.markDependency(seeding);
            resolver.markDependency(dying);
        }

        @Override
        public BlockStateModel bake(ModelBaker baker)
        {
            return new PlantBlockModel(
                SimpleModelWrapper.bake(baker, dormant, BlockModelRotation.IDENTITY),
                SimpleModelWrapper.bake(baker, sprouting, BlockModelRotation.IDENTITY),
                SimpleModelWrapper.bake(baker, budding, BlockModelRotation.IDENTITY),
                SimpleModelWrapper.bake(baker, blooming, BlockModelRotation.IDENTITY),
                SimpleModelWrapper.bake(baker, seeding, BlockModelRotation.IDENTITY),
                SimpleModelWrapper.bake(baker, dying, BlockModelRotation.IDENTITY)
            );
        }

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec()
        {
            return CODEC;
        }
    }
}
