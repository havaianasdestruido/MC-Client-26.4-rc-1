package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameType;

/* loaded from: client (1).jar:net/minecraft/server/commands/DefaultGameModeCommands.class */
public class DefaultGameModeCommands {
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("defaultgamemode").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument("gamemode", GameModeArgument.gameMode()).executes(c -> {
            return setMode((CommandSourceStack) c.getSource(), GameModeArgument.getGameMode(c, "gamemode"));
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setMode(final CommandSourceStack source, final GameType type) {
        MinecraftServer server = source.getServer();
        server.setDefaultGameType(type);
        int count = server.enforceGameTypeForPlayers(server.getForcedGameType());
        source.sendSuccess(() -> {
            return Component.translatable("commands.defaultgamemode.success", type.getLongDisplayName());
        }, true);
        return count;
    }
}
