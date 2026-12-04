package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.MacroFunction;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.timers.FunctionCallback;
import net.minecraft.world.level.timers.FunctionTagCallback;
import net.minecraft.world.level.timers.TimerQueue;

/* loaded from: client (1).jar:net/minecraft/server/commands/ScheduleCommand.class */
public class ScheduleCommand {
    private static final SimpleCommandExceptionType ERROR_SAME_TICK = new SimpleCommandExceptionType(Component.translatable("commands.schedule.same_tick"));
    private static final DynamicCommandExceptionType ERROR_CANT_REMOVE = new DynamicCommandExceptionType(s -> {
        return Component.translatableEscape("commands.schedule.cleared.failure", s);
    });
    private static final SimpleCommandExceptionType ERROR_MACRO = new SimpleCommandExceptionType(Component.translatableEscape("commands.schedule.macro", new Object[0]));
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_SCHEDULE = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggestResource((Stream<Identifier>) server.getScheduledEvents().getEventsIds().stream().map(Identifier::parse), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("schedule").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("function").then(Commands.argument("function", FunctionArgument.functions()).suggests(FunctionCommand.SUGGEST_FUNCTION).then(Commands.argument("time", TimeArgument.time(0)).executes(c -> {
            return schedule((CommandSourceStack) c.getSource(), FunctionArgument.getFunctionOrTag(c, "function"), IntegerArgument.getInteger(c, "time"), true);
        }).then(Commands.literal("append").executes(c2 -> {
            return schedule((CommandSourceStack) c2.getSource(), FunctionArgument.getFunctionOrTag(c2, "function"), IntegerArgument.getInteger(c2, "time"), false);
        })).then(Commands.literal("replace").executes(c3 -> {
            return schedule((CommandSourceStack) c3.getSource(), FunctionArgument.getFunctionOrTag(c3, "function"), IntegerArgument.getInteger(c3, "time"), true);
        }))))).then(Commands.literal("clear").then(Commands.argument("function", IdentifierArgument.id()).suggests(SUGGEST_SCHEDULE).executes(c4 -> {
            return remove((CommandSourceStack) c4.getSource(), IdentifierArgument.getId(c4, "function"));
        }))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int schedule(final CommandSourceStack source, final Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> callback, final int time, final boolean replace) throws CommandSyntaxException {
        if (time == 0) {
            throw ERROR_SAME_TICK.create();
        }
        long tickTime = source.getLevel().getGameTime() + time;
        Identifier callbackId = (Identifier) callback.getFirst();
        TimerQueue<MinecraftServer> queue = source.getServer().getScheduledEvents();
        Optional<CommandFunction<CommandSourceStack>> function = ((Either) callback.getSecond()).left();
        if (function.isPresent()) {
            if (function.get() instanceof MacroFunction) {
                throw ERROR_MACRO.create();
            }
            String scheduleId = callbackId.toString();
            if (replace) {
                queue.remove(scheduleId);
            }
            queue.schedule(scheduleId, tickTime, new FunctionCallback(callbackId));
            source.sendSuccess(() -> {
                return Component.translatable("commands.schedule.created.function", Component.translationArg(callbackId), Integer.valueOf(time), Long.valueOf(tickTime));
            }, true);
        } else {
            String scheduleId2 = "#" + String.valueOf(callbackId);
            if (replace) {
                queue.remove(scheduleId2);
            }
            queue.schedule(scheduleId2, tickTime, new FunctionTagCallback(callbackId));
            source.sendSuccess(() -> {
                return Component.translatable("commands.schedule.created.tag", Component.translationArg(callbackId), Integer.valueOf(time), Long.valueOf(tickTime));
            }, true);
        }
        return Math.floorMod(tickTime, Integer.MAX_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int remove(final CommandSourceStack source, final Identifier id) throws CommandSyntaxException {
        String stringId = id.toString();
        int count = source.getServer().getScheduledEvents().remove(stringId);
        if (count == 0) {
            throw ERROR_CANT_REMOVE.create(stringId);
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.schedule.cleared.success", Integer.valueOf(count), stringId);
        }, true);
        return count;
    }
}
