/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.overworld;

import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.CustomWeatherEffectRenderer;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.ClientHelpers;
import net.dries007.tfc.client.ClimateRenderCache;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.IBlockRain;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.devices.CharcoalForgeBlock;
import net.dries007.tfc.common.blocks.devices.FirepitBlock;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.climate.Climate;
import net.dries007.tfc.util.climate.ClimateModel;
import net.dries007.tfc.util.tracker.WeatherHelpers;

/**
 * Adapter for TFC overworld precipitation on Minecraft 26.4's render-state pipeline.
 *
 * The native weather renderer owns extraction-independent GPU preparation and
 * rendering. Its extraction state already receives TFC's climate-aware biome
 * precipitation queries. TFC-specific local precipitation, particles and rain
 * audio remain handled here.
 */
public final class TFCWeatherEffectRenderer implements CustomWeatherEffectRenderer
{
    public static final TFCWeatherEffectRenderer INSTANCE = new TFCWeatherEffectRenderer();

    private int rainSoundTime;

    private TFCWeatherEffectRenderer()
    {
    }

    @Override
    public void prepare(LevelRenderState levelRenderState, WeatherRenderState weatherRenderState, Vec3 camPos)
    {
        weatherRenderer().prepare(camPos, weatherRenderState);
    }

    @Override
    public boolean renderSnowAndRain(LevelRenderState levelRenderState, WeatherRenderState weatherRenderState, Vec3 camPos, @Nullable OitStage stage, RenderPass renderPass)
    {
        weatherRenderer().render(weatherRenderState, renderPass, stage);
        return true;
    }

    @Override
    public boolean tickRain(ClientLevel level, long ticks, Camera camera)
    {
        final Minecraft minecraft = Minecraft.getInstance();
        final float rainLevel = ClimateRenderCache.INSTANCE.getRainLevel(0f);
        final boolean isSnowing = ClimateRenderCache.INSTANCE.getInstantTemperature() < 0;
        if (rainLevel > 0.0F)
        {
            final RandomSource random = RandomSource.create(ticks * 312987231L);
            final BlockPos cameraPos = BlockPos.containing(camera.getPosition());
            final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            final float rainIntensity = calculateRainIntensity(level, cameraPos);

            final float adjustedRainIntensity = rainLevel
                * Mth.clampedMap(rainIntensity, 0, 0.3f, 0, 1)
                * (ClientHelpers.useFancyGraphics() ? 1f : 0.5f)
                * (minecraft.options.particles().get() == ParticleStatus.DECREASED ? 0.7f : 1f);
            final int particleAmount = isSnowing ? 0 : (int) (100f * adjustedRainIntensity * adjustedRainIntensity);

            boolean addedAnyParticles = false;
            if (!isSnowing)
            {
                for (int n = 0; n < particleAmount; n++)
                {
                    final int dx = random.nextInt(21) - 10;
                    final int dz = random.nextInt(21) - 10;

                    cursor.setWithOffset(cameraPos, dx, 0, dz);
                    cursor.setY(level.getHeight(Heightmap.Types.MOTION_BLOCKING, cursor.getX(), cursor.getZ()));

                    if (cursor.getY() > level.getMinBuildHeight() && cursor.getY() <= cameraPos.getY() + 10 && cursor.getY() >= cameraPos.getY() - 10)
                    {
                        cursor.move(Direction.DOWN);
                        addedAnyParticles = true;

                        if (minecraft.options.particles().get() == ParticleStatus.MINIMAL)
                        {
                            break;
                        }

                        final double offsetX = random.nextDouble();
                        final double offsetZ = random.nextDouble();
                        final BlockState state = level.getBlockState(cursor);
                        final FluidState fluid = level.getFluidState(cursor);
                        final VoxelShape shape = state.getBlock() instanceof IBlockRain
                            ? Shapes.block()
                            : state.getCollisionShape(level, cursor);
                        final double offsetY = Math.max(
                            shape.max(Direction.Axis.Y, offsetX, offsetZ),
                            fluid.getHeight(level, cursor)
                        );

                        final ParticleOptions options = !fluid.is(FluidTags.LAVA)
                            && !Helpers.isBlock(state, TFCTags.Blocks.SMOKES_IN_RAIN)
                            && !CampfireBlock.isLitCampfire(state)
                            && !(Helpers.isBlock(state, TFCBlocks.FIREPIT.get()) && state.getValue(FirepitBlock.LIT))
                            && !(Helpers.isBlock(state, TFCBlocks.CHARCOAL_FORGE.get()) && state.getValue(CharcoalForgeBlock.HEAT) > 0)
                            ? ParticleTypes.RAIN
                            : ParticleTypes.SMOKE;
                        level.addParticle(options, cursor.getX() + offsetX, cursor.getY() + offsetY, cursor.getZ() + offsetZ, 0.0, 0.0, 0.0);
                    }
                }
            }

            if (!isSnowing && addedAnyParticles && random.nextInt(3) < rainSoundTime++)
            {
                rainSoundTime = 0;
                final float adjustedRainSoundIntensity = rainLevel * Mth.clampedMap(rainIntensity, 0, 0.4f, 0, 1);

                if (cursor.getY() > cameraPos.getY() + 1 && level.getHeight(Heightmap.Types.MOTION_BLOCKING, cameraPos.getX(), cameraPos.getZ()) > Mth.floor(cameraPos.getY()))
                {
                    level.playLocalSound(cursor, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, adjustedRainSoundIntensity * 0.1f, 0.5f, false);
                }
                else
                {
                    level.playLocalSound(cursor, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, adjustedRainSoundIntensity * 0.2f, 1.0f, false);
                }
            }
        }

        return true;
    }

    private float calculateRainIntensity(ClientLevel level, BlockPos cameraPos)
    {
        final ClimateModel model = Climate.get(level);
        final long calendarTick = Calendars.get(level).getCalendarTicks();
        final float climateRain = model.getRain(calendarTick);
        final float climateRainfall = model.getInstantRainfall(level, cameraPos);
        return WeatherHelpers.calculateRealRainIntensity(climateRain, climateRainfall);
    }

    private static WeatherEffectRenderer weatherRenderer()
    {
        return Minecraft.getInstance().levelRenderer.weatherEffectRenderer();
    }
}
