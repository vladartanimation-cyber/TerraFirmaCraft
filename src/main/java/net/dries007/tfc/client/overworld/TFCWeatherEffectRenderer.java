/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.overworld;

import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.CustomWeatherEffectRenderer;
import org.jetbrains.annotations.Nullable;

/**
 * Adapter for TFC overworld precipitation on Minecraft 26.4's render-state pipeline.
 *
 * The native weather renderer owns extraction-independent GPU preparation and
 * rendering. Its extraction state already receives TFC's climate-aware biome
 * precipitation queries; TFC's per-position intensity and custom rain audio/
 * particle behavior can be layered onto this adapter without reviving the
 * removed immediate-mode renderer.
 */
public final class TFCWeatherEffectRenderer implements CustomWeatherEffectRenderer
{
    public static final TFCWeatherEffectRenderer INSTANCE = new TFCWeatherEffectRenderer();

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

    private static WeatherEffectRenderer weatherRenderer()
    {
        return Minecraft.getInstance().levelRenderer.weatherEffectRenderer();
    }
}
