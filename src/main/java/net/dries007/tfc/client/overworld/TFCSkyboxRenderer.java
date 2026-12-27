/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.overworld;

import java.util.List;

import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

/**
 * Adapter for TFC's overworld sky on Minecraft 26.4's render-state pipeline.
 *
 * The vanilla sky renderer is used as the GPU backend. TFC's calendar and
 * position-aware time calculation continues to provide the world day time;
 * the old immediate-mode sky geometry is intentionally not reused here.
 */
public final class TFCSkyboxRenderer implements CustomSkyboxRenderer
{
    public static final TFCSkyboxRenderer INSTANCE = new TFCSkyboxRenderer();

    private List<Star> stars = List.of();

    private TFCSkyboxRenderer()
    {
    }

    public void updateStars(List<Star> stars)
    {
        this.stars = List.copyOf(stars);
    }

    /**
     * Kept available for the upcoming custom star submission port.
     */
    public List<Star> stars()
    {
        return stars;
    }

    @Override
    public boolean renderSky(RenderPass renderPass, LevelRenderState levelRenderState, SkyRenderState skyRenderState, Matrix4fc modelViewMatrix)
    {
        final SkyRenderer renderer = Minecraft.getInstance().levelRenderer.skyRenderer();
        if (renderer == null)
        {
            return false;
        }

        renderer.prepare(skyRenderState);
        renderer.render(skyRenderState, renderPass, new Vector4f(skyRenderState.skyColor, 1.0F));
        return true;
    }
}
