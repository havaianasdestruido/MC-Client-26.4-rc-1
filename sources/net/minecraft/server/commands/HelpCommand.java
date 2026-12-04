package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/server/commands/HelpCommand.class */
public class HelpCommand {
    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.help.failed"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("help").executes(s -> {
            Map<CommandNode<CommandSourceStack>, String> usage = dispatcher.getSmartUsage(dispatcher.getRoot(), (CommandSourceStack) s.getSource());
            for (String line : usage.values()) {
                ((CommandSourceStack) s.getSource()).sendSuccess(() -> {
                    return Component.literal("/" + line);
                }, false);
            }
            return usage.size();
        }).then(Commands.argument("command", StringArgument.greedyString()).executes(s2 -> {
            ParseContext parseContext = ParseContext.of((CommandSourceStack) s2.getSource());
            ParseBox parseBox = ((CommandSourceStack) s2.getSource()).getServer().getCommands().parseBox();
            ParseBox.Result command = parseBox.parse(StringArgument.getString(s2, "command"), parseContext);
            if (command.isEmpty()) {
                throw ERROR_FAILED.create();
            }
            Map<CommandNode<ParseContext>, String> smartUsage = parseBox.getSmartUsage(command, parseContext);
            for (String line : smartUsage.values()) {
                ((CommandSourceStack) s2.getSource()).sendSuccess(() -> {
                    return Component.literal("/" + command.commandString() + " " + line);
                }, false);
            }
            return smartUsage.size();
        })));
    }
}
