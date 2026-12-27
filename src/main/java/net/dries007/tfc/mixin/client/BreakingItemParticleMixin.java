/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.config.TFCConfig;

/**
 * Keeps the rotten-food tint on item debris in the 26.4 particle provider.
 */
@Mixin(BreakingItemParticle.Provider.class)
public abstract class BreakingItemParticleMixin
{
    @Inject(method = "createParticle", at = @At("RETURN"))
    private void tfc$tintRottenFoodDebris(ItemParticleOption options, ClientLevel level,
                                          double x, double y, double z,
                                          double xAux, double yAux, double zAux,
                                          RandomSource random, CallbackInfoReturnable<Particle> cir)
    {
        final ItemStack stack = options.getItem().create();
        if (FoodCapability.isRotten(stack) && cir.getReturnValue() instanceof SingleQuadParticle particle)
        {
            final int color = TFCConfig.CLIENT.foodExpiryOverlayColor.get();
            particle.setColor(
                ((color >> 16) & 0xFF) / 255.0F,
                ((color >> 8) & 0xFF) / 255.0F,
                (color & 0xFF) / 255.0F
            );
        }
    }
}
