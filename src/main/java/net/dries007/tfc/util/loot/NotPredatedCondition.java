/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util.loot;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;

import org.jetbrains.annotations.Contract;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.util.Helpers;

public enum NotPredatedCondition implements LootItemCondition.ContextUser
{
    INSTANCE;

    public static final MapCodec<NotPredatedCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public MapCodec<NotPredatedCondition> codec()
    {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams()
    {
        return Set.of(LootContextParams.ATTACKING_ENTITY);
    }

    @Override
    public boolean test(LootContext context)
    {
        if (!context.hasParameter(LootContextParams.ATTACKING_ENTITY))
        {
            return true;
        }
        final Entity killer = context.getOptional(LootContextParams.ATTACKING_ENTITY);
        return killer instanceof Player || (!Helpers.isEntity(killer, TFCTags.Entities.LAND_PREDATORS) && !Helpers.isEntity(killer, TFCTags.Entities.OCEAN_PREDATORS));
    }

    @Override
    public @org.jetbrains.annotations.Nullable Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context)
    {
        return null;
    }

    @Contract(pure = true)
    public static LootItemCondition.Builder notPredated()
    {
        return () -> INSTANCE;
    }
}
