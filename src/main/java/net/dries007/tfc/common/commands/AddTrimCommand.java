/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.commands;

import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;

import net.dries007.tfc.util.Helpers;


import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.util.Metal;


public class AddTrimCommand
{
    private static final String FAIL_NOT_ARMOR = "tfc.commands.trim.not_armor";
    private static final String FAIL_BAD_MATERIAL = "tfc.commands.trim.bad_material";
    private static final String FAIL_BAD_TEMPLATE = "tfc.commands.trim.bad_template";

    public static LiteralArgumentBuilder<CommandSourceStack> create()
    {
        return Commands.literal("trim").requires(Commands.hasPermission(new PermissionCheck.Require(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS))))
            .then(Commands.argument("material", ItemArgument.item())
                .then(Commands.argument("pattern", ItemArgument.item())
                    .executes(context -> addTrim(context.getSource(), context.getArgument("material", ItemInput.class).item().value(), context.getArgument("pattern", ItemInput.class).item().value(), context.getSource().getPlayerOrException().getMainHandItem()))
                    .then(Commands.argument("metal", StringArgument.word())
                        .suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(
                            java.util.Arrays.stream(Metal.values()).map(Metal::getSerializedName), builder)))
                        .executes(context -> spawnSet(context.getSource(), context.getArgument("material", ItemInput.class).item().value(), context.getArgument("pattern", ItemInput.class).item().value(), Metal.valueOf(StringArgument.getString(context, "metal").toUpperCase(Locale.ROOT))))
                    )
                )
            );
    }

    public static int spawnSet(CommandSourceStack source, Item materialItem, Item patternItem, Metal metal) throws CommandSyntaxException
    {
        if (!metal.allParts())
        {
            source.sendFailure(Component.translatable(FAIL_NOT_ARMOR));
            return 0;
        }
        final Map<Metal.ItemType, ? extends Supplier<Item>> map = TFCItems.METAL_ITEMS.get(metal);
        final ServerPlayer player = source.getPlayerOrException();

        for (Metal.ItemType type : new Metal.ItemType[] {Metal.ItemType.HELMET, Metal.ItemType.CHESTPLATE, Metal.ItemType.GREAVES, Metal.ItemType.BOOTS})
        {
            final ItemStack stack = map.get(type).get().getDefaultInstance();
            addTrim(source, materialItem, patternItem, stack);
            Helpers.giveItemToPlayer(player, stack);
        }

        return Command.SINGLE_SUCCESS;
    }

    public static int addTrim(CommandSourceStack source, Item materialItem, Item patternItem, ItemStack item)
    {
        final Holder<TrimMaterial> material = materialItem.getDefaultInstance().get(DataComponents.PROVIDES_TRIM_MATERIAL);
        final Identifier templateId = BuiltInRegistries.ITEM.getKey(patternItem);
        final Identifier patternId = Identifier.parse(templateId.toString().replace("_armor_trim_smithing_template", ""));
        final ResourceKey<TrimPattern> patternKey = ResourceKey.create(Registries.TRIM_PATTERN, patternId);
        final Optional<Holder.Reference<TrimPattern>> pattern = source.getServer().registryAccess().lookupOrThrow(Registries.TRIM_PATTERN).get(patternKey);
        if (material == null)
        {
            source.sendFailure(Component.translatable(FAIL_BAD_MATERIAL));
            return 0;
        }
        if (pattern.isEmpty())
        {
            source.sendFailure(Component.translatable(FAIL_BAD_TEMPLATE));
            return 0;
        }
        item.set(DataComponents.TRIM, new ArmorTrim(material, pattern.get()));
        return Command.SINGLE_SUCCESS;
    }

}
