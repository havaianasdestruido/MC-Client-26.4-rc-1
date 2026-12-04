package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserBanList;

/* loaded from: client (1).jar:net/minecraft/server/commands/PardonCommand.class */
public class PardonCommand {
    private static final SimpleCommandExceptionType ERROR_NOT_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.pardon.failed"));
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_BANNED_PLAYER = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggest(server.getPlayerList().getBans().getUserList(), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("pardon").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.argument("targets", GameProfileArgument.gameProfile()).suggests(SUGGEST_BANNED_PLAYER).executes(c -> {
            return pardonPlayers((CommandSourceStack) c.getSource(), GameProfileArgument.getGameProfiles(c, "targets"));
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int pardonPlayers(final CommandSourceStack source, final Collection<NameAndId> players) throws CommandSyntaxException {
        UserBanList list = source.getServer().getPlayerList().getBans();
        int count = 0;
        for (NameAndId player : players) {
            if (list.isBanned(player)) {
                list.remove(player);
                count++;
                source.sendSuccess(() -> {
                    return Component.translatable("commands.pardon.success", Component.literal(player.name()));
                }, true);
            }
        }
        if (count == 0) {
            throw ERROR_NOT_BANNED.create();
        }
        return count;
    }
}
