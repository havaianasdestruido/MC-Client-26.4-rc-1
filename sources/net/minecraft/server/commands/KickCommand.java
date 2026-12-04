package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/* loaded from: client (1).jar:net/minecraft/server/commands/KickCommand.class */
public class KickCommand {
    private static final SimpleCommandExceptionType ERROR_KICKING_OWNER = new SimpleCommandExceptionType(Component.translatable("commands.kick.owner.failed"));
    private static final SimpleCommandExceptionType ERROR_SINGLEPLAYER = new SimpleCommandExceptionType(Component.translatable("commands.kick.singleplayer.failed"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("kick").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.argument("targets", EntityArgument.players()).executes(c -> {
            return kickPlayers((CommandSourceStack) c.getSource(), EntityArgument.getPlayers(c, "targets"), Component.translatable("multiplayer.disconnect.kicked"));
        }).then(Commands.argument("reason", MessageArgument.message()).executes(c2 -> {
            return kickPlayers((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, "targets"), MessageArgument.getMessage(c2, "reason"));
        }))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int kickPlayers(final CommandSourceStack source, final Collection<ServerPlayer> players, final Component reason) throws CommandSyntaxException {
        if (!source.getServer().isPublished()) {
            throw ERROR_SINGLEPLAYER.create();
        }
        int count = 0;
        for (ServerPlayer player : players) {
            if (!source.getServer().isSingleplayerOwner(player.nameAndId())) {
                player.connection.disconnect(reason);
                source.sendSuccess(() -> {
                    return Component.translatable("commands.kick.success", player.getDisplayName(), reason);
                }, true);
                count++;
            }
        }
        if (count == 0) {
            throw ERROR_KICKING_OWNER.create();
        }
        return count;
    }
}
