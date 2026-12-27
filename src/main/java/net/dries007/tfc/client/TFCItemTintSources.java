/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.util.Helpers;

public final class TFCItemTintSources
{
    private TFCItemTintSources() {}

    public static void register(RegisterEvent event)
    {
        event.register(ClientRegistries.ITEM_TINT_SOURCE_TYPE, Helpers.identifier("grass"), () -> Grass.MAP_CODEC);
        event.register(ClientRegistries.ITEM_TINT_SOURCE_TYPE, Helpers.identifier("foliage"), () -> Foliage.MAP_CODEC);
    }

    private record Grass() implements ItemTintSource
    {
        private static final MapCodec<Grass> MAP_CODEC = MapCodec.unit(new Grass());

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner)
        {
            return TFCColors.getGrassColor(null, 0);
        }

        @Override
        public MapCodec<? extends ItemTintSource> type()
        {
            return MAP_CODEC;
        }
    }

    private record Foliage() implements ItemTintSource
    {
        private static final MapCodec<Foliage> MAP_CODEC = MapCodec.unit(new Foliage());

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner)
        {
            return TFCColors.getFoliageColor(null, 0);
        }

        @Override
        public MapCodec<? extends ItemTintSource> type()
        {
            return MAP_CODEC;
        }
    }
}
