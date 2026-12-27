/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util.loot;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.ValidationContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import net.dries007.tfc.common.component.size.ItemSizeManager;

public class ApplyStackSizeFunction extends LootItemConditionalFunction
{
    public static final MapCodec<ApplyStackSizeFunction> CODEC = RecordCodecBuilder.mapCodec(i -> commonFields(i).apply(i, ApplyStackSizeFunction::new));

    public ApplyStackSizeFunction(Optional<Holder<LootItemCondition>> condition)
    {
        super(predicates);
    }

    @Override
    public MapCodec<ApplyStackSizeFunction> codec()
    {
        return CODEC;
    }

    @Override
    protected void validateCustom(ValidationContext context) {}

    @Override
    protected ItemStack run(ItemStack stack, LootContext context)
    {
        ItemSizeManager.get(stack).modifyWeight(stack);
        return stack;
    }
}
