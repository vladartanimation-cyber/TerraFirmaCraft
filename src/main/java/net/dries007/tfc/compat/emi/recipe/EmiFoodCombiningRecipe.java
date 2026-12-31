/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.compat.emi.recipe;

import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.component.food.IFood;
import net.dries007.tfc.common.recipes.FoodCombiningCraftingRecipe;
import net.dries007.tfc.compat.emi.EmiIntegration;

public class EmiFoodCombiningRecipe extends AutoLayoutRecipe<FoodCombiningCraftingRecipe>
{
    private final ItemStack input;

    public EmiFoodCombiningRecipe(Identifier id, ItemStack input)
    {
        super(EmiIntegration.FOOD_COMBINING, id, FoodCombiningCraftingRecipe.INSTANCE);
        this.input = input.copyWithCount(1);
        init(FoodCombiningCraftingRecipe.INSTANCE);
    }

    @Override
    protected void processRecipe(FoodCombiningCraftingRecipe recipe)
    {
        final ItemStack displayInput = input.copy();
        FoodCapability.setCreationDate(displayInput, IFood.INVISIBLE_NEVER_DECAY_FLAG);

        inputs.add(EmiStack.of(displayInput));
        inputs.add(EmiStack.of(displayInput.copy()));

        final ItemStack output = displayInput.copyWithCount(2);
        outputs.add(EmiStack.of(output));
    }

    @Override
    public boolean supportsRecipeTree()
    {
        return false;
    }
}
