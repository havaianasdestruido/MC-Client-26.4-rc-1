package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import java.util.Collection;
import java.util.stream.Stream;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.BanListEntry;
import net.minecraft.server.players.PlayerList;

/* loaded from: client (1).jar:net/minecraft/server/commands/BanListCommands.class */
public class BanListCommands {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("banlist").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).executes(s -> {
            PlayerList players = ((CommandSourceStack) s.getSource()).getServer().getPlayerList();
            return showList((CommandSourceStack) s.getSource(), Stream.concat(players.getBans().getEntries().stream(), players.getIpBans().getEntries().stream()).toList());
        }).then(Commands.literal("ips").executes(s2 -> {
            return showList((CommandSourceStack) s2.getSource(), ((CommandSourceStack) s2.getSource()).getServer().getPlayerList().getIpBans().getEntries());
        })).then(Commands.literal("players").executes(s3 -> {
            return showList((CommandSourceStack) s3.getSource(), ((CommandSourceStack) s3.getSource()).getServer().getPlayerList().getBans().getEntries());
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int showList(final CommandSourceStack source, final Collection<? extends BanListEntry<?>> list) {
        if (list.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.banlist.none");
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.banlist.list", Integer.valueOf(list.size()));
            }, false);
            for (BanListEntry<?> entry : list) {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.banlist.entry", entry.getDisplayName(), entry.getSource(), entry.getReasonMessage());
                }, false);
            }
        }
        return list.size();
    }
}
