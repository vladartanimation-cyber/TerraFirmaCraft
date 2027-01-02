/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.data.recipes;

import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.dries007.tfc.common.recipes.IRecipeResult;

import net.dries007.tfc.data.Accessors;

public interface Recipes extends Accessors
{
    default String nameOf(Recipe<?> recipe)
    {
        if (recipe instanceof IRecipeResult result)
            return nameOf(result.getResultItemForName());
        // Vanilla crafting recipes expose their result template. Read its item directly instead of
        // assembling a stack, which requires item data components to have been bound already.
        if (recipe instanceof ShapedRecipe shaped)
            return nameOf(shaped.result().item().value());
        if (recipe instanceof ShapelessRecipe shapeless)
            return nameOf(shapeless.result().item().value());
        if (recipe instanceof CraftingRecipe crafting)
            return nameOf(crafting.assemble(CraftingInput.EMPTY).getItem());
        throw new IllegalArgumentException("Recipe does not expose a static item result: " + recipe.getClass().getName());
    }

    default void add(Recipe<?> recipe)
    {
        add(nameOf(recipe), recipe);
    }

    default void add(String name, Recipe<?> recipe)
    {
        add(Objects.requireNonNull(BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()), "No recipe type").getPath(), name, recipe);
    }

    void add(String prefix, String name, Recipe<?> recipe);

    void remove(String... names);

    void replace(String name, Recipe<?> recipe);
}
