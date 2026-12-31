/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.mixin.client;

import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.client.TFCColors;
import net.dries007.tfc.client.overworld.ClientSolarCalculatorBridge;
import net.dries007.tfc.client.overworld.SkyPos;

@Mixin(EnvironmentAttributeProbe.class)
public abstract class EnvironmentAttributeProbeMixin
{
    @Shadow
    @Nullable
    private Level level;

    @Shadow
    @Nullable
    private Vec3 position;

    /**
     * Replace the biome's static environmental colors with TFC's climate colormaps.
     * Minecraft 26.4 resolves sky and fog colors through EnvironmentAttributeProbe,
     * so this keeps the climate colors position-aware without patching the old
     * immediate-mode sky or fog renderers.
     */
    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private <Value> void tfc$useClimateColors(EnvironmentAttribute<Value> attribute, float partialTicks, CallbackInfoReturnable<Value> cir)
    {
        if (level == null || position == null)
        {
            return;
        }

        final BlockPos pos = BlockPos.containing(position);
        if (attribute.equals(EnvironmentAttributes.SUN_ANGLE))
        {
            final SkyPos sun = ClientSolarCalculatorBridge.getSunPosition(level, pos);
            cir.setReturnValue((Value) Float.valueOf(sun.zenith() * Mth.RAD_TO_DEG));
            return;
        }
        if (attribute.equals(EnvironmentAttributes.MOON_ANGLE))
        {
            final SkyPos moon = ClientSolarCalculatorBridge.getMoonPosition(level, pos);
            cir.setReturnValue((Value) Float.valueOf(moon.zenith() * Mth.RAD_TO_DEG));
            return;
        }
        if (attribute.equals(EnvironmentAttributes.STAR_ANGLE))
        {
            final SkyPos stars = ClientSolarCalculatorBridge.getStarPosition(level, pos);
            cir.setReturnValue((Value) Float.valueOf(stars.azimuth() * Mth.RAD_TO_DEG));
            return;
        }
        if (attribute.equals(EnvironmentAttributes.MOON_PHASE))
        {
            final MoonPhase[] phases = MoonPhase.values();
            final int phase = Mth.positiveModulo(ClientSolarCalculatorBridge.getMoonPhase(), phases.length);
            cir.setReturnValue((Value) phases[phase]);
            return;
        }
        if (attribute.equals(EnvironmentAttributes.STAR_BRIGHTNESS))
        {
            final float solarZenith = ClientSolarCalculatorBridge.getSunPosition(level, pos).zenith();
            final float brightness = Math.clamp((solarZenith - Mth.HALF_PI) / Mth.HALF_PI, 0.0F, 1.0F);
            cir.setReturnValue((Value) Float.valueOf(brightness));
            return;
        }

        if (attribute.equals(EnvironmentAttributes.SUNRISE_SUNSET_COLOR))
        {
            final float solarZenith = ClientSolarCalculatorBridge.getSunPosition(level, pos).zenith();
            final float distanceFromHorizon = Math.abs(solarZenith - Mth.HALF_PI);
            final float alpha = Math.clamp(1.0F - distanceFromHorizon / 0.42F, 0.0F, 1.0F);
            cir.setReturnValue((Value) new Vector4f(1.0F, 0.42F, 0.16F, alpha));
            return;
        }

        if (!attribute.equals(EnvironmentAttributes.SKY_COLOR)
            && !attribute.equals(EnvironmentAttributes.FOG_COLOR)
            && !attribute.equals(EnvironmentAttributes.WATER_FOG_COLOR))
        {
            return;
        }

        final Biome biome = level.getBiome(pos).value();
        final int color;
        if (attribute.equals(EnvironmentAttributes.SKY_COLOR))
        {
            color = TFCColors.getSkyColor(level, biome, pos);
        }
        else if (attribute.equals(EnvironmentAttributes.FOG_COLOR))
        {
            color = TFCColors.getFogColor(level, biome, pos);
        }
        else
        {
            color = TFCColors.getWaterFogColor(level, biome, pos);
        }

        cir.setReturnValue((Value) new Vector3f(
            ((color >> 16) & 0xFF) / 255.0F,
            ((color >> 8) & 0xFF) / 255.0F,
            (color & 0xFF) / 255.0F
        ));
    }
}
