package net.minecraft.server.jsonrpc.internalapi;

import java.util.Objects;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/internalapi/MinecraftServerSettingsServiceImpl.class */
public class MinecraftServerSettingsServiceImpl implements MinecraftServerSettingsService {
    private final NotificationManager notificationManager;
    private final JsonRpcLogger jsonrpcLogger;

    public MinecraftServerSettingsServiceImpl(final NotificationManager notificationManager, final JsonRpcLogger jsonrpcLogger) {
        this.notificationManager = notificationManager;
        this.jsonrpcLogger = jsonrpcLogger;
    }

    private DedicatedServer server() {
        return (DedicatedServer) Objects.requireNonNull(this.notificationManager.server());
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean isAutoSave() {
        return server().isAutoSave();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean setAutoSave(final boolean enabled, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update autosave from {} to {}", Boolean.valueOf(isAutoSave()), Boolean.valueOf(enabled));
        server().setAutoSave(enabled);
        return isAutoSave();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public Difficulty getDifficulty() {
        return server().getWorldData().getDifficulty();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public Difficulty setDifficulty(final Difficulty difficulty, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update difficulty from '{}' to '{}'", getDifficulty(), difficulty);
        server().setDifficulty(difficulty);
        return getDifficulty();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean isEnforceWhitelist() {
        return server().isEnforceWhitelist();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean setEnforceWhitelist(final boolean enforce, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update enforce allowlist from {} to {}", Boolean.valueOf(isEnforceWhitelist()), Boolean.valueOf(enforce));
        server().setEnforceWhitelist(enforce);
        server().kickUnlistedPlayers();
        return isEnforceWhitelist();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean isUsingWhitelist() {
        return server().isUsingWhitelist();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean setUsingWhitelist(final boolean use, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update using allowlist from {} to {}", Boolean.valueOf(isUsingWhitelist()), Boolean.valueOf(use));
        server().setUsingWhitelist(use);
        server().kickUnlistedPlayers();
        return isUsingWhitelist();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int getMaxPlayers() {
        return server().getMaxPlayers();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int setMaxPlayers(final int maxPlayers, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update max players from {} to {}", Integer.valueOf(getMaxPlayers()), Integer.valueOf(maxPlayers));
        server().setMaxPlayers(maxPlayers);
        return getMaxPlayers();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int getPauseWhenEmptySeconds() {
        return server().pauseWhenEmptySeconds();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int setPauseWhenEmptySeconds(final int emptySeconds, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update pause when empty from {} seconds to {} seconds", Integer.valueOf(getPauseWhenEmptySeconds()), Integer.valueOf(emptySeconds));
        server().setPauseWhenEmptySeconds(emptySeconds);
        return getPauseWhenEmptySeconds();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int getPlayerIdleTimeout() {
        return server().playerIdleTimeout();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int setPlayerIdleTimeout(final int idleTime, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update player idle timeout from {} minutes to {} minutes", Integer.valueOf(getPlayerIdleTimeout()), Integer.valueOf(idleTime));
        server().setPlayerIdleTimeout(idleTime);
        return getPlayerIdleTimeout();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean allowFlight() {
        return server().allowFlight();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean setAllowFlight(final boolean allow, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update allow flight from {} to {}", Boolean.valueOf(allowFlight()), Boolean.valueOf(allow));
        server().setAllowFlight(allow);
        return allowFlight();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int getSpawnProtectionRadius() {
        return server().spawnProtectionRadius();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int setSpawnProtectionRadius(final int spawnProtection, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update spawn protection radius from {} to {}", Integer.valueOf(getSpawnProtectionRadius()), Integer.valueOf(spawnProtection));
        server().setSpawnProtectionRadius(spawnProtection);
        return getSpawnProtectionRadius();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public String getMotd() {
        return server().getMotd();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public String setMotd(final String motd, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update MOTD from '{}' to '{}'", getMotd(), motd);
        server().setMotd(motd);
        return getMotd();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean forceGameMode() {
        return server().forceGameMode();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean setForceGameMode(final boolean force, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update force game mode from {} to {}", Boolean.valueOf(forceGameMode()), Boolean.valueOf(force));
        server().setForceGameMode(force);
        return forceGameMode();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public GameType getGameMode() {
        return server().gameMode();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public GameType setGameMode(final GameType gameMode, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update game mode from '{}' to '{}'", getGameMode(), gameMode);
        server().setGameMode(gameMode);
        return getGameMode();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int getViewDistance() {
        return server().viewDistance();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int setViewDistance(final int viewDistance, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update view distance from {} to {}", Integer.valueOf(getViewDistance()), Integer.valueOf(viewDistance));
        server().setViewDistance(viewDistance);
        return getViewDistance();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int getSimulationDistance() {
        return server().simulationDistance();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int setSimulationDistance(final int simulationDistance, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update simulation distance from {} to {}", Integer.valueOf(getSimulationDistance()), Integer.valueOf(simulationDistance));
        server().setSimulationDistance(simulationDistance);
        return getSimulationDistance();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean acceptsTransfers() {
        return server().acceptsTransfers();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean setAcceptsTransfers(final boolean accept, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update accepts transfers from {} to {}", Boolean.valueOf(acceptsTransfers()), Boolean.valueOf(accept));
        server().setAcceptsTransfers(accept);
        return acceptsTransfers();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int getStatusHeartbeatInterval() {
        return server().statusHeartbeatInterval();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int setStatusHeartbeatInterval(final int statusHeartbeatInterval, final ClientInfo clientInfo) {
        if (server().setStatusHeartbeatInterval(statusHeartbeatInterval)) {
            this.jsonrpcLogger.log(clientInfo, "Updated status heartbeat interval from {} to {}", Integer.valueOf(getStatusHeartbeatInterval()), Integer.valueOf(statusHeartbeatInterval));
        } else {
            this.jsonrpcLogger.log(clientInfo, "The heartbeat interval was not updated to the new value of {} seconds as the json rpc server is null or a pre-existing heartbeat failed to get canceled", Integer.valueOf(statusHeartbeatInterval));
        }
        return getStatusHeartbeatInterval();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public LevelBasedPermissionSet getOperatorUserPermissions() {
        return server().operatorUserPermissions();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public LevelBasedPermissionSet setOperatorUserPermissions(final LevelBasedPermissionSet permissions, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update operator user permission level from {} to {}", getOperatorUserPermissions(), permissions.level());
        server().setOperatorUserPermissions(permissions);
        return getOperatorUserPermissions();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean hidesOnlinePlayers() {
        return server().hidesOnlinePlayers();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean setHidesOnlinePlayers(final boolean hide, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update hides online players from {} to {}", Boolean.valueOf(hidesOnlinePlayers()), Boolean.valueOf(hide));
        server().setHidesOnlinePlayers(hide);
        return hidesOnlinePlayers();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean repliesToStatus() {
        return server().repliesToStatus();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public boolean setRepliesToStatus(final boolean enable, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update replies to status from {} to {}", Boolean.valueOf(repliesToStatus()), Boolean.valueOf(enable));
        server().setRepliesToStatus(enable);
        return repliesToStatus();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int getEntityBroadcastRangePercentage() {
        return server().entityBroadcastRangePercentage();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService
    public int setEntityBroadcastRangePercentage(final int percentage, final ClientInfo clientInfo) {
        this.jsonrpcLogger.log(clientInfo, "Update entity broadcast range percentage from {}% to {}%", Integer.valueOf(getEntityBroadcastRangePercentage()), Integer.valueOf(percentage));
        server().setEntityBroadcastRangePercentage(percentage);
        return getEntityBroadcastRangePercentage();
    }
}
