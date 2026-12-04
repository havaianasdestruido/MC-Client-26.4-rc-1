package net.minecraft.server.commands;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DialogArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.Holder;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;

/* loaded from: client (1).jar:net/minecraft/server/commands/DebugConfigCommand.class */
public class DebugConfigCommand {
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_PLAYERS_IN_CONFIG_PHASE = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return SuggestionContext.suggest(getUuidsInConfig(server), builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("debugconfig").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.literal(VaultConfig.TAG_NAME).then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.player()).executes(c -> {
            return config((CommandSourceStack) c.getSource(), EntityArgument.getPlayer(c, JigsawBlockEntity.TARGET));
        }))).then(Commands.literal("unconfig").then(Commands.argument(JigsawBlockEntity.TARGET, UuidArgument.uuid()).suggests(SUGGEST_PLAYERS_IN_CONFIG_PHASE).executes(c2 -> {
            return unconfig((CommandSourceStack) c2.getSource(), UuidArgument.getUuid(c2, JigsawBlockEntity.TARGET));
        }))).then(Commands.literal("dialog").then(Commands.argument(JigsawBlockEntity.TARGET, UuidArgument.uuid()).suggests(SUGGEST_PLAYERS_IN_CONFIG_PHASE).then(Commands.argument("dialog", DialogArgument.dialog()).executes(c3 -> {
            return showDialog((CommandSourceStack) c3.getSource(), UuidArgument.getUuid(c3, JigsawBlockEntity.TARGET), DialogArgument.getDialog(c3, "dialog"));
        })))));
    }

    private static Iterable<String> getUuidsInConfig(final MinecraftServer server) {
        Set<String> result = new HashSet<>();
        for (Connection connection : server.getConnection().getConnections()) {
            PacketListener packetListener = connection.getPacketListener();
            if (packetListener instanceof ServerConfigurationPacketListenerImpl) {
                ServerConfigurationPacketListenerImpl configListener = (ServerConfigurationPacketListenerImpl) packetListener;
                result.add(configListener.getOwner().id().toString());
            }
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int config(final CommandSourceStack source, final ServerPlayer target) {
        GameProfile gameProfile = target.getGameProfile();
        target.connection.switchToConfig();
        source.sendSuccess(() -> {
            return Component.literal("Switched player " + gameProfile.name() + "(" + String.valueOf(gameProfile.id()) + ") to config mode");
        }, false);
        return 1;
    }

    private static ServerConfigurationPacketListenerImpl findConfigPlayer(final MinecraftServer server, final UUID target) {
        for (Connection connection : server.getConnection().getConnections()) {
            PacketListener packetListener = connection.getPacketListener();
            if (packetListener instanceof ServerConfigurationPacketListenerImpl) {
                ServerConfigurationPacketListenerImpl configListener = (ServerConfigurationPacketListenerImpl) packetListener;
                if (configListener.getOwner().id().equals(target)) {
                    return configListener;
                }
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int unconfig(final CommandSourceStack source, final UUID target) {
        ServerConfigurationPacketListenerImpl listener = findConfigPlayer(source.getServer(), target);
        if (listener != null) {
            listener.returnToWorld();
            return 1;
        }
        source.sendFailure(Component.literal("Can't find player to unconfig"));
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int showDialog(final CommandSourceStack source, final UUID target, final Holder<Dialog> dialog) {
        ServerConfigurationPacketListenerImpl listener = findConfigPlayer(source.getServer(), target);
        if (listener != null) {
            listener.send(new ClientboundShowDialogPacket(dialog));
            return 1;
        }
        source.sendFailure(Component.literal("Can't find player to talk to"));
        return 0;
    }
}
