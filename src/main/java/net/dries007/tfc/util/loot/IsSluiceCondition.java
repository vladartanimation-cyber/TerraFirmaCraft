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

public enum IsSluiceCondition implements LootItemCondition.ContextUser
{
    INSTANCE;

    public static final MapCodec<IsSluiceCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public MapCodec<IsSluiceCondition> codec()
    {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams()
    {
        return Set.of(TFCLoot.SLUICE);
    }

    @Override
    public boolean test(LootContext lootContext)
    {
        return lootContext.hasParameter(TFCLoot.SLUICE);
    }

    @Override
    public @org.jetbrains.annotations.Nullable Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context)
    {
        return null;
    }

    @Contract(pure = true)
    public static LootItemCondition.Builder isSluice()
    {
        return () -> INSTANCE;
    }
}
