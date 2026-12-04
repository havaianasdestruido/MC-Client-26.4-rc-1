package net.minecraft.server.jsonrpc.internalapi;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.players.NameAndId;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/internalapi/MinecraftPlayerListServiceImpl.class */
public class MinecraftPlayerListServiceImpl implements MinecraftPlayerListService {
    private final NotificationManager notificationManager;
    private final JsonRpcLogger jsonRpcLogger;

    public MinecraftPlayerListServiceImpl(final NotificationManager notificationManager, final JsonRpcLogger jsonRpcLogger) {
        this.notificationManager = notificationManager;
        this.jsonRpcLogger = jsonRpcLogger;
    }

    private DedicatedServer server() {
        return (DedicatedServer) Objects.requireNonNull(this.notificationManager.server());
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService
    public List<ServerPlayer> getPlayers() {
        return server().getPlayerList().getPlayers();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService
    public ServerPlayer getPlayer(final UUID uuid) {
        return server().getPlayerList().getPlayer(uuid);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService
    public Optional<NameAndId> fetchUserByName(final String name) {
        return server().services().nameToIdCache().get(name);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService
    public Optional<NameAndId> fetchUserById(final UUID id) {
        return Optional.ofNullable(server().services().sessionService().fetchProfile(id, true)).map(profile -> {
            return new NameAndId(profile.profile());
        });
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService
    public Optional<NameAndId> getCachedUserById(final UUID id) {
        return server().services().nameToIdCache().get(id);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService
    public Optional<ServerPlayer> getPlayer(final Optional<UUID> id, final Optional<String> name) {
        if (id.isPresent()) {
            return Optional.ofNullable(server().getPlayerList().getPlayer(id.get()));
        }
        if (name.isPresent()) {
            return Optional.ofNullable(server().getPlayerList().getPlayerByName(name.get()));
        }
        return Optional.empty();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService
    public List<ServerPlayer> getPlayersWithAddress(final String ip) {
        return server().getPlayerList().getPlayersWithAddress(ip);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService
    public void remove(final ServerPlayer serverPlayer, final ClientInfo clientInfo) {
        server().getPlayerList().remove(serverPlayer);
        this.jsonRpcLogger.log(clientInfo, "Remove player '{}'", serverPlayer.getPlainTextName());
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService
    public ServerPlayer getPlayerByName(final String name) {
        return server().getPlayerList().getPlayerByName(name);
    }
}
