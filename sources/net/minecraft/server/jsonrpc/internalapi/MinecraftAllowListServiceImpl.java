package net.minecraft.server.jsonrpc.internalapi;

import java.util.Collection;
import java.util.Objects;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserWhiteListEntry;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/internalapi/MinecraftAllowListServiceImpl.class */
public class MinecraftAllowListServiceImpl implements MinecraftAllowListService {
    private final NotificationManager notificationManager;
    private final JsonRpcLogger jsonrpcLogger;

    public MinecraftAllowListServiceImpl(final NotificationManager notificationManager, final JsonRpcLogger jsonrpcLogger) {
        this.notificationManager = notificationManager;
        this.jsonrpcLogger = jsonrpcLogger;
    }

    private DedicatedServer server() {
        return (DedicatedServer) Objects.requireNonNull(this.notificationManager.server());
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftAllowListService
    public Collection<UserWhiteListEntry> getEntries() {
        return server().getPlayerList().getWhiteList().getEntries();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftAllowListService
    public boolean add(final UserWhiteListEntry infos, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Add player '{}' to allowlist", infos.getUser());
        return server().getPlayerList().getWhiteList().add(infos);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftAllowListService
    public void clear(final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Clear allowlist", new Object[0]);
        server().getPlayerList().getWhiteList().clear();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftAllowListService
    public void remove(final NameAndId nameAndId, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Remove player '{}' from allowlist", nameAndId);
        server().getPlayerList().getWhiteList().remove(nameAndId);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftAllowListService
    public void kickUnlistedPlayers(final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Kick unlisted players", new Object[0]);
        server().kickUnlistedPlayers();
    }
}
