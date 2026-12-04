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
import net.minecraft.server.players.PlayerList;

/* loaded from: client (1).jar:net/minecraft/server/commands/DeOpCommands.class */
public class DeOpCommands {
    private static final SimpleCommandExceptionType ERROR_NOT_OP = new SimpleCommandExceptionType(Component.translatable("commands.deop.failed"));
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_OP_PLAYER_NAMES = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggest(server.getPlayerList().getOpNames(), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("deop").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.argument("targets", GameProfileArgument.gameProfile()).suggests(SUGGEST_OP_PLAYER_NAMES).executes(c -> {
            return deopPlayers((CommandSourceStack) c.getSource(), GameProfileArgument.getGameProfiles(c, "targets"));
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int deopPlayers(final CommandSourceStack source, final Collection<NameAndId> players) throws CommandSyntaxException {
        PlayerList list = source.getServer().getPlayerList();
        int count = 0;
        for (NameAndId player : players) {
            if (list.isOp(player)) {
                list.deop(player);
                count++;
                source.sendSuccess(() -> {
                    return Component.translatable("commands.deop.success", player.name());
                }, true);
            }
        }
        if (count == 0) {
            throw ERROR_NOT_OP.create();
        }
        source.getServer().kickUnlistedPlayers();
        return count;
    }
}
