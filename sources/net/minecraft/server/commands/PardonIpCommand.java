package net.minecraft.server.commands;

import com.google.common.net.InetAddresses;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.IpBanList;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/PardonIpCommand.class */
public class PardonIpCommand {
    private static final SimpleCommandExceptionType ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("commands.pardonip.invalid"));
    private static final SimpleCommandExceptionType ERROR_NOT_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.pardonip.failed"));
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_BANNED_PLAYER = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggest(server.getPlayerList().getIpBans().getUserList(), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("pardon-ip").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.argument(JigsawBlockEntity.TARGET, StringArgument.word()).suggests(SUGGEST_BANNED_PLAYER).executes(c -> {
            return unban((CommandSourceStack) c.getSource(), StringArgument.getString(c, JigsawBlockEntity.TARGET));
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int unban(final CommandSourceStack source, final String ip) throws CommandSyntaxException {
        if (!InetAddresses.isInetAddress(ip)) {
            throw ERROR_INVALID.create();
        }
        IpBanList bans = source.getServer().getPlayerList().getIpBans();
        if (!bans.isBanned(ip)) {
            throw ERROR_NOT_BANNED.create();
        }
        bans.remove(ip);
        source.sendSuccess(() -> {
            return Component.translatable("commands.pardonip.success", ip);
        }, true);
        return 1;
    }
}
