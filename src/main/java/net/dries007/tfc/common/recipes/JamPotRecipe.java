/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.recipes;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.Recipe;


import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.IPotInventory;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.recipes.outputs.PotOutput;
import net.dries007.tfc.util.tooltip.BlockEntityTooltip;
import net.dries007.tfc.util.tooltip.BlockEntityTooltips;
import net.dries007.tfc.util.Helpers;

public class JamPotRecipe extends PotRecipe
{
    public static final MapCodec<JamPotRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        PotRecipe.CODEC.forGetter(c -> c),
        ItemStackTemplate.CODEC.fieldOf("unsealed_result").forGetter(c -> c.jarredStack),
        ItemStackTemplate.CODEC.fieldOf("sealed_result").forGetter(c -> c.jarredStackWithLid),
        Identifier.CODEC.fieldOf("texture").forGetter(c -> c.texture)
    ).apply(i, JamPotRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, JamPotRecipe> STREAM_CODEC = StreamCodec.composite(
        PotRecipe.STREAM_CODEC, c -> c,
        ItemStackTemplate.STREAM_CODEC, c -> c.jarredStack,
        ItemStackTemplate.STREAM_CODEC, c -> c.jarredStackWithLid,
        Identifier.STREAM_CODEC, c -> c.texture,
        JamPotRecipe::new
    );

    public static final PotOutput.OutputType OUTPUT_TYPE = input -> {
        ItemStack stack = PotOutput.readItemStack(input, "unsealed_result");
        ItemStack stack2 = PotOutput.readItemStack(input, "sealed_result");
        Identifier texture = Helpers.identifier(input.getStringOr("texture", ""));
        return new JamPotRecipe.JamOutput(stack, stack2, texture);
    };

    private final ItemStackTemplate jarredStack;
    private final ItemStackTemplate jarredStackWithLid;
    private final Identifier texture;

    public JamPotRecipe(PotRecipe base, ItemStackTemplate jarredStack, ItemStackTemplate jarredStackWithLid, Identifier texture)
    {
        super(base);
        this.jarredStack = jarredStack;
        this.jarredStackWithLid = jarredStackWithLid;
        this.texture = texture;
    }

    @Override
    public Item getResultItemForName()
    {
        return jarredStackWithLid.item().value();
    }

    @Override
    public ItemStack getResultItem()
    {
        return jarredStackWithLid.create();
    }

    public Identifier getTexture()
    {
        return texture;
    }

    @Override
    public PotOutput getOutput(IPotInventory inventory)
    {
        inventory.clearFluid();
        return new JamOutput(jarredStack.create(), jarredStackWithLid.create(), texture);
    }

    @Override
    public RecipeSerializer<? extends Recipe<IPotInventory>> getSerializer()
    {
        return TFCRecipeSerializers.POT_JAM.get();
    }

    public record JamOutput(ItemStack unsealedStack, ItemStack sealedStack, Identifier texture) implements PotOutput
    {
        @Override
        public boolean isEmpty()
        {
            return unsealedStack.isEmpty() || sealedStack.isEmpty();
        }

        @Override
        public InteractionResult onInteract(IPotInventory entity, Player player, ItemStack clickedWith)
        {
            if (Helpers.isItem(clickedWith, TFCItems.EMPTY_JAR) && !unsealedStack.isEmpty())
            {
                // take the player's empty jar
                clickedWith.shrink(1);
                sealedStack.shrink(1);
                ItemStack output = unsealedStack.split(1);
                if (!player.getInventory().add(output)) player.drop(output, false, Prediction.PREDICTED);
                return InteractionResult.SUCCESS;
            }
            if (Helpers.isItem(clickedWith, TFCTags.Items.EMPTY_JARS_WITH_LID) && !sealedStack.isEmpty())
            {
                // take the player's empty jar
                clickedWith.shrink(1);
                unsealedStack.shrink(1);
                ItemStack output = sealedStack.split(1);
                if (!player.getInventory().add(output)) player.drop(output, false, Prediction.PREDICTED);
                return player.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.PASS;
        }

        @Override
        public Identifier getRenderTexture()
        {
            return texture;
        }

        @Override
        public float getFluidYLevel()
        {
            return Mth.clampedMap(unsealedStack.getCount(), 0, 4, 7f / 16, 10f / 16);
        }

        @Override
        public void write(ValueOutput output)
        {
            PotOutput.writeItemStack(output, "unsealed_result", unsealedStack);
            PotOutput.writeItemStack(output, "sealed_result", sealedStack);
            output.putString("texture", texture.toString());
        }

        @Override
        public OutputType getType()
        {
            return JamPotRecipe.OUTPUT_TYPE;
        }

        @Override
        public BlockEntityTooltip getTooltip()
        {
            return ((level, state, pos, entity, tooltip) -> {
                BlockEntityTooltips.itemWithCount(tooltip, sealedStack);
                FoodCapability.addTooltipInfo(sealedStack, tooltip);
            });
        }
    }
}
