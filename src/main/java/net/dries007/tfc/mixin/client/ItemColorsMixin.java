/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.mixin.client;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.mixin.client.accessor.ItemStackRenderStateAccessor;
import net.dries007.tfc.mixin.client.accessor.ItemStackRenderStateLayerAccessor;

/**
 * Applies the expiry overlay to rotten foods after the 26.4 item model has
 * populated its render-state layers. Existing model-provided tint sources win.
 */
@Mixin(ItemModelResolver.class)
public abstract class ItemColorsMixin
{
    @Inject(method = "appendItemLayers", at = @At("TAIL"))
    private void tfc$applyRottenFoodTint(ItemStackRenderState output, ItemStack item,
                                          ItemDisplayContext displayContext,
                                          @org.jetbrains.annotations.Nullable Level level,
                                          @org.jetbrains.annotations.Nullable ItemOwner owner,
                                          int seed, CallbackInfo ci)
    {
        if (!FoodCapability.isRotten(item))
        {
            return;
        }

        final ItemStackRenderStateAccessor state = (ItemStackRenderStateAccessor) output;
        final ItemStackRenderState.LayerRenderState[] layers = state.tfc$getLayers();
        final int layerCount = state.tfc$getActiveLayerCount();

        // Do not override model tint sources supplied by the item itself.
        for (int i = 0; i < layerCount; i++)
        {
            final IntList tintLayers = ((ItemStackRenderStateLayerAccessor) layers[i]).tfc$getTintLayers();
            if (tintLayers != null && !tintLayers.isEmpty())
            {
                return;
            }
        }

        final int color = TFCConfig.CLIENT.foodExpiryOverlayColor.get();
        for (int i = 0; i < layerCount; i++)
        {
            final ItemStackRenderStateLayerAccessor layer = (ItemStackRenderStateLayerAccessor) layers[i];
            layer.tfc$setTintLayers(new IntArrayList(new int[] { color }));
        }
    }
}
