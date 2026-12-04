package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;

/* loaded from: client (1).jar:net/minecraft/server/commands/TransferCommand.class */
public class TransferCommand {
    private static final SimpleCommandExceptionType ERROR_NO_PLAYERS = new SimpleCommandExceptionType(Component.translatable("commands.transfer.error.no_players"));
    private static final CommandResponseTracker.MessagesWithArgs<ServerPlayer, String, Integer> RESPONSE_TRANSFER = CommandResponseTracker.messages(ERROR_NO_PLAYERS, player, i, hostname, port -> {
        return Component.translatable("commands.transfer.success.single", player.getDisplayName(), hostname, port);
    }, playerCount, totalValue, hostname2, port2 -> {
        return Component.translatable("commands.transfer.success.multiple", Integer.valueOf(playerCount), hostname2, port2);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("transfer").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.argument("hostname", StringArgument.string()).executes(c -> {
            return transfer((CommandSourceStack) c.getSource(), StringArgument.getString(c, "hostname"), SharedConstants.DEFAULT_MINECRAFT_PORT, List.of(((CommandSourceStack) c.getSource()).getPlayerOrException()));
        }).then(Commands.argument("port", IntegerArgument.integer(1, 65535)).executes(c2 -> {
            return transfer((CommandSourceStack) c2.getSource(), StringArgument.getString(c2, "hostname"), IntegerArgument.getInteger(c2, "port"), List.of(((CommandSourceStack) c2.getSource()).getPlayerOrException()));
        }).then(Commands.argument("players", EntityArgument.players()).executes(c3 -> {
            return transfer((CommandSourceStack) c3.getSource(), StringArgument.getString(c3, "hostname"), IntegerArgument.getInteger(c3, "port"), EntityArgument.getPlayers(c3, "players"));
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int transfer(final CommandSourceStack source, final String hostname, final int port, final Collection<ServerPlayer> players) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            player.connection.send(new ClientboundTransferPacket(hostname, port, Map.of()));
            tracker.track(player);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArgs<? super ServerPlayer, CommandResponseTracker.MessagesWithArgs<ServerPlayer, String, Integer>, String>) RESPONSE_TRANSFER, (CommandResponseTracker.MessagesWithArgs<ServerPlayer, String, Integer>) hostname, (String) Integer.valueOf(port));
    }
}
