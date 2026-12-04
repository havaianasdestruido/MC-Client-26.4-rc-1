package net.minecraft.server.commands;

import com.google.common.net.InetAddresses;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.List;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.IpBanList;
import net.minecraft.server.players.IpBanListEntry;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/BanIpCommands.class */
public class BanIpCommands {
    private static final SimpleCommandExceptionType ERROR_INVALID_IP = new SimpleCommandExceptionType(Component.translatable("commands.banip.invalid"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.banip.failed"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ban-ip").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.argument(JigsawBlockEntity.TARGET, StringArgument.word()).executes(c -> {
            return banIpOrName((CommandSourceStack) c.getSource(), StringArgument.getString(c, JigsawBlockEntity.TARGET), null);
        }).then(Commands.argument("reason", MessageArgument.message()).executes(c2 -> {
            return banIpOrName((CommandSourceStack) c2.getSource(), StringArgument.getString(c2, JigsawBlockEntity.TARGET), MessageArgument.getMessage(c2, "reason"));
        }))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int banIpOrName(final CommandSourceStack source, final String target, final Component reason) throws CommandSyntaxException {
        if (InetAddresses.isInetAddress(target)) {
            return banIp(source, target, reason);
        }
        ServerPlayer player = source.getServer().getPlayerList().getPlayerByName(target);
        if (player != null) {
            return banIp(source, player.getIpAddress(), reason);
        }
        throw ERROR_INVALID_IP.create();
    }

    private static int banIp(final CommandSourceStack source, final String ip, final Component reason) throws CommandSyntaxException {
        IpBanList list = source.getServer().getPlayerList().getIpBans();
        if (list.isBanned(ip)) {
            throw ERROR_ALREADY_BANNED.create();
        }
        List<ServerPlayer> players = source.getServer().getPlayerList().getPlayersWithAddress(ip);
        IpBanListEntry entry = new IpBanListEntry(ip, null, source.getTextName(), null, reason == null ? null : reason.getString());
        list.add(entry);
        source.sendSuccess(() -> {
            return Component.translatable("commands.banip.success", ip, entry.getReasonMessage());
        }, true);
        if (!players.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.banip.info", Integer.valueOf(players.size()), EntitySelector.joinNames(players));
            }, true);
        }
        for (ServerPlayer player : players) {
            player.connection.disconnect(Component.translatable("multiplayer.disconnect.ip_banned"));
        }
        return players.size();
    }
}
