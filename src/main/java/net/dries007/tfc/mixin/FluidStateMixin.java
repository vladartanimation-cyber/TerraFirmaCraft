/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.mixin;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.util.Helpers;

@Mixin(FluidState.class)
public abstract class FluidStateMixin
{
    @Inject(method = "isSourceOfType(Lnet/minecraft/world/level/material/Fluid;)Z", at = @At("HEAD"), cancellable = true)
    private void tfc$recognizeInfiniteWater(Fluid fluidType, CallbackInfoReturnable<Boolean> cir)
    {
        final FluidState state = (FluidState) (Object) this;
        if (fluidType == Fluids.WATER && state.isSource() && Helpers.isFluid(state.getType(), TFCTags.Fluids.ANY_INFINITE_WATER))
        {
            cir.setReturnValue(true);
        }
    }
}
