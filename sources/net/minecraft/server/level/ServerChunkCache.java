package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.util.DevUtil;
import net.minecraft.util.FileUtil;
import net.minecraft.util.Util;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import net.minecraft.world.level.entity.ChunkStatusUpdateListener;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.SavedDataStorage;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/level/ServerChunkCache.class */
public class ServerChunkCache extends ChunkSource {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final DistanceManager distanceManager;
    private final ServerLevel level;
    private final ThreadedLevelLightEngine lightEngine;
    private final MainThreadExecutor mainThreadProcessor;
    public final ChunkMap chunkMap;
    private final SavedDataStorage savedDataStorage;
    private final TicketStorage ticketStorage;
    private static final int CACHE_SIZE = 4;
    @VisibleForDebug
    private NaturalSpawner.SpawnState lastSpawnState;
    private boolean spawnEnemies = true;
    private final long[] lastChunkPos = new long[4];
    private final ChunkStatus[] lastChunkStatus = new ChunkStatus[4];
    private final ChunkAccess[] lastChunk = new ChunkAccess[4];
    private final List<LevelChunk> spawningChunks = new ObjectArrayList();
    private final Set<ChunkHolder> chunkHoldersToBroadcast = new ReferenceOpenHashSet();
    private final Thread mainThread = Thread.currentThread();

    public ServerChunkCache(final ServerLevel level, final LevelStorageSource.LevelStorageAccess levelStorage, final DataFixer fixerUpper, final StructureTemplateManager structureTemplateManager, final Executor executor, final ChunkGenerator generator, final int viewDistance, final int simulationDistance, final boolean syncWrites, final ChunkStatusUpdateListener chunkStatusListener) {
        this.level = level;
        this.mainThreadProcessor = new MainThreadExecutor(this, level);
        Path dataFolder = levelStorage.getDimensionPath(level.dimension()).resolve("data");
        try {
            FileUtil.createDirectoriesSafe(dataFolder);
        } catch (IOException e) {
            LOGGER.error("Failed to create dimension data storage directory", e);
        }
        this.savedDataStorage = new SavedDataStorage(dataFolder, fixerUpper, level.registryAccess());
        this.ticketStorage = (TicketStorage) this.savedDataStorage.computeIfAbsent(TicketStorage.TYPE);
        this.chunkMap = new ChunkMap(level, levelStorage, fixerUpper, structureTemplateManager, executor, this.mainThreadProcessor, this, generator, chunkStatusListener, this.ticketStorage, viewDistance, syncWrites);
        this.lightEngine = this.chunkMap.getLightEngine();
        this.distanceManager = this.chunkMap.getDistanceManager();
        this.distanceManager.updateSimulationDistance(simulationDistance);
        clearCache();
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public ThreadedLevelLightEngine getLightEngine() {
        return this.lightEngine;
    }

    private ChunkHolder getVisibleChunkIfPresent(final long key) {
        return this.chunkMap.getVisibleChunkIfPresent(key);
    }

    private void storeInCache(final long pos, final ChunkAccess chunk, final ChunkStatus status) {
        for (int i = 3; i > 0; i--) {
            this.lastChunkPos[i] = this.lastChunkPos[i - 1];
            this.lastChunkStatus[i] = this.lastChunkStatus[i - 1];
            this.lastChunk[i] = this.lastChunk[i - 1];
        }
        this.lastChunkPos[0] = pos;
        this.lastChunkStatus[0] = status;
        this.lastChunk[0] = chunk;
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public ChunkAccess getChunk(final int x, final int z, final ChunkStatus targetStatus, final boolean loadOrGenerate) {
        ChunkAccess chunkAccess;
        if (Thread.currentThread() != this.mainThread) {
            return (ChunkAccess) CompletableFuture.supplyAsync(() -> {
                return getChunk(x, z, targetStatus, loadOrGenerate);
            }, this.mainThreadProcessor).join();
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.incrementCounter("getChunk");
        long pos = ChunkPos.pack(x, z);
        for (int i = 0; i < 4; i++) {
            if (pos == this.lastChunkPos[i] && targetStatus == this.lastChunkStatus[i] && ((chunkAccess = this.lastChunk[i]) != null || !loadOrGenerate)) {
                return chunkAccess;
            }
        }
        profiler.incrementCounter("getChunkCacheMiss");
        CompletableFuture<ChunkResult<ChunkAccess>> serverFuture = getChunkFutureMainThread(x, z, targetStatus, loadOrGenerate);
        MainThreadExecutor mainThreadExecutor = this.mainThreadProcessor;
        Objects.requireNonNull(serverFuture);
        mainThreadExecutor.managedBlock(this::isDone);
        ChunkResult<ChunkAccess> chunkResult = serverFuture.join();
        ChunkAccess chunk = chunkResult.orElse(null);
        if (chunk == null && loadOrGenerate) {
            throw ((IllegalStateException) DevUtil.pauseInIde(new IllegalStateException("Chunk not there when requested: " + chunkResult.getError())));
        }
        storeInCache(pos, chunk, targetStatus);
        return chunk;
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public LevelChunk getChunkNow(final int x, final int z) {
        ChunkAccess chunk;
        if (Thread.currentThread() != this.mainThread) {
            return null;
        }
        Profiler.get().incrementCounter("getChunkNow");
        long pos = ChunkPos.pack(x, z);
        for (int i = 0; i < 4; i++) {
            if (pos == this.lastChunkPos[i] && this.lastChunkStatus[i] == ChunkStatus.FULL) {
                ChunkAccess chunkAccess = this.lastChunk[i];
                if (chunkAccess instanceof LevelChunk) {
                    LevelChunk levelChunk = (LevelChunk) chunkAccess;
                    return levelChunk;
                }
                return null;
            }
        }
        ChunkHolder chunkHolder = getVisibleChunkIfPresent(pos);
        if (chunkHolder != null && (chunk = chunkHolder.getChunkIfPresent(ChunkStatus.FULL)) != null) {
            storeInCache(pos, chunk, ChunkStatus.FULL);
            if (chunk instanceof LevelChunk) {
                LevelChunk levelChunk2 = (LevelChunk) chunk;
                return levelChunk2;
            }
            return null;
        }
        return null;
    }

    private void clearCache() {
        Arrays.fill(this.lastChunkPos, ChunkPos.INVALID_CHUNK_POS);
        Arrays.fill(this.lastChunkStatus, (Object) null);
        Arrays.fill(this.lastChunk, (Object) null);
    }

    public CompletableFuture<ChunkResult<ChunkAccess>> getChunkFuture(final int x, final int z, final ChunkStatus targetStatus, final boolean loadOrGenerate) {
        CompletableFuture<ChunkResult<ChunkAccess>> serverFuture;
        boolean isMainThread = Thread.currentThread() == this.mainThread;
        if (isMainThread) {
            serverFuture = getChunkFutureMainThread(x, z, targetStatus, loadOrGenerate);
            MainThreadExecutor mainThreadExecutor = this.mainThreadProcessor;
            Objects.requireNonNull(serverFuture);
            mainThreadExecutor.managedBlock(this::isDone);
        } else {
            serverFuture = CompletableFuture.supplyAsync(() -> {
                return getChunkFutureMainThread(x, z, targetStatus, loadOrGenerate);
            }, this.mainThreadProcessor).thenCompose(chunk -> {
                return chunk;
            });
        }
        return serverFuture;
    }

    private CompletableFuture<ChunkResult<ChunkAccess>> getChunkFutureMainThread(final int x, final int z, final ChunkStatus targetStatus, final boolean loadOrGenerate) {
        ChunkPos pos = new ChunkPos(x, z);
        long key = pos.pack();
        int targetTicketLevel = ChunkLevel.byStatus(targetStatus);
        ChunkHolder chunkHolder = getVisibleChunkIfPresent(key);
        if (loadOrGenerate) {
            addTicket(new Ticket(TicketType.UNKNOWN, targetTicketLevel), pos);
            if (chunkAbsent(chunkHolder, targetTicketLevel)) {
                ProfilerFiller profiler = Profiler.get();
                profiler.push("chunkLoad");
                runDistanceManagerUpdates();
                chunkHolder = getVisibleChunkIfPresent(key);
                profiler.pop();
                if (chunkAbsent(chunkHolder, targetTicketLevel)) {
                    throw ((IllegalStateException) DevUtil.pauseInIde(new IllegalStateException("No chunk holder after ticket has been added")));
                }
            }
        }
        if (chunkAbsent(chunkHolder, targetTicketLevel)) {
            return GenerationChunkHolder.UNLOADED_CHUNK_FUTURE;
        }
        return chunkHolder.scheduleChunkGenerationTask(targetStatus, this.chunkMap);
    }

    private boolean chunkAbsent(final ChunkHolder chunkHolder, final int targetTicketLevel) {
        return chunkHolder == null || chunkHolder.getTicketLevel() > targetTicketLevel;
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public boolean hasChunk(final int x, final int z) {
        ChunkHolder chunkHolder = getVisibleChunkIfPresent(new ChunkPos(x, z).pack());
        int targetTicketLevel = ChunkLevel.byStatus(ChunkStatus.FULL);
        return !chunkAbsent(chunkHolder, targetTicketLevel);
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource, net.minecraft.world.level.chunk.LightChunkGetter
    public LightChunk getChunkForLighting(final int x, final int z) {
        long key = ChunkPos.pack(x, z);
        ChunkHolder chunkHolder = getVisibleChunkIfPresent(key);
        if (chunkHolder == null) {
            return null;
        }
        return chunkHolder.getChunkIfPresentUnchecked(ChunkStatus.INITIALIZE_LIGHT.getParent());
    }

    @Override // net.minecraft.world.level.chunk.LightChunkGetter
    public Level getLevel() {
        return this.level;
    }

    public boolean pollTask() {
        return this.mainThreadProcessor.pollTask();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean runDistanceManagerUpdates() {
        boolean updated = this.distanceManager.runAllUpdates(this.chunkMap);
        boolean promoted = this.chunkMap.promoteChunkMap();
        this.chunkMap.runGenerationTasks();
        if (updated || promoted) {
            clearCache();
            return true;
        }
        return false;
    }

    public boolean isPositionTicking(final long chunkKey) {
        ChunkHolder holder;
        if (!this.level.shouldTickBlocksAt(chunkKey) || (holder = getVisibleChunkIfPresent(chunkKey)) == null) {
            return false;
        }
        return holder.getTickingChunkFuture().getNow(ChunkHolder.UNLOADED_LEVEL_CHUNK).isSuccess();
    }

    public void save(final boolean flushStorage) {
        runDistanceManagerUpdates();
        this.chunkMap.saveAllChunks(flushStorage);
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource, java.lang.AutoCloseable
    public void close() throws IOException {
        save(true);
        this.savedDataStorage.close();
        this.lightEngine.close();
        this.chunkMap.close();
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public void tick(final BooleanSupplier haveTime, final boolean tickChunks) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("purge");
        if (this.level.tickRateManager().runsNormally() || !tickChunks) {
            this.ticketStorage.purgeStaleTickets(this.chunkMap);
        }
        runDistanceManagerUpdates();
        profiler.popPush("chunks");
        if (tickChunks) {
            tickChunks();
            this.chunkMap.tick();
        }
        profiler.popPush("unload");
        this.chunkMap.tick(haveTime);
        profiler.pop();
        clearCache();
    }

    private void tickChunks() {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("pollingChunks");
        if (this.level.tickRateManager().runsNormally()) {
            profiler.push("tickingChunks");
            tickChunks(profiler);
            profiler.pop();
        }
        broadcastChangedChunks(profiler);
        profiler.pop();
    }

    private void broadcastChangedChunks(final ProfilerFiller profiler) {
        profiler.push("broadcast");
        for (ChunkHolder chunkHolder : this.chunkHoldersToBroadcast) {
            LevelChunk chunk = chunkHolder.getTickingChunk();
            if (chunk != null) {
                chunkHolder.broadcastChanges(chunk);
            }
        }
        this.chunkHoldersToBroadcast.clear();
        profiler.pop();
    }

    private void tickChunks(final ProfilerFiller profiler) {
        List<MobCategory> spawningCategories;
        profiler.push("naturalSpawnCount");
        int chunkCount = this.distanceManager.getNaturalSpawnChunkCount();
        NaturalSpawner.SpawnState spawnCookie = NaturalSpawner.createState(chunkCount, this.level, this::getFullChunk, new LocalMobCapCalculator(this.chunkMap));
        this.lastSpawnState = spawnCookie;
        boolean doMobSpawning = ((Boolean) this.level.getGameRules().get(GameRules.SPAWN_MOBS)).booleanValue();
        int tickSpeed = ((Integer) this.level.getGameRules().get(GameRules.RANDOM_TICK_SPEED)).intValue();
        if (doMobSpawning) {
            boolean spawnPersistent = this.level.getGameTime() % 400 == 0;
            spawningCategories = NaturalSpawner.getFilteredSpawningCategories(spawnCookie, this.spawnEnemies, spawnPersistent);
        } else {
            spawningCategories = List.of();
        }
        List<LevelChunk> spawningChunks = this.spawningChunks;
        try {
            profiler.popPush("filteringSpawningChunks");
            this.chunkMap.collectSpawningChunks(spawningChunks);
            profiler.popPush("shuffleSpawningChunks");
            Util.shuffle(spawningChunks, this.level.getRandom());
            profiler.popPush("tickSpawningChunks");
            for (LevelChunk chunk : spawningChunks) {
                tickSpawningChunk(chunk, spawningCategories, spawnCookie);
            }
            profiler.popPush("tickTickingChunks");
            this.chunkMap.forEachBlockTickingChunk(chunk2 -> {
                this.level.tickChunk(chunk2, tickSpeed);
            });
            if (doMobSpawning) {
                profiler.popPush("customSpawners");
                this.level.tickCustomSpawners(this.spawnEnemies);
            }
            profiler.pop();
        } finally {
            spawningChunks.clear();
        }
    }

    private void tickSpawningChunk(final LevelChunk chunk, final List<MobCategory> spawningCategories, final NaturalSpawner.SpawnState spawnCookie) {
        ChunkPos chunkPos = chunk.getPos();
        chunk.incrementInhabitedTime();
        if (this.distanceManager.inEntityTickingRange(chunkPos.pack())) {
            this.level.tickThunder(chunk);
        }
        if (!spawningCategories.isEmpty() && this.level.canSpawnEntitiesInChunk(chunkPos)) {
            NaturalSpawner.spawnForChunk(this.level, chunk, spawnCookie, spawningCategories);
        }
    }

    private void getFullChunk(final long chunkKey, final Consumer<LevelChunk> output) {
        ChunkHolder chunkHolder = getVisibleChunkIfPresent(chunkKey);
        if (chunkHolder != null) {
            chunkHolder.getFullChunkFuture().getNow(ChunkHolder.UNLOADED_LEVEL_CHUNK).ifSuccess(output);
        }
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public String gatherStats() {
        return Integer.toString(getLoadedChunksCount());
    }

    @VisibleForTesting
    public int getPendingTasksCount() {
        return this.mainThreadProcessor.getPendingTasksCount();
    }

    public ChunkGenerator getGenerator() {
        return this.chunkMap.generator();
    }

    public ChunkGeneratorStructureState getGeneratorState() {
        return this.chunkMap.generatorState();
    }

    public RandomState randomState() {
        return this.chunkMap.randomState();
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public int getLoadedChunksCount() {
        return this.chunkMap.size();
    }

    public void blockChanged(final BlockPos pos) {
        int xc = SectionPos.blockToSectionCoord(pos.getX());
        int zc = SectionPos.blockToSectionCoord(pos.getZ());
        ChunkHolder chunk = getVisibleChunkIfPresent(ChunkPos.pack(xc, zc));
        if (chunk != null && chunk.blockChanged(pos)) {
            this.chunkHoldersToBroadcast.add(chunk);
        }
    }

    @Override // net.minecraft.world.level.chunk.LightChunkGetter
    public void onLightUpdate(final LightLayer layer, final SectionPos pos) {
        this.mainThreadProcessor.execute(() -> {
            ChunkHolder chunk = getVisibleChunkIfPresent(pos.chunk().pack());
            if (chunk != null && chunk.sectionLightChanged(layer, pos.y())) {
                this.chunkHoldersToBroadcast.add(chunk);
            }
        });
    }

    public boolean hasActiveTickets() {
        return this.ticketStorage.shouldKeepDimensionActive();
    }

    public void addTicket(final Ticket ticket, final ChunkPos pos) {
        this.ticketStorage.addTicket(ticket, pos);
    }

    public CompletableFuture<?> addTicketAndLoadWithRadius(final TicketType type, final ChunkPos pos, final int radius) {
        if (!type.doesLoad()) {
            throw new IllegalStateException("Ticket type " + String.valueOf(type) + " does not trigger chunk loading");
        }
        if (type.canExpireIfUnloaded()) {
            throw new IllegalStateException("Ticket type " + String.valueOf(type) + " can expire before it loads, cannot fetch asynchronously");
        }
        addTicketWithRadius(type, pos, radius);
        runDistanceManagerUpdates();
        ChunkHolder chunkHolder = getVisibleChunkIfPresent(pos.pack());
        Objects.requireNonNull(chunkHolder, "No chunk was scheduled for loading");
        return this.chunkMap.getChunkRangeFuture(chunkHolder, radius, i -> {
            return ChunkStatus.FULL;
        });
    }

    public void addTicketWithRadius(final TicketType type, final ChunkPos pos, final int radius) {
        this.ticketStorage.addTicketWithRadius(type, pos, radius);
    }

    public void removeTicketWithRadius(final TicketType type, final ChunkPos pos, final int radius) {
        this.ticketStorage.removeTicketWithRadius(type, pos, radius);
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public boolean updateChunkForced(final ChunkPos pos, final boolean forced) {
        return this.ticketStorage.updateChunkForced(pos, forced);
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public LongSet getForceLoadedChunks() {
        return this.ticketStorage.getForceLoadedChunks();
    }

    public void move(final ServerPlayer player) {
        if (!player.isRemoved()) {
            this.chunkMap.move(player);
            if (player.isReceivingWaypoints()) {
                this.level.getWaypointManager().updatePlayer(player);
            }
        }
    }

    public boolean hasEntityWithId(final int id) {
        return this.chunkMap.hasEntityWithId(id);
    }

    public void removeEntity(final Entity entity) {
        this.chunkMap.removeEntity(entity);
    }

    public void addEntity(final Entity entity) {
        this.chunkMap.addEntity(entity);
    }

    public void sendToTrackingPlayersAndSelf(final Entity entity, final Packet<? super ClientGamePacketListener> packet) {
        this.chunkMap.sendToTrackingPlayersAndSelf(entity, packet);
    }

    public void sendToTrackingPlayers(final Entity entity, final Packet<? super ClientGamePacketListener> packet) {
        this.chunkMap.sendToTrackingPlayers(entity, packet);
    }

    public void sendToTrackingPlayersFiltered(final Entity entity, final Packet<? super ClientGamePacketListener> packet, final Predicate<ServerPlayer> targetPredicate) {
        this.chunkMap.sendToTrackingPlayersFiltered(entity, packet, targetPredicate);
    }

    public void setViewDistance(final int newDistance) {
        this.chunkMap.setServerViewDistance(newDistance);
    }

    public void setSimulationDistance(final int simulationDistance) {
        this.distanceManager.updateSimulationDistance(simulationDistance);
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public void setSpawnSettings(final boolean spawnEnemies) {
        this.spawnEnemies = spawnEnemies;
    }

    public String getChunkDebugData(final ChunkPos pos) {
        return this.chunkMap.getChunkDebugData(pos);
    }

    public SavedDataStorage getDataStorage() {
        return this.savedDataStorage;
    }

    public PoiManager getPoiManager() {
        return this.chunkMap.getPoiManager();
    }

    public ChunkScanAccess chunkScanner() {
        return this.chunkMap.chunkScanner();
    }

    @VisibleForDebug
    public NaturalSpawner.SpawnState getLastSpawnState() {
        return this.lastSpawnState;
    }

    public void deactivateTicketsOnClosing() {
        this.ticketStorage.deactivateTicketsOnClosing();
    }

    public void onChunkReadyToSend(final ChunkHolder chunk) {
        if (chunk.hasChangesToBroadcast()) {
            this.chunkHoldersToBroadcast.add(chunk);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/level/ServerChunkCache$MainThreadExecutor.class */
    public final class MainThreadExecutor extends BlockableEventLoop<Runnable> {
        final /* synthetic */ ServerChunkCache this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private MainThreadExecutor(final ServerChunkCache this$0, final Level level) {
            super("Chunk source main thread executor for " + String.valueOf(level.dimension().identifier()), false);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.util.thread.TaskScheduler
        public Runnable wrapRunnable(final Runnable runnable) {
            return runnable;
        }

        @Override // net.minecraft.util.thread.BlockableEventLoop
        protected boolean shouldRun(final Runnable task) {
            return true;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.util.thread.BlockableEventLoop
        public boolean scheduleExecutables() {
            return true;
        }

        @Override // net.minecraft.util.thread.BlockableEventLoop
        protected Thread getRunningThread() {
            return this.this$0.mainThread;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.util.thread.BlockableEventLoop
        public void doRunTask(final Runnable task) {
            Profiler.get().incrementCounter("runTask");
            super.doRunTask(task);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.util.thread.BlockableEventLoop
        public boolean pollTask() {
            if (this.this$0.runDistanceManagerUpdates()) {
                return true;
            }
            this.this$0.lightEngine.tryScheduleUpdate();
            return super.pollTask();
        }
    }
}
