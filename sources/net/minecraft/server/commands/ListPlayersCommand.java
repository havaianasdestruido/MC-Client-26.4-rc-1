package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import java.util.List;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

/* loaded from: client (1).jar:net/minecraft/server/commands/ListPlayersCommand.class */
public class ListPlayersCommand {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("list").executes(c -> {
            return listPlayers((CommandSourceStack) c.getSource());
        }).then(Commands.literal("uuids").executes(c2 -> {
            return listPlayersWithUuids((CommandSourceStack) c2.getSource());
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listPlayers(final CommandSourceStack source) {
        return format(source, (v0) -> {
            return v0.getDisplayName();
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listPlayersWithUuids(final CommandSourceStack source) {
        return format(source, player -> {
            return Component.translatable("commands.list.nameAndId", player.getName(), Component.translationArg(player.getGameProfile().id()));
        });
    }

    private static int format(final CommandSourceStack source, final Function<ServerPlayer, Component> formatter) {
        PlayerList playerList = source.getServer().getPlayerList();
        List<ServerPlayer> players = playerList.getPlayers();
        Component listComponent = ComponentUtils.formatList(players, formatter);
        source.sendSuccess(() -> {
            return Component.translatable("commands.list.players", Integer.valueOf(players.size()), Integer.valueOf(playerList.getMaxPlayers()), listComponent);
        }, false);
        return players.size();
    }
}
