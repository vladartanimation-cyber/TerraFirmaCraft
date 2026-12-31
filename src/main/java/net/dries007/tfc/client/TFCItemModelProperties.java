/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.client;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.heat.Heat;
import net.dries007.tfc.common.component.heat.HeatCapability;
import net.dries007.tfc.common.items.TFCFishingRodItem;
import net.dries007.tfc.util.Helpers;

/**
 * Item model properties used by TFC's item definitions.
 *
 * The 26.4 item model system registers property codecs once, then references
 * these identifiers from range-dispatch item models.
 */
public final class TFCItemModelProperties
{
    private TFCItemModelProperties() {}

    public static void registerRangeProperties(RegisterEvent event)
    {
        event.register(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, helper -> {
            helper.register(Helpers.identifier("cast"), Cast.CODEC);
            helper.register(Helpers.identifier("throwing"), Throwing.CODEC);
            helper.register(Helpers.identifier("damaged"), Damaged.CODEC);
            helper.register(Helpers.identifier("sealed"), Sealed.CODEC);
            helper.register(Helpers.identifier("heat"), HeatLevel.CODEC);
        });
    }

    private record Cast() implements RangeSelectItemModelProperty
    {
        private static final MapCodec<Cast> CODEC = MapCodec.unit(new Cast());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed)
        {
            final LivingEntity entity = owner == null ? null : owner.asLivingEntity();
            return entity instanceof Player player && TFCFishingRodItem.isThisTheHeldRod(player, stack) && player.fishing != null ? 1f : 0f;
        }

        @Override
        public MapCodec<? extends RangeSelectItemModelProperty> type()
        {
            return CODEC;
        }
    }

    private record Throwing() implements RangeSelectItemModelProperty
    {
        private static final MapCodec<Throwing> CODEC = MapCodec.unit(new Throwing());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed)
        {
            final LivingEntity entity = owner == null ? null : owner.asLivingEntity();
            return entity != null && ((entity.isUsingItem() && entity.getUseItem() == stack) || (entity instanceof Monster monster && monster.isAggressive())) ? 1f : 0f;
        }

        @Override
        public MapCodec<? extends RangeSelectItemModelProperty> type()
        {
            return CODEC;
        }
    }

    private record Damaged() implements RangeSelectItemModelProperty
    {
        private static final MapCodec<Damaged> CODEC = MapCodec.unit(new Damaged());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed)
        {
            return stack.getDamageValue() > stack.getMaxDamage() - 10 ? 1f : 0f;
        }

        @Override
        public MapCodec<? extends RangeSelectItemModelProperty> type()
        {
            return CODEC;
        }
    }

    private record Sealed() implements RangeSelectItemModelProperty
    {
        private static final MapCodec<Sealed> CODEC = MapCodec.unit(new Sealed());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed)
        {
            if (stack.has(TFCComponents.CONTENTS.get()))
            {
                return 1f;
            }
            return stack.has(TFCComponents.BARREL.get()) && !stack.get(TFCComponents.BARREL.get()).isEmpty() ? 1f : 0f;
        }

        @Override
        public MapCodec<? extends RangeSelectItemModelProperty> type()
        {
            return CODEC;
        }
    }

    private record HeatLevel() implements RangeSelectItemModelProperty
    {
        private static final MapCodec<HeatLevel> CODEC = MapCodec.unit(new HeatLevel());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed)
        {
            return Math.clamp(HeatCapability.getTemperature(stack) / Heat.maxVisibleTemperature(), 0f, 1f);
        }

        @Override
        public MapCodec<? extends RangeSelectItemModelProperty> type()
        {
            return CODEC;
        }
    }
}
