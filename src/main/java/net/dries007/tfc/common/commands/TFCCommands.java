/*
 * Licensed under the EUPL, Version 1.2.
 * You may obtain a copy of the Licence at:
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 */

package net.dries007.tfc.common.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

@SuppressWarnings("unused")
public final class TFCCommands
{
    private static final String DISABLED = "tfc.commands.disabled_by_tfc";

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context)
    {
        dispatcher.register(Commands.literal("tfc")
            .then(ClearWorldCommand.create())
            .then(PlayerCommand.create())
            .then(CountBlockCommand.create(context))
            .then(PropickCommand.create())
            .then(AddTrimCommand.create(context)));

        dispatcher.getRoot().getChildren().removeIf(node -> node.getName().equals("time") || node.getName().equals("weather"));
        dispatcher.register(TimeCommand.create());
        dispatcher.register(WeatherCommand.create());

        dispatcher.getRoot().getChild("neoforge").getChildren().removeIf(node -> node.getName().equals("day"));
        dispatcher.register(Commands.literal("neoforge")
            .then(Commands.literal("day")
                .executes(c -> { c.getSource().sendFailure(Component.translatable(DISABLED, "/time")); return 0; })));

        dispatcher.getRoot().getChild("gamerule").getChildren().removeIf(node -> node.getName().equals("doDaylightCycle"));
        dispatcher.register(Commands.literal("gamerule")
            .then(Commands.literal("doDaylightCycle")
                .executes(c -> { c.getSource().sendFailure(Component.translatable(DISABLED, "/time set dayLength")); return 0; })));
    }
}
