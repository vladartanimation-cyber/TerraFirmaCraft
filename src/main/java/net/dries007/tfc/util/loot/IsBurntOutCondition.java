/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util.loot;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;

import org.jetbrains.annotations.Contract;

public enum IsBurntOutCondition implements LootItemCondition.ContextUser
{
    INSTANCE;

    public static final MapCodec<IsBurntOutCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public MapCodec<IsBurntOutCondition> codec()
    {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams()
    {
        return Set.of(TFCLoot.BURNT_OUT);
    }

    @Override
    public boolean test(LootContext context)
    {
        return context.hasParameter(TFCLoot.BURNT_OUT);
    }

    @Override
    public @org.jetbrains.annotations.Nullable Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context)
    {
        return null;
    }

    @Contract(pure = true)
    public static LootItemCondition.Builder isBurntOut()
    {
        return () -> INSTANCE;
    }
}
