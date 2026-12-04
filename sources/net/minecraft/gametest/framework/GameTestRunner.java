package net.minecraft.gametest.framework;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestRunner.class */
public class GameTestRunner {
    public static final int DEFAULT_TESTS_PER_ROW = 8;
    private static final Logger LOGGER = LogUtils.getLogger();
    private final MinecraftServer server;
    private final GameTestTicker testTicker;
    private final List<GameTestInfo> allTestInfos;
    private ImmutableList<GameTestBatch> batches;
    private final GameTestBatcher testBatcher;
    private TestEnvironmentDefinition.Activation<?> currentEnvironment;
    private final StructureSpawner existingStructureSpawner;
    private final StructureSpawner newStructureSpawner;
    private final boolean haltOnError;
    private final boolean clearBetweenBatches;
    private final List<GameTestBatchListener> batchListeners = new ArrayList();
    private final List<GameTestInfo> scheduledForRerun = new ArrayList();
    private boolean stopped = true;

    /* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestRunner$GameTestBatcher.class */
    public interface GameTestBatcher {
        Collection<GameTestBatch> batch(Collection<GameTestInfo> infos);
    }

    /* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestRunner$StructureSpawner.class */
    public interface StructureSpawner {
        public static final StructureSpawner IN_PLACE = testInfo -> {
            return Optional.ofNullable(testInfo.prepareTestStructure()).map(e -> {
                return e.startExecution(1);
            });
        };
        public static final StructureSpawner NOT_SET = testInfo -> {
            return Optional.empty();
        };

        Optional<GameTestInfo> spawnStructure(GameTestInfo testInfo);

        default void onBatchStart(final MinecraftServer server) {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestRunner$Builder.class */
    public static class Builder {
        private final MinecraftServer server;
        private final Collection<GameTestBatch> batches;
        private final GameTestTicker testTicker = GameTestTicker.SINGLETON;
        private GameTestBatcher batcher = GameTestBatchFactory.fromGameTestInfo();
        private StructureSpawner existingStructureSpawner = StructureSpawner.IN_PLACE;
        private StructureSpawner newStructureSpawner = StructureSpawner.NOT_SET;
        private boolean haltOnError = false;
        private boolean clearBetweenBatches = false;

        private Builder(final Collection<GameTestBatch> batches, final MinecraftServer server) {
            this.batches = batches;
            this.server = server;
        }

        public static Builder fromBatches(final Collection<GameTestBatch> batches, final MinecraftServer server) {
            return new Builder(batches, server);
        }

        public static Builder fromInfo(final Collection<GameTestInfo> tests, final MinecraftServer server) {
            return fromBatches(GameTestBatchFactory.fromGameTestInfo().batch(tests), server);
        }

        public Builder haltOnError() {
            this.haltOnError = true;
            return this;
        }

        public Builder clearBetweenBatches() {
            this.clearBetweenBatches = true;
            return this;
        }

        public Builder newStructureSpawner(final StructureSpawner structureSpawner) {
            this.newStructureSpawner = structureSpawner;
            return this;
        }

        public Builder existingStructureSpawner(final StructureGridSpawner spawner) {
            this.existingStructureSpawner = spawner;
            return this;
        }

        public Builder batcher(final GameTestBatcher batcher) {
            this.batcher = batcher;
            return this;
        }

        public GameTestRunner build() {
            return new GameTestRunner(this.batcher, this.batches, this.server, this.testTicker, this.existingStructureSpawner, this.newStructureSpawner, this.haltOnError, this.clearBetweenBatches);
        }
    }

    protected GameTestRunner(final GameTestBatcher batcher, final Collection<GameTestBatch> batches, final MinecraftServer server, final GameTestTicker testTicker, final StructureSpawner existingStructureSpawner, final StructureSpawner newStructureSpawner, final boolean haltOnError, final boolean clearBetweenBatches) {
        this.server = server;
        this.testTicker = testTicker;
        this.testBatcher = batcher;
        this.existingStructureSpawner = existingStructureSpawner;
        this.newStructureSpawner = newStructureSpawner;
        this.batches = ImmutableList.copyOf(batches);
        this.haltOnError = haltOnError;
        this.clearBetweenBatches = clearBetweenBatches;
        this.allTestInfos = (List) this.batches.stream().flatMap(batch -> {
            return batch.gameTestInfos().stream();
        }).collect(Util.toMutableList());
        testTicker.setRunner(this);
        this.allTestInfos.forEach(info -> {
            info.addListener(new ReportGameListener());
        });
    }

    public List<GameTestInfo> getTestInfos() {
        return this.allTestInfos;
    }

    public void start() {
        this.stopped = false;
        runBatch(0);
    }

    public void stop() {
        this.stopped = true;
        if (this.currentEnvironment != null) {
            endCurrentEnvironment();
        }
    }

    public void rerunTest(final GameTestInfo info) {
        GameTestInfo copy = info.copyReset();
        info.getListeners().forEach(listener -> {
            listener.testAddedForRerun(info, copy, this);
        });
        this.allTestInfos.add(copy);
        this.scheduledForRerun.add(copy);
        if (this.stopped) {
            runScheduledRerunTests();
        }
    }

    private void runBatch(final int batchIndex) {
        if (batchIndex >= this.batches.size()) {
            endCurrentEnvironment();
            runScheduledRerunTests();
            return;
        }
        if (batchIndex > 0 && this.clearBetweenBatches) {
            GameTestBatch lastBatch = (GameTestBatch) this.batches.get(batchIndex - 1);
            lastBatch.gameTestInfos().forEach(gameTestInfo -> {
                ServerLevel level = gameTestInfo.getLevel();
                TestInstanceBlockEntity testInstanceBlockEntity = gameTestInfo.getTestInstanceBlockEntity();
                StructureUtils.clearSpaceForStructure(testInstanceBlockEntity.getTestBoundingBox(), level);
                level.destroyBlock(testInstanceBlockEntity.getBlockPos(), false);
            });
        }
        final GameTestBatch currentBatch = (GameTestBatch) this.batches.get(batchIndex);
        this.existingStructureSpawner.onBatchStart(this.server);
        this.newStructureSpawner.onBatchStart(this.server);
        Collection<GameTestInfo> testInfosForThisBatch = createStructuresForBatch(currentBatch.gameTestInfos());
        LOGGER.info("Running test environment '{}' batch {} ({} tests)...", new Object[]{currentBatch.environment().getRegisteredName(), Integer.valueOf(currentBatch.index()), Integer.valueOf(testInfosForThisBatch.size())});
        endCurrentEnvironment();
        this.currentEnvironment = TestEnvironmentDefinition.activate(currentBatch.environment().value(), this.server.getLevel(currentBatch.dimension()));
        this.batchListeners.forEach(listener -> {
            listener.testBatchStarting(currentBatch);
        });
        final MultipleTestTracker currentBatchTracker = new MultipleTestTracker();
        Objects.requireNonNull(currentBatchTracker);
        testInfosForThisBatch.forEach(this::addTestToTrack);
        currentBatchTracker.addListener(new GameTestListener(this) { // from class: net.minecraft.gametest.framework.GameTestRunner.1
            final /* synthetic */ GameTestRunner this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            private void testCompleted(final GameTestInfo testInfo) {
                if (currentBatchTracker.isDone()) {
                    List<GameTestBatchListener> list = this.this$0.batchListeners;
                    GameTestBatch gameTestBatch = currentBatch;
                    list.forEach(listener2 -> {
                        listener2.testBatchFinished(gameTestBatch);
                    });
                    new LongArraySet(testInfo.getLevel().getForceLoadedChunks()).forEach(pos -> {
                        testInfo.getLevel().setChunkForced(ChunkPos.getX(pos), ChunkPos.getZ(pos), false);
                    });
                    this.this$0.runBatch(batchIndex + 1);
                }
            }

            @Override // net.minecraft.gametest.framework.GameTestListener
            public void testStructureLoaded(final GameTestInfo testInfo) {
            }

            @Override // net.minecraft.gametest.framework.GameTestListener
            public void testPassed(final GameTestInfo testInfo, final GameTestRunner runner) {
                testInfo.getTestInstanceBlockEntity().removeBarriers();
                testCompleted(testInfo);
            }

            @Override // net.minecraft.gametest.framework.GameTestListener
            public void testFailed(final GameTestInfo testInfo, final GameTestRunner runner) {
                if (this.this$0.haltOnError) {
                    this.this$0.endCurrentEnvironment();
                    new LongArraySet(testInfo.getLevel().getForceLoadedChunks()).forEach(pos -> {
                        testInfo.getLevel().setChunkForced(ChunkPos.getX(pos), ChunkPos.getZ(pos), false);
                    });
                    GameTestTicker.SINGLETON.clear();
                    return;
                }
                testCompleted(testInfo);
            }

            @Override // net.minecraft.gametest.framework.GameTestListener
            public void testAddedForRerun(final GameTestInfo original, final GameTestInfo copy, final GameTestRunner runner) {
            }
        });
        GameTestTicker gameTestTicker = this.testTicker;
        Objects.requireNonNull(gameTestTicker);
        testInfosForThisBatch.forEach(this::add);
    }

    private void endCurrentEnvironment() {
        if (this.currentEnvironment != null) {
            this.currentEnvironment.teardown();
            this.currentEnvironment = null;
        }
    }

    private void runScheduledRerunTests() {
        if (!this.scheduledForRerun.isEmpty()) {
            LOGGER.info("Starting re-run of tests: {}", this.scheduledForRerun.stream().map(info -> {
                return info.id().toString();
            }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT)));
            this.batches = ImmutableList.copyOf(this.testBatcher.batch(this.scheduledForRerun));
            this.scheduledForRerun.clear();
            this.stopped = false;
            runBatch(0);
            return;
        }
        this.batches = ImmutableList.of();
        this.stopped = true;
    }

    public void addListener(final GameTestBatchListener listener) {
        this.batchListeners.add(listener);
    }

    private Collection<GameTestInfo> createStructuresForBatch(final Collection<GameTestInfo> batch) {
        return batch.stream().map(this::spawn).flatMap((v0) -> {
            return v0.stream();
        }).toList();
    }

    private Optional<GameTestInfo> spawn(final GameTestInfo testInfo) {
        if (testInfo.getTestBlockPos() == null) {
            return this.newStructureSpawner.spawnStructure(testInfo);
        }
        return this.existingStructureSpawner.spawnStructure(testInfo);
    }
}
