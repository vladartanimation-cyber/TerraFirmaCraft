/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.mixin.client;

import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.dries007.tfc.util.Helpers;

@Mixin(HangingSignEditScreen.class)
public abstract class HangingSignEditScreenMixin
{
    @Mutable
    @Final
    @Shadow
    private Identifier texture;

    @Inject(method = "<init>(Lnet/minecraft/world/level/block/entity/SignBlockEntity;Lnet/minecraft/world/level/block/entity/SignTextSlot;Z)V", at = @At("TAIL"))
    private void tfc$useHangingSignTexture(SignBlockEntity sign, SignTextSlot slot, boolean shouldFilter, CallbackInfo ci)
    {
        final String[] parts = BuiltInRegistries.BLOCK.getKey(sign.getBlockState().getBlock()).getPath().split("/");
        if (parts.length == 4 && parts[0].equals("wood")
            && (parts[1].equals("hanging_sign") || parts[1].equals("wall_hanging_sign")))
        {
            this.texture = Helpers.identifier("textures/entity/signs/hanging/" + parts[2] + "/" + parts[3] + ".png");
        }
    }
}
