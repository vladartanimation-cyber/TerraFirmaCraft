/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.util.loot;

import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;

import net.dries007.tfc.common.blockentities.CropBlockEntity;

public class CropYieldProvider extends MinMaxProvider
{
    public CropYieldProvider(ContextFloatProvider min, ContextFloatProvider max)
    {
        super(min, max);
    }

    @Override
    public float getFloatUnsafe(LootContext context)
    {
        final BlockEntity entity = context.getOptional(LootContextParams.BLOCK_ENTITY);
        if (entity instanceof CropBlockEntity crop)
        {
            return Mth.lerp(crop.getYield(), min.getFloat(context), max.getFloat(context));
        }
        return min.getFloat(context);
    }

    @Override
    public void validate(ValidationContext context)
    {
        Validatable.validate(context, "min", min);
        Validatable.validate(context, "max", max);
    }

    @Override
    public MapCodec<CropYieldProvider> codec()
    {
        return TFCLoot.CROP_YIELD.get();
    }
}
