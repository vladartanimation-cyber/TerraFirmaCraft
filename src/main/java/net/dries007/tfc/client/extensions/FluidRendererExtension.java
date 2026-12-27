/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client.extensions;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntBiFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import org.jetbrains.annotations.Nullable;

/** Fluid presentation metadata shared by TFC's model registration and its own render helpers. */
public record FluidRendererExtension(
    int tintColor,
    ToIntBiFunction<BlockAndTintGetter, BlockPos> tintColorFunction,
    Identifier stillTexture,
    Identifier flowingTexture,
    @Nullable Identifier overlayTexture,
    @Nullable Identifier renderOverlayTexture
) implements IClientFluidExtensions
{
    private static final Map<Fluid, FluidRendererExtension> EXTENSIONS = new ConcurrentHashMap<>();
    private static final FluidRendererExtension DEFAULT = new FluidRendererExtension(
        0xFFFFFFFF, (level, pos) -> 0xFFFFFFFF,
        Identifier.withDefaultNamespace("block/water_still"),
        Identifier.withDefaultNamespace("block/water_flow"), null, null);

    public FluidRendererExtension(int tintColor, Identifier stillTexture, Identifier flowingTexture,
        @Nullable Identifier overlayTexture, @Nullable Identifier renderOverlayTexture)
    {
        this(tintColor, (level, pos) -> tintColor, stillTexture, flowingTexture, overlayTexture, renderOverlayTexture);
    }

    public static void register(Fluid fluid, FluidRendererExtension extension)
    {
        EXTENSIONS.put(fluid, extension);
    }

    public static FluidRendererExtension of(Fluid fluid)
    {
        return EXTENSIONS.getOrDefault(fluid, DEFAULT);
    }

    public static void registerFluidModels(RegisterFluidModelsEvent event)
    {
        EXTENSIONS.forEach((fluid, extension) -> {
            FluidTintSource tint = new FluidTintSource()
            {
                @Override
                public int color(FluidState state)
                {
                    return extension.tintColor;
                }

                @Override
                public int colorInWorld(FluidState fluidState, BlockState blockState, BlockAndTintGetter level, BlockPos pos)
                {
                    return extension.tintColorFunction.applyAsInt(level, pos);
                }
            };
            event.register(fluid, new FluidModel.Unbaked(
                new Material(extension.stillTexture),
                new Material(extension.flowingTexture),
                extension.overlayTexture == null ? null : new Material(extension.overlayTexture),
                tint
            ));
        });
    }

    public int getTintColor()
    {
        return tintColor;
    }

    public int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos)
    {
        return tintColorFunction.applyAsInt(getter, pos);
    }

    @Override
    @Nullable
    public Identifier getRenderOverlayTexture(Minecraft minecraft)
    {
        return renderOverlayTexture;
    }
}
