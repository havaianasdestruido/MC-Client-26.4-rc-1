package net.minecraft.server.level;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMaps;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongConsumer;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.SharedConstants;
import net.minecraft.core.SectionPos;
import net.minecraft.util.TriState;
import net.minecraft.util.thread.TaskScheduler;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.chunk.LevelChunk;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/level/DistanceManager.class */
public abstract class DistanceManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int PLAYER_TICKET_LEVEL = ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);
    private final LoadingChunkTracker loadingChunkTracker;
    private final SimulationChunkTracker simulationChunkTracker;
    private final TicketStorage ticketStorage;
    private final ThrottlingChunkTaskDispatcher ticketDispatcher;
    private final Executor mainThreadExecutor;
    private final Long2ObjectMap<ObjectSet<ServerPlayer>> playersPerChunk = new Long2ObjectOpenHashMap();
    private final FixedPlayerDistanceChunkTracker naturalSpawnChunkCounter = new FixedPlayerDistanceChunkTracker(this, 8);
    private final PlayerTicketTracker playerTicketManager = new PlayerTicketTracker(this, 32);
    protected final Set<ChunkHolder> chunksToUpdateFutures = new ReferenceOpenHashSet();
    private final LongSet ticketsToRelease = new LongOpenHashSet();
    private int simulationDistance = 10;

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract boolean isChunkToRemove(final long node);

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract ChunkHolder getChunk(final long node);

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract ChunkHolder updateChunkScheduling(final long node, final int level, final ChunkHolder chunk, final int oldLevel);

    /* JADX INFO: Access modifiers changed from: protected */
    public DistanceManager(final TicketStorage ticketStorage, final Executor executor, final Executor mainThreadExecutor) {
        this.ticketStorage = ticketStorage;
        this.loadingChunkTracker = new LoadingChunkTracker(this, ticketStorage);
        this.simulationChunkTracker = new SimulationChunkTracker(ticketStorage);
        TaskScheduler<Runnable> mainThreadTaskScheduler = TaskScheduler.wrapExecutor("player ticket throttler", mainThreadExecutor);
        this.ticketDispatcher = new ThrottlingChunkTaskDispatcher(mainThreadTaskScheduler, executor, 4);
        this.mainThreadExecutor = mainThreadExecutor;
    }

    public boolean runAllUpdates(final ChunkMap scheduler) {
        this.naturalSpawnChunkCounter.runAllUpdates();
        this.simulationChunkTracker.runAllUpdates();
        this.playerTicketManager.runAllUpdates();
        int updates = Integer.MAX_VALUE - this.loadingChunkTracker.runDistanceUpdates(Integer.MAX_VALUE);
        boolean updated = updates != 0;
        if (updated && SharedConstants.DEBUG_VERBOSE_SERVER_EVENTS) {
            LOGGER.debug("DMU {}", Integer.valueOf(updates));
        }
        if (updateChunkFutures(scheduler)) {
            return true;
        }
        releaseTickets(scheduler);
        return updated;
    }

    private boolean updateChunkFutures(final ChunkMap scheduler) {
        if (!this.chunksToUpdateFutures.isEmpty()) {
            for (ChunkHolder chunksToUpdateFuture : this.chunksToUpdateFutures) {
                chunksToUpdateFuture.updateHighestAllowedStatus(scheduler);
            }
            for (ChunkHolder chunkHolder : this.chunksToUpdateFutures) {
                chunkHolder.updateFutures(scheduler, this.mainThreadExecutor);
            }
            this.chunksToUpdateFutures.clear();
            return true;
        }
        return false;
    }

    private void releaseTickets(final ChunkMap scheduler) {
        if (!this.ticketsToRelease.isEmpty()) {
            LongIterator iterator = this.ticketsToRelease.iterator();
            while (iterator.hasNext()) {
                long pos = iterator.nextLong();
                if (this.ticketStorage.getTickets(pos).stream().anyMatch(t -> {
                    return t.getType() == TicketType.PLAYER_LOADING;
                })) {
                    ChunkHolder chunk = scheduler.getUpdatingChunkIfPresent(pos);
                    if (chunk == null) {
                        throw new IllegalStateException();
                    }
                    CompletableFuture<ChunkResult<LevelChunk>> future = chunk.getEntityTickingChunkFuture();
                    future.thenAccept(c -> {
                        this.mainThreadExecutor.execute(() -> {
                            this.ticketDispatcher.release(pos, () -> {
                            }, false);
                        });
                    });
                }
            }
            this.ticketsToRelease.clear();
        }
    }

    public void addPlayer(final SectionPos pos, final ServerPlayer player) {
        ChunkPos chunk = pos.chunk();
        long chunkPos = chunk.pack();
        ((ObjectSet) this.playersPerChunk.computeIfAbsent(chunkPos, k -> {
            return new ObjectOpenHashSet();
        })).add(player);
        this.naturalSpawnChunkCounter.update(chunkPos, 0, true);
        this.playerTicketManager.update(chunkPos, 0, true);
        this.ticketStorage.addTicket(new Ticket(TicketType.PLAYER_SIMULATION, getPlayerTicketLevel()), chunk);
    }

    public void removePlayer(final SectionPos pos, final ServerPlayer player) {
        ChunkPos chunk = pos.chunk();
        long chunkPos = chunk.pack();
        ObjectSet<ServerPlayer> chunkPlayers = (ObjectSet) this.playersPerChunk.get(chunkPos);
        chunkPlayers.remove(player);
        if (chunkPlayers.isEmpty()) {
            this.playersPerChunk.remove(chunkPos);
            this.naturalSpawnChunkCounter.update(chunkPos, Integer.MAX_VALUE, false);
            this.playerTicketManager.update(chunkPos, Integer.MAX_VALUE, false);
            this.ticketStorage.removeTicket(new Ticket(TicketType.PLAYER_SIMULATION, getPlayerTicketLevel()), chunk);
        }
    }

    private int getPlayerTicketLevel() {
        return Math.max(0, ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING) - this.simulationDistance);
    }

    public boolean inEntityTickingRange(final long key) {
        return ChunkLevel.isEntityTicking(this.simulationChunkTracker.getLevel(key));
    }

    public boolean inBlockTickingRange(final long key) {
        return ChunkLevel.isBlockTicking(this.simulationChunkTracker.getLevel(key));
    }

    public int getChunkLevel(final long key, final boolean simulation) {
        if (simulation) {
            return this.simulationChunkTracker.getLevel(key);
        }
        return this.loadingChunkTracker.getLevel(key);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void updatePlayerTickets(final int viewDistance) {
        this.playerTicketManager.updateViewDistance(viewDistance);
    }

    public void updateSimulationDistance(final int newDistance) {
        if (newDistance != this.simulationDistance) {
            this.simulationDistance = newDistance;
            this.ticketStorage.replaceTicketLevelOfType(getPlayerTicketLevel(), TicketType.PLAYER_SIMULATION);
        }
    }

    public int getNaturalSpawnChunkCount() {
        this.naturalSpawnChunkCounter.runAllUpdates();
        return this.naturalSpawnChunkCounter.chunks.size();
    }

    public TriState hasPlayersNearby(final long pos) {
        this.naturalSpawnChunkCounter.runAllUpdates();
        int distance = this.naturalSpawnChunkCounter.getLevel(pos);
        if (distance <= NaturalSpawner.INSCRIBED_SQUARE_SPAWN_DISTANCE_CHUNK) {
            return TriState.TRUE;
        }
        if (distance > 8) {
            return TriState.FALSE;
        }
        return TriState.DEFAULT;
    }

    public void forEachEntityTickingChunk(final LongConsumer consumer) {
        ObjectIterator it = Long2ByteMaps.fastIterable(this.simulationChunkTracker.chunks).iterator();
        while (it.hasNext()) {
            Long2ByteMap.Entry entry = (Long2ByteMap.Entry) it.next();
            byte level = entry.getByteValue();
            long key = entry.getLongKey();
            if (ChunkLevel.isEntityTicking(level)) {
                consumer.accept(key);
            }
        }
    }

    public LongIterator getSpawnCandidateChunks() {
        this.naturalSpawnChunkCounter.runAllUpdates();
        return this.naturalSpawnChunkCounter.chunks.keySet().iterator();
    }

    public String getDebugStatus() {
        return this.ticketDispatcher.getDebugStatus();
    }

    public boolean hasTickets() {
        return this.ticketStorage.hasTickets();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/level/DistanceManager$FixedPlayerDistanceChunkTracker.class */
    public class FixedPlayerDistanceChunkTracker extends ChunkTracker {
        protected final Long2ByteMap chunks;
        protected final int maxDistance;
        final /* synthetic */ DistanceManager this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        protected FixedPlayerDistanceChunkTracker(final DistanceManager this$0, final int maxDistance) {
            super(maxDistance + 2, 16, 256);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.chunks = new Long2ByteOpenHashMap();
            this.maxDistance = maxDistance;
            this.chunks.defaultReturnValue((byte) (maxDistance + 2));
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
        public int getLevel(final long node) {
            return this.chunks.get(node);
        }

        @Override // net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint
        protected void setLevel(final long node, final int level) {
            byte oldLevel;
            if (level > this.maxDistance) {
                oldLevel = this.chunks.remove(node);
            } else {
                oldLevel = this.chunks.put(node, (byte) level);
            }
            onLevelChange(node, oldLevel, level);
        }

        protected void onLevelChange(final long node, final int oldLevel, final int level) {
        }

        @Override // net.minecraft.server.level.ChunkTracker
        protected int getLevelFromSource(final long to) {
            return havePlayer(to) ? 0 : Integer.MAX_VALUE;
        }

        private boolean havePlayer(final long chunkPos) {
            ObjectSet<ServerPlayer> players = (ObjectSet) this.this$0.playersPerChunk.get(chunkPos);
            return (players == null || players.isEmpty()) ? false : true;
        }

        public void runAllUpdates() {
            runUpdates(Integer.MAX_VALUE);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/level/DistanceManager$PlayerTicketTracker.class */
    public class PlayerTicketTracker extends FixedPlayerDistanceChunkTracker {
        private int viewDistance;
        private final Long2IntMap toUpdateFromLevel;
        private final Long2IntMap queueLevels;
        final /* synthetic */ DistanceManager this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        protected PlayerTicketTracker(final DistanceManager this$0, final int maxDistance) {
            super(this$0, maxDistance);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.toUpdateFromLevel = new Long2IntOpenHashMap();
            this.queueLevels = new Long2IntOpenHashMap();
            this.viewDistance = 0;
            this.queueLevels.defaultReturnValue(maxDistance + 2);
        }

        @Override // net.minecraft.server.level.DistanceManager.FixedPlayerDistanceChunkTracker
        protected void onLevelChange(final long node, final int oldLevel, final int level) {
            this.toUpdateFromLevel.putIfAbsent(node, oldLevel);
        }

        public void updateViewDistance(final int viewDistance) {
            ObjectIterator it = this.chunks.long2ByteEntrySet().iterator();
            while (it.hasNext()) {
                Long2ByteMap.Entry entry = (Long2ByteMap.Entry) it.next();
                byte level = entry.getByteValue();
                long key = entry.getLongKey();
                onLevelChange(key, haveTicketFor(level), level <= viewDistance);
            }
            this.viewDistance = viewDistance;
        }

        private void onLevelChange(final long key, final boolean saw, final boolean sees) {
            if (saw != sees) {
                Ticket ticket = new Ticket(TicketType.PLAYER_LOADING, DistanceManager.PLAYER_TICKET_LEVEL);
                if (sees) {
                    this.this$0.ticketDispatcher.submit(() -> {
                        this.this$0.mainThreadExecutor.execute(() -> {
                            if (haveTicketFor(getLevel(key))) {
                                this.this$0.ticketStorage.addTicket(key, ticket);
                                this.this$0.ticketsToRelease.add(key);
                                return;
                            }
                            this.this$0.ticketDispatcher.release(key, () -> {
                            }, false);
                        });
                    }, key, () -> {
                        return this.queueLevels.get(key);
                    });
                } else {
                    this.this$0.ticketDispatcher.release(key, () -> {
                        this.this$0.mainThreadExecutor.execute(() -> {
                            this.this$0.ticketStorage.removeTicket(key, ticket);
                        });
                    }, true);
                }
            }
        }

        @Override // net.minecraft.server.level.DistanceManager.FixedPlayerDistanceChunkTracker
        public void runAllUpdates() {
            super.runAllUpdates();
            if (this.toUpdateFromLevel.isEmpty()) {
                return;
            }
            ObjectIterator it = Long2IntMaps.fastIterable(this.toUpdateFromLevel).iterator();
            while (it.hasNext()) {
                Long2IntMap.Entry entry = (Long2IntMap.Entry) it.next();
                long node = entry.getLongKey();
                int oldLevel = entry.getIntValue();
                int level = getLevel(node);
                this.this$0.ticketDispatcher.onLevelChange(ChunkPos.unpack(node), () -> {
                    return this.queueLevels.get(node);
                }, level, l -> {
                    if (l >= this.queueLevels.defaultReturnValue()) {
                        this.queueLevels.remove(node);
                    } else {
                        this.queueLevels.put(node, l);
                    }
                });
                onLevelChange(node, haveTicketFor(oldLevel), haveTicketFor(level));
            }
            this.toUpdateFromLevel.clear();
        }

        private boolean haveTicketFor(final int level) {
            return level <= this.viewDistance;
        }
    }
}
