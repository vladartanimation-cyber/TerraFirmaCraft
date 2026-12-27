/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.client.event.AppendDebugScreenProfilesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

import net.dries007.tfc.TerraFirmaCraft;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.world.ChunkGeneratorExtension;
import net.dries007.tfc.world.chunkdata.ChunkData;

import static net.dries007.tfc.util.tracker.WeatherHelpers.*;

public final class TFCClimateDebugEntry implements DebugScreenEntry
{
    public static final DeferredRegister<DebugScreenEntry> REGISTRY =
        DeferredRegister.create(ClientRegistries.DEBUG_SCREEN_ENTRY, TerraFirmaCraft.MOD_ID);

    private static final Holder<DebugScreenEntry> CLIMATE_ENTRY = REGISTRY.register("climate", TFCClimateDebugEntry::new);

    public static void appendToProfiles(AppendDebugScreenProfilesEvent event)
    {
        event.includeInProfile(CLIMATE_ENTRY.key(), DebugScreenProfile.DEFAULT, DebugScreenEntryStatus.ALWAYS_ON);
    }

    @Override
    public boolean isAllowed(boolean reducedDebugInfo)
    {
        return !reducedDebugInfo && TFCConfig.CLIENT.enableDebug.get();
    }

    @Override
    public void display(DebugScreenDisplayer displayer, @Nullable Level serverOrClientLevel,
                        @Nullable LevelChunk clientChunk,
                        @Nullable LevelChunk serverChunk)
    {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
        {
            return;
        }

        final Entity camera = mc.getCameraEntity();
        if (camera == null)
        {
            return;
        }

        final BlockPos pos = BlockPos.containing(camera.getX(), camera.getBoundingBox().minY, camera.getZ());
        if (!mc.level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4))
        {
            return;
        }

        final List<String> lines = new ArrayList<>();
        lines.add("");
        lines.add("§b" + TerraFirmaCraft.MOD_NAME);
        lines.add("Date: %s Tick: %d Calendar: %d".formatted(
            Calendars.CLIENT.getTimeAndDate().getString(),
            Calendars.CLIENT.getTicks(),
            Calendars.CLIENT.getCalendarTicks()
        ));
        lines.add("Temperature: Sea Level Avg: %.3f Avg: %.3f Now: %.3f".formatted(
            ClimateRenderCache.INSTANCE.getAverageSeaLevelTemperature(),
            ClimateRenderCache.INSTANCE.getAverageTemperature(),
            ClimateRenderCache.INSTANCE.getInstantTemperature()
        ));
        lines.add("Rain: Avg: %.3f Var: %.3f Now: %.3f".formatted(
            ClimateRenderCache.INSTANCE.getAverageRainfall(),
            ClimateRenderCache.INSTANCE.getRainVariance(),
            ClimateRenderCache.INSTANCE.getInstantRainfall()
        ));
        lines.add("Water: Avg: %.3f Base: %.3f Now: %.3f".formatted(
            ClimateRenderCache.INSTANCE.getAverageGroundwater(),
            ClimateRenderCache.INSTANCE.getBaseGroundwater(),
            ClimateRenderCache.INSTANCE.getInstantGroundwater()
        ));

        final var wind = ClimateRenderCache.INSTANCE.getWind();
        lines.add(ComponentText.wind(wind.x, wind.y));

        final ChunkData data = ChunkData.get(mc.level, pos);
        if (data.status() == ChunkData.Status.CLIENT)
        {
            lines.add("F: %s".formatted(data.getForestType().getSerializedName()));
        }
        else
        {
            lines.add("[Waiting for chunk data]");
        }

        final MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.overworld().getChunkSource().getGenerator() instanceof ChunkGeneratorExtension ex)
        {
            final int approxSurfaceY = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
            ex.chunkDataGenerator().displayDebugInfo(lines, pos, approxSurfaceY);
        }

        lines.forEach(displayer::addPriorityLine);
    }

    private static final class ComponentText
    {
        private static String wind(float x, float z)
        {
            return net.minecraft.network.chat.Component.translatable("tfc.tooltip.wind_speed",
                    Mth.floor(windKMH(ClimateRenderCache.INSTANCE.getWind())),
                    String.format("%.0f", Math.abs(x * 100)),
                    Helpers.translateEnum(x > 0 ? Direction.EAST : Direction.WEST),
                    String.format("%.0f", Math.abs(z * 100)),
                    Helpers.translateEnum(z > 0 ? Direction.SOUTH : Direction.NORTH))
                .getString();
        }
    }
}
