package net.minecraft.server.jsonrpc.internalapi;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.notifications.NotificationManager;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/internalapi/MinecraftServerStateServiceImpl.class */
public class MinecraftServerStateServiceImpl implements MinecraftServerStateService {
    private final NotificationManager notificationManager;
    private final JsonRpcLogger jsonrpcLogger;

    public MinecraftServerStateServiceImpl(final NotificationManager notificationManager, final JsonRpcLogger jsonrpcLogger) {
        this.notificationManager = notificationManager;
        this.jsonrpcLogger = jsonrpcLogger;
    }

    private DedicatedServer server() {
        return (DedicatedServer) Objects.requireNonNull(this.notificationManager.server());
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerStateService
    public boolean isReady() {
        MinecraftServer server = this.notificationManager.server();
        return server != null && server.isReady();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerStateService
    public boolean saveEverything(final boolean suppressLogs, final boolean flush, final boolean force, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Save everything. SuppressLogs: {}, flush: {}, force: {}", Boolean.valueOf(suppressLogs), Boolean.valueOf(flush), Boolean.valueOf(force));
        return server().saveEverything(suppressLogs, flush, force);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerStateService
    public void halt(final boolean waitForShutdown, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Halt server. WaitForShutdown: {}", Boolean.valueOf(waitForShutdown));
        server().halt(waitForShutdown);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerStateService
    public void sendSystemMessage(final Component message, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Send system message: '{}'", message.getString());
        server().sendSystemMessage(message);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerStateService
    public void sendSystemMessage(final Component message, final boolean overlay, final Collection<ServerPlayer> players, final ClientInfo clientInfo) {
        List<String> playerNames = players.stream().map((v0) -> {
            return v0.getPlainTextName();
        }).toList();
        this.jsonrpcLogger.log(clientInfo, "Send system message to '{}' players (overlay: {}): '{}'", Integer.valueOf(playerNames.size()), Boolean.valueOf(overlay), message.getString());
        for (ServerPlayer player : players) {
            if (overlay) {
                player.sendOverlayMessage(message);
            } else {
                player.sendSystemMessage(message);
            }
        }
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerStateService
    public void broadcastSystemMessage(final Component message, final boolean overlay, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Broadcast system message (overlay: {}): '{}'", Boolean.valueOf(overlay), message.getString());
        for (ServerPlayer player : server().getPlayerList().getPlayers()) {
            if (overlay) {
                player.sendOverlayMessage(message);
            } else {
                player.sendSystemMessage(message);
            }
        }
    }
}
