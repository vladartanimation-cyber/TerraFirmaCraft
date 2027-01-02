/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.recipes;

import java.util.Optional;
import java.util.function.Function;

import org.jetbrains.annotations.VisibleForTesting;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;

/**
 * An advanced recipe that takes advantage of two additional mechanisms to provide a rich set of behaviors.
 * <ul>
 *     <li>It uses an {@link ItemStackProvider} as an output, identifying the input via the {@code primary_ingredient}</li>
 *     <li>It uses an {@link ItemStackProvider} to compute the remaining items, allowing damaging inputs or other functions</li>
 * </ul>
 */
public class AdvancedShapelessRecipe extends ShapelessRecipe implements IRecipeResult
{
    public static final MapCodec<AdvancedShapelessRecipe> CODEC = RecordCodecBuilder.<AdvancedShapelessRecipe>mapCodec(i -> i.group(
        // This part of the codec is identical to the shapeless recipe codec
        Ingredient.CODEC
            .listOf()
            .fieldOf("ingredients")
            .flatXmap(list -> {
                final Ingredient[] values = list.toArray(Ingredient[]::new); // Neo skip the empty check and immediately create the array.
                final int length = ShapedRecipePattern.getMaxHeight() * ShapedRecipePattern.getMaxWidth();
                return values.length == 0
                    ? DataResult.error(() -> "No ingredients for shapeless recipe")
                    : values.length > length
                        ? DataResult.error(() -> "Too many ingredients for shapeless recipe. The maximum is: %s".formatted(length))
                        : DataResult.success(NonNullList.of(values[0], values));
            }, DataResult::success)
            .forGetter(c -> c.ingredients),
        ItemStackProvider.CODEC.fieldOf("result").forGetter(c -> c.result),
        ItemStackProvider.CODEC.optionalFieldOf("remainder").forGetter(c -> c.remainder),
        Ingredient.CODEC.optionalFieldOf("primary_ingredient").forGetter(c -> c.primaryIngredient)
    ).apply(i, AdvancedShapelessRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, AdvancedShapelessRecipe> STREAM_CODEC = StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC
            .apply(ByteBufCodecs.list())
            .map(NonNullList::copyOf, Function.identity()), c -> c.ingredients,
        ItemStackProvider.STREAM_CODEC, c -> c.result,
        ByteBufCodecs.optional(ItemStackProvider.STREAM_CODEC), c -> c.remainder,
        ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), c -> c.primaryIngredient,
        AdvancedShapelessRecipe::new
    );

    private final NonNullList<Ingredient> ingredients;
    private final ItemStackProvider result;
    private final Optional<ItemStackProvider> remainder;
    private final Optional<Ingredient> primaryIngredient;

    public AdvancedShapelessRecipe(NonNullList<Ingredient> ingredients, ItemStackProvider result, Optional<ItemStackProvider> remainder, Optional<Ingredient> primaryIngredient)
    {
        super(new Recipe.CommonInfo(false),
            new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
            new ItemStackTemplate(Items.STONE),
            ingredients);

        this.ingredients = ingredients;
        this.result = result;
        this.remainder = remainder;
        this.primaryIngredient = primaryIngredient;
    }

    /**
     * This recipe's output is computed from its input provider rather than a static template.
     */
    @Override
    @org.jetbrains.annotations.Nullable
    public ItemStackTemplate result()
    {
        return null;
    }

    @Override
    public ItemStack assemble(CraftingInput input)
    {
        RecipeHelpers.setCraftingInput(input);
        final ItemStack output = result.getSingleStack(getPrimaryInput(input).copy());
        RecipeHelpers.clearCraftingInput();
        return output;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input)
    {
        return remainder.map(remainder -> {
                RecipeHelpers.setCraftingInput(input);
                final var remain = RecipeHelpers.getRemainderItemsWithProvider(input, remainder, getPrimaryInput(input));
                RecipeHelpers.clearCraftingInput();
                return remain;
            })
            .orElseGet(() -> super.getRemainingItems(input));
    }

    private ItemStack getPrimaryInput(CraftingInput input)
    {
        final Ingredient primaryInput = primaryIngredient.orElseThrow();
        for (int i = 0; i < input.size(); i++)
        {
            final ItemStack item = input.getItem(i);
            if (primaryInput.test(item))
            {
                return item;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial()
    {
        return result.dependsOnInput();
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public RecipeSerializer<ShapelessRecipe> getSerializer()
    {
        return (RecipeSerializer) TFCRecipeSerializers.ADVANCED_SHAPELESS_CRAFTING.get();
    }

    @Override
    public Item getResultItemForName()
    {
        return result.item();
    }

    public ItemStack getResultItem()
    {
        return result.getEmptyStack();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries)
    {
        return getResultItem();
    }

    public NonNullList<Ingredient> ingredients()
    {
        return ingredients;
    }

    public ItemStackProvider getResult()
    {
        return result; // todo this doesn't actually take into account setting the crafting container.
    }

    @VisibleForTesting
    public Optional<ItemStackProvider> getRemainder()
    {
        return remainder;
    }

    @VisibleForTesting
    public Optional<Ingredient> getPrimaryIngredient()
    {
        return primaryIngredient;
    }
}
