/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.dries007.tfc.client.overworld.SolarCalculator;

@Mixin(DaylightDetectorBlock.class)
public abstract class DaylightDetectorBlockMixin
{
    @WrapOperation(
        method = "updateSignalStrength",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;getEffectiveSkyBrightness(Lnet/minecraft/core/BlockPos;)I")
    )
    private static int updateSignalStrengthWithSolarSkyDarken(LevelReader levelReader, BlockPos queryPos, Operation<Integer> original, BlockState state, Level level, BlockPos pos)
    {
        return levelReader.getBrightness(LightLayer.SKY, queryPos) - SolarCalculator.getSkyDarken(level, queryPos);
    }

    @WrapOperation(
        method = "updateSignalStrength",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeReader;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/core/BlockPos;)Ljava/lang/Object;")
    )
    private static Object updateSignalStrengthWithSolarSunAngle(EnvironmentAttributeReader reader, EnvironmentAttribute<?> attribute, BlockPos queryPos, Operation<Object> original, BlockState state, Level level, BlockPos pos)
    {
        if (attribute == EnvironmentAttributes.SUN_ANGLE)
        {
            return SolarCalculator.getSunAngle(level, queryPos);
        }
        return original.call(reader, attribute, queryPos);
    }
}
