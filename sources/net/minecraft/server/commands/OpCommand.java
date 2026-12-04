package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.stream.Stream;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;

/* loaded from: client (1).jar:net/minecraft/server/commands/OpCommand.class */
public class OpCommand {
    private static final SimpleCommandExceptionType ERROR_ALREADY_OP = new SimpleCommandExceptionType(Component.translatable("commands.op.failed"));
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_NON_OP_PLAYERS = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        PlayerList list = server.getPlayerList();
        return SuggestionContext.suggest((Stream<String>) list.getPlayers().stream().filter(player -> {
            return !list.isOp(player.nameAndId());
        }).map(pl -> {
            return pl.getGameProfile().name();
        }), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("op").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.argument("targets", GameProfileArgument.gameProfile()).suggests(SUGGEST_NON_OP_PLAYERS).executes(c -> {
            return opPlayers((CommandSourceStack) c.getSource(), GameProfileArgument.getGameProfiles(c, "targets"));
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int opPlayers(final CommandSourceStack source, final Collection<NameAndId> players) throws CommandSyntaxException {
        PlayerList list = source.getServer().getPlayerList();
        int count = 0;
        for (NameAndId player : players) {
            if (!list.isOp(player)) {
                list.op(player);
                count++;
                source.sendSuccess(() -> {
                    return Component.translatable("commands.op.success", player.name());
                }, true);
            }
        }
        if (count == 0) {
            throw ERROR_ALREADY_OP.create();
        }
        return count;
    }
}
