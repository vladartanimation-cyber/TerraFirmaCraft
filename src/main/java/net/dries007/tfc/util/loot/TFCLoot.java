/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util.loot;


import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.util.Helpers;

import static net.dries007.tfc.TerraFirmaCraft.*;

public class TFCLoot
{
    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> CONDITIONS = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, MOD_ID);
    public static final DeferredRegister<MapCodec<? extends ContextFloatProvider>> NUMBER_PROVIDERS = DeferredRegister.create(Registries.CONTEXT_FLOAT_PROVIDER_TYPE, MOD_ID);
    public static final DeferredRegister<MapCodec<? extends LootItemFunction>> LOOT_FUNCTIONS = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, MOD_ID);

    public static final LootContextParam<Boolean> ISOLATED = new LootContextParam<>(Helpers.identifier("isolated"));
    public static final LootContextParam<Boolean> BURNT_OUT = new LootContextParam<>(Helpers.identifier("burnt_out"));
    public static final LootContextParam<Boolean> SLUICE = new LootContextParam<>(Helpers.identifier("sluice"));

    public static final java.util.function.Supplier<MapCodec<IsIsolatedCondition>> IS_ISOLATED = lootCondition("is_isolated", IsIsolatedCondition.CODEC);
    public static final java.util.function.Supplier<MapCodec<IsBurntOutCondition>> IS_BURNT_OUT = lootCondition("is_burnt_out", IsBurntOutCondition.CODEC);
    public static final java.util.function.Supplier<MapCodec<IsSluiceCondition>> IS_SLUICE = lootCondition("is_sluice", IsSluiceCondition.CODEC);
    public static final java.util.function.Supplier<MapCodec<IsMaleCondition>> IS_MALE = lootCondition("is_male", IsMaleCondition.CODEC);
    public static final java.util.function.Supplier<MapCodec<NotPredatedCondition>> NOT_PREDATED = lootCondition("not_predated", NotPredatedCondition.CODEC);
    public static final java.util.function.Supplier<MapCodec<CropYieldProvider>> CROP_YIELD = numberProvider("crop_yield_uniform", MinMaxProvider.codec(CropYieldProvider::new));
    public static final java.util.function.Supplier<MapCodec<AnimalYieldProvider>> ANIMAL_YIELD = numberProvider("animal_yield", MinMaxProvider.codec(AnimalYieldProvider::new));
    public static final java.util.function.Supplier<MapCodec<CopyFluidFunction>> COPY_FLUID = lootFunction("copy_fluid", CopyFluidFunction.CODEC);
    public static final java.util.function.Supplier<MapCodec<RottenFunction>> ROTTEN = lootFunction("rotten", RottenFunction.CODEC);
    public static final java.util.function.Supplier<MapCodec<ApplyStackSizeFunction>> APPLY_STACK_SIZE = lootFunction("apply_stack_size", ApplyStackSizeFunction.CODEC);

    private static <T extends LootItemFunction> java.util.function.Supplier<MapCodec<T>> lootFunction(String id, MapCodec<T> codec)
    {
        return LOOT_FUNCTIONS.register(id, () -> codec);
    }

    private static <T extends LootItemCondition> java.util.function.Supplier<MapCodec<T>> lootCondition(String id, MapCodec<T> codec)
    {
        return CONDITIONS.register(id, () -> codec);
    }

    private static <T extends ContextFloatProvider> java.util.function.Supplier<MapCodec<T>> numberProvider(String id, MapCodec<T> codec)
    {
        return NUMBER_PROVIDERS.register(id, () -> codec);
    }
}
