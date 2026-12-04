package net.minecraft.server.dedicated;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Writer;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.ServerConnectionDetails;
import net.minecraft.network.protocol.game.ClientboundLowDiskSpaceWarningPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.gui.MinecraftServerGui;
import net.minecraft.server.jsonrpc.ManagementServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.LoggingLevelLoadListener;
import net.minecraft.server.network.ServerTextFilter;
import net.minecraft.server.network.TextFilter;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.server.rcon.RconConsoleSource;
import net.minecraft.server.rcon.thread.QueryThreadGs4;
import net.minecraft.server.rcon.thread.RconThread;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.Util;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debugchart.RemoteDebugSampleType;
import net.minecraft.util.debugchart.RemoteSampleLogger;
import net.minecraft.util.debugchart.SampleLogger;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.util.monitoring.jmx.MinecraftServerStatistics;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.scores.ScoreHolder;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/dedicated/DedicatedServer.class */
public class DedicatedServer extends MinecraftServer implements ServerInterface {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int CONVERSION_RETRY_DELAY_MS = 5000;
    private static final int CONVERSION_RETRIES = 2;
    private final Queue<String> consoleInput;
    private QueryThreadGs4 queryThreadGs4;
    private final RconConsoleSource rconConsoleSource;
    private RconThread rconThread;
    private final DedicatedServerSettings settings;
    private MinecraftServerGui gui;
    private final ServerTextFilter serverTextFilter;
    private RemoteSampleLogger tickTimeLogger;
    private boolean isTickTimeLoggingEnabled;
    private final ServerLinks serverLinks;
    private final Map<String, String> codeOfConductTexts;
    private final ManagementServer jsonRpcServer;

    public DedicatedServer(final Thread serverThread, final LevelStorageSource.LevelStorageAccess levelStorageSource, final PackRepository packRepository, final WorldStem worldStem, final Optional<GameRules> gameRules, final DedicatedServerSettings settings, final DataFixer fixerUpper, final Services services, final ManagementServer jsonRpcServer, final NotificationManager notificationManager) {
        super(serverThread, levelStorageSource, packRepository, worldStem, gameRules, Proxy.NO_PROXY, fixerUpper, services, LoggingLevelLoadListener.forDedicatedServer(), true, notificationManager, settings.getProperties().keyRotationPeriodSeconds * TimeUtil.MILLISECONDS_PER_SECOND);
        this.consoleInput = new ConcurrentLinkedQueue();
        this.settings = settings;
        this.rconConsoleSource = new RconConsoleSource(this);
        this.serverTextFilter = ServerTextFilter.createFromConfig(settings.getProperties());
        this.jsonRpcServer = jsonRpcServer;
        this.serverLinks = createServerLinks(settings);
        if (settings.getProperties().codeOfConduct) {
            this.codeOfConductTexts = readCodeOfConducts();
        } else {
            this.codeOfConductTexts = Map.of();
        }
    }

    private static Map<String, String> readCodeOfConducts() {
        Path path = Path.of("codeofconduct", new String[0]);
        if (!Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) {
            throw new IllegalArgumentException("Code of Conduct folder does not exist: " + String.valueOf(path));
        }
        try {
            ImmutableMap.Builder<String, String> builder = ImmutableMap.builder();
            Stream<Path> files = Files.list(path);
            for (Path file : files.toList()) {
                String filename = file.getFileName().toString();
                if (filename.endsWith(".txt")) {
                    String language = filename.substring(0, filename.length() - 4).toLowerCase(Locale.ROOT);
                    if (!file.toRealPath(new LinkOption[0]).getParent().equals(path.toAbsolutePath())) {
                        throw new IllegalArgumentException("Failed to read Code of Conduct file \"" + filename + "\" because it links to a file outside the allowed directory");
                    }
                    try {
                        String codeOfConduct = String.join(SigningCryptoUtils.MIME_LINE_SEPARATOR, Files.readAllLines(file, StandardCharsets.UTF_8));
                        builder.put(language, StringUtil.stripColor(codeOfConduct));
                    } catch (IOException e) {
                        throw new IllegalArgumentException("Failed to read Code of Conduct file " + filename, e);
                    }
                }
            }
            if (files != null) {
                files.close();
            }
            return builder.build();
        } catch (IOException e2) {
            throw new IllegalArgumentException("Failed to read Code of Conduct folder", e2);
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    protected boolean initServer() throws IOException {
        Thread consoleThread = new Thread(this, "Server console handler") { // from class: net.minecraft.server.dedicated.DedicatedServer.1
            final /* synthetic */ DedicatedServer this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                String line;
                BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
                while (!this.this$0.isStopped() && this.this$0.isRunning() && (line = reader.readLine()) != null) {
                    try {
                        this.this$0.handleConsoleInput(line);
                    } catch (IOException e) {
                        DedicatedServer.LOGGER.error("Exception handling console input", e);
                        return;
                    }
                }
            }
        };
        consoleThread.setDaemon(true);
        consoleThread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
        consoleThread.start();
        LOGGER.info("Starting minecraft server version {}", SharedConstants.getCurrentVersion().name());
        if ((Runtime.getRuntime().maxMemory() / 1024) / 1024 < 512) {
            LOGGER.warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }
        LOGGER.info("Loading properties");
        DedicatedServerProperties properties = this.settings.getProperties();
        if (isSingleplayer()) {
            setLocalIp("127.0.0.1");
        } else {
            setUsesAuthentication(properties.onlineMode);
            setPreventProxyConnections(properties.preventProxyConnections);
            setLocalIp(properties.serverIp);
        }
        this.worldData.setGameType(properties.gameMode.get());
        LOGGER.info("Default game type: {}", properties.gameMode.get());
        InetAddress localAddress = null;
        if (!getLocalIp().isEmpty()) {
            localAddress = InetAddress.getByName(getLocalIp());
        }
        if (getPort() < 0) {
            setPort(properties.serverPort);
        }
        LOGGER.info("Starting Minecraft server on {}:{}", getLocalIp().isEmpty() ? ScoreHolder.WILDCARD_NAME : getLocalIp(), Integer.valueOf(getPort()));
        try {
            getConnection().startTcpServerListener(localAddress, getPort());
            if (!usesAuthentication()) {
                LOGGER.warn("**** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!");
                LOGGER.warn("The server will make no attempt to authenticate usernames. Beware.");
                LOGGER.warn("While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose.");
                LOGGER.warn("To change this, set \"online-mode\" to \"true\" in the server.properties file.");
            }
            if (convertOldUsers()) {
                this.services.nameToIdCache().save();
            }
            if (!OldUsersConverter.areOldUserlistsRemoved()) {
                return false;
            }
            setPlayerList(new DedicatedPlayerList(this, registries(), this.playerDataStorage));
            this.tickTimeLogger = new RemoteSampleLogger(TpsDebugDimensions.values().length, debugSubscribers(), RemoteDebugSampleType.TICK_TIME);
            long levelNanoTime = Util.getNanos();
            this.services.nameToIdCache().resolveOfflineUsers(!usesAuthentication());
            LOGGER.info("Preparing level \"{}\"", getLevelIdName());
            loadLevel();
            long elapsed = Util.getNanos() - levelNanoTime;
            String time = String.format(Locale.ROOT, "%.3fs", Double.valueOf(elapsed / 1.0E9d));
            LOGGER.info("Done ({})! For help, type \"help\"", time);
            if (properties.announcePlayerAchievements != null) {
                getGameRules().set(GameRules.SHOW_ADVANCEMENT_MESSAGES, properties.announcePlayerAchievements, this);
            }
            if (properties.enableQuery) {
                LOGGER.info("Starting GS4 status listener");
                this.queryThreadGs4 = QueryThreadGs4.create(this);
            }
            if (properties.enableRcon) {
                LOGGER.info("Starting remote control listener");
                this.rconThread = RconThread.create(this);
            }
            if (getMaxTickLength() > 0) {
                Thread watchdog = new Thread(new ServerWatchdog(this), "Server Watchdog");
                watchdog.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(LOGGER));
                watchdog.setDaemon(true);
                watchdog.start();
            }
            if (properties.enableJmxMonitoring) {
                MinecraftServerStatistics.registerJmxMonitoring(this);
                LOGGER.info("JMX monitoring enabled");
            }
            saveEverything(false, true, true);
            notificationManager().serverStarted();
            return true;
        } catch (IOException e) {
            LOGGER.warn("**** FAILED TO BIND TO PORT!");
            LOGGER.warn("The exception was: {}", e.toString());
            LOGGER.warn("Perhaps a server is already running on that port?");
            return false;
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isEnforceWhitelist() {
        return this.settings.getProperties().enforceWhitelist.get().booleanValue();
    }

    @Override // net.minecraft.server.MinecraftServer
    public void setEnforceWhitelist(final boolean enforceWhitelist) {
        this.settings.update(p -> {
            return p.enforceWhitelist.update(registryAccess(), Boolean.valueOf(enforceWhitelist));
        });
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isUsingWhitelist() {
        return this.settings.getProperties().whiteList.get().booleanValue();
    }

    @Override // net.minecraft.server.MinecraftServer
    public void setUsingWhitelist(final boolean usingWhitelist) {
        this.settings.update(p -> {
            return p.whiteList.update(registryAccess(), Boolean.valueOf(usingWhitelist));
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void tickServer(final BooleanSupplier haveTime) {
        super.tickServer(haveTime);
        if (this.jsonRpcServer != null) {
            this.jsonRpcServer.tick();
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean saveAllChunks(final boolean silent, final boolean flush, final boolean force) {
        notificationManager().serverSaveStarted();
        boolean savedChunks = super.saveAllChunks(silent, flush, force);
        notificationManager().serverSaveCompleted();
        return savedChunks;
    }

    @Override // net.minecraft.server.MinecraftServer
    public void sendLowDiskSpaceWarning() {
        super.sendLowDiskSpaceWarning();
        Permission.HasCommandLevel adminCheck = new Permission.HasCommandLevel(PermissionLevel.ADMINS);
        getPlayerList().getPlayers().stream().filter(p -> {
            return p.permissions().hasPermission(adminCheck);
        }).forEach(p2 -> {
            p2.connection.send(ClientboundLowDiskSpaceWarningPacket.INSTANCE);
        });
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean allowFlight() {
        return this.settings.getProperties().allowFlight.get().booleanValue();
    }

    public void setAllowFlight(final boolean allowed) {
        this.settings.update(p -> {
            return p.allowFlight.update(registryAccess(), Boolean.valueOf(allowed));
        });
    }

    @Override // net.minecraft.server.ServerInterface
    public DedicatedServerProperties getProperties() {
        return this.settings.getProperties();
    }

    public void setDifficulty(final Difficulty difficulty) {
        this.settings.update(p -> {
            return p.difficulty.update(registryAccess(), difficulty);
        });
        forceDifficulty();
    }

    @Override // net.minecraft.server.MinecraftServer
    protected void forceDifficulty() {
        setDifficulty(getProperties().difficulty.get(), true);
    }

    public int viewDistance() {
        return this.settings.getProperties().viewDistance.get().intValue();
    }

    public void setViewDistance(final int viewDistance) {
        this.settings.update(p -> {
            return p.viewDistance.update(registryAccess(), Integer.valueOf(viewDistance));
        });
        getPlayerList().setViewDistance(viewDistance);
    }

    public int simulationDistance() {
        return this.settings.getProperties().simulationDistance.get().intValue();
    }

    public void setSimulationDistance(final int simulationDistance) {
        this.settings.update(p -> {
            return p.simulationDistance.update(registryAccess(), Integer.valueOf(simulationDistance));
        });
        getPlayerList().setSimulationDistance(simulationDistance);
    }

    @Override // net.minecraft.server.MinecraftServer
    public SystemReport fillServerSystemReport(final SystemReport systemReport) {
        systemReport.setDetail("Is Modded", () -> {
            return getModdedStatus().fullDescription();
        });
        systemReport.setDetail("Type", () -> {
            return "Dedicated Server";
        });
        return systemReport;
    }

    @Override // net.minecraft.server.MinecraftServer
    public void dumpServerProperties(final Path path) throws IOException {
        DedicatedServerProperties serverProperties = getProperties();
        Writer output = Files.newBufferedWriter(path, new OpenOption[0]);
        try {
            output.write(String.format(Locale.ROOT, "sync-chunk-writes=%s%n", Boolean.valueOf(serverProperties.syncChunkWrites)));
            output.write(String.format(Locale.ROOT, "gamemode=%s%n", serverProperties.gameMode.get()));
            output.write(String.format(Locale.ROOT, "entity-broadcast-range-percentage=%d%n", serverProperties.entityBroadcastRangePercentage.get()));
            output.write(String.format(Locale.ROOT, "max-world-size=%d%n", Integer.valueOf(serverProperties.maxWorldSize)));
            output.write(String.format(Locale.ROOT, "view-distance=%d%n", serverProperties.viewDistance.get()));
            output.write(String.format(Locale.ROOT, "simulation-distance=%d%n", serverProperties.simulationDistance.get()));
            output.write(String.format(Locale.ROOT, "generate-structures=%s%n", Boolean.valueOf(serverProperties.worldOptions.generateStructures())));
            output.write(String.format(Locale.ROOT, "use-native=%s%n", Boolean.valueOf(serverProperties.useNativeTransport)));
            output.write(String.format(Locale.ROOT, "rate-limit=%d%n", Integer.valueOf(serverProperties.rateLimitPacketsPerSecond)));
            output.write(String.format(Locale.ROOT, "command-spam-threshold-seconds=%d%n", Integer.valueOf(serverProperties.commandSpamThresholdSeconds)));
            output.write(String.format(Locale.ROOT, "chat-spam-threshold-seconds=%d%n", Integer.valueOf(serverProperties.chatSpamThresholdSeconds)));
            if (output != null) {
                output.close();
            }
        } catch (Throwable th) {
            if (output != null) {
                try {
                    output.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void onServerExit() {
        if (this.serverTextFilter != null) {
            this.serverTextFilter.close();
        }
        if (this.gui != null) {
            this.gui.close();
        }
        if (this.rconThread != null) {
            this.rconThread.stop();
        }
        if (this.queryThreadGs4 != null) {
            this.queryThreadGs4.stop();
        }
        if (this.jsonRpcServer != null) {
            try {
                this.jsonRpcServer.stop(true);
            } catch (InterruptedException e) {
                LOGGER.error("Interrupted while stopping the management server", e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void tickConnection() {
        super.tickConnection();
        handleConsoleInputs();
    }

    public void handleConsoleInput(final String msg) {
        this.consoleInput.add(msg);
    }

    public void handleConsoleInputs() {
        while (true) {
            String input = this.consoleInput.poll();
            if (input != null) {
                CommandSourceStack source = createCommandSourceStack();
                if (source == null) {
                    LOGGER.warn("Rejecting command '{}', server has not started", input);
                } else {
                    getCommands().performPrefixedCommand(source, input);
                }
            } else {
                return;
            }
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isDedicatedServer() {
        return true;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getRateLimitPacketsPerSecond() {
        return getProperties().rateLimitPacketsPerSecond;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getCommandSpamThresholdSeconds() {
        return getProperties().commandSpamThresholdSeconds;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getChatSpamThresholdSeconds() {
        return getProperties().chatSpamThresholdSeconds;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean useNativeTransport() {
        return getProperties().useNativeTransport;
    }

    @Override // net.minecraft.server.MinecraftServer
    public DedicatedPlayerList getPlayerList() {
        return (DedicatedPlayerList) super.getPlayerList();
    }

    @Override // net.minecraft.server.ServerInfo
    public int getMaxPlayers() {
        return this.settings.getProperties().maxPlayers.get().intValue();
    }

    public void setMaxPlayers(final int maxPlayers) {
        this.settings.update(p -> {
            return p.maxPlayers.update(registryAccess(), Integer.valueOf(maxPlayers));
        });
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isPublished() {
        return true;
    }

    @Override // net.minecraft.server.ServerInterface
    public String getServerIp() {
        return getLocalIp();
    }

    @Override // net.minecraft.server.ServerInterface
    public int getServerPort() {
        return getPort();
    }

    @Override // net.minecraft.server.ServerInterface
    public String getServerName() {
        return getMotd();
    }

    public void showGui() {
        if (this.gui == null) {
            this.gui = MinecraftServerGui.showFrameFor(this);
        }
    }

    public int spawnProtectionRadius() {
        return getProperties().spawnProtection.get().intValue();
    }

    public void setSpawnProtectionRadius(final int spawnProtectionRadius) {
        this.settings.update(p -> {
            return p.spawnProtection.update(registryAccess(), Integer.valueOf(spawnProtectionRadius));
        });
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isUnderSpawnProtection(final ServerLevel level, final BlockPos pos, final Player player) {
        LevelData.RespawnData respawnData = level.getRespawnData();
        if (level.dimension() != respawnData.dimension() || getPlayerList().getOps().isEmpty() || getPlayerList().isOp(player.nameAndId()) || spawnProtectionRadius() <= 0) {
            return false;
        }
        BlockPos spawnPos = respawnData.pos();
        int xd = Mth.abs(pos.getX() - spawnPos.getX());
        int zd = Mth.abs(pos.getZ() - spawnPos.getZ());
        int dist = Math.max(xd, zd);
        return dist <= spawnProtectionRadius();
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean repliesToStatus() {
        return getProperties().enableStatus.get().booleanValue();
    }

    public void setRepliesToStatus(final boolean enable) {
        this.settings.update(p -> {
            return p.enableStatus.update(registryAccess(), Boolean.valueOf(enable));
        });
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean enableLegacyStatus() {
        return getProperties().enableLegacyStatus;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean hidesOnlinePlayers() {
        return getProperties().hideOnlinePlayers.get().booleanValue();
    }

    public void setHidesOnlinePlayers(final boolean hide) {
        this.settings.update(p -> {
            return p.hideOnlinePlayers.update(registryAccess(), Boolean.valueOf(hide));
        });
    }

    @Override // net.minecraft.server.MinecraftServer
    public LevelBasedPermissionSet operatorUserPermissions() {
        return getProperties().opPermissions.get();
    }

    public void setOperatorUserPermissions(final LevelBasedPermissionSet permissions) {
        this.settings.update(p -> {
            return p.opPermissions.update(registryAccess(), permissions);
        });
    }

    @Override // net.minecraft.server.MinecraftServer
    public PermissionSet getFunctionCompilationPermissions() {
        return getProperties().functionPermissions;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int playerIdleTimeout() {
        return this.settings.getProperties().playerIdleTimeout.get().intValue();
    }

    @Override // net.minecraft.server.MinecraftServer
    public void setPlayerIdleTimeout(final int playerIdleTimeout) {
        this.settings.update(p -> {
            return p.playerIdleTimeout.update(registryAccess(), Integer.valueOf(playerIdleTimeout));
        });
    }

    public int statusHeartbeatInterval() {
        return this.settings.getProperties().statusHeartbeatInterval.get().intValue();
    }

    public boolean setStatusHeartbeatInterval(final int statusHeartbeatInterval) {
        if (this.jsonRpcServer != null && this.jsonRpcServer.scheduleHeartbeat(notificationManager(), statusHeartbeatInterval)) {
            this.settings.update(p -> {
                return p.statusHeartbeatInterval.update(registryAccess(), Integer.valueOf(statusHeartbeatInterval));
            });
            return true;
        }
        return false;
    }

    @Override // net.minecraft.server.MinecraftServer, net.minecraft.server.ServerInfo
    public String getMotd() {
        return this.settings.getProperties().motd.get();
    }

    @Override // net.minecraft.server.MinecraftServer
    public void setMotd(final String motd) {
        this.settings.update(p -> {
            return p.motd.update(registryAccess(), motd);
        });
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean shouldRconBroadcast() {
        return getProperties().broadcastRconToOps;
    }

    @Override // net.minecraft.server.MinecraftServer, net.minecraft.commands.CommandSource
    public boolean shouldInformAdmins() {
        return getProperties().broadcastConsoleToOps;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getAbsoluteMaxWorldSize() {
        return getProperties().maxWorldSize;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getCompressionThreshold() {
        return getProperties().networkCompressionThreshold;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean enforceSecureProfile() {
        DedicatedServerProperties properties = getProperties();
        return properties.enforceSecureProfile && properties.onlineMode && this.services.canValidateProfileKeys();
    }

    @Override // net.minecraft.server.MinecraftServer
    public String statusContactDetails() {
        return Strings.emptyToNull(getProperties().statusContactDetails);
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean logIPs() {
        return getProperties().logIPs;
    }

    protected boolean convertOldUsers() {
        boolean userBanlistConverted = false;
        for (int retries = 0; !userBanlistConverted && retries <= 2; retries++) {
            if (retries > 0) {
                LOGGER.warn("Encountered a problem while converting the user banlist, retrying in a few seconds");
                waitForRetry();
            }
            userBanlistConverted = OldUsersConverter.convertUserBanlist(this);
        }
        boolean ipBanlistConverted = false;
        for (int retries2 = 0; !ipBanlistConverted && retries2 <= 2; retries2++) {
            if (retries2 > 0) {
                LOGGER.warn("Encountered a problem while converting the ip banlist, retrying in a few seconds");
                waitForRetry();
            }
            ipBanlistConverted = OldUsersConverter.convertIpBanlist(this);
        }
        boolean opListConverted = false;
        for (int retries3 = 0; !opListConverted && retries3 <= 2; retries3++) {
            if (retries3 > 0) {
                LOGGER.warn("Encountered a problem while converting the op list, retrying in a few seconds");
                waitForRetry();
            }
            opListConverted = OldUsersConverter.convertOpsList(this);
        }
        boolean whitelistConverted = false;
        for (int retries4 = 0; !whitelistConverted && retries4 <= 2; retries4++) {
            if (retries4 > 0) {
                LOGGER.warn("Encountered a problem while converting the whitelist, retrying in a few seconds");
                waitForRetry();
            }
            whitelistConverted = OldUsersConverter.convertWhiteList(this);
        }
        boolean playersConverted = false;
        for (int retries5 = 0; !playersConverted && retries5 <= 2; retries5++) {
            if (retries5 > 0) {
                LOGGER.warn("Encountered a problem while converting the player save files, retrying in a few seconds");
                waitForRetry();
            }
            playersConverted = OldUsersConverter.convertPlayers(this);
        }
        return userBanlistConverted || ipBanlistConverted || opListConverted || whitelistConverted || playersConverted;
    }

    private void waitForRetry() {
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException e) {
        }
    }

    public long getMaxTickLength() {
        return getProperties().maxTickTime;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getMaxChainedNeighborUpdates() {
        return getProperties().maxChainedNeighborUpdates;
    }

    @Override // net.minecraft.server.ServerInterface
    public String getPluginNames() {
        return LocalTime.ROOT_LOCALE;
    }

    @Override // net.minecraft.server.ServerInterface
    public String runCommand(final String command) {
        this.rconConsoleSource.prepareForCommand();
        executeBlocking(() -> {
            getCommands().performPrefixedCommand(this.rconConsoleSource.createCommandSourceStack(), command);
        });
        return this.rconConsoleSource.getCommandResponse();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void stopServer() {
        notificationManager().serverShuttingDown();
        super.stopServer();
        Util.shutdownExecutors();
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isSingleplayerOwner(final NameAndId nameAndId) {
        return false;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int getScaledTrackingDistance(final int range) {
        return (entityBroadcastRangePercentage() * range) / 100;
    }

    public int entityBroadcastRangePercentage() {
        return getProperties().entityBroadcastRangePercentage.get().intValue();
    }

    public void setEntityBroadcastRangePercentage(final int range) {
        this.settings.update(p -> {
            return p.entityBroadcastRangePercentage.update(registryAccess(), Integer.valueOf(range));
        });
    }

    @Override // net.minecraft.server.ServerInterface
    public String getLevelIdName() {
        return this.storageSource.getLevelId();
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean forceSynchronousWrites() {
        return this.settings.getProperties().syncChunkWrites;
    }

    @Override // net.minecraft.server.MinecraftServer
    public TextFilter createTextFilterForPlayer(final ServerPlayer player) {
        if (this.serverTextFilter != null) {
            return this.serverTextFilter.createContext(player.getGameProfile());
        }
        return TextFilter.DUMMY;
    }

    @Override // net.minecraft.server.MinecraftServer
    public GameType getForcedGameType() {
        if (forceGameMode()) {
            return this.worldData.getGameType();
        }
        return null;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean forceGameMode() {
        return this.settings.getProperties().forceGameMode.get().booleanValue();
    }

    @Override // net.minecraft.server.MinecraftServer
    public void setForceGameMode(final boolean forceGameMode) {
        this.settings.update(p -> {
            return p.forceGameMode.update(registryAccess(), Boolean.valueOf(forceGameMode));
        });
        enforceGameTypeForPlayers(getForcedGameType());
    }

    public GameType gameMode() {
        return getProperties().gameMode.get();
    }

    public void setGameMode(final GameType gameMode) {
        this.settings.update(p -> {
            return p.gameMode.update(registryAccess(), gameMode);
        });
        this.worldData.setGameType(gameMode());
        enforceGameTypeForPlayers(getForcedGameType());
    }

    @Override // net.minecraft.server.MinecraftServer
    public Optional<MinecraftServer.ServerResourcePackInfo> getServerResourcePack() {
        return this.settings.getProperties().serverResourcePackInfo;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void endMetricsRecordingTick() {
        super.endMetricsRecordingTick();
        this.isTickTimeLoggingEnabled = debugSubscribers().hasAnySubscriberFor(DebugSubscriptions.DEDICATED_SERVER_TICK_TIME);
    }

    @Override // net.minecraft.server.MinecraftServer
    protected SampleLogger getTickTimeLogger() {
        return this.tickTimeLogger;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isTickTimeLoggingEnabled() {
        return this.isTickTimeLoggingEnabled;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean acceptsTransfers() {
        return this.settings.getProperties().acceptsTransfers.get().booleanValue();
    }

    public void setAcceptsTransfers(final boolean acceptTransfers) {
        this.settings.update(p -> {
            return p.acceptsTransfers.update(registryAccess(), Boolean.valueOf(acceptTransfers));
        });
    }

    @Override // net.minecraft.server.MinecraftServer, net.minecraft.server.ServerInfo
    public boolean acceptsConnection(final Connection connection, final ServerConnectionDetails details) {
        DedicatedServerProperties properties = this.settings.getProperties();
        if (properties.allowedConnectionIds.isEmpty()) {
            return true;
        }
        return properties.acceptsConnectionId(details.properties().get(ServerConnectionDetails.KEY_ID));
    }

    @Override // net.minecraft.server.MinecraftServer
    public ServerLinks serverLinks() {
        return this.serverLinks;
    }

    @Override // net.minecraft.server.MinecraftServer
    public int pauseWhenEmptySeconds() {
        return this.settings.getProperties().pauseWhenEmptySeconds.get().intValue();
    }

    public void setPauseWhenEmptySeconds(final int seconds) {
        this.settings.update(p -> {
            return p.pauseWhenEmptySeconds.update(registryAccess(), Integer.valueOf(seconds));
        });
    }

    private static ServerLinks createServerLinks(final DedicatedServerSettings settings) {
        Optional<URI> bugReportLink = parseBugReportLink(settings.getProperties());
        return (ServerLinks) bugReportLink.map(bugLink -> {
            return new ServerLinks(List.of(ServerLinks.KnownLinkType.BUG_REPORT.create(bugLink)));
        }).orElse(ServerLinks.EMPTY);
    }

    private static Optional<URI> parseBugReportLink(final DedicatedServerProperties properties) {
        String bugReportLink = properties.bugReportLink;
        if (bugReportLink.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Util.parseAndValidateUntrustedUri(bugReportLink));
        } catch (Exception e) {
            LOGGER.warn("Failed to parse bug link {}", bugReportLink, e);
            return Optional.empty();
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    public Map<String, String> getCodeOfConducts() {
        return this.codeOfConductTexts;
    }
}
