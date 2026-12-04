package net.minecraft.gametest.framework;

import com.google.common.base.Stopwatch;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.services.ServicesKeySet;
import com.mojang.brigadier.StringReader;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Lifecycle;
import java.net.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import net.minecraft.CrashReport;
import net.minecraft.ReportType;
import net.minecraft.SystemReport;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceSelectorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestBatchFactory;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.gizmos.GizmoCollector;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.LoggingLevelLoadListener;
import net.minecraft.server.notifications.EmptyNotificationService;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.server.players.UserNameToIdResolver;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.util.debugchart.SampleLogger;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestServer.class */
public class GameTestServer extends MinecraftServer {
    private static final int PROGRESS_REPORT_INTERVAL = 20;
    private static final int TEST_POSITION_RANGE = 14999992;
    private final LocalSampleLogger sampleLogger;
    private final Optional<String> testSelection;
    private final boolean verify;
    private final int repeatCount;
    private List<GameTestBatch> testBatches;
    private final Stopwatch stopwatch;
    private MultipleTestTracker testTracker;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Services NO_SERVICES = new Services(null, ServicesKeySet.EMPTY, null, new MockUserNameToIdResolver(), new MockProfileResolver());
    private static final FeatureFlagSet ENABLED_FEATURES = FeatureFlags.REGISTRY.allFlags().subtract(FeatureFlagSet.of(FeatureFlags.REDSTONE_EXPERIMENTS, FeatureFlags.MINECART_IMPROVEMENTS));
    private static final WorldOptions WORLD_OPTIONS = new WorldOptions(0, false, false);

    public static GameTestServer create(final Thread serverThread, final LevelStorageSource.LevelStorageAccess levelStorageSource, final PackRepository packRepository, final Optional<String> testSelection, final boolean verify, final int repeatCount) {
        packRepository.reload();
        ArrayList<String> enabledPacks = new ArrayList<>(packRepository.getAvailableIds());
        enabledPacks.remove("vanilla");
        enabledPacks.addFirst("vanilla");
        WorldDataConfiguration defaultTestConfig = new WorldDataConfiguration(new DataPackConfig(enabledPacks, List.of()), ENABLED_FEATURES);
        LevelSettings testSettings = new LevelSettings("Test Level", GameType.CREATIVE, LevelSettings.DifficultySettings.DEFAULT, true, defaultTestConfig);
        WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, defaultTestConfig, false, true);
        WorldLoader.InitConfig initConfig = new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.DEDICATED, LevelBasedPermissionSet.OWNER);
        try {
            LOGGER.debug("Starting resource loading");
            Stopwatch stopwatch = Stopwatch.createStarted();
            WorldStem worldStem = (WorldStem) Util.blockUntilDone(executor -> {
                return WorldLoader.load(initConfig, context -> {
                    Registry<LevelStem> noDatapackDimensions = new MappedRegistry(Registries.LEVEL_STEM, Lifecycle.stable()).freeze();
                    WorldDimensions worldDimensions = ((WorldPreset) context.datapackWorldRegistries().lookupOrThrow((ResourceKey) Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT_ALL_DIMENSIONS).value()).createWorldDimensions();
                    WorldDimensions.Complete dimensions = worldDimensions.bake(noDatapackDimensions);
                    PrimaryLevelData levelData = new PrimaryLevelData(testSettings, dimensions.specialWorldProperty(), dimensions.lifecycle());
                    return new WorldLoader.DataLoadOutput(new LevelDataAndDimensions.WorldDataAndGenSettings(levelData, new WorldGenSettings(WORLD_OPTIONS, worldDimensions)), dimensions.dimensionsRegistryAccess());
                }, WorldStem::new, Util.backgroundExecutor(), executor);
            }).get();
            stopwatch.stop();
            LOGGER.debug("Finished resource loading after {} ms", Long.valueOf(stopwatch.elapsed(TimeUnit.MILLISECONDS)));
            return new GameTestServer(serverThread, levelStorageSource, packRepository, worldStem, testSelection, verify, repeatCount);
        } catch (Exception e) {
            LOGGER.warn("Failed to load vanilla datapack, bit oops", e);
            System.exit(-1);
            throw new IllegalStateException();
        }
    }

    private GameTestServer(final Thread serverThread, final LevelStorageSource.LevelStorageAccess levelStorageSource, final PackRepository packRepository, final WorldStem worldStem, final Optional<String> testSelection, final boolean verify, final int repeatCount) {
        super(serverThread, levelStorageSource, packRepository, worldStem, Optional.of(new GameRules(ENABLED_FEATURES)), Proxy.NO_PROXY, DataFixers.getDataFixer(), NO_SERVICES, LoggingLevelLoadListener.forDedicatedServer(), false, new NotificationManager(), DEFAULT_MIN_REKEY_TIME_MS);
        this.sampleLogger = new LocalSampleLogger(4);
        this.testBatches = new ArrayList();
        this.stopwatch = Stopwatch.createUnstarted();
        this.testSelection = testSelection;
        this.repeatCount = repeatCount;
        this.verify = verify;
    }

    @Override // net.minecraft.server.MinecraftServer
    protected boolean initServer() {
        setPlayerList(new PlayerList(this, this, registries(), this.playerDataStorage, new EmptyNotificationService()) { // from class: net.minecraft.gametest.framework.GameTestServer.1
            {
                Objects.requireNonNull(this);
            }
        });
        Gizmos.withCollector(GizmoCollector.NOOP);
        loadLevel();
        this.testBatches = evaluateTestsToRun(this);
        LOGGER.info("Started game test server");
        return true;
    }

    private List<GameTestBatch> evaluateTestsToRun(final MinecraftServer server) {
        Collection<Holder.Reference<GameTestInstance>> tests;
        GameTestBatchFactory.TestDecorator decorator;
        Registry<GameTestInstance> testRegistry = server.registryAccess().lookupOrThrow((ResourceKey) Registries.TEST_INSTANCE);
        if (this.testSelection.isPresent()) {
            tests = getTestsForSelection(server.registryAccess(), this.testSelection.get()).filter(test -> {
                return !((GameTestInstance) test.value()).manualOnly();
            }).toList();
            if (tests.isEmpty()) {
                LOGGER.warn("Test selection matcher ({}) found no tests", this.testSelection.get());
                System.exit(-1);
            }
            if (this.verify) {
                decorator = GameTestServer::rotateAndMultiply;
                LOGGER.info("Verify requested. Will run each test that matches {} {} times", this.testSelection.get(), Integer.valueOf(100 * Rotation.values().length));
            } else if (this.repeatCount > 0) {
                decorator = this::multiplyTest;
                LOGGER.info("Each test that matches {} will be run {} times (total: {})", new Object[]{this.testSelection.get(), Integer.valueOf(this.repeatCount), Integer.valueOf(tests.size() * this.repeatCount)});
            } else {
                decorator = GameTestBatchFactory.DIRECT;
                LOGGER.info("Will run tests matching {} ({} tests)", this.testSelection.get(), Integer.valueOf(tests.size()));
            }
        } else {
            tests = testRegistry.listElements().filter(test2 -> {
                return !((GameTestInstance) test2.value()).manualOnly();
            }).toList();
            decorator = GameTestBatchFactory.DIRECT;
        }
        return GameTestBatchFactory.divideIntoBatches(tests, decorator, server);
    }

    private static Stream<GameTestInfo> rotateAndMultiply(final Holder.Reference<GameTestInstance> test, final ServerLevel level) {
        Rotation[] values;
        Stream.Builder<GameTestInfo> builder = Stream.builder();
        for (Rotation rotation : Rotation.values()) {
            for (int i = 0; i < 100; i++) {
                builder.add(new GameTestInfo(test, rotation, level, RetryOptions.noRetries()));
            }
        }
        return builder.build();
    }

    public static Stream<Holder.Reference<GameTestInstance>> getTestsForSelection(final HolderLookup.Provider registries, final String selection) {
        return ResourceSelectorArgument.parse(new StringReader(selection), registries.lookupOrThrow((ResourceKey) Registries.TEST_INSTANCE)).stream();
    }

    private Stream<GameTestInfo> multiplyTest(final Holder.Reference<GameTestInstance> test, final ServerLevel level) {
        Stream.Builder<GameTestInfo> builder = Stream.builder();
        for (int i = 0; i < this.repeatCount; i++) {
            builder.add(new GameTestInfo(test, Rotation.NONE, level, RetryOptions.noRetries()));
        }
        return builder.build();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void tickServer(final BooleanSupplier haveTime) {
        super.tickServer(haveTime);
        ServerLevel level = overworld();
        if (!haveTestsStarted()) {
            startTests(level);
        }
        if (level.getGameTime() % 20 == 0) {
            LOGGER.info("{}", this.testTracker.getProgressBar());
        }
        if (this.testTracker.isDone()) {
            halt(false);
            LOGGER.info("{}", this.testTracker.getProgressBar());
            GlobalTestReporter.finish();
            LOGGER.info("========= {} GAME TESTS COMPLETE IN {} ======================", Integer.valueOf(this.testTracker.getTotalCount()), this.stopwatch.stop());
            if (this.testTracker.hasFailedRequired()) {
                LOGGER.info("{} required tests failed :(", Integer.valueOf(this.testTracker.getFailedRequiredCount()));
                this.testTracker.getFailedRequired().forEach(GameTestServer::logFailedTest);
            } else {
                LOGGER.info("All {} required tests passed :)", Integer.valueOf(this.testTracker.getTotalCount()));
            }
            if (this.testTracker.hasFailedOptional()) {
                LOGGER.info("{} optional tests failed", Integer.valueOf(this.testTracker.getFailedOptionalCount()));
                this.testTracker.getFailedOptional().forEach(GameTestServer::logFailedTest);
            }
            LOGGER.info("====================================================");
        }
    }

    private static void logFailedTest(final GameTestInfo testInfo) {
        if (testInfo.getRotation() != Rotation.NONE) {
            LOGGER.info("   - {} with rotation {}: {}", new Object[]{testInfo.id(), testInfo.getRotation().getSerializedName(), testInfo.getError().getDescription().getString()});
        } else {
            LOGGER.info("   - {}: {}", testInfo.id(), testInfo.getError().getDescription().getString());
        }
    }

    @Override // net.minecraft.server.MinecraftServer
    protected SampleLogger getTickTimeLogger() {
        return this.sampleLogger;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isTickTimeLoggingEnabled() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void waitUntilNextTick() {
        runAllTasks();
    }

    @Override // net.minecraft.server.MinecraftServer
    public SystemReport fillServerSystemReport(final SystemReport systemReport) {
        systemReport.setDetail("Type", "Game test server");
        return systemReport;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void onServerExit() {
        super.onServerExit();
        LOGGER.info("Game test server shutting down");
        System.exit(this.testTracker != null ? this.testTracker.getFailedRequiredCount() : -1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.MinecraftServer
    public void onServerCrash(final CrashReport report) {
        super.onServerCrash(report);
        LOGGER.error("Game test server crashed\n{}", report.getFriendlyReport(ReportType.CRASH));
        System.exit(1);
    }

    private void startTests(final ServerLevel level) {
        RandomSource random = level.getRandom();
        BlockPos startPos = new BlockPos(random.nextIntBetweenInclusive(-14999992, TEST_POSITION_RANGE), 4, random.nextIntBetweenInclusive(-14999992, TEST_POSITION_RANGE));
        level.setRespawnData(LevelData.RespawnData.of(level.dimension(), startPos, 0.0f, 0.0f));
        GameTestRunner runner = GameTestRunner.Builder.fromBatches(this.testBatches, this).newStructureSpawner(new StructureGridSpawner(resourceKey -> {
            return startPos;
        }, 8, false)).build();
        Collection<GameTestInfo> testInfos = runner.getTestInfos();
        this.testTracker = new MultipleTestTracker(testInfos);
        LOGGER.info("{} tests are now running at position {}!", Integer.valueOf(this.testTracker.getTotalCount()), startPos.toShortString());
        this.stopwatch.reset();
        this.stopwatch.start();
        runner.start();
    }

    private boolean haveTestsStarted() {
        return this.testTracker != null;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isHardcore() {
        return false;
    }

    @Override // net.minecraft.server.MinecraftServer
    public LevelBasedPermissionSet operatorUserPermissions() {
        return LevelBasedPermissionSet.ALL;
    }

    @Override // net.minecraft.server.MinecraftServer
    public PermissionSet getFunctionCompilationPermissions() {
        return LevelBasedPermissionSet.OWNER;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean shouldRconBroadcast() {
        return false;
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
        return false;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isPublished() {
        return false;
    }

    @Override // net.minecraft.server.MinecraftServer, net.minecraft.commands.CommandSource
    public boolean shouldInformAdmins() {
        return false;
    }

    @Override // net.minecraft.server.MinecraftServer
    public boolean isSingleplayerOwner(final NameAndId nameAndId) {
        return false;
    }

    @Override // net.minecraft.server.ServerInfo
    public int getMaxPlayers() {
        return 1;
    }

    /* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestServer$MockUserNameToIdResolver.class */
    private static class MockUserNameToIdResolver implements UserNameToIdResolver {
        private final Set<NameAndId> savedIds = new HashSet();

        private MockUserNameToIdResolver() {
        }

        @Override // net.minecraft.server.players.UserNameToIdResolver
        public void add(final NameAndId nameAndId) {
            this.savedIds.add(nameAndId);
        }

        @Override // net.minecraft.server.players.UserNameToIdResolver
        public Optional<NameAndId> get(final String name) {
            return this.savedIds.stream().filter(e -> {
                return e.name().equals(name);
            }).findFirst().or(() -> {
                return Optional.of(NameAndId.createOffline(name));
            });
        }

        @Override // net.minecraft.server.players.UserNameToIdResolver
        public Optional<NameAndId> get(final UUID id) {
            return this.savedIds.stream().filter(e -> {
                return e.id().equals(id);
            }).findFirst();
        }

        @Override // net.minecraft.server.players.UserNameToIdResolver
        public void resolveOfflineUsers(final boolean value) {
        }

        @Override // net.minecraft.server.players.UserNameToIdResolver
        public void save() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestServer$MockProfileResolver.class */
    private static class MockProfileResolver implements ProfileResolver {
        private MockProfileResolver() {
        }

        @Override // net.minecraft.server.players.ProfileResolver
        public Optional<GameProfile> fetchByName(final String name) {
            return Optional.empty();
        }

        @Override // net.minecraft.server.players.ProfileResolver
        public Optional<GameProfile> fetchById(final UUID id) {
            return Optional.empty();
        }
    }
}
