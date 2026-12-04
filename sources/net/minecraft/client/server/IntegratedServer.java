package net.minecraft.client.server;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WorldOptionsScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.players.NameAndId;
import net.minecraft.stats.Stats;
import net.minecraft.util.ModCheck;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/server/IntegratedServer.class */
public class IntegratedServer extends MinecraftServer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MIN_SIM_DISTANCE = 2;
    public static final int MAX_PLAYERS = 8;
    private final Minecraft minecraft;
    private boolean paused;
    private int publishedPort;
    private LanServerPinger lanPinger;
    private UUID uuid;
    private int previousSimulationDistance;
    private volatile List<SimpleGizmoCollector.GizmoInstance> latestTicksGizmos;
    private final SimpleGizmoCollector gizmoCollector;
    private MinecraftServer.MultiplayerScope multiplayerScope;
    private boolean guestCommandAccess;
    private boolean forceGameMode;

    public IntegratedServer(final Thread serverThread, final Minecraft minecraft, final LevelStorageSource.LevelStorageAccess levelStorageAccess, final PackRepository packRepository, final WorldStem worldStem, final Optional<GameRules> gameRules, final Services services, final LevelLoadListener levelLoadListener) {
        super(serverThread, levelStorageAccess, packRepository, worldStem, gameRules, minecraft.getProxy(), minecraft.getFixerUpper(), services, levelLoadListener, false, new NotificationManager(), DEFAULT_MIN_REKEY_TIME_MS);
        this.paused = true;
        this.publishedPort = -1;
        this.previousSimulationDistance = 0;
        this.latestTicksGizmos = new ArrayList();
        this.gizmoCollector = new SimpleGizmoCollector();
        this.multiplayerScope = MinecraftServer.MultiplayerScope.OFF;
        this.guestCommandAccess = false;
        this.forceGameMode = true;
        setSingleplayerProfile(minecraft.getGameProfile());
        setDemo(minecraft.isDemo());
        setPlayerList(new IntegratedPlayerList(this, registries(), this.playerDataStorage));
        this.minecraft = minecraft;
    }

    @Override // net.minecraft.server.MinecraftServer
    protected boolean initServer() {
        LOGGER.info("Starting integrated minecraft server version {}", SharedConstants.getCurrentVersion().name());
        setUsesAuthentication(true);
        loadLevel();
        GameProfile host = getSingleplayerProfile();
        String levelName = getWorldData().getLevelName();
        setMotd(host != null ? host.name() + " - " + levelName : levelName);
        saveEverything(false, true, true);
        return true;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isPaused() {
        return this.paused;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void processPacketsAndTick(final boolean sprinting) {
        Gizmos.TemporaryCollection withCollector = Gizmos.withCollector(this.gizmoCollector);
        try {
            super.processPacketsAndTick(sprinting);
            if (withCollector != null) {
                withCollector.close();
            }
            if (tickRateManager().runsNormally()) {
                this.latestTicksGizmos = this.gizmoCollector.drainGizmos();
            }
        } catch (Throwable th) {
            if (withCollector != null) {
                try {
                    withCollector.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void tickServer(final BooleanSupplier haveTime) {
        boolean wasPaused = this.paused;
        this.paused = Minecraft.getInstance().isPaused() || getPlayerList().getPlayers().isEmpty();
        ProfilerFiller profiler = Profiler.get();
        if (!wasPaused && this.paused) {
            profiler.push("autoSave");
            LOGGER.info("Saving and pausing game...");
            saveEverything(false, false, false);
            profiler.pop();
        }
        if (this.paused) {
            tickPaused();
            return;
        }
        if (wasPaused) {
            forceGameTimeSynchronization();
        }
        super.tickServer(haveTime);
        int serverViewDistance = Math.max(2, this.minecraft.options.renderDistance().get().intValue());
        if (serverViewDistance != getPlayerList().getViewDistance()) {
            LOGGER.info("Changing view distance to {}, from {}", Integer.valueOf(serverViewDistance), Integer.valueOf(getPlayerList().getViewDistance()));
            getPlayerList().setViewDistance(serverViewDistance);
        }
        int serverSimulationDistance = Math.max(2, this.minecraft.options.simulationDistance().get().intValue());
        if (serverSimulationDistance != this.previousSimulationDistance) {
            LOGGER.info("Changing simulation distance to {}, from {}", Integer.valueOf(serverSimulationDistance), Integer.valueOf(this.previousSimulationDistance));
            getPlayerList().setSimulationDistance(serverSimulationDistance);
            this.previousSimulationDistance = serverSimulationDistance;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public LocalSampleLogger getTickTimeLogger() {
        return this.minecraft.getDebugOverlay().getTickTimeLogger();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void waitUntilNextTick() {
        Gizmos.TemporaryCollection withCollector = Gizmos.withCollector(this.gizmoCollector);
        try {
            super.waitUntilNextTick();
            if (withCollector != null) {
                withCollector.close();
            }
        } catch (Throwable th) {
            if (withCollector != null) {
                try {
                    withCollector.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isTickTimeLoggingEnabled() {
        return true;
    }

    private void tickPaused() {
        tickConnection();
        for (ServerPlayer player : getPlayerList().getPlayers()) {
            player.awardStat(Stats.TOTAL_WORLD_TIME);
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean shouldRconBroadcast() {
        return true;
    }

    @Override // net.minecraft.server.MinecraftServer, net.minecraft.commands.CommandSource
    public boolean shouldInformAdmins() {
        return true;
    }

    @Override // net.minecraft.server.MinecraftServer
    public Path getServerDirectory() {
        return this.minecraft.gameDirectory.toPath();
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isDedicatedServer() {
        return false;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getRateLimitPacketsPerSecond() {
        return 0;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getCommandSpamThresholdSeconds() {
        return 0;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getChatSpamThresholdSeconds() {
        return 0;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean useNativeTransport() {
        return this.minecraft.options.useNativeTransport();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void onServerCrash(final CrashReport report) {
        BlockableEventLoop.relayDelayCrash(report);
    }

    @Override // net.minecraft.server.MinecraftServer
    public SystemReport fillServerSystemReport(final SystemReport systemReport) {
        systemReport.setDetail("Type", "Integrated Server");
        systemReport.setDetail("Is Modded", () -> {
            return getModdedStatus().fullDescription();
        });
        Minecraft minecraft = this.minecraft;
        Objects.requireNonNull(minecraft);
        systemReport.setDetail("Launched Version", this::getLaunchedVersion);
        return systemReport;
    }

    @Override // net.minecraft.server.MinecraftServer
    public ModCheck getModdedStatus() {
        return Minecraft.checkModStatus().merge(super.getModdedStatus());
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean publishServer(final MinecraftServer.MultiplayerScope scope, final boolean allowCommands, final int port) {
        setGuestCommandAccess(allowCommands);
        return publishServer(scope, port);
    }

    public boolean publishServer(final MinecraftServer.MultiplayerScope scope, final int port) {
        if (scope == MinecraftServer.MultiplayerScope.OFF || isPublished()) {
            return false;
        }
        try {
            this.minecraft.prepareForMultiplayer();
            this.minecraft.getConnection().prepareKeyPair();
            getConnection().startTcpServerListener(null, port);
            LOGGER.info("Published LAN server on port {}", Integer.valueOf(port));
            this.publishedPort = port;
            this.lanPinger = new LanServerPinger(getMotd(), Integer.toString(port));
            this.lanPinger.start();
            setMultiplayerScope(scope);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public void setWorldGameType(final GameType gameMode) {
        setDefaultGameType(gameMode);
        updateGameModeBasedOnPermission();
    }

    public void setPersonalGameType(final GameType gameMode) {
        ServerPlayer serverPlayer;
        if (this.minecraft.player == null || (serverPlayer = getPlayerList().getPlayer(this.minecraft.player.getUUID())) == null) {
            return;
        }
        serverPlayer.setGameMode(gameMode);
    }

    @Override // net.minecraft.server.MinecraftServer
    public int enforceGameTypeForPlayers(final GameType gameType) {
        if (gameType == null) {
            return 0;
        }
        return updateGameModeBasedOnPermission();
    }

    public void setWorldAllowCommands(final boolean allowCommands) {
        getWorldData().setAllowCommands(allowCommands);
        updateGameModeBasedOnPermission();
        updatePermissions();
    }

    public GameType getPersonalGameMode() {
        ServerPlayer serverPlayer;
        if (this.minecraft.player == null || (serverPlayer = getPlayerList().getPlayer(this.minecraft.player.getUUID())) == null) {
            return null;
        }
        return serverPlayer.gameMode();
    }

    private int updateGameModeBasedOnPermission() {
        if (!forceGameMode()) {
            return 0;
        }
        int count = 0;
        for (ServerPlayer player : getPlayerList().getPlayers()) {
            if (!player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && player.setGameMode(getWorldData().getGameType())) {
                count++;
            }
        }
        return count;
    }

    @Override // net.minecraft.server.MinecraftServer
    public LevelBasedPermissionSet getProfilePermissions(final NameAndId nameAndId) {
        if (isSingleplayerOwner(nameAndId)) {
            if (getPlayerList().isOp(nameAndId)) {
                return LevelBasedPermissionSet.OWNER;
            }
        } else {
            LevelBasedPermissionSet customPermissionLevel = getCustomPermissionLevel();
            if (customPermissionLevel != null) {
                return customPermissionLevel;
            }
        }
        return super.getProfilePermissions(nameAndId);
    }

    protected LevelBasedPermissionSet getCustomPermissionLevel() {
        if (this.worldData.isAllowCommands()) {
            return this.guestCommandAccess ? LevelBasedPermissionSet.GAMEMASTER : LevelBasedPermissionSet.ALL;
        }
        return null;
    }

    public boolean getGuestCommandAccess() {
        return this.guestCommandAccess;
    }

    public void setGuestCommandAccess(final boolean commandAccess) {
        this.guestCommandAccess = commandAccess;
        updatePermissions();
        updateGameModeBasedOnPermission();
    }

    private void updatePermissions() {
        for (ServerPlayer player : getPlayerList().getPlayers()) {
            getPlayerList().sendPlayerPermissionLevel(player);
        }
    }

    private void teardownPublishedState() {
        stopLanPinger();
        this.publishedPort = -1;
        setMultiplayerScope(MinecraftServer.MultiplayerScope.OFF);
    }

    private void stopLanPinger() {
        if (this.lanPinger != null) {
            this.lanPinger.interrupt();
            this.lanPinger = null;
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean unpublishServer() {
        if (!isPublished()) {
            return false;
        }
        if (this.multiplayerScope == MinecraftServer.MultiplayerScope.LAN) {
            LOGGER.info("Unpublishing integrated server (was on port {})", Integer.valueOf(this.publishedPort));
        }
        getConnection().stopTcpServerListener();
        Component reason = Component.translatable("multiplayer.disconnect.server_shutdown");
        for (ServerPlayer player : List.copyOf(getPlayerList().getPlayers())) {
            if (!player.getUUID().equals(this.uuid)) {
                player.connection.disconnect(reason);
            }
        }
        teardownPublishedState();
        return true;
    }

    @Override // net.minecraft.server.MinecraftServer
    public void stopServer() {
        teardownPublishedState();
        super.stopServer();
    }

    @Override // net.minecraft.server.MinecraftServer
    public void halt(final boolean wait) {
        executeBlocking(() -> {
            List<ServerPlayer> players = List.copyOf(getPlayerList().getPlayers());
            for (ServerPlayer player : players) {
                if (!player.getUUID().equals(this.uuid)) {
                    getPlayerList().remove(player);
                }
            }
        });
        super.halt(wait);
        stopLanPinger();
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isPublished() {
        return this.multiplayerScope != MinecraftServer.MultiplayerScope.OFF;
    }

    @Override // net.minecraft.server.MinecraftServer
    public void setDefaultGameType(final GameType gameType) {
        super.setDefaultGameType(gameType);
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof WorldOptionsScreen) {
            WorldOptionsScreen worldOptionsScreen = (WorldOptionsScreen) screen;
            worldOptionsScreen.onDefaultGameModeChanged(gameType);
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getPort() {
        return this.publishedPort;
    }

    @Override // net.minecraft.server.MinecraftServer
    public LevelBasedPermissionSet operatorUserPermissions() {
        return LevelBasedPermissionSet.GAMEMASTER;
    }

    @Override // net.minecraft.server.MinecraftServer
    public LevelBasedPermissionSet getFunctionCompilationPermissions() {
        return LevelBasedPermissionSet.GAMEMASTER;
    }

    public void setUUID(final UUID uuid) {
        this.uuid = uuid;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isSingleplayerOwner(final NameAndId nameAndId) {
        return getSingleplayerProfile() != null && nameAndId.name().equalsIgnoreCase(getSingleplayerProfile().name());
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getScaledTrackingDistance(final int baseRange) {
        return (int) (this.minecraft.options.entityDistanceScaling().get().doubleValue() * baseRange);
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean forceSynchronousWrites() {
        return this.minecraft.options.syncWrites;
    }

    @Override // net.minecraft.server.MinecraftServer
    public GameType getForcedGameType() {
        if (forceGameMode() && isPublished() && !isHardcore()) {
            return this.worldData.getGameType();
        }
        return null;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean forceGameMode() {
        return this.forceGameMode;
    }

    @Override // net.minecraft.server.MinecraftServer
    public void setForceGameMode(final boolean forceGameMode) {
        this.forceGameMode = forceGameMode;
        enforceGameTypeForPlayers(getDefaultGameType());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public GlobalPos selectLevelLoadFocusPos() {
        UUID lastSinglePlayerOwnerUUID = this.worldData.getSinglePlayerUUID();
        if (lastSinglePlayerOwnerUUID == null) {
            return super.selectLevelLoadFocusPos();
        }
        Optional<CompoundTag> playerData = this.playerDataStorage.load(new NameAndId(lastSinglePlayerOwnerUUID, "<single player owner>"));
        if (playerData.isEmpty()) {
            return super.selectLevelLoadFocusPos();
        }
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(LOGGER);
        try {
            ValueInput input = TagValueInput.create(reporter, registryAccess(), playerData.get());
            ServerPlayer.SavedPosition loadedPosition = (ServerPlayer.SavedPosition) input.read(ServerPlayer.SavedPosition.MAP_CODEC).orElse(ServerPlayer.SavedPosition.EMPTY);
            if (loadedPosition.dimension().isPresent() && loadedPosition.position().isPresent()) {
                GlobalPos globalPos = new GlobalPos(loadedPosition.dimension().get(), BlockPos.containing(loadedPosition.position().get()));
                reporter.close();
                return globalPos;
            }
            reporter.close();
            return super.selectLevelLoadFocusPos();
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    public void sendLowDiskSpaceWarning() {
        super.sendLowDiskSpaceWarning();
        this.minecraft.sendLowDiskSpaceWarning();
    }

    @Override // net.minecraft.server.MinecraftServer, net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter
    public void reportChunkLoadFailure(final Throwable throwable, final RegionStorageInfo storageInfo, final ChunkPos pos) {
        super.reportChunkLoadFailure(throwable, storageInfo, pos);
        warnOnLowDiskSpace();
        this.minecraft.execute(() -> {
            SystemToast.onChunkLoadFailure(this.minecraft, pos);
        });
    }

    @Override // net.minecraft.server.MinecraftServer, net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter
    public void reportChunkSaveFailure(final Throwable throwable, final RegionStorageInfo storageInfo, final ChunkPos pos) {
        super.reportChunkSaveFailure(throwable, storageInfo, pos);
        warnOnLowDiskSpace();
        this.minecraft.execute(() -> {
            SystemToast.onChunkSaveFailure(this.minecraft, pos);
        });
    }

    @Override // net.minecraft.server.ServerInfo
    public int getMaxPlayers() {
        return 8;
    }

    public Collection<SimpleGizmoCollector.GizmoInstance> getPerTickGizmos() {
        return this.latestTicksGizmos;
    }

    private void setMultiplayerScope(final MinecraftServer.MultiplayerScope multiplayerScope) {
        if (this.multiplayerScope == multiplayerScope) {
            return;
        }
        this.multiplayerScope = multiplayerScope;
    }

    public MinecraftServer.MultiplayerScope getMultiplayerScope() {
        return this.multiplayerScope;
    }
}
