package net.minecraft.server;

import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.datafixers.DataFixer;
import com.mojang.jtracy.DiscontinuousFrame;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.lang.management.ThreadInfo;
import java.net.Proxy;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.gametest.framework.GameTestTicker;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.ServerConnectionDetails;
import net.minecraft.network.chat.ChatDecorator;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.bossevents.CustomBossEvents;
import net.minecraft.server.level.ChunkLoadCounter;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.DemoMode;
import net.minecraft.server.level.PlayerSpawnFinder;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.level.progress.ChunkLoadStatusView;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.network.ServerConnectionListener;
import net.minecraft.server.network.TextFilter;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.notifications.ServerActivityMonitor;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.FileUtil;
import net.minecraft.util.ModCheck;
import net.minecraft.util.Mth;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.PngInfo;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.Util;
import net.minecraft.util.crypto.SessionKeyExchange;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.util.debug.ServerDebugSubscribers;
import net.minecraft.util.debugchart.SampleLogger;
import net.minecraft.util.debugchart.TpsDebugDimensions;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.ResultField;
import net.minecraft.util.profiling.SingleTickProfiler;
import net.minecraft.util.profiling.jfr.Environment;
import net.minecraft.util.profiling.jfr.JfrProfiler;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.util.profiling.metrics.profiling.ActiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.InactiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.MetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.ServerMetricsSamplersProvider;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.Stopwatches;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleMap;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.saveddata.WeatherData;
import net.minecraft.world.level.storage.CommandStorage;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.level.timers.TimerQueue;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.ScoreboardSaveData;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/MinecraftServer.class */
public abstract class MinecraftServer extends ReentrantBlockableEventLoop<TickTask> implements CommandSource, ServerInfo, ChunkIOErrorReporter {
    public static final String VANILLA_BRAND = "vanilla";
    private static final float AVERAGE_TICK_TIME_SMOOTHING = 0.8f;
    private static final int TICK_STATS_SPAN = 100;
    private static final int OVERLOADED_TICKS_THRESHOLD = 20;
    private static final int OVERLOADED_TICKS_WARNING_INTERVAL = 100;
    private static final int MAX_STATUS_PLAYER_SAMPLE = 12;
    public static final int SPAWN_POSITION_SEARCH_RADIUS = 5;
    private static final int SERVER_ACTIVITY_MONITOR_SECONDS_BETWEEN_NOTIFICATIONS = 30;
    private static final int AUTOSAVE_INTERVAL = 6000;
    private static final int MIMINUM_AUTOSAVE_TICKS = 100;
    private static final int MAX_TICK_LATENCY = 3;
    public static final int ABSOLUTE_MAX_WORLD_SIZE = 29999984;
    public static final String SERVER_THREAD_NAME = "Server thread";
    protected final LevelStorageSource.LevelStorageAccess storageSource;
    protected final PlayerDataStorage playerDataStorage;
    private final SavedDataStorage savedDataStorage;
    private final List<Runnable> tickables;
    private final GameRules gameRules;
    private MetricsRecorder metricsRecorder;
    private Consumer<ProfileResults> onMetricsRecordingStopped;
    private Consumer<Path> onMetricsRecordingFinished;
    private boolean willStartRecordingMetrics;
    private TimeProfiler debugCommandProfiler;
    private boolean debugCommandProfilerDelayStart;
    private final ServerConnectionListener connection;
    private final LevelLoadListener levelLoadListener;
    private ServerStatus status;
    private ServerStatus.Favicon statusIcon;
    private final RandomSource random;
    private final DataFixer fixerUpper;
    private String localIp;
    private int port;
    private final LayeredRegistryAccess<RegistryLayer> registries;
    private final Map<ResourceKey<Level>, ServerLevel> levels;
    private PlayerList playerList;
    private volatile boolean running;
    private boolean stopped;
    private int tickCount;
    private int ticksUntilAutosave;
    protected final Proxy proxy;
    private boolean onlineMode;
    private boolean preventProxyConnections;
    private String motd;
    private int playerIdleTimeout;
    private final long[] tickTimesNanos;
    private long aggregatedTickTimesNanos;
    private final SessionKeyExchange.ServerSideFactory connectionPeerFactory;
    private GameProfile singleplayerProfile;
    private boolean isDemo;
    private volatile boolean isReady;
    private long lastOverloadWarningNanos;
    protected final Services services;
    private final NotificationManager notificationManager;
    private final ServerActivityMonitor serverActivityMonitor;
    private long lastServerStatus;
    private final Thread serverThread;
    private long lastTickNanos;
    private long taskExecutionStartNanos;
    private long idleTimeNanos;
    private long nextTickTimeNanos;
    private boolean waitingForNextTick;
    private long delayedTasksMaxNextTickTimeNanos;
    private boolean mayHaveDelayedTasks;
    private final PackRepository packRepository;
    private final WorldGenSettings worldGenSettings;
    private final ServerScoreboard scoreboard;
    private Stopwatches stopwatches;
    private CommandStorage commandStorage;
    private final CustomBossEvents customBossEvents;
    private final RandomSequences randomSequences;
    private final WeatherData weatherData;
    private final ServerFunctionManager functionManager;
    private boolean enforceWhitelist;
    private boolean usingWhitelist;
    private float smoothedTickTimeMillis;
    private final Executor executor;
    private String serverId;
    private ReloadableResources resources;
    private final StructureTemplateManager structureTemplateManager;
    private final ServerTickRateManager tickRateManager;
    private final ServerDebugSubscribers debugSubscribers;
    protected final WorldData worldData;
    private LevelData.RespawnData effectiveRespawnData;
    private int emptyTicks;
    private volatile boolean isSaving;
    private final SuppressedExceptionCollector suppressedExceptions;
    private final DiscontinuousFrame tickFrame;
    private final PacketProcessor packetProcessor;
    private final TimerQueue<MinecraftServer> scheduledEvents;
    private final ServerClockManager clockManager;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final long OVERLOADED_THRESHOLD_NANOS = (20 * TimeUtil.NANOSECONDS_PER_SECOND) / 20;
    private static final long OVERLOADED_WARNING_INTERVAL_NANOS = 10 * TimeUtil.NANOSECONDS_PER_SECOND;
    private static final long STATUS_EXPIRE_TIME_NANOS = 5 * TimeUtil.NANOSECONDS_PER_SECOND;
    private static final long PREPARE_LEVELS_DEFAULT_DELAY_NANOS = 10 * TimeUtil.NANOSECONDS_PER_MILLISECOND;
    protected static final long DEFAULT_MIN_REKEY_TIME_MS = 60 * TimeUtil.MILLISECONDS_PER_SECOND;
    public static final LevelSettings DEMO_SETTINGS = new LevelSettings("Demo World", GameType.SURVIVAL, LevelSettings.DifficultySettings.DEFAULT, false, WorldDataConfiguration.DEFAULT);
    public static final Supplier<GameRules> DEFAULT_GAME_RULES = () -> {
        return new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures());
    };
    public static final NameAndId ANONYMOUS_PLAYER_PROFILE = new NameAndId(Util.NIL_UUID, "Anonymous Player");
    public static final Component SERVER_COMMAND_SENDER_NAME = Component.literal("Server");

    protected abstract boolean initServer() throws IOException;

    public abstract LevelBasedPermissionSet operatorUserPermissions();

    public abstract PermissionSet getFunctionCompilationPermissions();

    public abstract boolean shouldRconBroadcast();

    protected abstract SampleLogger getTickTimeLogger();

    public abstract boolean isTickTimeLoggingEnabled();

    public abstract SystemReport fillServerSystemReport(final SystemReport systemReport);

    public abstract boolean isDedicatedServer();

    public abstract int getRateLimitPacketsPerSecond();

    public abstract int getCommandSpamThresholdSeconds();

    public abstract int getChatSpamThresholdSeconds();

    public abstract boolean useNativeTransport();

    public abstract boolean isPublished();

    public abstract boolean shouldInformAdmins();

    public abstract boolean isSingleplayerOwner(NameAndId nameAndId);

    public static <S extends MinecraftServer> S spin(final Function<Thread, S> factory) {
        AtomicReference<S> serverReference = new AtomicReference<>();
        Thread thread = new Thread(() -> {
            ((MinecraftServer) serverReference.get()).runServer();
        }, SERVER_THREAD_NAME);
        thread.setUncaughtExceptionHandler(t, e -> {
            LOGGER.error("Uncaught exception in server thread", e);
        });
        if (Runtime.getRuntime().availableProcessors() > 4) {
            thread.setPriority(8);
        }
        S server = factory.apply(thread);
        serverReference.set(server);
        thread.start();
        return server;
    }

    public MinecraftServer(final Thread serverThread, final LevelStorageSource.LevelStorageAccess storageSource, final PackRepository packRepository, final WorldStem worldStem, final Optional<GameRules> gameRules, final Proxy proxy, final DataFixer fixerUpper, final Services services, final LevelLoadListener levelLoadListener, final boolean propagatesCrashes, final NotificationManager notificationManager, final long minRekeyTimeMs) {
        super("Server", propagatesCrashes);
        this.tickables = new ArrayList();
        this.metricsRecorder = InactiveMetricsRecorder.INSTANCE;
        this.onMetricsRecordingStopped = results -> {
            stopRecordingMetrics();
        };
        this.onMetricsRecordingFinished = ignored -> {
        };
        this.random = RandomSource.create();
        this.port = -1;
        this.levels = new LinkedHashMap();
        this.running = true;
        this.ticksUntilAutosave = AUTOSAVE_INTERVAL;
        this.tickTimesNanos = new long[100];
        this.aggregatedTickTimesNanos = 0L;
        this.lastTickNanos = Util.getNanos();
        this.taskExecutionStartNanos = Util.getNanos();
        this.nextTickTimeNanos = Util.getNanos();
        this.waitingForNextTick = false;
        this.scoreboard = new ServerScoreboard(this);
        this.debugSubscribers = new ServerDebugSubscribers(this);
        this.effectiveRespawnData = LevelData.RespawnData.DEFAULT;
        this.suppressedExceptions = new SuppressedExceptionCollector();
        this.registries = worldStem.registries();
        if (!this.registries.compositeAccess().lookupOrThrow((ResourceKey) Registries.LEVEL_STEM).containsKey(LevelStem.OVERWORLD)) {
            throw new IllegalStateException("Missing Overworld dimension data");
        }
        this.savedDataStorage = new SavedDataStorage(storageSource.getLevelPath(LevelResource.DATA), fixerUpper, this.registries.compositeAccess());
        this.worldData = worldStem.worldDataAndGenSettings().data();
        this.worldGenSettings = worldStem.worldDataAndGenSettings().genSettings();
        this.savedDataStorage.set(WorldGenSettings.TYPE, this.worldGenSettings);
        this.connectionPeerFactory = new SessionKeyExchange.ServerSideFactory(new SecureRandom(), minRekeyTimeMs);
        this.proxy = proxy;
        this.packRepository = packRepository;
        this.resources = new ReloadableResources(worldStem.resourceManager(), worldStem.dataPackResources());
        this.services = services;
        this.connection = new ServerConnectionListener(this);
        this.tickRateManager = new ServerTickRateManager(this);
        this.levelLoadListener = levelLoadListener;
        this.storageSource = storageSource;
        this.playerDataStorage = storageSource.createPlayerStorage();
        this.randomSequences = (RandomSequences) this.savedDataStorage.computeIfAbsent(RandomSequences.TYPE);
        this.weatherData = (WeatherData) getDataStorage().computeIfAbsent(WeatherData.TYPE);
        this.gameRules = new GameRules(this.worldData.enabledFeatures(), (GameRuleMap) this.savedDataStorage.computeIfAbsent(GameRuleMap.TYPE));
        gameRules.ifPresent(g -> {
            this.gameRules.setAll(g, (MinecraftServer) null);
        });
        this.fixerUpper = fixerUpper;
        this.functionManager = new ServerFunctionManager(this, this.resources.managers.getFunctionLibrary());
        HolderGetter<Block> blockLookup = this.registries.compositeAccess().lookupOrThrow((ResourceKey) Registries.BLOCK).filterFeatures(this.worldData.enabledFeatures());
        this.structureTemplateManager = new StructureTemplateManager(worldStem.resourceManager(), storageSource, fixerUpper, blockLookup);
        this.serverThread = serverThread;
        this.executor = Util.backgroundExecutor();
        this.resources.managers.getRecipeManager().finalizeRecipeLoading(this.worldData.enabledFeatures());
        this.tickFrame = TracyClient.createDiscontinuousFrame("Server Tick");
        this.notificationManager = notificationManager;
        this.serverActivityMonitor = new ServerActivityMonitor(notificationManager, 30);
        this.packetProcessor = new PacketProcessor(serverThread);
        this.clockManager = (ServerClockManager) getDataStorage().computeIfAbsent(ServerClockManager.TYPE);
        this.clockManager.init(this);
        this.customBossEvents = (CustomBossEvents) this.savedDataStorage.computeIfAbsent(CustomBossEvents.TYPE);
        this.scheduledEvents = (TimerQueue) this.savedDataStorage.computeIfAbsent(TimerQueue.TYPE);
    }

    public ChunkLoadStatusView createChunkLoadStatusView(final int radius) {
        return new ChunkLoadStatusView(this) { // from class: net.minecraft.server.MinecraftServer.1
            private ChunkMap chunkMap;
            private int centerChunkX;
            private int centerChunkZ;
            final /* synthetic */ MinecraftServer this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.server.level.progress.ChunkLoadStatusView
            public void moveTo(final ResourceKey<Level> dimension, final ChunkPos centerChunk) {
                ServerLevel level = this.this$0.getLevel(dimension);
                this.chunkMap = level != null ? level.getChunkSource().chunkMap : null;
                this.centerChunkX = centerChunk.x();
                this.centerChunkZ = centerChunk.z();
            }

            @Override // net.minecraft.server.level.progress.ChunkLoadStatusView
            public ChunkStatus get(final int x, final int z) {
                if (this.chunkMap == null) {
                    return null;
                }
                return this.chunkMap.getLatestStatus(ChunkPos.pack((x + this.centerChunkX) - radius, (z + this.centerChunkZ) - radius));
            }

            @Override // net.minecraft.server.level.progress.ChunkLoadStatusView
            public int radius() {
                return radius;
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void loadLevel() {
        boolean startedWorldLoadProfiling = !JvmProfiler.INSTANCE.isRunning() && SharedConstants.DEBUG_JFR_PROFILING_ENABLE_LEVEL_LOADING && JvmProfiler.INSTANCE.start(Environment.from(this));
        ProfiledDuration profiledDuration = JvmProfiler.INSTANCE.onWorldLoadedStarted();
        this.worldData.setModdedInfo(getServerModName(), getModdedStatus().shouldReportAsModified());
        createLevels();
        forceDifficulty();
        prepareLevels();
        if (profiledDuration != null) {
            profiledDuration.finish(true);
        }
        if (startedWorldLoadProfiling) {
            try {
                JvmProfiler.INSTANCE.stop();
            } catch (Throwable t) {
                LOGGER.warn("Failed to stop JFR profiling", t);
            }
        }
    }

    protected void forceDifficulty() {
    }

    protected void createLevels() {
        ServerLevel level;
        ServerLevelData levelData = this.worldData.overworldData();
        boolean isDebug = this.worldData.isDebugWorld();
        Registry<LevelStem> dimensions = this.registries.compositeAccess().lookupOrThrow((ResourceKey) Registries.LEVEL_STEM);
        WorldOptions worldOptions = this.worldGenSettings.options();
        ImmutableList of = ImmutableList.of(new PhantomSpawner(), new PatrolSpawner(), new CatSpawner(), new VillageSiege(), new WanderingTraderSpawner(this.savedDataStorage));
        LevelStem overworldData = dimensions.getValue(LevelStem.OVERWORLD);
        ServerLevel overworld = new ServerLevel(this, this.executor, this.storageSource, levelData, Level.OVERWORLD, overworldData, of, true);
        this.levels.put(Level.OVERWORLD, overworld);
        this.scoreboard.load(((ScoreboardSaveData) this.savedDataStorage.computeIfAbsent(ScoreboardSaveData.TYPE)).getData());
        this.commandStorage = new CommandStorage(this.savedDataStorage);
        this.stopwatches = (Stopwatches) this.savedDataStorage.computeIfAbsent(Stopwatches.TYPE);
        if (!levelData.isInitialized()) {
            try {
                setInitialSpawn(overworld, levelData, worldOptions.generateBonusChest(), isDebug, this.levelLoadListener);
                levelData.setInitialized(true);
                if (isDebug) {
                    setupDebugLevel(this.worldData);
                }
                levelData.setInitialized(true);
            } catch (Throwable t) {
                CrashReport report = CrashReport.forThrowable(t, "Exception initializing level");
                try {
                    overworld.fillReportDetails(report);
                } catch (Throwable th) {
                }
                throw new ReportedException(report);
            }
        }
        if (isDebug) {
            this.tickRateManager.setFrozen(true);
        }
        GlobalPos focusPos = selectLevelLoadFocusPos();
        this.levelLoadListener.updateFocus(focusPos.dimension(), ChunkPos.containing(focusPos.pos()));
        for (Map.Entry<ResourceKey<LevelStem>, LevelStem> entry : dimensions.entrySet()) {
            ResourceKey<LevelStem> name = entry.getKey();
            if (name != LevelStem.OVERWORLD) {
                ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, name.identifier());
                DerivedLevelData derivedLevelData = new DerivedLevelData(this.worldData, levelData);
                level = new ServerLevel(this, this.executor, this.storageSource, derivedLevelData, dimension, entry.getValue(), ImmutableList.of(), false);
                this.levels.put(dimension, level);
            } else {
                level = overworld;
            }
            level.getWorldBorder().setAbsoluteMaxSize(getAbsoluteMaxWorldSize());
            getPlayerList().addWorldborderListener(level);
        }
    }

    private static void setInitialSpawn(final ServerLevel level, final ServerLevelData levelData, final boolean spawnBonusChest, final boolean isDebug, final LevelLoadListener levelLoadListener) {
        BlockPos testedPos;
        if (SharedConstants.DEBUG_ONLY_GENERATE_HALF_THE_WORLD && SharedConstants.DEBUG_WORLD_RECREATE) {
            levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), new BlockPos(0, 64, -100), 0.0f, 0.0f));
        } else if (isDebug) {
            levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), BlockPos.ZERO.above(80), 0.0f, 0.0f));
        } else {
            ServerChunkCache chunkSource = level.getChunkSource();
            ChunkPos spawnChunk = chunkSource.getGenerator().getOrigin(chunkSource.randomState());
            levelLoadListener.start(LevelLoadListener.Stage.PREPARE_GLOBAL_SPAWN, 0);
            levelLoadListener.updateFocus(level.dimension(), spawnChunk);
            int height = chunkSource.getGenerator().getSpawnHeight(level);
            if (height < level.getMinY()) {
                BlockPos worldPosition = spawnChunk.getWorldPosition();
                height = level.getHeight(Heightmap.Types.WORLD_SURFACE, worldPosition.getX() + 8, worldPosition.getZ() + 8);
            }
            levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), spawnChunk.getWorldPosition().offset(8, height, 8), 0.0f, 0.0f));
            int xChunkOffset = 0;
            int zChunkOffset = 0;
            int dXChunk = 0;
            int dZChunk = -1;
            int i = 0;
            while (true) {
                if (i < Mth.square(11)) {
                    if (xChunkOffset >= -5 && xChunkOffset <= 5 && zChunkOffset >= -5 && zChunkOffset <= 5 && (testedPos = PlayerSpawnFinder.getSpawnPosInChunk(level, new ChunkPos(spawnChunk.x() + xChunkOffset, spawnChunk.z() + zChunkOffset))) != null) {
                        levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), testedPos, 0.0f, 0.0f));
                        break;
                    }
                    if (xChunkOffset == zChunkOffset || ((xChunkOffset < 0 && xChunkOffset == (-zChunkOffset)) || (xChunkOffset > 0 && xChunkOffset == 1 - zChunkOffset))) {
                        int olddx = dXChunk;
                        dXChunk = -dZChunk;
                        dZChunk = olddx;
                    }
                    xChunkOffset += dXChunk;
                    zChunkOffset += dZChunk;
                    i++;
                } else {
                    break;
                }
            }
            if (spawnBonusChest) {
                level.registryAccess().lookup(Registries.FEATURE).flatMap(registry -> {
                    return registry.get(MiscOverworldFeatures.BONUS_CHEST);
                }).ifPresent(feature -> {
                    ((Feature) feature.value()).place(level, chunkSource.getGenerator(), level.getRandom(), levelData.getRespawnData().pos());
                });
            }
            levelLoadListener.finish(LevelLoadListener.Stage.PREPARE_GLOBAL_SPAWN);
        }
    }

    private void setupDebugLevel(final WorldData worldData) {
        worldData.setDifficulty(Difficulty.NORMAL);
        worldData.setDifficultyLocked(true);
        ServerLevelData levelData = worldData.overworldData();
        getGameRules().set(GameRules.ADVANCE_WEATHER, false, this);
        getGameRules().set(GameRules.ADVANCE_TIME, false, this);
        getGameRules().set(GameRules.SPAWN_WANDERING_TRADERS, false, this);
        getGameRules().set(GameRules.TNT_EXPLODES, false, this);
        this.clockManager.moveToTimeMarker(registryAccess().getOrThrow(WorldClocks.OVERWORLD), ClockTimeMarkers.NOON);
        levelData.setGameType(GameType.SPECTATOR);
    }

    private void prepareLevels() {
        ChunkLoadCounter chunkLoadCounter = new ChunkLoadCounter();
        for (ServerLevel level : this.levels.values()) {
            chunkLoadCounter.track(level, () -> {
                TicketStorage savedTickets = (TicketStorage) level.getDataStorage().get(TicketStorage.TYPE);
                if (savedTickets != null) {
                    savedTickets.activateAllDeactivatedTickets();
                }
            });
        }
        this.levelLoadListener.start(LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS, chunkLoadCounter.totalChunks());
        do {
            this.levelLoadListener.update(LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS, chunkLoadCounter.readyChunks(), chunkLoadCounter.totalChunks());
            this.nextTickTimeNanos = Util.getNanos() + PREPARE_LEVELS_DEFAULT_DELAY_NANOS;
            waitUntilNextTick();
        } while (chunkLoadCounter.pendingChunks() > 0);
        this.levelLoadListener.finish(LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS);
        updateMobSpawningFlags();
        updateEffectiveRespawnData();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GlobalPos selectLevelLoadFocusPos() {
        return this.worldData.overworldData().getRespawnData().globalPos();
    }

    public GameType getDefaultGameType() {
        return this.worldData.getGameType();
    }

    public boolean isHardcore() {
        return this.worldData.isHardcore();
    }

    public boolean saveAllChunks(final boolean silent, final boolean flush, final boolean force) {
        this.scoreboard.storeToSaveDataIfDirty((ScoreboardSaveData) getDataStorage().computeIfAbsent(ScoreboardSaveData.TYPE));
        boolean result = false;
        for (ServerLevel level : getAllLevels()) {
            if (!silent) {
                LOGGER.info("Saving chunks for level '{}'/{}", level, level.dimension().identifier());
            }
            level.save(null, flush, SharedConstants.DEBUG_DONT_SAVE_WORLD || (level.noSave && !force));
            result = true;
        }
        GameProfile singleplayerProfile = getSingleplayerProfile();
        this.storageSource.saveDataTag(this.worldData, singleplayerProfile == null ? null : singleplayerProfile.id());
        if (flush) {
            this.savedDataStorage.saveAndJoin();
        } else {
            this.savedDataStorage.scheduleSave();
        }
        return result;
    }

    public boolean saveEverything(final boolean silent, final boolean flush, final boolean force) {
        try {
            this.isSaving = true;
            getPlayerList().saveAll();
            boolean result = saveAllChunks(silent, flush, force);
            warnOnLowDiskSpace();
            this.isSaving = false;
            return result;
        } catch (Throwable th) {
            this.isSaving = false;
            throw th;
        }
    }

    @Override // net.minecraft.util.thread.TaskScheduler, java.lang.AutoCloseable
    public void close() {
        stopServer();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void stopServer() {
        this.packetProcessor.close();
        if (this.metricsRecorder.isRecording()) {
            cancelRecordingMetrics();
        }
        LOGGER.info("Stopping server");
        getConnection().stop();
        this.isSaving = true;
        if (this.playerList != null) {
            LOGGER.info("Saving players");
            this.playerList.saveAll();
            this.playerList.removeAllForShutdown();
        }
        LOGGER.info("Saving worlds");
        for (ServerLevel level : getAllLevels()) {
            if (level != null) {
                level.noSave = false;
            }
        }
        while (this.levels.values().stream().anyMatch(l -> {
            return l.getChunkSource().chunkMap.hasWork();
        })) {
            this.nextTickTimeNanos = Util.getNanos() + TimeUtil.NANOSECONDS_PER_MILLISECOND;
            for (ServerLevel level2 : getAllLevels()) {
                level2.getChunkSource().deactivateTicketsOnClosing();
                level2.getChunkSource().tick(() -> {
                    return true;
                }, false);
            }
            waitUntilNextTick();
        }
        saveAllChunks(false, true, false);
        for (ServerLevel level3 : getAllLevels()) {
            if (level3 != null) {
                try {
                    level3.close();
                } catch (IOException e) {
                    LOGGER.error("Exception closing the level", e);
                }
            }
        }
        this.isSaving = false;
        this.savedDataStorage.close();
        this.resources.close();
        try {
            this.storageSource.close();
        } catch (IOException e2) {
            LOGGER.error("Failed to unlock level {}", this.storageSource.getLevelId(), e2);
        }
    }

    public String getLocalIp() {
        return this.localIp;
    }

    public void setLocalIp(final String ip) {
        this.localIp = ip;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void halt(final boolean wait) {
        this.running = false;
        if (wait) {
            try {
                this.serverThread.join();
            } catch (InterruptedException e) {
                LOGGER.error("Error while shutting down", e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void runServer() {
        long thisTickNanos;
        try {
            if (!initServer()) {
                throw new IllegalStateException("Failed to initialize server");
            }
            this.nextTickTimeNanos = Util.getNanos();
            this.statusIcon = loadStatusIcon().orElse(null);
            this.status = buildServerStatus();
            while (this.running) {
                if (!isPaused() && this.tickRateManager.isSprinting() && this.tickRateManager.checkShouldSprintThisTick()) {
                    thisTickNanos = 0;
                    this.nextTickTimeNanos = Util.getNanos();
                    this.lastOverloadWarningNanos = this.nextTickTimeNanos;
                } else {
                    thisTickNanos = this.tickRateManager.nanosecondsPerTick();
                    long behindTimeNanos = Util.getNanos() - this.nextTickTimeNanos;
                    if (behindTimeNanos > OVERLOADED_THRESHOLD_NANOS + (20 * thisTickNanos) && this.nextTickTimeNanos - this.lastOverloadWarningNanos >= OVERLOADED_WARNING_INTERVAL_NANOS + (100 * thisTickNanos)) {
                        long ticks = behindTimeNanos / thisTickNanos;
                        LOGGER.warn("Can't keep up! Is the server overloaded? Running {}ms or {} ticks behind", Long.valueOf(behindTimeNanos / TimeUtil.NANOSECONDS_PER_MILLISECOND), Long.valueOf(ticks));
                        this.nextTickTimeNanos += ticks * thisTickNanos;
                        this.lastOverloadWarningNanos = this.nextTickTimeNanos;
                    }
                }
                boolean sprinting = thisTickNanos == 0;
                if (this.debugCommandProfilerDelayStart) {
                    this.debugCommandProfilerDelayStart = false;
                    this.debugCommandProfiler = new TimeProfiler(Util.getNanos(), this.tickCount);
                }
                this.nextTickTimeNanos += thisTickNanos;
                Profiler.Scope ignored = Profiler.use(createProfiler());
                try {
                    processPacketsAndTick(sprinting);
                    ProfilerFiller profiler = Profiler.get();
                    profiler.push("nextTickWait");
                    this.mayHaveDelayedTasks = true;
                    this.delayedTasksMaxNextTickTimeNanos = Math.max(Util.getNanos() + thisTickNanos, this.nextTickTimeNanos);
                    startMeasuringTaskExecutionTime();
                    waitUntilNextTick();
                    finishMeasuringTaskExecutionTime();
                    if (sprinting) {
                        this.tickRateManager.endTickWork();
                    }
                    profiler.pop();
                    logFullTickTime();
                    if (ignored != null) {
                        ignored.close();
                    }
                    endMetricsRecordingTick();
                    this.isReady = true;
                    JvmProfiler.INSTANCE.onServerTick(this.smoothedTickTimeMillis);
                } catch (Throwable th) {
                    if (ignored != null) {
                        try {
                            ignored.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
            try {
                this.stopped = true;
                stopServer();
                onServerExit();
            } catch (Throwable t) {
                try {
                    LOGGER.error("Exception stopping the server", t);
                    onServerExit();
                } finally {
                }
            }
        } catch (Throwable t2) {
            try {
                LOGGER.error("Encountered an unexpected exception", t2);
                CrashReport report = constructOrExtractCrashReport(t2);
                fillSystemReport(report.getSystemReport());
                Path file = getServerDirectory().resolve("crash-reports").resolve("crash-" + Util.getFilenameFormattedDateTime() + "-server.txt");
                if (report.saveToFile(file, ReportType.CRASH)) {
                    LOGGER.error("This crash report has been saved to: {}", file.toAbsolutePath());
                } else {
                    LOGGER.error("We were unable to save this crash report to disk.");
                }
                onServerCrash(report);
                try {
                    this.stopped = true;
                    stopServer();
                    onServerExit();
                } catch (Throwable t3) {
                    try {
                        LOGGER.error("Exception stopping the server", t3);
                        onServerExit();
                    } finally {
                    }
                }
            } catch (Throwable th3) {
                try {
                    this.stopped = true;
                    stopServer();
                    onServerExit();
                } catch (Throwable t4) {
                    try {
                        LOGGER.error("Exception stopping the server", t4);
                        onServerExit();
                    } finally {
                        onServerExit();
                    }
                }
                throw th3;
            }
        }
    }

    private void logFullTickTime() {
        long currentTime = Util.getNanos();
        if (isTickTimeLoggingEnabled()) {
            getTickTimeLogger().logSample(currentTime - this.lastTickNanos);
        }
        this.lastTickNanos = currentTime;
    }

    private void startMeasuringTaskExecutionTime() {
        if (isTickTimeLoggingEnabled()) {
            this.taskExecutionStartNanos = Util.getNanos();
            this.idleTimeNanos = 0L;
        }
    }

    private void finishMeasuringTaskExecutionTime() {
        if (isTickTimeLoggingEnabled()) {
            SampleLogger tickTimelogger = getTickTimeLogger();
            tickTimelogger.logPartialSample((Util.getNanos() - this.taskExecutionStartNanos) - this.idleTimeNanos, TpsDebugDimensions.SCHEDULED_TASKS.ordinal());
            tickTimelogger.logPartialSample(this.idleTimeNanos, TpsDebugDimensions.IDLE.ordinal());
        }
    }

    private static CrashReport constructOrExtractCrashReport(final Throwable t) {
        CrashReport report;
        ReportedException firstReported = null;
        Throwable th = t;
        while (true) {
            Throwable cause = th;
            if (cause == null) {
                break;
            }
            if (cause instanceof ReportedException) {
                ReportedException reportedException = (ReportedException) cause;
                firstReported = reportedException;
            }
            th = cause.getCause();
        }
        if (firstReported != null) {
            report = firstReported.getReport();
            if (firstReported != t) {
                report.addCategory("Wrapped in").setDetailError("Wrapping exception", t);
            }
        } else {
            report = new CrashReport("Exception in server tick loop", t);
        }
        return report;
    }

    private boolean haveTime() {
        if (!runningTask()) {
            if (Util.getNanos() >= (this.mayHaveDelayedTasks ? this.delayedTasksMaxNextTickTimeNanos : this.nextTickTimeNanos)) {
                return false;
            }
        }
        return true;
    }

    public NotificationManager notificationManager() {
        return this.notificationManager;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void waitUntilNextTick() {
        runAllTasks();
        this.waitingForNextTick = true;
        try {
            managedBlock(() -> {
                return !haveTime();
            });
        } finally {
            this.waitingForNextTick = false;
        }
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    protected void waitForTasks() {
        boolean shouldLogTime = isTickTimeLoggingEnabled();
        long waitStart = shouldLogTime ? Util.getNanos() : 0L;
        long waitNanos = this.waitingForNextTick ? this.nextTickTimeNanos - Util.getNanos() : BlockableEventLoop.BLOCK_TIME_NANOS;
        LockSupport.parkNanos("waiting for tasks", waitNanos);
        if (shouldLogTime) {
            this.idleTimeNanos += Util.getNanos() - waitStart;
        }
    }

    @Override // net.minecraft.util.thread.TaskScheduler
    public TickTask wrapRunnable(final Runnable runnable) {
        return new TickTask(this.tickCount, runnable);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.util.thread.BlockableEventLoop
    public boolean shouldRun(final TickTask task) {
        return task.getTick() + 3 < this.tickCount || haveTime();
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    protected boolean pollTask() {
        boolean mayHaveMoreTasks = pollTaskInternal();
        this.mayHaveDelayedTasks = mayHaveMoreTasks;
        return mayHaveMoreTasks;
    }

    private boolean pollTaskInternal() {
        if (super.pollTask()) {
            return true;
        }
        if (this.tickRateManager.isSprinting() || shouldRunAllTasks() || haveTime()) {
            for (ServerLevel level : getAllLevels()) {
                if (level.getChunkSource().pollTask()) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.util.thread.ReentrantBlockableEventLoop, net.minecraft.util.thread.BlockableEventLoop
    public void doRunTask(final TickTask task) {
        Profiler.get().incrementCounter("runTask");
        super.doRunTask((MinecraftServer) task);
    }

    private Optional<ServerStatus.Favicon> loadStatusIcon() {
        Optional<Path> iconPath = Optional.of(getFile("server-icon.png")).filter(x$0 -> {
            return Files.isRegularFile(x$0, new LinkOption[0]);
        }).or(() -> {
            return this.storageSource.getIconFile().filter(x$02 -> {
                return Files.isRegularFile(x$02, new LinkOption[0]);
            });
        });
        return iconPath.flatMap(path -> {
            try {
                byte[] contents = Files.readAllBytes(path);
                PngInfo pngInfo = PngInfo.fromBytes(contents);
                if (pngInfo.width() != 64 || pngInfo.height() != 64) {
                    throw new IllegalArgumentException("Invalid world icon size [" + pngInfo.width() + ", " + pngInfo.height() + "], but expected [64, 64]");
                }
                return Optional.of(new ServerStatus.Favicon(contents));
            } catch (Exception e) {
                LOGGER.error("Couldn't load server icon", e);
                return Optional.empty();
            }
        });
    }

    public Optional<Path> getWorldScreenshotFile() {
        return this.storageSource.getIconFile();
    }

    public Path getServerDirectory() {
        return Path.of(LocalTime.ROOT_LOCALE, new String[0]);
    }

    public ServerActivityMonitor getServerActivityMonitor() {
        return this.serverActivityMonitor;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onServerCrash(final CrashReport report) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onServerExit() {
    }

    public boolean isPaused() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tickServer(final BooleanSupplier haveTime) {
        long nano = Util.getNanos();
        int emptyTickThreshold = pauseWhenEmptySeconds() * 20;
        if (emptyTickThreshold > 0) {
            if (this.playerList.getPlayerCount() == 0 && !this.tickRateManager.isSprinting()) {
                this.emptyTicks++;
            } else {
                this.emptyTicks = 0;
            }
            if (this.emptyTicks >= emptyTickThreshold) {
                if (this.emptyTicks == emptyTickThreshold) {
                    LOGGER.info("Server empty for {} seconds, pausing", Integer.valueOf(pauseWhenEmptySeconds()));
                    autoSave();
                }
                tickConnection();
                return;
            }
        }
        this.tickCount++;
        this.tickRateManager.tick();
        tickChildren(haveTime);
        if (nano - this.lastServerStatus >= STATUS_EXPIRE_TIME_NANOS) {
            this.lastServerStatus = nano;
            this.status = buildServerStatus();
        }
        this.ticksUntilAutosave--;
        if (this.ticksUntilAutosave <= 0) {
            autoSave();
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("tallying");
        long tickTime = Util.getNanos() - nano;
        int tickIndex = this.tickCount % 100;
        this.aggregatedTickTimesNanos -= this.tickTimesNanos[tickIndex];
        this.aggregatedTickTimesNanos += tickTime;
        this.tickTimesNanos[tickIndex] = tickTime;
        this.smoothedTickTimeMillis = (this.smoothedTickTimeMillis * 0.8f) + ((((float) tickTime) / ((float) TimeUtil.NANOSECONDS_PER_MILLISECOND)) * 0.19999999f);
        logTickMethodTime(nano);
        profiler.pop();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void processPacketsAndTick(final boolean sprinting) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("tick");
        this.tickFrame.start();
        profiler.push("scheduledPacketProcessing");
        this.packetProcessor.processQueuedPackets();
        profiler.pop();
        tickServer(sprinting ? () -> {
            return false;
        } : this::haveTime);
        this.tickFrame.end();
        profiler.pop();
    }

    private void autoSave() {
        this.ticksUntilAutosave = computeNextAutosaveInterval();
        LOGGER.debug("Autosave started");
        ProfilerFiller profiler = Profiler.get();
        profiler.push("save");
        saveEverything(true, false, false);
        profiler.pop();
        LOGGER.debug("Autosave finished");
    }

    private void logTickMethodTime(final long startTime) {
        if (isTickTimeLoggingEnabled()) {
            getTickTimeLogger().logPartialSample(Util.getNanos() - startTime, TpsDebugDimensions.TICK_SERVER_METHOD.ordinal());
        }
    }

    private int computeNextAutosaveInterval() {
        float ticksPerSecond;
        if (this.tickRateManager.isSprinting()) {
            long estimatedTickTimeNanos = getAverageTickTimeNanos() + 1;
            ticksPerSecond = ((float) TimeUtil.NANOSECONDS_PER_SECOND) / ((float) estimatedTickTimeNanos);
        } else {
            ticksPerSecond = this.tickRateManager.tickrate();
        }
        return Math.max(100, (int) (ticksPerSecond * 300.0f));
    }

    public void onTickRateChanged() {
        int newAutosaveInterval = computeNextAutosaveInterval();
        if (newAutosaveInterval < this.ticksUntilAutosave) {
            this.ticksUntilAutosave = newAutosaveInterval;
        }
    }

    private ServerStatus buildServerStatus() {
        ServerStatus.Players players = buildPlayerStatus();
        return new ServerStatus(Component.nullToEmpty(getMotd()), Optional.of(players), Optional.of(ServerStatus.Version.current()), Optional.ofNullable(this.statusIcon), enforceSecureProfile(), Optional.ofNullable(statusContactDetails()));
    }

    private ServerStatus.Players buildPlayerStatus() {
        List<ServerPlayer> players = this.playerList.getPlayers();
        int maxPlayers = getMaxPlayers();
        if (hidesOnlinePlayers()) {
            return new ServerStatus.Players(maxPlayers, players.size(), List.of());
        }
        int sampleSize = Math.min(players.size(), 12);
        ObjectArrayList<NameAndId> sample = new ObjectArrayList<>(sampleSize);
        int offset = Mth.nextInt(this.random, 0, players.size() - sampleSize);
        for (int i = 0; i < sampleSize; i++) {
            ServerPlayer player = players.get(offset + i);
            sample.add(player.allowsListing() ? player.nameAndId() : ANONYMOUS_PLAYER_PROFILE);
        }
        Util.shuffle(sample, this.random);
        return new ServerStatus.Players(maxPlayers, players.size(), sample);
    }

    protected void tickChildren(final BooleanSupplier haveTime) {
        ProfilerFiller profiler = Profiler.get();
        getPlayerList().getPlayers().forEach(player -> {
            player.connection.suspendFlushing();
        });
        profiler.push("commandFunctions");
        getFunctions().tick();
        profiler.pop();
        if (this.tickRateManager.runsNormally()) {
            profiler.push("clocks");
            this.clockManager.tick();
            profiler.pop();
        }
        if (this.tickCount % 20 == 0) {
            profiler.push("timeSync");
            forceGameTimeSynchronization();
            profiler.pop();
        }
        profiler.push("levels");
        updateEffectiveRespawnData();
        for (ServerLevel level : getAllLevels()) {
            profiler.push(() -> {
                return String.valueOf(level) + " " + String.valueOf(level.dimension().identifier());
            });
            profiler.push("tick");
            try {
                level.tick(haveTime);
                profiler.pop();
                profiler.pop();
            } catch (Throwable t) {
                CrashReport report = CrashReport.forThrowable(t, "Exception ticking world");
                level.fillReportDetails(report);
                throw new ReportedException(report);
            }
        }
        profiler.popPush("connection");
        tickConnection();
        profiler.popPush("players");
        this.playerList.tick();
        profiler.popPush("debugSubscribers");
        this.debugSubscribers.tick();
        if (this.tickRateManager.runsNormally()) {
            profiler.popPush("gameTests");
            GameTestTicker.SINGLETON.tick();
        }
        profiler.popPush("server gui refresh");
        for (Runnable tickable : this.tickables) {
            tickable.run();
        }
        profiler.popPush("send chunks");
        for (ServerPlayer player2 : this.playerList.getPlayers()) {
            player2.connection.chunkSender.sendNextChunks(player2);
            player2.connection.resumeFlushing();
        }
        profiler.pop();
        this.serverActivityMonitor.tick();
    }

    private void updateEffectiveRespawnData() {
        LevelData.RespawnData respawnData = this.worldData.overworldData().getRespawnData();
        ServerLevel respawnLevel = findRespawnDimension();
        this.effectiveRespawnData = respawnLevel.getWorldBorderAdjustedRespawnData(respawnData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tickConnection() {
        getConnection().tick();
    }

    public void forceGameTimeSynchronization() {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("timeSync");
        this.playerList.broadcastAll(new ClientboundSetTimePacket(overworld().getGameTime(), Map.of()));
        profiler.pop();
    }

    public void addTickable(final Runnable tickable) {
        this.tickables.add(tickable);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setId(final String serverId) {
        this.serverId = serverId;
    }

    public boolean isShutdown() {
        return !this.serverThread.isAlive();
    }

    public Path getFile(final String name) {
        return getServerDirectory().resolve(name);
    }

    public final ServerLevel overworld() {
        return this.levels.get(Level.OVERWORLD);
    }

    public ServerLevel getLevel(final ResourceKey<Level> dimension) {
        return this.levels.get(dimension);
    }

    public Set<ResourceKey<Level>> levelKeys() {
        return this.levels.keySet();
    }

    public Iterable<ServerLevel> getAllLevels() {
        return this.levels.values();
    }

    @Override // net.minecraft.server.ServerInfo
    public String getServerVersion() {
        return SharedConstants.getCurrentVersion().name();
    }

    @Override // net.minecraft.server.ServerInfo
    public int getPlayerCount() {
        return this.playerList.getPlayerCount();
    }

    public String[] getPlayerNames() {
        return this.playerList.getPlayerNamesArray();
    }

    public String getServerModName() {
        return "vanilla";
    }

    public ServerClockManager clockManager() {
        return this.clockManager;
    }

    public SystemReport fillSystemReport(final SystemReport systemReport) {
        systemReport.setDetail("Server Running", () -> {
            return Boolean.toString(this.running);
        });
        if (this.playerList != null) {
            systemReport.setDetail("All players", () -> {
                List<ServerPlayer> players = this.playerList.getPlayers();
                return players.size() + " / " + this.playerList.getMaxPlayers() + "; " + ((String) players.stream().map(p -> {
                    return p.debugInfo(true);
                }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT)));
            });
        }
        systemReport.setDetail("Active Data Packs", () -> {
            return PackRepository.displayPackList(this.packRepository.getSelectedPacks());
        });
        systemReport.setDetail("Available Data Packs", () -> {
            return PackRepository.displayPackList(this.packRepository.getAvailablePacks());
        });
        systemReport.setDetail("Enabled Feature Flags", () -> {
            return FeatureFlags.REGISTRY.toNames(this.worldData.enabledFeatures()).stream().map((v0) -> {
                return v0.toString();
            }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
        });
        systemReport.setDetail(JfrProfiler.WORLD_GEN_CATEGORY, () -> {
            return this.worldData.worldGenSettingsLifecycle().toString();
        });
        systemReport.setDetail("World Seed", () -> {
            return String.valueOf(this.worldGenSettings.options().seed());
        });
        SuppressedExceptionCollector suppressedExceptionCollector = this.suppressedExceptions;
        Objects.requireNonNull(suppressedExceptionCollector);
        systemReport.setDetail("Suppressed Exceptions", this::dump);
        if (this.serverId != null) {
            systemReport.setDetail("Server Id", () -> {
                return this.serverId;
            });
        }
        return fillServerSystemReport(systemReport);
    }

    public ModCheck getModdedStatus() {
        return ModCheck.identify("vanilla", this::getServerModName, "Server", MinecraftServer.class);
    }

    @Override // net.minecraft.commands.CommandSource
    public void sendSystemMessage(final Component message) {
        LOGGER.info("System chat: {}", message.getString());
    }

    public SessionKeyExchange.ServerSideFactory connectionPeerFactory() {
        return this.connectionPeerFactory;
    }

    public int getPort() {
        return this.port;
    }

    public void setPort(final int port) {
        this.port = port;
    }

    public GameProfile getSingleplayerProfile() {
        return this.singleplayerProfile;
    }

    public void setSingleplayerProfile(final GameProfile singleplayerProfile) {
        this.singleplayerProfile = singleplayerProfile;
    }

    public boolean isSingleplayer() {
        return this.singleplayerProfile != null;
    }

    public void setDifficulty(final Difficulty difficulty, final boolean ignoreLock) {
        if (!ignoreLock && this.worldData.isDifficultyLocked()) {
            return;
        }
        this.worldData.setDifficulty(this.worldData.isHardcore() ? Difficulty.HARD : difficulty);
        updateMobSpawningFlags();
        getPlayerList().getPlayers().forEach(this::sendDifficultyUpdate);
    }

    public int getScaledTrackingDistance(final int baseRange) {
        return baseRange;
    }

    public void updateMobSpawningFlags() {
        for (ServerLevel level : getAllLevels()) {
            level.setSpawnSettings(level.isSpawningMonsters());
        }
    }

    public void setDifficultyLocked(final boolean locked) {
        this.worldData.setDifficultyLocked(locked);
        getPlayerList().getPlayers().forEach(this::sendDifficultyUpdate);
    }

    private void sendDifficultyUpdate(final ServerPlayer player) {
        LevelData levelData = player.level().getLevelData();
        player.connection.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
    }

    public boolean isDemo() {
        return this.isDemo;
    }

    public void setDemo(final boolean demo) {
        this.isDemo = demo;
    }

    public Map<String, String> getCodeOfConducts() {
        return Map.of();
    }

    public Optional<ServerResourcePackInfo> getServerResourcePack() {
        return Optional.empty();
    }

    public boolean isResourcePackRequired() {
        return getServerResourcePack().filter((v0) -> {
            return v0.isRequired();
        }).isPresent();
    }

    public boolean usesAuthentication() {
        return this.onlineMode;
    }

    public void setUsesAuthentication(final boolean onlineMode) {
        this.onlineMode = onlineMode;
    }

    public boolean getPreventProxyConnections() {
        return this.preventProxyConnections;
    }

    public void setPreventProxyConnections(final boolean preventProxyConnections) {
        this.preventProxyConnections = preventProxyConnections;
    }

    public boolean allowFlight() {
        return true;
    }

    @Override // net.minecraft.server.ServerInfo
    public String getMotd() {
        return this.motd;
    }

    public void setMotd(final String motd) {
        this.motd = motd;
    }

    public boolean isStopped() {
        return this.stopped;
    }

    public PlayerList getPlayerList() {
        return this.playerList;
    }

    public void setPlayerList(final PlayerList players) {
        this.playerList = players;
    }

    public void setDefaultGameType(final GameType gameType) {
        this.worldData.setGameType(gameType);
    }

    public int enforceGameTypeForPlayers(final GameType gameType) {
        if (gameType == null) {
            return 0;
        }
        int count = 0;
        for (ServerPlayer player : getPlayerList().getPlayers()) {
            if (player.setGameMode(gameType)) {
                count++;
            }
        }
        return count;
    }

    public ServerConnectionListener getConnection() {
        return this.connection;
    }

    public boolean isReady() {
        return this.isReady;
    }

    public boolean publishServer(final MultiplayerScope scope, final boolean allowCommands, final int port) {
        return false;
    }

    public boolean unpublishServer() {
        return false;
    }

    public int getTickCount() {
        return this.tickCount;
    }

    public boolean isUnderSpawnProtection(final ServerLevel level, final BlockPos pos, final Player player) {
        return false;
    }

    public boolean repliesToStatus() {
        return true;
    }

    public boolean enableLegacyStatus() {
        return true;
    }

    public boolean hidesOnlinePlayers() {
        return false;
    }

    public Proxy getProxy() {
        return this.proxy;
    }

    public int playerIdleTimeout() {
        return this.playerIdleTimeout;
    }

    public void setPlayerIdleTimeout(final int playerIdleTimeout) {
        this.playerIdleTimeout = playerIdleTimeout;
    }

    public Services services() {
        return this.services;
    }

    public ServerStatus getStatus() {
        return this.status;
    }

    public void invalidateStatus() {
        this.lastServerStatus = 0L;
    }

    public int getAbsoluteMaxWorldSize() {
        return ABSOLUTE_MAX_WORLD_SIZE;
    }

    @Override // net.minecraft.util.thread.ReentrantBlockableEventLoop, net.minecraft.util.thread.BlockableEventLoop
    public boolean scheduleExecutables() {
        return super.scheduleExecutables() && !isStopped();
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    public void executeIfPossible(final Runnable command) {
        if (isStopped()) {
            throw new RejectedExecutionException("Server already shutting down");
        }
        super.executeIfPossible(command);
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    public Thread getRunningThread() {
        return this.serverThread;
    }

    public int getCompressionThreshold() {
        return 256;
    }

    public boolean enforceSecureProfile() {
        return false;
    }

    public String statusContactDetails() {
        return null;
    }

    public long getNextTickTime() {
        return this.nextTickTimeNanos;
    }

    public DataFixer getFixerUpper() {
        return this.fixerUpper;
    }

    public ServerAdvancementManager getAdvancements() {
        return this.resources.managers.getAdvancements();
    }

    public ServerFunctionManager getFunctions() {
        return this.functionManager;
    }

    public CompletableFuture<Void> reloadResources(final Collection<String> packsToEnable) {
        CompletableFuture<Void> result = CompletableFuture.supplyAsync(() -> {
            Stream stream = packsToEnable.stream();
            PackRepository packRepository = this.packRepository;
            Objects.requireNonNull(packRepository);
            return (ImmutableList) stream.map(this::getPack).filter((v0) -> {
                return Objects.nonNull(v0);
            }).flatMap((v0) -> {
                return v0.open();
            }).collect(ImmutableList.toImmutableList());
        }, this).thenCompose(packsToLoad -> {
            CloseableResourceManager resources = new MultiPackResourceManager(PackType.SERVER_DATA, packsToLoad);
            List<Registry.PendingTags<?>> postponedTags = TagLoader.loadTagsForExistingRegistries(resources, this.registries.compositeAccess());
            return ReloadableServerResources.loadResources(resources, this.registries, postponedTags, this.worldData.enabledFeatures(), isDedicatedServer() ? Commands.CommandSelection.DEDICATED : Commands.CommandSelection.INTEGRATED, getFunctionCompilationPermissions(), this.executor, this).whenComplete(unit, throwable -> {
                if (throwable != null) {
                    resources.close();
                }
            }).thenApply(managers -> {
                return new ReloadableResources(resources, managers);
            });
        }).thenAcceptAsync(newResources -> {
            this.resources.close();
            this.resources = newResources;
            this.packRepository.setSelected(packsToEnable);
            WorldDataConfiguration newConfig = new WorldDataConfiguration(getSelectedPacks(this.packRepository, true), this.worldData.enabledFeatures());
            this.worldData.setDataConfiguration(newConfig);
            this.resources.managers.updateComponentsAndStaticRegistryTags();
            this.resources.managers.getRecipeManager().finalizeRecipeLoading(this.worldData.enabledFeatures());
            getPlayerList().saveAll();
            getPlayerList().reloadResources();
            this.functionManager.replaceLibrary(this.resources.managers.getFunctionLibrary());
            this.structureTemplateManager.onResourceManagerReload(this.resources.resourceManager);
        }, (Executor) this);
        if (isSameThread()) {
            Objects.requireNonNull(result);
            managedBlock(this::isDone);
        }
        return result;
    }

    public static WorldDataConfiguration configurePackRepository(final PackRepository packRepository, final WorldDataConfiguration initialDataConfig, final boolean initMode, final boolean safeMode) {
        DataPackConfig dataPackConfig = initialDataConfig.dataPacks();
        FeatureFlagSet forcedFeatures = initMode ? FeatureFlagSet.of() : initialDataConfig.enabledFeatures();
        FeatureFlagSet allowedFeatures = initMode ? FeatureFlags.REGISTRY.allFlags() : initialDataConfig.enabledFeatures();
        packRepository.reload();
        if (safeMode) {
            return configureRepositoryWithSelection(packRepository, List.of("vanilla"), forcedFeatures, false);
        }
        Set<String> selected = new LinkedHashSet<>();
        for (String id : dataPackConfig.getEnabled()) {
            if (packRepository.isAvailable(id)) {
                selected.add(id);
            } else {
                LOGGER.warn("Missing data pack {}", id);
            }
        }
        for (Pack pack : packRepository.getAvailablePacks()) {
            String packId = pack.getId();
            if (!dataPackConfig.getDisabled().contains(packId)) {
                FeatureFlagSet packFeatures = pack.getRequestedFeatures();
                boolean isSelected = selected.contains(packId);
                if (!isSelected && pack.getPackSource().shouldAddAutomatically()) {
                    if (packFeatures.isSubsetOf(allowedFeatures)) {
                        LOGGER.info("Found new data pack {}, loading it automatically", packId);
                        selected.add(packId);
                    } else {
                        LOGGER.info("Found new data pack {}, but can't load it due to missing features {}", packId, FeatureFlags.printMissingFlags(allowedFeatures, packFeatures));
                    }
                }
                if (isSelected && !packFeatures.isSubsetOf(allowedFeatures)) {
                    LOGGER.warn("Pack {} requires features {} that are not enabled for this world, disabling pack.", packId, FeatureFlags.printMissingFlags(allowedFeatures, packFeatures));
                    selected.remove(packId);
                }
            }
        }
        if (selected.isEmpty()) {
            LOGGER.info("No datapacks selected, forcing vanilla");
            selected.add("vanilla");
        }
        return configureRepositoryWithSelection(packRepository, selected, forcedFeatures, true);
    }

    private static WorldDataConfiguration configureRepositoryWithSelection(final PackRepository packRepository, final Collection<String> selected, final FeatureFlagSet forcedFeatures, final boolean disableInactive) {
        packRepository.setSelected(selected);
        enableForcedFeaturePacks(packRepository, forcedFeatures);
        DataPackConfig packConfig = getSelectedPacks(packRepository, disableInactive);
        FeatureFlagSet packRequestedFeatures = packRepository.getRequestedFeatureFlags().join(forcedFeatures);
        return new WorldDataConfiguration(packConfig, packRequestedFeatures);
    }

    private static void enableForcedFeaturePacks(final PackRepository packRepository, final FeatureFlagSet forcedFeatures) {
        FeatureFlagSet providedFeatures = packRepository.getRequestedFeatureFlags();
        FeatureFlagSet missingFeatures = forcedFeatures.subtract(providedFeatures);
        if (missingFeatures.isEmpty()) {
            return;
        }
        ObjectArraySet objectArraySet = new ObjectArraySet(packRepository.getSelectedIds());
        for (Pack pack : packRepository.getAvailablePacks()) {
            if (missingFeatures.isEmpty()) {
                break;
            } else if (pack.getPackSource() == PackSource.FEATURE) {
                String packId = pack.getId();
                FeatureFlagSet packFeatures = pack.getRequestedFeatures();
                if (!packFeatures.isEmpty() && packFeatures.intersects(missingFeatures) && packFeatures.isSubsetOf(forcedFeatures)) {
                    if (!objectArraySet.add(packId)) {
                        throw new IllegalStateException("Tried to force '" + packId + "', but it was already enabled");
                    }
                    LOGGER.info("Found feature pack ('{}') for requested feature, forcing to enabled", packId);
                    missingFeatures = missingFeatures.subtract(packFeatures);
                }
            }
        }
        packRepository.setSelected(objectArraySet);
    }

    private static DataPackConfig getSelectedPacks(final PackRepository packRepository, final boolean disableInactive) {
        Collection<String> selected = packRepository.getSelectedIds();
        ImmutableList copyOf = ImmutableList.copyOf(selected);
        List<String> disabled = disableInactive ? packRepository.getAvailableIds().stream().filter(id -> {
            return !selected.contains(id);
        }).toList() : List.of();
        return new DataPackConfig(copyOf, disabled);
    }

    public void kickUnlistedPlayers() {
        if (!isEnforceWhitelist() || !isUsingWhitelist()) {
            return;
        }
        PlayerList playerList = getPlayerList();
        UserWhiteList whiteList = playerList.getWhiteList();
        List<ServerPlayer> players = List.copyOf(playerList.getPlayers());
        for (ServerPlayer player : players) {
            if (!whiteList.isWhiteListed(player.nameAndId())) {
                player.connection.disconnect(Component.translatable("multiplayer.disconnect.not_whitelisted"));
            }
        }
    }

    public PackRepository getPackRepository() {
        return this.packRepository;
    }

    public Commands getCommands() {
        return this.resources.managers.getCommands();
    }

    public CommandSourceStack createCommandSourceStack() {
        ServerLevel level = findRespawnDimension();
        if (level == null) {
            return null;
        }
        return createCommandSourceStack(level);
    }

    public CommandSourceStack createCommandSourceStack(final ServerLevel level) {
        return new CommandSourceStack(this, Vec3.atLowerCornerOf(level.getRespawnData().pos()), Vec2.ZERO, level, LevelBasedPermissionSet.OWNER, SERVER_COMMAND_SENDER_NAME, this);
    }

    public ServerLevel findRespawnDimension() {
        LevelData.RespawnData respawnData = getWorldData().overworldData().getRespawnData();
        ResourceKey<Level> respawnDimension = respawnData.dimension();
        ServerLevel respawnLevel = getLevel(respawnDimension);
        return respawnLevel != null ? respawnLevel : overworld();
    }

    public void setRespawnData(final LevelData.RespawnData respawnData) {
        ServerLevelData levelData = this.worldData.overworldData();
        LevelData.RespawnData oldRespawnData = levelData.getRespawnData();
        if (!oldRespawnData.equals(respawnData)) {
            levelData.setSpawn(respawnData);
            getPlayerList().broadcastAll(new ClientboundSetDefaultSpawnPositionPacket(respawnData));
            updateEffectiveRespawnData();
        }
    }

    public LevelData.RespawnData getRespawnData() {
        return this.effectiveRespawnData;
    }

    @Override // net.minecraft.commands.CommandSource
    public boolean acceptsSuccess() {
        return true;
    }

    @Override // net.minecraft.commands.CommandSource
    public boolean acceptsFailure() {
        return true;
    }

    public WorldGenSettings getWorldGenSettings() {
        return this.worldGenSettings;
    }

    public RecipeManager getRecipeManager() {
        return this.resources.managers.getRecipeManager();
    }

    public ServerScoreboard getScoreboard() {
        return this.scoreboard;
    }

    public CommandStorage getCommandStorage() {
        if (this.commandStorage == null) {
            throw new NullPointerException("Called before server init");
        }
        return this.commandStorage;
    }

    public Stopwatches getStopwatches() {
        if (this.stopwatches == null) {
            throw new NullPointerException("Called before server init");
        }
        return this.stopwatches;
    }

    public CustomBossEvents getCustomBossEvents() {
        return this.customBossEvents;
    }

    public RandomSource getRandomSequence(final Identifier key) {
        return this.randomSequences.get(key, this.worldGenSettings.options().seed());
    }

    public RandomSequences getRandomSequences() {
        return this.randomSequences;
    }

    public void setWeatherParameters(final int clearTime, final int rainTime, final boolean raining, final boolean thundering) {
        WeatherData weatherData = getWeatherData();
        weatherData.setClearWeatherTime(clearTime);
        weatherData.setRainTime(rainTime);
        weatherData.setThunderTime(rainTime);
        weatherData.setRaining(raining);
        weatherData.setThundering(thundering);
    }

    public WeatherData getWeatherData() {
        return this.weatherData;
    }

    public boolean isEnforceWhitelist() {
        return this.enforceWhitelist;
    }

    public void setEnforceWhitelist(final boolean enforceWhitelist) {
        this.enforceWhitelist = enforceWhitelist;
    }

    public boolean isUsingWhitelist() {
        return this.usingWhitelist;
    }

    public void setUsingWhitelist(final boolean usingWhitelist) {
        this.usingWhitelist = usingWhitelist;
    }

    public float getCurrentSmoothedTickTime() {
        return this.smoothedTickTimeMillis;
    }

    public ServerTickRateManager tickRateManager() {
        return this.tickRateManager;
    }

    public long getAverageTickTimeNanos() {
        return this.aggregatedTickTimesNanos / Math.min(100, Math.max(this.tickCount, 1));
    }

    public long[] getTickTimesNanos() {
        return this.tickTimesNanos;
    }

    public LevelBasedPermissionSet getProfilePermissions(final NameAndId nameAndId) {
        if (getPlayerList().isOp(nameAndId)) {
            ServerOpListEntry opListEntry = getPlayerList().getOps().get(nameAndId);
            if (opListEntry != null) {
                return opListEntry.permissions();
            }
            return operatorUserPermissions();
        }
        return LevelBasedPermissionSet.ALL;
    }

    public void dumpServerProperties(final Path path) throws IOException {
    }

    private void saveDebugReport(final Path output) {
        Path levelsDir = output.resolve("levels");
        try {
            for (Map.Entry<ResourceKey<Level>, ServerLevel> level : this.levels.entrySet()) {
                Identifier levelId = level.getKey().identifier();
                Path levelPath = levelId.resolveAgainst(levelsDir);
                Files.createDirectories(levelPath, new FileAttribute[0]);
                level.getValue().saveDebugReport(levelPath);
            }
            dumpGameRules(output.resolve("gamerules.txt"));
            dumpClasspath(output.resolve("classpath.txt"));
            dumpMiscStats(output.resolve("stats.txt"));
            dumpThreads(output.resolve("threads.txt"));
            dumpServerProperties(output.resolve("server.properties.txt"));
            dumpNativeModules(output.resolve("modules.txt"));
        } catch (IOException e) {
            LOGGER.warn("Failed to save debug report", e);
        }
    }

    private void dumpMiscStats(final Path path) throws IOException {
        Writer output = Files.newBufferedWriter(path, new OpenOption[0]);
        try {
            output.write(String.format(Locale.ROOT, "pending_tasks: %d\n", Integer.valueOf(getPendingTasksCount())));
            output.write(String.format(Locale.ROOT, "average_tick_time: %f\n", Float.valueOf(getCurrentSmoothedTickTime())));
            output.write(String.format(Locale.ROOT, "tick_times: %s\n", Arrays.toString(this.tickTimesNanos)));
            output.write(String.format(Locale.ROOT, "queue: %s\n", Util.backgroundExecutor()));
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

    private void dumpGameRules(final Path path) throws IOException {
        Writer output = Files.newBufferedWriter(path, new OpenOption[0]);
        try {
            final List<String> entries = new ArrayList<>();
            final GameRules gameRules = getGameRules();
            gameRules.visitGameRuleTypes(new GameRuleTypeVisitor(this) { // from class: net.minecraft.server.MinecraftServer.2
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.world.level.gamerules.GameRuleTypeVisitor
                public <T> void visit(final GameRule<T> gameRule) {
                    entries.add(String.format(Locale.ROOT, "%s=%s\n", gameRule.getIdentifier(), gameRules.getAsString(gameRule)));
                }
            });
            for (String entry : entries) {
                output.write(entry);
            }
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

    private void dumpClasspath(final Path path) throws IOException {
        Writer output = Files.newBufferedWriter(path, new OpenOption[0]);
        try {
            String classpath = System.getProperty("java.class.path");
            String separator = File.pathSeparator;
            for (String s : Splitter.on(separator).split(classpath)) {
                output.write(s);
                output.write(SigningCryptoUtils.MIME_LINE_SEPARATOR);
            }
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

    private void dumpThreads(final Path path) throws IOException {
        ThreadInfo[] threadInfos = Util.dumpThreadInfo();
        Arrays.sort(threadInfos, Comparator.comparing((v0) -> {
            return v0.getThreadName();
        }));
        Writer output = Files.newBufferedWriter(path, new OpenOption[0]);
        try {
            for (ThreadInfo threadInfo : threadInfos) {
                output.write(threadInfo.toString());
                output.write(10);
            }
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

    private void dumpNativeModules(final Path path) throws IOException {
        Writer output = Files.newBufferedWriter(path, new OpenOption[0]);
        try {
            List<NativeModuleLister.NativeModuleInfo> modules = new ArrayList<>(NativeModuleLister.listModules());
            modules.sort(Comparator.comparing((v0) -> {
                return v0.name();
            }, String.CASE_INSENSITIVE_ORDER));
            for (NativeModuleLister.NativeModuleInfo module : modules) {
                output.write(module.toString());
                output.write(10);
            }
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

    private ProfilerFiller createProfiler() {
        if (this.willStartRecordingMetrics) {
            this.metricsRecorder = ActiveMetricsRecorder.createStarted(new ServerMetricsSamplersProvider(Util.timeSource(), isDedicatedServer()), Util.timeSource(), Util.ioPool(), new MetricsPersister("server"), this.onMetricsRecordingStopped, reportPath -> {
                executeBlocking(() -> {
                    saveDebugReport(reportPath.resolve("server"));
                });
                this.onMetricsRecordingFinished.accept(reportPath);
            });
            this.willStartRecordingMetrics = false;
        }
        this.metricsRecorder.startTick();
        return SingleTickProfiler.decorateFiller(this.metricsRecorder.getProfiler(), SingleTickProfiler.createTickProfiler("Server"));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void endMetricsRecordingTick() {
        this.metricsRecorder.endTick();
    }

    public boolean isRecordingMetrics() {
        return this.metricsRecorder.isRecording();
    }

    public void startRecordingMetrics(final Consumer<ProfileResults> onStopped, final Consumer<Path> onFinished) {
        this.onMetricsRecordingStopped = report -> {
            stopRecordingMetrics();
            onStopped.accept(report);
        };
        this.onMetricsRecordingFinished = onFinished;
        this.willStartRecordingMetrics = true;
    }

    public void stopRecordingMetrics() {
        this.metricsRecorder = InactiveMetricsRecorder.INSTANCE;
    }

    public void finishRecordingMetrics() {
        this.metricsRecorder.end();
    }

    public void cancelRecordingMetrics() {
        this.metricsRecorder.cancel();
    }

    public Path getWorldPath(final LevelResource resource) {
        return this.storageSource.getLevelPath(resource);
    }

    public boolean forceSynchronousWrites() {
        return true;
    }

    public StructureTemplateManager getStructureTemplateManager() {
        return this.structureTemplateManager;
    }

    public WorldData getWorldData() {
        return this.worldData;
    }

    public RegistryAccess.Frozen registryAccess() {
        return this.registries.compositeAccess();
    }

    public LayeredRegistryAccess<RegistryLayer> registries() {
        return this.registries;
    }

    public ReloadableServerRegistries.Holder reloadableRegistries() {
        return this.resources.managers.fullRegistries();
    }

    public TextFilter createTextFilterForPlayer(final ServerPlayer player) {
        return TextFilter.DUMMY;
    }

    public ServerPlayerGameMode createGameModeForPlayer(final ServerPlayer player) {
        return isDemo() ? new DemoMode(player) : new ServerPlayerGameMode(player);
    }

    public GameType getForcedGameType() {
        return null;
    }

    public boolean forceGameMode() {
        return false;
    }

    public void setForceGameMode(final boolean forceGameMode) {
    }

    public ResourceManager getResourceManager() {
        return this.resources.resourceManager;
    }

    public boolean isCurrentlySaving() {
        return this.isSaving;
    }

    public boolean isTimeProfilerRunning() {
        return this.debugCommandProfilerDelayStart || this.debugCommandProfiler != null;
    }

    public void startTimeProfiler() {
        this.debugCommandProfilerDelayStart = true;
    }

    public ProfileResults stopTimeProfiler() {
        if (this.debugCommandProfiler == null) {
            return EmptyProfileResults.EMPTY;
        }
        ProfileResults results = this.debugCommandProfiler.stop(Util.getNanos(), this.tickCount);
        this.debugCommandProfiler = null;
        return results;
    }

    public int getMaxChainedNeighborUpdates() {
        return SharedConstants.MAX_CHAINED_NEIGHBOR_UPDATES;
    }

    public void logChatMessage(final Component message, final ChatType.Bound chatType, final String tag) {
        String decoratedMessage = chatType.decorate(message).getString();
        if (tag != null) {
            LOGGER.info("[{}] {}", tag, decoratedMessage);
        } else {
            LOGGER.info("{}", decoratedMessage);
        }
    }

    public ChatDecorator getChatDecorator() {
        return ChatDecorator.PLAIN;
    }

    public boolean logIPs() {
        return true;
    }

    public void handleCustomClickAction(final Identifier id, final Optional<Tag> payload) {
        LOGGER.debug("Received custom click action {} with payload {}", id, payload.orElse(null));
    }

    public LevelLoadListener getLevelLoadListener() {
        return this.levelLoadListener;
    }

    public boolean setAutoSave(final boolean enable) {
        boolean success = false;
        for (ServerLevel level : getAllLevels()) {
            if (level != null && level.noSave == enable) {
                level.noSave = !enable;
                success = true;
            }
        }
        return success;
    }

    public boolean isAutoSave() {
        for (ServerLevel level : getAllLevels()) {
            if (level != null && !level.noSave) {
                return true;
            }
        }
        return false;
    }

    public <T> void onGameRuleChanged(final GameRule<T> rule, final T value) {
        notificationManager().onGameRuleChanged(rule, value);
        if (rule == GameRules.REDUCED_DEBUG_INFO) {
            byte event = ((Boolean) value).booleanValue() ? (byte) 22 : (byte) 23;
            for (ServerPlayer player : getPlayerList().getPlayers()) {
                player.connection.send(new ClientboundEntityEventPacket(player, event));
            }
        } else if (rule == GameRules.LIMITED_CRAFTING || rule == GameRules.IMMEDIATE_RESPAWN) {
            ClientboundGameEventPacket.Type eventType = rule == GameRules.LIMITED_CRAFTING ? ClientboundGameEventPacket.LIMITED_CRAFTING : ClientboundGameEventPacket.IMMEDIATE_RESPAWN;
            ClientboundGameEventPacket packet = new ClientboundGameEventPacket(eventType, ((Boolean) value).booleanValue() ? 1.0f : 0.0f);
            getPlayerList().getPlayers().forEach(player2 -> {
                player2.connection.send(packet);
            });
        } else if (rule == GameRules.LOCATOR_BAR) {
            getAllLevels().forEach(level -> {
                ServerWaypointManager waypointManager = level.getWaypointManager();
                if (((Boolean) value).booleanValue()) {
                    List<ServerPlayer> players = level.players();
                    Objects.requireNonNull(waypointManager);
                    players.forEach(this::updatePlayer);
                    return;
                }
                waypointManager.breakAllConnections();
            });
        } else if (rule == GameRules.SPAWN_MONSTERS) {
            updateMobSpawningFlags();
        } else if (rule == GameRules.ADVANCE_TIME) {
            getPlayerList().broadcastAll(clockManager().createFullSyncPacket());
        }
    }

    @Deprecated
    public GameRules getGlobalGameRules() {
        return overworld().getGameRules();
    }

    public SavedDataStorage getDataStorage() {
        return this.savedDataStorage;
    }

    public TimerQueue<MinecraftServer> getScheduledEvents() {
        return this.scheduledEvents;
    }

    public GameRules getGameRules() {
        return this.gameRules;
    }

    /* loaded from: client (1).jar:net/minecraft/server/MinecraftServer$MultiplayerScope.class */
    public enum MultiplayerScope {
        OFF("off"),
        LAN("lan");
        
        private final Component translatable;
        private final Component tooltip;

        MultiplayerScope(final String key) {
            this.translatable = Component.translatable("menu.multiplayerOptions.network." + key);
            this.tooltip = Component.translatable("menu.multiplayerOptions.network." + key + ".tooltip");
        }

        public Component getDisplayName() {
            return this.translatable;
        }

        public Component getTooltip() {
            return this.tooltip;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/server/MinecraftServer$ServerResourcePackInfo.class */
    public static final class ServerResourcePackInfo extends Record {
        private final UUID id;
        private final String url;
        private final String hash;
        private final boolean isRequired;
        private final Component prompt;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.MinecraftServer.ServerResourcePackInfo.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.MinecraftServer.ServerResourcePackInfo.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.MinecraftServer.ServerResourcePackInfo.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.MinecraftServer.ServerResourcePackInfo.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.MinecraftServer.ServerResourcePackInfo.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.MinecraftServer.ServerResourcePackInfo.equals(java.lang.Object):boolean");
        }

        public ServerResourcePackInfo(UUID id, String url, String hash, boolean isRequired, Component prompt) {
            this.id = id;
            this.url = url;
            this.hash = hash;
            this.isRequired = isRequired;
            this.prompt = prompt;
        }

        public UUID id() {
            return this.id;
        }

        public String url() {
            return this.url;
        }

        public String hash() {
            return this.hash;
        }

        public boolean isRequired() {
            return this.isRequired;
        }

        public Component prompt() {
            return this.prompt;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/MinecraftServer$ReloadableResources.class */
    public static final class ReloadableResources extends Record implements AutoCloseable {
        private final CloseableResourceManager resourceManager;
        private final ReloadableServerResources managers;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.MinecraftServer.ReloadableResources.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.MinecraftServer.ReloadableResources.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.MinecraftServer.ReloadableResources.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.MinecraftServer.ReloadableResources.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.MinecraftServer.ReloadableResources.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.MinecraftServer.ReloadableResources.equals(java.lang.Object):boolean");
        }

        private ReloadableResources(CloseableResourceManager resourceManager, ReloadableServerResources managers) {
            this.resourceManager = resourceManager;
            this.managers = managers;
        }

        public CloseableResourceManager resourceManager() {
            return this.resourceManager;
        }

        public ReloadableServerResources managers() {
            return this.managers;
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            this.resourceManager.close();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/MinecraftServer$TimeProfiler.class */
    public static class TimeProfiler {
        private final long startNanos;
        private final int startTick;

        private TimeProfiler(final long startNanos, final int startTick) {
            this.startNanos = startNanos;
            this.startTick = startTick;
        }

        private ProfileResults stop(final long stopNanos, final int stopTick) {
            return new ProfileResults(this) { // from class: net.minecraft.server.MinecraftServer.TimeProfiler.1
                final /* synthetic */ TimeProfiler this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.util.profiling.ProfileResults
                public List<ResultField> getTimes(final String path) {
                    return Collections.emptyList();
                }

                @Override // net.minecraft.util.profiling.ProfileResults
                public boolean saveResults(final Path file) {
                    return false;
                }

                @Override // net.minecraft.util.profiling.ProfileResults
                public long getStartTimeNano() {
                    return this.this$0.startNanos;
                }

                @Override // net.minecraft.util.profiling.ProfileResults
                public int getStartTimeTicks() {
                    return this.this$0.startTick;
                }

                @Override // net.minecraft.util.profiling.ProfileResults
                public long getEndTimeNano() {
                    return stopNanos;
                }

                @Override // net.minecraft.util.profiling.ProfileResults
                public int getEndTimeTicks() {
                    return stopTick;
                }

                @Override // net.minecraft.util.profiling.ProfileResults
                public String getProfilerResults() {
                    return LocalTime.ROOT_LOCALE;
                }
            };
        }
    }

    public boolean acceptsTransfers() {
        return false;
    }

    @Override // net.minecraft.server.ServerInfo
    public boolean acceptsConnection(final Connection connection, final ServerConnectionDetails details) {
        return true;
    }

    private void storeChunkIoError(final CrashReport report, final ChunkPos pos, final RegionStorageInfo storageInfo) {
        Util.ioPool().execute(() -> {
            try {
                Path debugDir = getFile("debug");
                FileUtil.createDirectoriesSafe(debugDir);
                String sanitizedLevelName = FileUtil.sanitizeName(storageInfo.level());
                Path reportFile = debugDir.resolve("chunk-" + sanitizedLevelName + "-" + Util.getFilenameFormattedDateTime() + "-server.txt");
                FileStore fileStore = Files.getFileStore(debugDir);
                long remainingSpace = fileStore.getUsableSpace();
                if (remainingSpace < 8192) {
                    LOGGER.warn("Not storing chunk IO report due to low space on drive {}", fileStore.name());
                    return;
                }
                CrashReportCategory category = report.addCategory("Chunk Info");
                Objects.requireNonNull(storageInfo);
                category.setDetail("Level", this::level);
                category.setDetail(ServerPlayer.TAG_DIMENSION, () -> {
                    return storageInfo.dimension().identifier().toString();
                });
                Objects.requireNonNull(storageInfo);
                category.setDetail(JfrProfiler.STORAGE_CATEGORY, this::type);
                Objects.requireNonNull(pos);
                category.setDetail(DefaultVertexFormat.POSITION_SEMANTIC_NAME, this::toString);
                report.saveToFile(reportFile, ReportType.CHUNK_IO_ERROR);
                LOGGER.info("Saved details to {}", report.getSaveFile());
            } catch (Exception e) {
                LOGGER.warn("Failed to store chunk IO exception", e);
            }
        });
    }

    public void reportChunkLoadFailure(final Throwable throwable, final RegionStorageInfo storageInfo, final ChunkPos pos) {
        LOGGER.error("Failed to load chunk {},{}", new Object[]{Integer.valueOf(pos.x()), Integer.valueOf(pos.z()), throwable});
        this.suppressedExceptions.addEntry("chunk/load", throwable);
        storeChunkIoError(CrashReport.forThrowable(throwable, "Chunk load failure"), pos, storageInfo);
        warnOnLowDiskSpace();
    }

    public void reportChunkSaveFailure(final Throwable throwable, final RegionStorageInfo storageInfo, final ChunkPos pos) {
        LOGGER.error("Failed to save chunk {},{}", new Object[]{Integer.valueOf(pos.x()), Integer.valueOf(pos.z()), throwable});
        this.suppressedExceptions.addEntry("chunk/save", throwable);
        storeChunkIoError(CrashReport.forThrowable(throwable, "Chunk save failure"), pos, storageInfo);
        warnOnLowDiskSpace();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void warnOnLowDiskSpace() {
        if (this.storageSource.checkForLowDiskSpace()) {
            sendLowDiskSpaceWarning();
        }
    }

    public void sendLowDiskSpaceWarning() {
        LOGGER.warn("Low disk space! Might not be able to save the world.");
    }

    public void reportPacketHandlingException(final Throwable throwable, final PacketType<?> packetType) {
        this.suppressedExceptions.addEntry("packet/" + String.valueOf(packetType), throwable);
    }

    public ServerLinks serverLinks() {
        return ServerLinks.EMPTY;
    }

    protected int pauseWhenEmptySeconds() {
        return 0;
    }

    public PacketProcessor packetProcessor() {
        return this.packetProcessor;
    }

    public ServerDebugSubscribers debugSubscribers() {
        return this.debugSubscribers;
    }
}
