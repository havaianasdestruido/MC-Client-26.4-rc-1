package net.minecraft.server.level;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtException;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundChunksBiomesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.util.CsvOutput;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.StaticCache2D;
import net.minecraft.util.TriState;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.UpdateInterval;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.world.level.entity.ChunkStatusUpdateListener;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/level/ChunkMap.class */
public class ChunkMap extends SimpleRegionStorage implements ChunkHolder.PlayerProvider, GeneratingChunkMap {
    private static final byte CHUNK_TYPE_REPLACEABLE = -1;
    private static final byte CHUNK_TYPE_UNKNOWN = 0;
    private static final byte CHUNK_TYPE_FULL = 1;
    private static final int CHUNK_SAVED_PER_TICK = 200;
    private static final int CHUNK_SAVED_EAGERLY_PER_TICK = 20;
    private static final int EAGER_CHUNK_SAVE_COOLDOWN_IN_MILLIS = 10000;
    private static final int MAX_ACTIVE_CHUNK_WRITES = 128;
    public static final int MIN_VIEW_DISTANCE = 2;
    public static final int MAX_VIEW_DISTANCE = 32;
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> updatingChunkMap;
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> visibleChunkMap;
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> pendingUnloads;
    private final List<ChunkGenerationTask> pendingGenerationTasks;
    private final ServerLevel level;
    private final ThreadedLevelLightEngine lightEngine;
    private final BlockableEventLoop<Runnable> mainThreadExecutor;
    private final RandomState randomState;
    private final ChunkGeneratorStructureState chunkGeneratorState;
    private final TicketStorage ticketStorage;
    private final PoiManager poiManager;
    private final LongSet toDrop;
    private boolean modified;
    private final ChunkTaskDispatcher worldgenTaskDispatcher;
    private final ChunkTaskDispatcher lightTaskDispatcher;
    private final ChunkStatusUpdateListener chunkStatusListener;
    private final DistanceManager distanceManager;
    private final PlayerMap playerMap;
    private final Int2ObjectMap<TrackedEntity> entityMap;
    private final Long2ByteMap chunkTypeCache;
    private final Long2LongMap nextChunkSaveTime;
    private final LongSet chunksToEagerlySave;
    private final Queue<Runnable> unloadQueue;
    private final AtomicInteger activeChunkWrites;
    private int serverViewDistance;
    private final WorldGenContext worldGenContext;
    private static final ChunkResult<List<ChunkAccess>> UNLOADED_CHUNK_LIST_RESULT = ChunkResult.error("Unloaded chunks found in range");
    private static final CompletableFuture<ChunkResult<List<ChunkAccess>>> UNLOADED_CHUNK_LIST_FUTURE = CompletableFuture.completedFuture(UNLOADED_CHUNK_LIST_RESULT);
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int FORCED_TICKET_LEVEL = ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);

    public ChunkMap(final ServerLevel level, final LevelStorageSource.LevelStorageAccess levelStorage, final DataFixer dataFixer, final StructureTemplateManager structureManager, final Executor executor, final BlockableEventLoop<Runnable> mainThreadExecutor, final LightChunkGetter chunkGetter, final ChunkGenerator generator, final ChunkStatusUpdateListener chunkStatusListener, final TicketStorage ticketStorage, final int serverViewDistance, final boolean syncWrites) {
        super(new RegionStorageInfo(levelStorage.getLevelId(), level.dimension(), "chunk"), levelStorage.getDimensionPath(level.dimension()).resolve("region"), dataFixer, syncWrites, DataFixTypes.CHUNK);
        this.updatingChunkMap = new Long2ObjectLinkedOpenHashMap<>();
        this.visibleChunkMap = this.updatingChunkMap.clone();
        this.pendingUnloads = new Long2ObjectLinkedOpenHashMap<>();
        this.pendingGenerationTasks = new ArrayList();
        this.toDrop = new LongOpenHashSet();
        this.playerMap = new PlayerMap();
        this.entityMap = new Int2ObjectOpenHashMap();
        this.chunkTypeCache = new Long2ByteOpenHashMap();
        this.nextChunkSaveTime = new Long2LongOpenHashMap();
        this.chunksToEagerlySave = new LongLinkedOpenHashSet();
        this.unloadQueue = new ConcurrentLinkedQueue();
        this.activeChunkWrites = new AtomicInteger();
        Path storageFolder = levelStorage.getDimensionPath(level.dimension());
        this.level = level;
        HolderLookup.Provider registryAccess = level.registryAccess();
        long levelSeed = level.getSeed();
        this.randomState = RandomState.createForGenerator(registryAccess.lookupOrThrow((ResourceKey) Registries.NOISE), levelSeed, generator, level);
        this.chunkGeneratorState = generator.createState(registryAccess.lookupOrThrow((ResourceKey) Registries.STRUCTURE_SET), this.randomState, levelSeed);
        this.mainThreadExecutor = mainThreadExecutor;
        ConsecutiveExecutor worldgen = new ConsecutiveExecutor(executor, "worldgen");
        this.chunkStatusListener = chunkStatusListener;
        ConsecutiveExecutor light = new ConsecutiveExecutor(executor, "light");
        this.worldgenTaskDispatcher = new ChunkTaskDispatcher(worldgen, executor);
        this.lightTaskDispatcher = new ChunkTaskDispatcher(light, executor);
        this.lightEngine = new ThreadedLevelLightEngine(chunkGetter, this, this.level.dimensionType().hasSkyLight(), light, this.lightTaskDispatcher);
        this.distanceManager = new DistanceManager(this, ticketStorage, executor, mainThreadExecutor);
        this.ticketStorage = ticketStorage;
        this.poiManager = new PoiManager(new RegionStorageInfo(levelStorage.getLevelId(), level.dimension(), "poi"), storageFolder.resolve("poi"), dataFixer, syncWrites, registryAccess, level);
        setServerViewDistance(serverViewDistance);
        this.worldGenContext = new WorldGenContext(level, generator, structureManager, this.lightEngine, mainThreadExecutor, this::setChunkUnsaved);
    }

    private void setChunkUnsaved(final ChunkPos chunkPos) {
        this.chunksToEagerlySave.add(chunkPos.pack());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ChunkGenerator generator() {
        return this.worldGenContext.generator();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ChunkGeneratorStructureState generatorState() {
        return this.chunkGeneratorState;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public RandomState randomState() {
        return this.randomState;
    }

    public boolean isChunkTracked(final ServerPlayer player, final int chunkX, final int chunkZ) {
        return player.getChunkTrackingView().contains(chunkX, chunkZ) && !player.connection.chunkSender.isPending(ChunkPos.pack(chunkX, chunkZ));
    }

    private boolean isChunkOnTrackedBorder(final ServerPlayer player, final int chunkX, final int chunkZ) {
        if (!isChunkTracked(player, chunkX, chunkZ)) {
            return false;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if ((dx != 0 || dz != 0) && !isChunkTracked(player, chunkX + dx, chunkZ + dz)) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ThreadedLevelLightEngine getLightEngine() {
        return this.lightEngine;
    }

    public ChunkHolder getUpdatingChunkIfPresent(final long key) {
        return (ChunkHolder) this.updatingChunkMap.get(key);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ChunkHolder getVisibleChunkIfPresent(final long key) {
        return (ChunkHolder) this.visibleChunkMap.get(key);
    }

    public ChunkStatus getLatestStatus(final long key) {
        ChunkHolder chunkHolder = getVisibleChunkIfPresent(key);
        if (chunkHolder != null) {
            return chunkHolder.getLatestStatus();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public IntSupplier getChunkQueueLevel(final long pos) {
        return () -> {
            ChunkHolder chunk = getVisibleChunkIfPresent(pos);
            if (chunk == null) {
                return ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1;
            }
            return Math.min(chunk.getQueueLevel(), ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT - 1);
        };
    }

    public String getChunkDebugData(final ChunkPos pos) {
        ChunkHolder chunkHolder = getVisibleChunkIfPresent(pos.pack());
        if (chunkHolder == null) {
            return "null";
        }
        String result = chunkHolder.getTicketLevel() + "\n";
        ChunkStatus status = chunkHolder.getLatestStatus();
        ChunkAccess chunk = chunkHolder.getLatestChunk();
        if (status != null) {
            result = result + "St: §" + status.getIndex() + String.valueOf(status) + "§r\n";
        }
        if (chunk != null) {
            result = result + "Ch: §" + chunk.getPersistedStatus().getIndex() + String.valueOf(chunk.getPersistedStatus()) + "§r\n";
        }
        FullChunkStatus fullStatus = chunkHolder.getFullStatus();
        return (result + String.valueOf((char) 167) + fullStatus.ordinal() + String.valueOf(fullStatus)) + "§r";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public CompletableFuture<ChunkResult<List<ChunkAccess>>> getChunkRangeFuture(final ChunkHolder centerChunk, final int range, final IntFunction<ChunkStatus> distanceToStatus) {
        if (range == 0) {
            ChunkStatus status = distanceToStatus.apply(0);
            return centerChunk.scheduleChunkGenerationTask(status, this).thenApply(r -> {
                return r.map((v0) -> {
                    return List.of(v0);
                });
            });
        }
        int chunkCount = Mth.square((range * 2) + 1);
        List<CompletableFuture<ChunkResult<ChunkAccess>>> deps = new ArrayList<>(chunkCount);
        ChunkPos centerPos = centerChunk.getPos();
        for (int z = -range; z <= range; z++) {
            for (int x = -range; x <= range; x++) {
                int distance = Math.max(Math.abs(x), Math.abs(z));
                long chunkNode = ChunkPos.pack(centerPos.x() + x, centerPos.z() + z);
                ChunkHolder chunk = getUpdatingChunkIfPresent(chunkNode);
                if (chunk == null) {
                    return UNLOADED_CHUNK_LIST_FUTURE;
                }
                ChunkStatus depStatus = distanceToStatus.apply(distance);
                deps.add(chunk.scheduleChunkGenerationTask(depStatus, this));
            }
        }
        return Util.sequence(deps).thenApply(chunkResults -> {
            List<ChunkAccess> chunks = new ArrayList<>(chunkResults.size());
            Iterator i$ = chunkResults.iterator();
            while (i$.hasNext()) {
                ChunkResult<ChunkAccess> chunkResult = (ChunkResult) i$.next();
                if (chunkResult == null) {
                    throw debugFuturesAndCreateReportedException(new IllegalStateException("At least one of the chunk futures were null"), "n/a");
                }
                ChunkAccess chunk2 = chunkResult.orElse(null);
                if (chunk2 == null) {
                    return UNLOADED_CHUNK_LIST_RESULT;
                }
                chunks.add(chunk2);
            }
            return ChunkResult.of(chunks);
        });
    }

    public ReportedException debugFuturesAndCreateReportedException(final IllegalStateException exception, final String details) {
        StringBuilder sb = new StringBuilder();
        Consumer<ChunkHolder> addToDebug = holder -> {
            holder.getAllFutures().forEach(pair -> {
                ChunkStatus status = (ChunkStatus) pair.getFirst();
                CompletableFuture<ChunkResult<ChunkAccess>> future = (CompletableFuture) pair.getSecond();
                if (future != null && future.isDone() && future.join() == null) {
                    sb.append(holder.getPos()).append(" - status: ").append(status).append(" future: ").append(future).append(System.lineSeparator());
                }
            });
        };
        sb.append("Updating:").append(System.lineSeparator());
        this.updatingChunkMap.values().forEach(addToDebug);
        sb.append("Visible:").append(System.lineSeparator());
        this.visibleChunkMap.values().forEach(addToDebug);
        CrashReport report = CrashReport.forThrowable(exception, "Chunk loading");
        CrashReportCategory category = report.addCategory("Chunk loading");
        category.setDetail("Details", details);
        category.setDetail("Futures", sb);
        return new ReportedException(report);
    }

    public CompletableFuture<ChunkResult<LevelChunk>> prepareEntityTickingChunk(final ChunkHolder chunk) {
        return getChunkRangeFuture(chunk, 2, distance -> {
            return ChunkStatus.FULL;
        }).thenApply(chunkResult -> {
            return chunkResult.map(list -> {
                return (LevelChunk) list.get(list.size() / 2);
            });
        });
    }

    private ChunkHolder updateChunkScheduling(final long node, final int level, ChunkHolder chunk, final int oldLevel) {
        if (!ChunkLevel.isLoaded(oldLevel) && !ChunkLevel.isLoaded(level)) {
            return chunk;
        }
        if (chunk != null) {
            chunk.setTicketLevel(level);
        }
        if (chunk != null) {
            if (!ChunkLevel.isLoaded(level)) {
                this.toDrop.add(node);
            } else {
                this.toDrop.remove(node);
            }
        }
        if (ChunkLevel.isLoaded(level) && chunk == null) {
            chunk = (ChunkHolder) this.pendingUnloads.remove(node);
            if (chunk != null) {
                chunk.setTicketLevel(level);
            } else {
                chunk = new ChunkHolder(ChunkPos.unpack(node), level, this.level, this.lightEngine, this::onLevelChange, this);
            }
            this.updatingChunkMap.put(node, chunk);
            this.modified = true;
        }
        return chunk;
    }

    private void onLevelChange(final ChunkPos pos, final IntSupplier oldLevel, final int newLevel, final IntConsumer setQueueLevel) {
        this.worldgenTaskDispatcher.onLevelChange(pos, oldLevel, newLevel, setQueueLevel);
        this.lightTaskDispatcher.onLevelChange(pos, oldLevel, newLevel, setQueueLevel);
    }

    @Override // net.minecraft.world.level.chunk.storage.SimpleRegionStorage, java.lang.AutoCloseable
    public void close() throws IOException {
        try {
            this.worldgenTaskDispatcher.close();
            this.lightTaskDispatcher.close();
            this.poiManager.close();
        } finally {
            super.close();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void saveAllChunks(final boolean flushStorage) {
        if (flushStorage) {
            List<ChunkHolder> chunksToSave = this.visibleChunkMap.values().stream().filter((v0) -> {
                return v0.wasAccessibleSinceLastSave();
            }).peek((v0) -> {
                v0.refreshAccessibility();
            }).toList();
            MutableBoolean didWork = new MutableBoolean();
            do {
                didWork.setFalse();
                chunksToSave.stream().map(chunk -> {
                    BlockableEventLoop<Runnable> blockableEventLoop = this.mainThreadExecutor;
                    Objects.requireNonNull(chunk);
                    blockableEventLoop.managedBlock(this::isReadyForSaving);
                    return chunk.getLatestChunk();
                }).filter(chunkAccess -> {
                    return (chunkAccess instanceof ImposterProtoChunk) || (chunkAccess instanceof LevelChunk);
                }).filter(this::save).forEach(c -> {
                    didWork.setTrue();
                });
            } while (didWork.isTrue());
            this.poiManager.flushAll();
            processUnloads(() -> {
                return true;
            });
            synchronize(true).join();
            return;
        }
        this.nextChunkSaveTime.clear();
        long now = Util.getMillis();
        ObjectIterator it = this.visibleChunkMap.values().iterator();
        while (it.hasNext()) {
            ChunkHolder chunk2 = (ChunkHolder) it.next();
            saveChunkIfNeeded(chunk2, now);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tick(final BooleanSupplier haveTime) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("poi");
        this.poiManager.tick(haveTime);
        profiler.popPush("chunk_unload");
        if (!this.level.noSave()) {
            processUnloads(haveTime);
        }
        profiler.pop();
    }

    public boolean hasWork() {
        return this.lightEngine.hasLightWork() || !this.pendingUnloads.isEmpty() || !this.updatingChunkMap.isEmpty() || this.poiManager.hasWork() || !this.toDrop.isEmpty() || !this.unloadQueue.isEmpty() || this.worldgenTaskDispatcher.hasWork() || this.lightTaskDispatcher.hasWork() || this.distanceManager.hasTickets();
    }

    private void processUnloads(final BooleanSupplier haveTime) {
        Runnable unloadTask;
        LongIterator iterator = this.toDrop.iterator();
        while (iterator.hasNext()) {
            long pos = iterator.nextLong();
            ChunkHolder chunkHolder = (ChunkHolder) this.updatingChunkMap.get(pos);
            if (chunkHolder != null) {
                this.updatingChunkMap.remove(pos);
                this.pendingUnloads.put(pos, chunkHolder);
                this.modified = true;
                scheduleUnload(pos, chunkHolder);
            }
            iterator.remove();
        }
        int minimalNumberOfChunksToProcess = Math.max(0, this.unloadQueue.size() - LevelEvent.PARTICLES_SHOOT_SMOKE);
        while (true) {
            if ((minimalNumberOfChunksToProcess > 0 || haveTime.getAsBoolean()) && (unloadTask = this.unloadQueue.poll()) != null) {
                minimalNumberOfChunksToProcess--;
                unloadTask.run();
            }
        }
        saveChunksEagerly(haveTime);
    }

    private void saveChunksEagerly(final BooleanSupplier haveTime) {
        long now = Util.getMillis();
        int eagerlySavedCount = 0;
        LongIterator iterator = this.chunksToEagerlySave.iterator();
        while (eagerlySavedCount < 20 && this.activeChunkWrites.get() < 128 && haveTime.getAsBoolean() && iterator.hasNext()) {
            long chunkPos = iterator.nextLong();
            ChunkHolder chunkHolder = (ChunkHolder) this.visibleChunkMap.get(chunkPos);
            ChunkAccess latestChunk = chunkHolder != null ? chunkHolder.getLatestChunk() : null;
            if (latestChunk == null || !latestChunk.isUnsaved()) {
                iterator.remove();
            } else if (saveChunkIfNeeded(chunkHolder, now)) {
                eagerlySavedCount++;
                iterator.remove();
            }
        }
    }

    private void scheduleUnload(final long pos, final ChunkHolder chunkHolder) {
        CompletableFuture<?> saveSyncFuture = chunkHolder.getSaveSyncFuture();
        Runnable runnable = () -> {
            CompletableFuture<?> currentFuture = chunkHolder.getSaveSyncFuture();
            if (currentFuture != saveSyncFuture) {
                scheduleUnload(pos, chunkHolder);
                return;
            }
            ChunkAccess chunk = chunkHolder.getLatestChunk();
            if (this.pendingUnloads.remove(pos, chunkHolder) && chunk != null) {
                if (chunk instanceof LevelChunk) {
                    LevelChunk levelChunk = (LevelChunk) chunk;
                    levelChunk.setLoaded(false);
                }
                save(chunk);
                if (chunk instanceof LevelChunk) {
                    LevelChunk levelChunk2 = (LevelChunk) chunk;
                    this.level.unload(levelChunk2);
                }
                this.lightEngine.updateChunkStatus(chunk.getPos());
                this.lightEngine.tryScheduleUpdate();
                this.nextChunkSaveTime.remove(chunk.getPos().pack());
            }
        };
        Queue<Runnable> queue = this.unloadQueue;
        Objects.requireNonNull(queue);
        saveSyncFuture.thenRunAsync(runnable, (v1) -> {
            r2.add(v1);
        }).whenComplete(ignored, throwable -> {
            if (throwable != null) {
                LOGGER.error("Failed to save chunk {}", chunkHolder.getPos(), throwable);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean promoteChunkMap() {
        if (!this.modified) {
            return false;
        }
        this.visibleChunkMap = this.updatingChunkMap.clone();
        this.modified = false;
        return true;
    }

    private CompletableFuture<ChunkAccess> scheduleChunkLoad(final ChunkPos pos) {
        CompletableFuture<U> thenApplyAsync = readChunk(pos).thenApplyAsync(chunkData -> {
            return chunkData.map(tag -> {
                SerializableChunkData parsedData = SerializableChunkData.parse(this.level, this.level.palettedContainerFactory(), tag);
                if (parsedData == null) {
                    LOGGER.error("Chunk file at {} is missing level data, skipping", pos);
                }
                return parsedData;
            });
        }, Util.backgroundExecutor().forName("parseChunk"));
        CompletableFuture<?> poiFuture = this.poiManager.prefetch(pos.x(), pos.z());
        if (poiFuture == null) {
            poiFuture = CompletableFuture.completedFuture(null);
        }
        return thenApplyAsync.thenCombine((CompletionStage) poiFuture, (BiFunction<? super U, ? super U, ? extends V>) chunkData2, ignored -> {
            return chunkData2;
        }).thenApplyAsync(chunkData3 -> {
            Profiler.get().incrementCounter("chunkLoad");
            if (chunkData3.isPresent()) {
                ChunkAccess chunk = ((SerializableChunkData) chunkData3.get()).read(this.level, this.poiManager, storageInfo(), pos);
                markPosition(pos, chunk.getPersistedStatus().getChunkType());
                return chunk;
            }
            return createEmptyChunk(pos);
        }, (Executor) this.mainThreadExecutor).exceptionallyAsync(throwable -> {
            return handleChunkLoadFailure(throwable, pos);
        }, this.mainThreadExecutor);
    }

    private ChunkAccess handleChunkLoadFailure(final Throwable throwable, final ChunkPos pos) {
        Throwable th;
        Throwable th2;
        if (throwable instanceof CompletionException) {
            CompletionException e = (CompletionException) throwable;
            th = e.getCause();
        } else {
            th = throwable;
        }
        Throwable unwrapped = th;
        if (unwrapped instanceof ReportedException) {
            ReportedException e2 = (ReportedException) unwrapped;
            th2 = e2.getCause();
        } else {
            th2 = unwrapped;
        }
        Throwable cause = th2;
        boolean alwaysThrow = cause instanceof Error;
        boolean ioException = (cause instanceof IOException) || (cause instanceof NbtException);
        if (alwaysThrow) {
            CrashReport report = CrashReport.forThrowable(throwable, "Exception loading chunk");
            CrashReportCategory chunkBeingLoaded = report.addCategory("Chunk being loaded");
            chunkBeingLoaded.setDetail("pos", pos);
            markPositionReplaceable(pos);
            throw new ReportedException(report);
        }
        if (!ioException) {
        }
        this.level.getServer().reportChunkLoadFailure(cause, storageInfo(), pos);
        return createEmptyChunk(pos);
    }

    private ChunkAccess createEmptyChunk(final ChunkPos pos) {
        markPositionReplaceable(pos);
        return new ProtoChunk(pos, UpgradeData.EMPTY, this.level, this.level.palettedContainerFactory(), null);
    }

    private void markPositionReplaceable(final ChunkPos pos) {
        this.chunkTypeCache.put(pos.pack(), (byte) -1);
    }

    private void markPosition(final ChunkPos pos, final ChunkType type) {
        this.chunkTypeCache.put(pos.pack(), type == ChunkType.PROTOCHUNK ? (byte) -1 : (byte) 1);
    }

    @Override // net.minecraft.server.level.GeneratingChunkMap
    public GenerationChunkHolder acquireGeneration(final long chunkNode) {
        ChunkHolder chunkHolder = (ChunkHolder) this.updatingChunkMap.get(chunkNode);
        chunkHolder.increaseGenerationRefCount();
        return chunkHolder;
    }

    @Override // net.minecraft.server.level.GeneratingChunkMap
    public void releaseGeneration(final GenerationChunkHolder chunkHolder) {
        chunkHolder.decreaseGenerationRefCount();
    }

    @Override // net.minecraft.server.level.GeneratingChunkMap
    public CompletableFuture<ChunkAccess> applyStep(final GenerationChunkHolder chunkHolder, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache) {
        ChunkPos pos = chunkHolder.getPos();
        if (step.targetStatus() == ChunkStatus.EMPTY) {
            return scheduleChunkLoad(pos);
        }
        try {
            GenerationChunkHolder holder = cache.get(pos);
            ChunkAccess centerChunk = holder.getChunkIfPresentUnchecked(step.targetStatus().getParent());
            if (centerChunk == null) {
                throw new IllegalStateException("Parent chunk missing");
            }
            return step.apply(this.worldGenContext, cache, centerChunk);
        } catch (Exception e) {
            e.getStackTrace();
            CrashReport report = CrashReport.forThrowable(e, "Exception generating new chunk");
            CrashReportCategory category = report.addCategory("Chunk to be generated");
            category.setDetail("Status being generated", () -> {
                return step.targetStatus().getName();
            });
            category.setDetail("Location", String.format(Locale.ROOT, "%d,%d", Integer.valueOf(pos.x()), Integer.valueOf(pos.z())));
            category.setDetail("Position hash", Long.valueOf(ChunkPos.pack(pos.x(), pos.z())));
            category.setDetail("Generator", generator());
            throw new ReportedException(report);
        }
    }

    @Override // net.minecraft.server.level.GeneratingChunkMap
    public ChunkGenerationTask scheduleGenerationTask(final ChunkStatus targetStatus, final ChunkPos pos) {
        ChunkGenerationTask task = ChunkGenerationTask.create(this, targetStatus, pos);
        this.pendingGenerationTasks.add(task);
        return task;
    }

    private void runGenerationTask(final ChunkGenerationTask task) {
        GenerationChunkHolder chunk = task.getCenter();
        ChunkTaskDispatcher chunkTaskDispatcher = this.worldgenTaskDispatcher;
        Runnable runnable = () -> {
            CompletableFuture<?> future = task.runUntilWait();
            if (future == null) {
                return;
            }
            future.thenRun(() -> {
                runGenerationTask(task);
            });
        };
        long pack = chunk.getPos().pack();
        Objects.requireNonNull(chunk);
        chunkTaskDispatcher.submit(runnable, pack, this::getQueueLevel);
    }

    @Override // net.minecraft.server.level.GeneratingChunkMap
    public void runGenerationTasks() {
        this.pendingGenerationTasks.forEach(this::runGenerationTask);
        this.pendingGenerationTasks.clear();
    }

    public CompletableFuture<ChunkResult<LevelChunk>> prepareTickingChunk(final ChunkHolder chunk) {
        CompletableFuture<ChunkResult<List<ChunkAccess>>> future = getChunkRangeFuture(chunk, 1, distance -> {
            return ChunkStatus.FULL;
        });
        return future.thenApplyAsync(listResult -> {
            return listResult.map(list -> {
                LevelChunk levelChunk = (LevelChunk) list.get(list.size() / 2);
                levelChunk.postProcessGeneration(this.level);
                this.level.startTickingChunk(levelChunk);
                CompletableFuture<?> sendSyncFuture = chunk.getSendSyncFuture();
                if (sendSyncFuture.isDone()) {
                    onChunkReadyToSend(chunk, levelChunk);
                } else {
                    sendSyncFuture.thenAcceptAsync(ignored -> {
                        onChunkReadyToSend(chunk, levelChunk);
                    }, (Executor) this.mainThreadExecutor);
                }
                return levelChunk;
            });
        }, (Executor) this.mainThreadExecutor);
    }

    private void onChunkReadyToSend(final ChunkHolder chunkHolder, final LevelChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        for (ServerPlayer player : this.playerMap.getAllPlayers()) {
            if (player.getChunkTrackingView().contains(chunkPos)) {
                markChunkPendingToSend(player, chunk);
            }
        }
        this.level.getChunkSource().onChunkReadyToSend(chunkHolder);
        this.level.debugSynchronizers().registerChunk(chunk);
    }

    public CompletableFuture<ChunkResult<LevelChunk>> prepareAccessibleChunk(final ChunkHolder chunk) {
        return getChunkRangeFuture(chunk, 1, ChunkLevel::getStatusAroundFullChunk).thenApply(chunkResult -> {
            return chunkResult.map(list -> {
                return (LevelChunk) list.get(list.size() / 2);
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Stream<ChunkHolder> allChunksWithAtLeastStatus(final ChunkStatus status) {
        int level = ChunkLevel.byStatus(status);
        return this.visibleChunkMap.values().stream().filter(chunk -> {
            return chunk.getTicketLevel() <= level;
        });
    }

    private boolean saveChunkIfNeeded(final ChunkHolder chunk, final long now) {
        if (!chunk.wasAccessibleSinceLastSave() || !chunk.isReadyForSaving()) {
            return false;
        }
        ChunkAccess chunkAccess = chunk.getLatestChunk();
        if ((!(chunkAccess instanceof ImposterProtoChunk) && !(chunkAccess instanceof LevelChunk)) || !chunkAccess.isUnsaved()) {
            return false;
        }
        long chunkPos = chunkAccess.getPos().pack();
        long nextSaveTime = this.nextChunkSaveTime.getOrDefault(chunkPos, -1L);
        if (now < nextSaveTime) {
            return false;
        }
        boolean saved = save(chunkAccess);
        chunk.refreshAccessibility();
        if (saved) {
            this.nextChunkSaveTime.put(chunkPos, now + 10000);
        }
        return saved;
    }

    private boolean save(final ChunkAccess chunk) {
        this.poiManager.flush(chunk.getPos());
        if (!chunk.tryMarkSaved()) {
            return false;
        }
        ChunkPos pos = chunk.getPos();
        try {
            ChunkStatus status = chunk.getPersistedStatus();
            if (status.getChunkType() != ChunkType.LEVELCHUNK) {
                if (isExistingChunkFull(pos)) {
                    return false;
                }
                if (status == ChunkStatus.EMPTY && chunk.getAllStarts().isEmpty()) {
                    return false;
                }
            }
            Profiler.get().incrementCounter("chunkSave");
            this.activeChunkWrites.incrementAndGet();
            SerializableChunkData data = SerializableChunkData.copyOf(this.level, chunk);
            Objects.requireNonNull(data);
            CompletableFuture<CompoundTag> encodedData = CompletableFuture.supplyAsync(this::write, Util.backgroundExecutor());
            Objects.requireNonNull(encodedData);
            write(pos, this::join).handle(ignored, throwable -> {
                if (throwable != null) {
                    this.level.getServer().reportChunkSaveFailure(throwable, storageInfo(), pos);
                }
                this.activeChunkWrites.decrementAndGet();
                return null;
            });
            markPosition(pos, status.getChunkType());
            return true;
        } catch (Exception e) {
            this.level.getServer().reportChunkSaveFailure(e, storageInfo(), pos);
            return false;
        }
    }

    private boolean isExistingChunkFull(final ChunkPos pos) {
        byte cachedChunkType = this.chunkTypeCache.get(pos.pack());
        if (cachedChunkType != 0) {
            return cachedChunkType == 1;
        }
        try {
            CompoundTag currentTag = readChunk(pos).join().orElse(null);
            if (currentTag == null) {
                markPositionReplaceable(pos);
                return false;
            }
            ChunkType chunkType = SerializableChunkData.getChunkStatusFromTag(currentTag).getChunkType();
            markPosition(pos, chunkType);
            return chunkType == ChunkType.LEVELCHUNK;
        } catch (Exception e) {
            LOGGER.error("Failed to read chunk {}", pos, e);
            markPositionReplaceable(pos);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setServerViewDistance(final int newViewDistance) {
        int actualNewDistance = Math.clamp(newViewDistance, 2, 32);
        if (actualNewDistance != this.serverViewDistance) {
            this.serverViewDistance = actualNewDistance;
            this.distanceManager.updatePlayerTickets(this.serverViewDistance);
            for (ServerPlayer player : this.playerMap.getAllPlayers()) {
                updateChunkTracking(player);
            }
        }
    }

    private int getPlayerViewDistance(final ServerPlayer player) {
        return Math.clamp(player.requestedViewDistance(), 2, this.serverViewDistance);
    }

    private void markChunkPendingToSend(final ServerPlayer player, final ChunkPos pos) {
        LevelChunk chunk = getChunkToSend(pos.pack());
        if (chunk != null) {
            markChunkPendingToSend(player, chunk);
        }
    }

    private static void markChunkPendingToSend(final ServerPlayer player, final LevelChunk chunk) {
        player.connection.chunkSender.markChunkPendingToSend(chunk);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void dropChunk(final ServerPlayer player, final ChunkPos pos) {
        player.connection.chunkSender.dropChunk(player, pos);
    }

    public LevelChunk getChunkToSend(final long key) {
        ChunkHolder chunkHolder = getVisibleChunkIfPresent(key);
        if (chunkHolder == null) {
            return null;
        }
        return chunkHolder.getChunkToSend();
    }

    public int size() {
        return this.visibleChunkMap.size();
    }

    public net.minecraft.server.level.DistanceManager getDistanceManager() {
        return this.distanceManager;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void dumpChunks(final Writer output) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("z").addColumn("level").addColumn("in_memory").addColumn("status").addColumn("full_status").addColumn("accessible_ready").addColumn("ticking_ready").addColumn("entity_ticking_ready").addColumn("ticket").addColumn("spawning").addColumn("block_entity_count").addColumn("ticking_ticket").addColumn("ticking_level").addColumn("block_ticks").addColumn("fluid_ticks").build(output);
        ObjectBidirectionalIterator it = this.visibleChunkMap.long2ObjectEntrySet().iterator();
        while (it.hasNext()) {
            Long2ObjectMap.Entry<ChunkHolder> entry = (Long2ObjectMap.Entry) it.next();
            long posKey = entry.getLongKey();
            ChunkPos pos = ChunkPos.unpack(posKey);
            ChunkHolder holder = (ChunkHolder) entry.getValue();
            Optional<ChunkAccess> chunk = Optional.ofNullable(holder.getLatestChunk());
            Optional flatMap = chunk.flatMap(chunkAccess -> {
                if (chunkAccess instanceof LevelChunk) {
                    LevelChunk levelChunk = (LevelChunk) chunkAccess;
                    return Optional.of(levelChunk);
                }
                return Optional.empty();
            });
            csvOutput.writeRow(Integer.valueOf(pos.x()), Integer.valueOf(pos.z()), Integer.valueOf(holder.getTicketLevel()), Boolean.valueOf(chunk.isPresent()), chunk.map((v0) -> {
                return v0.getPersistedStatus();
            }).orElse(null), flatMap.map((v0) -> {
                return v0.getFullStatus();
            }).orElse(null), printFuture(holder.getFullChunkFuture()), printFuture(holder.getTickingChunkFuture()), printFuture(holder.getEntityTickingChunkFuture()), this.ticketStorage.getTicketDebugString(posKey, false), Boolean.valueOf(anyPlayerCloseEnoughForSpawning(pos)), flatMap.map(c -> {
                return Integer.valueOf(c.getBlockEntities().size());
            }).orElse(0), this.ticketStorage.getTicketDebugString(posKey, true), Integer.valueOf(this.distanceManager.getChunkLevel(posKey, true)), flatMap.map(levelChunk -> {
                return Integer.valueOf(levelChunk.getBlockTicks().count());
            }).orElse(0), flatMap.map(levelChunk2 -> {
                return Integer.valueOf(levelChunk2.getFluidTicks().count());
            }).orElse(0));
        }
    }

    private static String printFuture(final CompletableFuture<ChunkResult<LevelChunk>> future) {
        try {
            ChunkResult<LevelChunk> result = future.getNow(null);
            if (result != null) {
                return result.isSuccess() ? "done" : "unloaded";
            }
            return "not completed";
        } catch (CancellationException e) {
            return "cancelled";
        } catch (CompletionException e2) {
            return "failed " + e2.getCause().getMessage();
        }
    }

    private CompletableFuture<Optional<CompoundTag>> readChunk(final ChunkPos pos) {
        return read(pos).thenApplyAsync(chunkTag -> {
            return chunkTag.map(this::upgradeChunkTag);
        }, Util.backgroundExecutor().forName("upgradeChunk"));
    }

    private CompoundTag upgradeChunkTag(final CompoundTag tag) {
        return upgradeChunkTag(tag, -1, getChunkDataFixContextTag(this.level.dimension(), generator().getTypeNameForDataFixer()), SharedConstants.getCurrentVersion().dataVersion().version());
    }

    public static CompoundTag getChunkDataFixContextTag(final ResourceKey<Level> dimension, final Optional<Identifier> generatorIdentifier) {
        CompoundTag contextTag = new CompoundTag();
        contextTag.putString(ChunkRegionIoEvent.Fields.DIMENSION, dimension.identifier().toString());
        generatorIdentifier.ifPresent(identifier -> {
            contextTag.putString("generator", identifier.toString());
        });
        return contextTag;
    }

    public void collectSpawningChunks(final List<LevelChunk> output) {
        LevelChunk chunk;
        LongIterator spawnCandidateChunks = this.distanceManager.getSpawnCandidateChunks();
        while (spawnCandidateChunks.hasNext()) {
            ChunkHolder holder = (ChunkHolder) this.visibleChunkMap.get(spawnCandidateChunks.nextLong());
            if (holder != null && (chunk = holder.getTickingChunk()) != null && anyPlayerCloseEnoughForSpawningInternal(holder.getPos())) {
                output.add(chunk);
            }
        }
    }

    public void forEachBlockTickingChunk(final Consumer<LevelChunk> tickingChunkConsumer) {
        this.distanceManager.forEachEntityTickingChunk(chunkPos -> {
            LevelChunk chunk;
            ChunkHolder holder = (ChunkHolder) this.visibleChunkMap.get(chunkPos);
            if (holder == null || (chunk = holder.getTickingChunk()) == null) {
                return;
            }
            tickingChunkConsumer.accept(chunk);
        });
    }

    public boolean anyPlayerCloseEnoughForSpawning(final ChunkPos pos) {
        TriState triState = this.distanceManager.hasPlayersNearby(pos.pack());
        if (triState == TriState.DEFAULT) {
            return anyPlayerCloseEnoughForSpawningInternal(pos);
        }
        return triState.toBoolean(true);
    }

    public boolean anyPlayerCloseEnoughTo(final BlockPos pos, final int maxDistance) {
        Vec3 target = new Vec3(pos);
        for (ServerPlayer player : this.playerMap.getAllPlayers()) {
            if (playerIsCloseEnoughTo(player, target, maxDistance)) {
                return true;
            }
        }
        return false;
    }

    private boolean anyPlayerCloseEnoughForSpawningInternal(final ChunkPos pos) {
        for (ServerPlayer player : this.playerMap.getAllPlayers()) {
            if (playerIsCloseEnoughForSpawning(player, pos)) {
                return true;
            }
        }
        return false;
    }

    public List<ServerPlayer> getPlayersCloseForSpawning(final ChunkPos pos) {
        long key = pos.pack();
        if (!this.distanceManager.hasPlayersNearby(key).toBoolean(true)) {
            return List.of();
        }
        ImmutableList.Builder<ServerPlayer> builder = ImmutableList.builder();
        for (ServerPlayer player : this.playerMap.getAllPlayers()) {
            if (playerIsCloseEnoughForSpawning(player, pos)) {
                builder.add(player);
            }
        }
        return builder.build();
    }

    private boolean playerIsCloseEnoughForSpawning(final ServerPlayer player, final ChunkPos pos) {
        if (player.isSpectator()) {
            return false;
        }
        double distanceToChunk = euclideanDistanceSquared(pos, player.position());
        return distanceToChunk < 16384.0d;
    }

    private boolean playerIsCloseEnoughTo(final ServerPlayer player, final Vec3 pos, final int maxDistance) {
        if (player.isSpectator()) {
            return false;
        }
        double distanceToPos = player.position().distanceTo(pos);
        return distanceToPos < ((double) maxDistance);
    }

    private static double euclideanDistanceSquared(final ChunkPos chunkPos, final Vec3 pos) {
        double xPos = SectionPos.sectionToBlockCoord(chunkPos.x(), 8);
        double zPos = SectionPos.sectionToBlockCoord(chunkPos.z(), 8);
        double xd = xPos - pos.x;
        double zd = zPos - pos.z;
        return (xd * xd) + (zd * zd);
    }

    private boolean skipPlayer(final ServerPlayer player) {
        return player.isSpectator() && !((Boolean) this.level.getGameRules().get(GameRules.SPECTATORS_GENERATE_CHUNKS)).booleanValue();
    }

    private void updatePlayerStatus(final ServerPlayer player, final boolean added) {
        boolean ignored = skipPlayer(player);
        boolean wasIgnored = this.playerMap.ignoredOrUnknown(player);
        if (added) {
            this.playerMap.addPlayer(player, ignored);
            updatePlayerPos(player);
            if (!ignored) {
                this.distanceManager.addPlayer(SectionPos.of(player), player);
            }
            player.setChunkTrackingView(ChunkTrackingView.EMPTY);
            updateChunkTracking(player);
            return;
        }
        SectionPos lastPos = player.getLastSectionPos();
        this.playerMap.removePlayer(player);
        if (!wasIgnored) {
            this.distanceManager.removePlayer(lastPos, player);
        }
        applyChunkTrackingView(player, ChunkTrackingView.EMPTY);
    }

    private void updatePlayerPos(final ServerPlayer player) {
        SectionPos pos = SectionPos.of(player);
        player.setLastSectionPos(pos);
    }

    public void move(final ServerPlayer player) {
        ObjectIterator it = this.entityMap.values().iterator();
        while (it.hasNext()) {
            TrackedEntity trackedEntity = (TrackedEntity) it.next();
            if (trackedEntity.entity == player) {
                trackedEntity.updatePlayers(this.level.players());
            } else {
                trackedEntity.updatePlayer(player);
            }
        }
        SectionPos oldSection = player.getLastSectionPos();
        SectionPos newSection = SectionPos.of(player);
        boolean wasIgnored = this.playerMap.ignored(player);
        boolean ignored = skipPlayer(player);
        boolean positionChanged = oldSection.asLong() != newSection.asLong();
        if (positionChanged || wasIgnored != ignored) {
            updatePlayerPos(player);
            if (!wasIgnored) {
                this.distanceManager.removePlayer(oldSection, player);
            }
            if (!ignored) {
                this.distanceManager.addPlayer(newSection, player);
            }
            if (!wasIgnored && ignored) {
                this.playerMap.ignorePlayer(player);
            }
            if (wasIgnored && !ignored) {
                this.playerMap.unIgnorePlayer(player);
            }
            updateChunkTracking(player);
        }
    }

    private void updateChunkTracking(final ServerPlayer player) {
        ChunkPos chunkPos = player.chunkPosition();
        int playerViewDistance = getPlayerViewDistance(player);
        ChunkTrackingView chunkTrackingView = player.getChunkTrackingView();
        if (chunkTrackingView instanceof ChunkTrackingView.Positioned) {
            ChunkTrackingView.Positioned view = (ChunkTrackingView.Positioned) chunkTrackingView;
            if (view.center().equals(chunkPos) && view.viewDistance() == playerViewDistance) {
                return;
            }
        }
        applyChunkTrackingView(player, ChunkTrackingView.of(chunkPos, playerViewDistance));
    }

    /* JADX WARN: Code restructure failed: missing block: B:10:0x0038, code lost:
        if (r0.center().equals(r0.center()) == false) goto L11;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void applyChunkTrackingView(final net.minecraft.server.level.ServerPlayer r7, final net.minecraft.server.level.ChunkTrackingView r8) {
        /*
            r6 = this;
            r0 = r7
            net.minecraft.server.level.ServerLevel r0 = r0.level()
            r1 = r6
            net.minecraft.server.level.ServerLevel r1 = r1.level
            if (r0 == r1) goto Lc
            return
        Lc:
            r0 = r7
            net.minecraft.server.level.ChunkTrackingView r0 = r0.getChunkTrackingView()
            r9 = r0
            r0 = r8
            boolean r0 = r0 instanceof net.minecraft.server.level.ChunkTrackingView.Positioned
            if (r0 == 0) goto L59
            r0 = r8
            net.minecraft.server.level.ChunkTrackingView$Positioned r0 = (net.minecraft.server.level.ChunkTrackingView.Positioned) r0
            r10 = r0
            r0 = r9
            boolean r0 = r0 instanceof net.minecraft.server.level.ChunkTrackingView.Positioned
            if (r0 == 0) goto L3b
            r0 = r9
            net.minecraft.server.level.ChunkTrackingView$Positioned r0 = (net.minecraft.server.level.ChunkTrackingView.Positioned) r0
            r11 = r0
            r0 = r11
            net.minecraft.world.level.ChunkPos r0 = r0.center()
            r1 = r10
            net.minecraft.world.level.ChunkPos r1 = r1.center()
            boolean r0 = r0.equals(r1)
            if (r0 != 0) goto L59
        L3b:
            r0 = r7
            net.minecraft.server.network.ServerGamePacketListenerImpl r0 = r0.connection
            net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket r1 = new net.minecraft.network.protocol.game.ClientboundSetChunkCacheCenterPacket
            r2 = r1
            r3 = r10
            net.minecraft.world.level.ChunkPos r3 = r3.center()
            int r3 = r3.x()
            r4 = r10
            net.minecraft.world.level.ChunkPos r4 = r4.center()
            int r4 = r4.z()
            r2.<init>(r3, r4)
            r0.send(r1)
        L59:
            r0 = r9
            r1 = r8
            r2 = r6
            r3 = r7
            void r2 = (v2) -> { // java.util.function.Consumer.accept(java.lang.Object):void
                r2.lambda$applyChunkTrackingView$0(r3, v2);
            }
            r3 = r7
            void r3 = (v1) -> { // java.util.function.Consumer.accept(java.lang.Object):void
                lambda$applyChunkTrackingView$1(r3, v1);
            }
            net.minecraft.server.level.ChunkTrackingView.difference(r0, r1, r2, r3)
            r0 = r7
            r1 = r8
            r0.setChunkTrackingView(r1)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.level.ChunkMap.applyChunkTrackingView(net.minecraft.server.level.ServerPlayer, net.minecraft.server.level.ChunkTrackingView):void");
    }

    @Override // net.minecraft.server.level.ChunkHolder.PlayerProvider
    public List<ServerPlayer> getPlayers(final ChunkPos pos, final boolean borderOnly) {
        Set<ServerPlayer> allPlayers = this.playerMap.getAllPlayers();
        ImmutableList.Builder<ServerPlayer> result = ImmutableList.builder();
        for (ServerPlayer player : allPlayers) {
            if ((borderOnly && isChunkOnTrackedBorder(player, pos.x(), pos.z())) || (!borderOnly && isChunkTracked(player, pos.x(), pos.z()))) {
                result.add(player);
            }
        }
        return result.build();
    }

    public boolean hasEntityWithId(final int id) {
        return this.entityMap.containsKey(id);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addEntity(final Entity entity) {
        if (entity instanceof EnderDragonPart) {
            return;
        }
        EntityType<?> type = entity.getType();
        int range = type.clientTrackingRange() * 16;
        if (range == 0) {
            return;
        }
        if (this.entityMap.containsKey(entity.getId())) {
            throw ((IllegalStateException) DevUtil.pauseInIde(new IllegalStateException("Entity is already tracked!")));
        }
        UpdateInterval updateInterval = type.hasUpdateInterval() ? UpdateInterval.periodic(type.updateInterval()) : UpdateInterval.NEVER;
        TrackedEntity trackedEntity = new TrackedEntity(this, entity, range, updateInterval, type.trackDeltas());
        this.entityMap.put(entity.getId(), trackedEntity);
        trackedEntity.updatePlayers(this.level.players());
        if (entity instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) entity;
            updatePlayerStatus(player, true);
            ObjectIterator it = this.entityMap.values().iterator();
            while (it.hasNext()) {
                TrackedEntity e = (TrackedEntity) it.next();
                if (e.entity != player) {
                    e.updatePlayer(player);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void removeEntity(final Entity entity) {
        if (entity instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) entity;
            updatePlayerStatus(player, false);
            ObjectIterator it = this.entityMap.values().iterator();
            while (it.hasNext()) {
                ((TrackedEntity) it.next()).removePlayer(player);
            }
        }
        TrackedEntity trackedEntity = (TrackedEntity) this.entityMap.remove(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.broadcastRemoved();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tick() {
        for (ServerPlayer player : this.playerMap.getAllPlayers()) {
            updateChunkTracking(player);
        }
        List<ServerPlayer> movedPlayers = new ArrayList<>();
        List<ServerPlayer> players = this.level.players();
        ObjectIterator it = this.entityMap.values().iterator();
        while (it.hasNext()) {
            TrackedEntity trackedEntity = (TrackedEntity) it.next();
            SectionPos oldPos = trackedEntity.lastSectionPos;
            SectionPos newPos = SectionPos.of(trackedEntity.entity);
            boolean sectionPosChanged = !Objects.equals(oldPos, newPos);
            if (sectionPosChanged) {
                trackedEntity.updatePlayers(players);
                Entity entity = trackedEntity.entity;
                if (entity instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer) entity;
                    movedPlayers.add(serverPlayer);
                }
                trackedEntity.lastSectionPos = newPos;
                trackedEntity.sectionPosChanged = true;
            }
        }
        if (!movedPlayers.isEmpty()) {
            ObjectIterator it2 = this.entityMap.values().iterator();
            while (it2.hasNext()) {
                ((TrackedEntity) it2.next()).updatePlayers(movedPlayers);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void sendEntityChanges() {
        ObjectIterator it = this.entityMap.values().iterator();
        while (it.hasNext()) {
            TrackedEntity trackedEntity = (TrackedEntity) it.next();
            trackedEntity.sendChanges();
        }
    }

    public void sendToTrackingPlayers(final Entity entity, final Packet<? super ClientGamePacketListener> packet) {
        TrackedEntity trackedEntity = (TrackedEntity) this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.sendToTrackingPlayers(packet);
        }
    }

    public void sendToTrackingPlayersFiltered(final Entity entity, final Packet<? super ClientGamePacketListener> packet, final Predicate<ServerPlayer> targetPredicate) {
        TrackedEntity trackedEntity = (TrackedEntity) this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.sendToTrackingPlayersFiltered(packet, targetPredicate);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void sendToTrackingPlayersAndSelf(final Entity entity, final Packet<? super ClientGamePacketListener> packet) {
        TrackedEntity trackedEntity = (TrackedEntity) this.entityMap.get(entity.getId());
        if (trackedEntity != null) {
            trackedEntity.sendToTrackingPlayersAndSelf(packet);
        }
    }

    public boolean isTrackedByAnyPlayer(final Entity entity) {
        TrackedEntity trackedEntity = (TrackedEntity) this.entityMap.get(entity.getId());
        return (trackedEntity == null || trackedEntity.seenBy.isEmpty()) ? false : true;
    }

    public void forEachEntityTrackedBy(final ServerPlayer player, final Consumer<Entity> consumer) {
        ObjectIterator it = this.entityMap.values().iterator();
        while (it.hasNext()) {
            TrackedEntity entity = (TrackedEntity) it.next();
            if (entity.seenBy.contains(player.connection)) {
                consumer.accept(entity.entity);
            }
        }
    }

    public void resendBiomesForChunks(final List<ChunkAccess> chunks) {
        LevelChunk chunk;
        Map<ServerPlayer, List<LevelChunk>> chunksForPlayers = new HashMap<>();
        for (ChunkAccess chunkAccess : chunks) {
            ChunkPos pos = chunkAccess.getPos();
            if (chunkAccess instanceof LevelChunk) {
                LevelChunk levelChunk = (LevelChunk) chunkAccess;
                chunk = levelChunk;
            } else {
                chunk = this.level.getChunk(pos.x(), pos.z());
            }
            for (ServerPlayer player : getPlayers(pos, false)) {
                chunksForPlayers.computeIfAbsent(player, p -> {
                    return new ArrayList();
                }).add(chunk);
            }
        }
        chunksForPlayers.forEach(player2, chunkList -> {
            player2.connection.send(ClientboundChunksBiomesPacket.forChunks(chunkList));
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public PoiManager getPoiManager() {
        return this.poiManager;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void onFullChunkStatusChange(final ChunkPos pos, final FullChunkStatus status) {
        this.chunkStatusListener.onChunkStatusChange(pos, status);
    }

    public void waitForLightBeforeSending(final ChunkPos centerChunk, final int chunkRadius) {
        int affectedLightChunkRadius = chunkRadius + 1;
        ChunkPos.rangeClosed(centerChunk, affectedLightChunkRadius).forEach(chunkPos -> {
            ChunkHolder chunkHolder = getVisibleChunkIfPresent(chunkPos.pack());
            if (chunkHolder != null) {
                chunkHolder.addSendDependency(this.lightEngine.waitForPendingTasks(chunkPos.x(), chunkPos.z()));
            }
        });
    }

    public void forEachReadyToSendChunk(final Consumer<LevelChunk> consumer) {
        ObjectIterator it = this.visibleChunkMap.values().iterator();
        while (it.hasNext()) {
            ChunkHolder chunkHolder = (ChunkHolder) it.next();
            LevelChunk chunk = chunkHolder.getChunkToSend();
            if (chunk != null) {
                consumer.accept(chunk);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/level/ChunkMap$DistanceManager.class */
    public class DistanceManager extends net.minecraft.server.level.DistanceManager {
        final /* synthetic */ ChunkMap this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        protected DistanceManager(final ChunkMap this$0, final TicketStorage ticketStorage, final Executor executor, final Executor mainThreadExecutor) {
            super(ticketStorage, executor, mainThreadExecutor);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.server.level.DistanceManager
        protected boolean isChunkToRemove(final long node) {
            return this.this$0.toDrop.contains(node);
        }

        @Override // net.minecraft.server.level.DistanceManager
        protected ChunkHolder getChunk(final long node) {
            return this.this$0.getUpdatingChunkIfPresent(node);
        }

        @Override // net.minecraft.server.level.DistanceManager
        protected ChunkHolder updateChunkScheduling(final long node, final int level, final ChunkHolder chunk, final int oldLevel) {
            return this.this$0.updateChunkScheduling(node, level, chunk, oldLevel);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/level/ChunkMap$TrackedEntity.class */
    public class TrackedEntity implements ServerEntity.Synchronizer {
        private final ServerEntity serverEntity;
        private final Entity entity;
        private final int range;
        private SectionPos lastSectionPos;
        private boolean sectionPosChanged;
        private final Set<ServerPlayerConnection> seenBy;
        final /* synthetic */ ChunkMap this$0;

        public TrackedEntity(final ChunkMap this$0, final Entity entity, final int range, final UpdateInterval updateInterval, final boolean trackDelta) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.seenBy = Sets.newIdentityHashSet();
            this.serverEntity = new ServerEntity(this$0.level, entity, updateInterval, trackDelta, this);
            this.entity = entity;
            this.range = range;
            this.lastSectionPos = SectionPos.of(entity);
        }

        public boolean equals(final Object obj) {
            if (obj instanceof TrackedEntity) {
                TrackedEntity trackedEntity = (TrackedEntity) obj;
                return trackedEntity.entity.getId() == this.entity.getId();
            }
            return false;
        }

        public int hashCode() {
            return this.entity.getId();
        }

        @Override // net.minecraft.server.level.ServerEntity.Synchronizer
        public void sendToTrackingPlayers(final Packet<? super ClientGamePacketListener> packet) {
            for (ServerPlayerConnection connection : this.seenBy) {
                connection.send(packet);
            }
        }

        @Override // net.minecraft.server.level.ServerEntity.Synchronizer
        public void sendToTrackingPlayersAndSelf(final Packet<? super ClientGamePacketListener> packet) {
            sendToTrackingPlayers(packet);
            Entity entity = this.entity;
            if (entity instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) entity;
                player.connection.send(packet);
            }
        }

        @Override // net.minecraft.server.level.ServerEntity.Synchronizer
        public void sendToTrackingPlayersFiltered(final Packet<? super ClientGamePacketListener> packet, final Predicate<ServerPlayer> targetPredicate) {
            for (ServerPlayerConnection connection : this.seenBy) {
                if (targetPredicate.test(connection.getPlayer())) {
                    connection.send(packet);
                }
            }
        }

        public void broadcastRemoved() {
            for (ServerPlayerConnection connection : this.seenBy) {
                this.serverEntity.removePairing(connection.getPlayer());
            }
        }

        public void removePlayer(final ServerPlayer player) {
            if (this.seenBy.remove(player.connection)) {
                this.serverEntity.removePairing(player);
                if (this.seenBy.isEmpty()) {
                    this.this$0.level.debugSynchronizers().dropEntity(this.entity);
                }
            }
        }

        public void updatePlayer(final ServerPlayer player) {
            if (player == this.entity) {
                return;
            }
            Vec3 deltaToPlayer = player.position().subtract(this.entity.position());
            int playerViewDistance = this.this$0.getPlayerViewDistance(player);
            double visibleRange = Math.min(getEffectiveRange(), playerViewDistance * 16);
            double distanceSquared = (deltaToPlayer.x * deltaToPlayer.x) + (deltaToPlayer.z * deltaToPlayer.z);
            double rangeSquared = visibleRange * visibleRange;
            boolean visibleToPlayer = distanceSquared <= rangeSquared && this.entity.broadcastToPlayer(player) && this.this$0.isChunkTracked(player, this.entity.chunkPosition().x(), this.entity.chunkPosition().z());
            if (visibleToPlayer) {
                if (this.seenBy.add(player.connection)) {
                    this.serverEntity.addPairing(player);
                    if (this.seenBy.size() == 1) {
                        this.this$0.level.debugSynchronizers().registerEntity(this.entity);
                    }
                    this.this$0.level.debugSynchronizers().startTrackingEntity(player, this.entity);
                    return;
                }
                return;
            }
            removePlayer(player);
        }

        private int scaledRange(final int range) {
            return this.this$0.level.getServer().getScaledTrackingDistance(range);
        }

        private int getEffectiveRange() {
            int effectiveRange = this.range;
            for (Entity passenger : this.entity.getIndirectPassengers()) {
                int passengerRange = passenger.getType().clientTrackingRange() * 16;
                if (passengerRange > effectiveRange) {
                    effectiveRange = passengerRange;
                }
            }
            return scaledRange(effectiveRange);
        }

        public void updatePlayers(final List<ServerPlayer> players) {
            for (ServerPlayer player : players) {
                updatePlayer(player);
            }
        }

        public void sendChanges() {
            if (this.sectionPosChanged || this.entity.needsSync || this.this$0.distanceManager.inEntityTickingRange(this.lastSectionPos.chunk().pack())) {
                this.serverEntity.sendChanges();
                this.sectionPosChanged = false;
            }
        }
    }
}
