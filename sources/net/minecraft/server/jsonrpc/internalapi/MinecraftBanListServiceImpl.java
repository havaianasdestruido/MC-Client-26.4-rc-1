package net.minecraft.server.jsonrpc.internalapi;

import java.util.Collection;
import java.util.Objects;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.players.IpBanListEntry;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserBanListEntry;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/internalapi/MinecraftBanListServiceImpl.class */
public class MinecraftBanListServiceImpl implements MinecraftBanListService {
    private final NotificationManager notificationManager;
    private final JsonRpcLogger jsonrpcLogger;

    public MinecraftBanListServiceImpl(final NotificationManager notificationManager, final JsonRpcLogger jsonrpcLogger) {
        this.notificationManager = notificationManager;
        this.jsonrpcLogger = jsonrpcLogger;
    }

    private DedicatedServer server() {
        return (DedicatedServer) Objects.requireNonNull(this.notificationManager.server());
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftBanListService
    public void addUserBan(final UserBanListEntry ban, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Add player '{}' to banlist. Reason: '{}'", ban.getDisplayName(), ban.getReasonMessage().getString());
        server().getPlayerList().getBans().add(ban);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftBanListService
    public void removeUserBan(final NameAndId nameAndId, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Remove player '{}' from banlist", nameAndId);
        server().getPlayerList().getBans().remove(nameAndId);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftBanListService
    public void clearUserBans(final ClientInfo clientInfo) {
        server().getPlayerList().getBans().clear();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftBanListService
    public Collection<UserBanListEntry> getUserBanEntries() {
        return server().getPlayerList().getBans().getEntries();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftBanListService
    public Collection<IpBanListEntry> getIpBanEntries() {
        return server().getPlayerList().getIpBans().getEntries();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftBanListService
    public void addIpBan(final IpBanListEntry ipBanEntry, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Add ip '{}' to ban list", ipBanEntry.getUser());
        server().getPlayerList().getIpBans().add(ipBanEntry);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftBanListService
    public void clearIpBans(final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Clear ip ban list", new Object[0]);
        server().getPlayerList().getIpBans().clear();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftBanListService
    public void removeIpBan(final String ip, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Remove ip '{}' from ban list", ip);
        server().getPlayerList().getIpBans().remove(ip);
    }
}
