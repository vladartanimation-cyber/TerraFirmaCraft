/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.compat.emi.recipe;

import java.util.List;
import com.google.common.collect.Lists;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import net.dries007.tfc.common.recipes.AdvancedShapedRecipe;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;
import net.dries007.tfc.compat.emi.EmiHelpers;
import net.dries007.tfc.compat.emi.widgets.CyclingSlotWidget;
import net.dries007.tfc.compat.emi.widgets.ItemStackProviderWidget;

public class EmiAdvancedShapedRecipe extends EmiCraftingRecipe
{
    private final ItemStackProvider provider;
    private final int inputSlot;
    private final boolean isSpecial;

    public EmiAdvancedShapedRecipe(Identifier id, AdvancedShapedRecipe recipe)
    {
        super(padIngredients(recipe), EmiHelpers.nonDecayStack(recipe.getResultItem()), id, false);
        provider = recipe.getResultProvider();
        inputSlot = recipe.getInputRow() * 3 + recipe.getInputColumn();
        isSpecial = recipe.isSpecial();
    }

    @Override
    public void addWidgets(WidgetHolder widgets)
    {
        // Match EMI's shaped-crafting layout, but use the provider widget for input-dependent outputs.
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 60, 18);

        int sOff = 0;
        if (canFit(1, 3))
        {
            sOff -= 1;
        }
        if (canFit(3, 1))
        {
            sOff -= 3;
        }

        SlotWidget primary = null;
        for (int i = 0; i < 9; i++)
        {
            int s = i + sOff;
            int x = i % 3 * 18;
            int y = i / 3 * 18;

            if (s >= 0 && s < input.size())
            {
                EmiIngredient ingredient = input.get(s);
                if (ingredient.isEmpty())
                {
                    widgets.addSlot(EmiStack.of(ItemStack.EMPTY), x, y);
                }
                else
                {
                    SlotWidget slot = widgets.add(new CyclingSlotWidget(ingredient, s, x, y));
                    if (s == inputSlot)
                    {
                        primary = slot;
                    }
                }
            }
            else
            {
                widgets.addSlot(EmiStack.of(ItemStack.EMPTY), x, y);
            }
        }

        if (isSpecial && primary != null)
        {
            widgets.add(new ItemStackProviderWidget(primary, provider, 1524, 92, 14))
                .large(true)
                .recipeContext(this);
        }
        else
        {
            widgets.addSlot(output, 92, 14).large(true).recipeContext(this);
        }
    }

    @Override
    public boolean supportsRecipeTree()
    {
        return !isSpecial;
    }

    // Copied from EMI's EmiShapedRecipe#padIngredients, which is not available to subclass unfortunately
    private static List<EmiIngredient> padIngredients(AdvancedShapedRecipe recipe)
    {
        List<EmiIngredient> list = Lists.newArrayList();
        int i = 0;
        for (int y = 0; y < 3; y++)
        {
            for (int x = 0; x < 3; x++)
            {
                if (x >= recipe.getWidth() || y >= recipe.getHeight() || i >= recipe.getIngredients().size())
                {
                    list.add(EmiStack.EMPTY);
                }
                else
                {
                    list.add(recipe.getIngredients().get(i++).map(EmiIngredient::of).orElse(EmiStack.EMPTY));
                }
            }
        }
        return list;
    }
}
