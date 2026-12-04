package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Stopwatch;
import net.minecraft.world.Stopwatches;

/* loaded from: client (1).jar:net/minecraft/server/commands/StopwatchCommand.class */
public class StopwatchCommand {
    private static final DynamicCommandExceptionType ERROR_ALREADY_EXISTS = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.stopwatch.already_exists", id);
    });
    public static final DynamicCommandExceptionType ERROR_DOES_NOT_EXIST = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("commands.stopwatch.does_not_exist", id);
    });
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_STOPWATCHES = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggestResource(server.getStopwatches().ids(), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("stopwatch").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("create").then(Commands.argument("id", IdentifierArgument.id()).executes(c -> {
            return createStopwatch((CommandSourceStack) c.getSource(), IdentifierArgument.getId(c, "id"));
        }))).then(Commands.literal("query").then(Commands.argument("id", IdentifierArgument.id()).suggests(SUGGEST_STOPWATCHES).then(Commands.argument("scale", DoubleArgument.doubleArg()).executes(c2 -> {
            return queryStopwatch((CommandSourceStack) c2.getSource(), IdentifierArgument.getId(c2, "id"), DoubleArgument.getDouble(c2, "scale"));
        })).executes(c3 -> {
            return queryStopwatch((CommandSourceStack) c3.getSource(), IdentifierArgument.getId(c3, "id"), 1.0d);
        }))).then(Commands.literal("restart").then(Commands.argument("id", IdentifierArgument.id()).suggests(SUGGEST_STOPWATCHES).executes(c4 -> {
            return restartStopwatch((CommandSourceStack) c4.getSource(), IdentifierArgument.getId(c4, "id"));
        }))).then(Commands.literal("remove").then(Commands.argument("id", IdentifierArgument.id()).suggests(SUGGEST_STOPWATCHES).executes(c5 -> {
            return removeStopwatch((CommandSourceStack) c5.getSource(), IdentifierArgument.getId(c5, "id"));
        }))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int createStopwatch(final CommandSourceStack source, final Identifier id) throws CommandSyntaxException {
        MinecraftServer server = source.getServer();
        Stopwatches stopwatches = server.getStopwatches();
        Stopwatch now = new Stopwatch(Stopwatches.currentTime());
        if (!stopwatches.add(id, now)) {
            throw ERROR_ALREADY_EXISTS.create(id);
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.stopwatch.create.success", Component.translationArg(id));
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int queryStopwatch(final CommandSourceStack source, final Identifier id, final double scale) throws CommandSyntaxException {
        MinecraftServer server = source.getServer();
        Stopwatches stopwatches = server.getStopwatches();
        Stopwatch stopwatch = stopwatches.get(id);
        if (stopwatch == null) {
            throw ERROR_DOES_NOT_EXIST.create(id);
        }
        long currentTime = Stopwatches.currentTime();
        double elapsedSeconds = stopwatch.elapsedSeconds(currentTime);
        source.sendSuccess(() -> {
            return Component.translatable("commands.stopwatch.query", Component.translationArg(id), Double.valueOf(elapsedSeconds));
        }, true);
        return (int) (elapsedSeconds * scale);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int restartStopwatch(final CommandSourceStack source, final Identifier id) throws CommandSyntaxException {
        MinecraftServer server = source.getServer();
        Stopwatches stopwatches = server.getStopwatches();
        if (!stopwatches.update(id, stopwatch -> {
            return new Stopwatch(Stopwatches.currentTime());
        })) {
            throw ERROR_DOES_NOT_EXIST.create(id);
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.stopwatch.restart.success", Component.translationArg(id));
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int removeStopwatch(final CommandSourceStack source, final Identifier id) throws CommandSyntaxException {
        MinecraftServer server = source.getServer();
        Stopwatches stopwatches = server.getStopwatches();
        if (!stopwatches.remove(id)) {
            throw ERROR_DOES_NOT_EXIST.create(id);
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.stopwatch.remove.success", Component.translationArg(id));
        }, true);
        return 1;
    }
}
