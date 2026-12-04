package net.minecraft.server.commands;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;

/* loaded from: client (1).jar:net/minecraft/server/commands/WardenSpawnTrackerCommand.class */
public class WardenSpawnTrackerCommand {
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_SET_LEVEL = CommandResponseTracker.messages(player, i -> {
        return Component.translatable("commands.warden_spawn_tracker.set.success.single", player.getDisplayName());
    }, playerCount, i2 -> {
        return Component.translatable("commands.warden_spawn_tracker.set.success.multiple", Integer.valueOf(playerCount));
    });
    private static final CommandResponseTracker.Messages<ServerPlayer> RESPONSE_RESET = CommandResponseTracker.messages(player, i -> {
        return Component.translatable("commands.warden_spawn_tracker.clear.success.single", player.getDisplayName());
    }, playerCount, i2 -> {
        return Component.translatable("commands.warden_spawn_tracker.clear.success.multiple", Integer.valueOf(playerCount));
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("warden_spawn_tracker").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("clear").executes(c -> {
            return resetTracker((CommandSourceStack) c.getSource(), ImmutableList.of(((CommandSourceStack) c.getSource()).getPlayerOrException()));
        })).then(Commands.literal("set").then(Commands.argument("warning_level", IntegerArgument.integer(0, 4)).executes(c2 -> {
            return setWarningLevel((CommandSourceStack) c2.getSource(), ImmutableList.of(((CommandSourceStack) c2.getSource()).getPlayerOrException()), IntegerArgument.getInteger(c2, "warning_level"));
        }))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setWarningLevel(final CommandSourceStack source, final Collection<ServerPlayer> players, final int warningLevel) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            player.getWardenSpawnTracker().setWarningLevel(warningLevel);
            tracker.track(player);
        }
        return tracker.sendFeedback(source, true, RESPONSE_SET_LEVEL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetTracker(final CommandSourceStack source, final Collection<ServerPlayer> players) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            player.getWardenSpawnTracker().reset();
            tracker.track(player);
        }
        return tracker.sendFeedback(source, true, RESPONSE_RESET);
    }
}
