/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util.loot;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.util.context.ContextKey;
import java.util.Set;

import org.jetbrains.annotations.Contract;

public enum IsIsolatedCondition implements LootItemCondition.ContextUser
{
    INSTANCE;

    public static final MapCodec<IsIsolatedCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public MapCodec<IsIsolatedCondition> codec()
    {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams()
    {
        return Set.of(TFCLoot.ISOLATED);
    }

    @Override
    public boolean test(LootContext context)
    {
        return context.hasParameter(TFCLoot.ISOLATED);
    }

    @Override
    public @org.jetbrains.annotations.Nullable Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context)
    {
        return null;
    }

    @Contract(pure = true)
    public static LootItemCondition.Builder isIsolated()
    {
        return () -> INSTANCE;
    }
}
