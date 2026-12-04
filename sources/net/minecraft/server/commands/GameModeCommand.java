package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/server/commands/GameModeCommand.class */
public class GameModeCommand {
    public static final PermissionCheck PERMISSION_CHECK = new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("gamemode").requires(Commands.hasPermission(PERMISSION_CHECK)).then(Commands.argument("gamemode", GameModeArgument.gameMode()).executes(c -> {
            return setMode(c, Collections.singleton(((CommandSourceStack) c.getSource()).getPlayerOrException()), GameModeArgument.getGameMode(c, "gamemode"));
        }).then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.players()).executes(c2 -> {
            return setMode(c2, EntityArgument.getPlayers(c2, JigsawBlockEntity.TARGET), GameModeArgument.getGameMode(c2, "gamemode"));
        }))));
    }

    private static void logGamemodeChange(final CommandSourceStack source, final ServerPlayer target, final GameType newType) {
        Component mode = Component.translatable("gameMode." + newType.getName());
        if (source.getEntity() == target) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.gamemode.success.self", mode);
            }, true);
            return;
        }
        if (((Boolean) source.getLevel().getGameRules().get(GameRules.SEND_COMMAND_FEEDBACK)).booleanValue()) {
            target.sendSystemMessage(Component.translatable("gameMode.changed", mode));
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.gamemode.success.other", target.getDisplayName(), mode);
        }, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setMode(final CommandContext<CommandSourceStack> context, final Collection<ServerPlayer> players, final GameType type) {
        int count = 0;
        for (ServerPlayer player : players) {
            if (setGameMode((CommandSourceStack) context.getSource(), player, type)) {
                count++;
            }
        }
        return count;
    }

    public static void setGameMode(final ServerPlayer player, final GameType type) {
        setGameMode(player.createCommandSourceStack(), player, type);
    }

    private static boolean setGameMode(final CommandSourceStack source, final ServerPlayer player, final GameType type) {
        if (player.setGameMode(type)) {
            logGamemodeChange(source, player, type);
            return true;
        }
        return false;
    }
}
