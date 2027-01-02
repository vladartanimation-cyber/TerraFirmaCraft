/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.recipes.outputs;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import net.dries007.tfc.common.component.food.FoodCapability;

/**
 * An item stack output represented by a serializable template. The template is important during
 * data generation: encoding an ItemStack would resolve the item's default components before the
 * registries have finished binding them.
 *
 * A missing template represents an empty output, which is needed by recipes whose modifiers
 * construct their result from the input.
 */
public record ItemStackProvider(
    ItemStackTemplate template,
    List<ItemStackModifier> modifiers
) {
    public ItemStackProvider(Optional<ItemStackTemplate> template, List<ItemStackModifier> modifiers)
    {
        this(template.orElse(null), modifiers);
    }

    /**
     * Creates a provider from a stack. Empty stacks are represented by an absent template because
     * ItemStackTemplate rejects AIR and other empty items.
     */
    public ItemStackProvider(ItemStack stack, List<ItemStackModifier> modifiers)
    {
        this(stack.isEmpty() ? null : ItemStackTemplate.fromStack(stack), modifiers);
    }

    /**
     * Creates the runtime stack only when it is actually needed, after item components are bound.
     */
    public ItemStack stack()
    {
        return template == null ? ItemStack.EMPTY : FoodCapability.setTransientNonDecaying(template.create());
    }

    /**
     * Gets the output item without constructing an ItemStack or requiring its default components.
     */
    public Item item()
    {
        return template == null ? Items.AIR : template.item().value();
    }

    public static final Codec<ItemStackProvider> CODEC = Codec.either(
        RecordCodecBuilder.<ItemStackProvider>create(i -> i.group(
            ItemStackTemplate.CODEC.optionalFieldOf("stack").forGetter(c -> Optional.ofNullable(c.template)),
            ItemStackModifier.CODEC.listOf().fieldOf("modifiers").forGetter(c -> c.modifiers)
        ).apply(i, ItemStackProvider::new)),
        ItemStackTemplate.CODEC
    ).xmap(
        e -> e.map(Function.identity(), ItemStackProvider::of),
        provider -> provider.modifiers.isEmpty() && provider.template != null
            ? Either.right(provider.template)
            : Either.left(provider)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStackProvider> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), c -> Optional.ofNullable(c.template),
        ItemStackModifier.STREAM_CODEC.apply(ByteBufCodecs.list()), c -> c.modifiers,
        ItemStackProvider::new
    );

    private static final ItemStackProvider EMPTY = of(ItemStack.EMPTY);
    private static final ItemStackProvider COPY_INPUT = of(ItemStack.EMPTY, CopyInputModifier.INSTANCE);

    public static ItemStackProvider empty()
    {
        return EMPTY;
    }

    public static ItemStackProvider copyInput()
    {
        return COPY_INPUT;
    }

    public static ItemStackProvider of(ItemStackTemplate template)
    {
        return new ItemStackProvider(template, List.of());
    }

    public static ItemStackProvider of(ItemLike item)
    {
        return new ItemStackProvider(new ItemStackTemplate(item.asItem()), List.of());
    }

    public static ItemStackProvider of(ItemLike item, ItemStackModifier... modifiers)
    {
        return of(item, 1, List.of(modifiers));
    }

    public static ItemStackProvider of(ItemLike item, int count)
    {
        return of(item, count, List.of());
    }

    public static ItemStackProvider of(ItemLike item, int count, List<ItemStackModifier> modifiers)
    {
        return new ItemStackProvider(new ItemStackTemplate(item.asItem(), count), modifiers);
    }

    public static ItemStackProvider of(ItemStack stack)
    {
        return of(stack, List.of());
    }

    public static ItemStackProvider of(ItemStack stack, ItemStackModifier... modifiers)
    {
        return of(stack, List.of(modifiers));
    }

    public static ItemStackProvider of(ItemStackModifier... modifiers)
    {
        return of(ItemStack.EMPTY, List.of(modifiers));
    }

    public static ItemStackProvider of(ItemStack stack, List<ItemStackModifier> modifiers)
    {
        return new ItemStackProvider(stack, modifiers);
    }

    /**
     * Gets the output stack for this provider, for the given input stack, assuming the input is a single item.
     *
     * @param input The input stack. <strong>Important:</strong> the input stack will be treated as if it has count = 1.
     * @return A new stack, independent of the input stack size.
     */
    public ItemStack getSingleStack(ItemStack input)
    {
        return getStack(input.copyWithCount(1));
    }

    /**
     * {@link ItemStackProvider#getSingleStack(ItemStack)} but for JEI
     */
    public ItemStack getSingleStackDisplayOnly(ItemStack input)
    {
        return getStack(input.copyWithCount(1), ItemStackModifier.Context.NO_RANDOM_CHANCE);
    }

    /**
     * @param input An input stack, as matched by the ingredient of a recipe using this provider.
     * @return The stacks to display in place of {@code input}, which may be empty if the provider produces no output for it.
     * @see ItemStackModifier#displayInputs(ItemStack)
     */
    public List<ItemStack> displayInputs(ItemStack input)
    {
        List<ItemStack> inputs = List.of(input);
        for (ItemStackModifier modifier : modifiers)
        {
            inputs = inputs.stream().flatMap(stack -> modifier.displayInputs(stack).stream()).toList();
        }
        return inputs;
    }

    /**
     * Gets the output stack from this provider, without taking into consideration the input
     *
     * @return A new stack, possibly invalid if the provider is dependent on the input stack.
     */
    public ItemStack getEmptyStack()
    {
        return getStack(ItemStack.EMPTY, ItemStackModifier.Context.NO_RANDOM_CHANCE);
    }

    /**
     * Gets the output stack from this provider, for the given input stack.
     *
     * @param input The input stack. <strong>Important:</strong> The input stack will be treated as an entire stack, including count, and the
     *              returned stack may be the same count as the input due to the presence of {@link CopyInputModifier}s. If this behavior is
     *              not desired, use {@link #getSingleStack(ItemStack)}.
     * @return A new stack, possibly dependent on the input stack size.
     */
    public ItemStack getStack(ItemStack input)
    {
        return getStack(input, ItemStackModifier.Context.DEFAULT);
    }

    /**
     * {@link ItemStackProvider#getStack(ItemStack)} but for JEI
     */
    public ItemStack getStackDisplayOnly(ItemStack input)
    {
        return getStack(input, ItemStackModifier.Context.NO_RANDOM_CHANCE);
    }

    /**
     * Gets the output stack from this provider, for the given input stack, and allows providing a non-typical
     * context to the provider.
     * @return A new stack, possibly dependent on the input stack
     */
    public ItemStack getStack(ItemStack input, ItemStackModifier.Context context)
    {
        ItemStack output = stack();

        // Since we might need to be able to apply modifiers to the entire output at once, set the count here.
        if (!input.isEmpty())
        {
            output.setCount(output.getCount() * input.getCount());
        }

        for (ItemStackModifier modifier : modifiers)
        {
            output = modifier.apply(output, input, context);
        }
        return output;
    }

    /**
     * @return {@code true} if the item stack provider is dependent on its input in such a way that would render the output meaningless without proper inputs.
     */
    public boolean dependsOnInput()
    {
        for (ItemStackModifier modifier : modifiers)
        {
            if (modifier.dependsOnInput())
            {
                return true;
            }
        }
        return false;
    }
}
