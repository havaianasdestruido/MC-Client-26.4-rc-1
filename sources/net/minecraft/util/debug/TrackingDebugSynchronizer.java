package net.minecraft.util.debug;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundDebugBlockValuePacket;
import net.minecraft.network.protocol.game.ClientboundDebugChunkValuePacket;
import net.minecraft.network.protocol.game.ClientboundDebugEntityValuePacket;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;

/* loaded from: client (1).jar:net/minecraft/util/debug/TrackingDebugSynchronizer.class */
public abstract class TrackingDebugSynchronizer<T> {
    protected final DebugSubscription<T> subscription;
    private final Set<UUID> subscribedPlayers = new ObjectOpenHashSet();

    public TrackingDebugSynchronizer(final DebugSubscription<T> subscription) {
        this.subscription = subscription;
    }

    public final void tick(final ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            boolean wasSubscribed = this.subscribedPlayers.contains(player.getUUID());
            boolean isSubscribed = player.debugSubscriptions().contains(this.subscription);
            if (isSubscribed != wasSubscribed) {
                if (isSubscribed) {
                    addSubscriber(player);
                } else {
                    this.subscribedPlayers.remove(player.getUUID());
                }
            }
        }
        this.subscribedPlayers.removeIf(id -> {
            return level.getPlayerByUUID(id) == null;
        });
        if (!this.subscribedPlayers.isEmpty()) {
            pollAndSendUpdates(level);
        }
    }

    private void addSubscriber(final ServerPlayer player) {
        this.subscribedPlayers.add(player.getUUID());
        player.getChunkTrackingView().forEach(chunkPos -> {
            if (!player.connection.chunkSender.isPending(chunkPos.pack())) {
                startTrackingChunk(player, chunkPos);
            }
        });
        player.level().getChunkSource().chunkMap.forEachEntityTrackedBy(player, entity -> {
            startTrackingEntity(player, entity);
        });
    }

    protected final void sendToPlayersTrackingChunk(final ServerLevel level, final ChunkPos trackedChunk, final Packet<? super ClientGamePacketListener> packet) {
        ChunkMap chunkMap = level.getChunkSource().chunkMap;
        for (UUID playerId : this.subscribedPlayers) {
            Player playerByUUID = level.getPlayerByUUID(playerId);
            if (playerByUUID instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) playerByUUID;
                if (chunkMap.isChunkTracked(player, trackedChunk.x(), trackedChunk.z())) {
                    player.connection.send(packet);
                }
            }
        }
    }

    protected final void sendToPlayersTrackingEntity(final ServerLevel level, final Entity trackedEntity, final Packet<? super ClientGamePacketListener> packet) {
        ChunkMap chunkMap = level.getChunkSource().chunkMap;
        chunkMap.sendToTrackingPlayersFiltered(trackedEntity, packet, player -> {
            return this.subscribedPlayers.contains(player.getUUID());
        });
    }

    public final void startTrackingChunk(final ServerPlayer player, final ChunkPos chunkPos) {
        if (this.subscribedPlayers.contains(player.getUUID())) {
            sendInitialChunk(player, chunkPos);
        }
    }

    public final void startTrackingEntity(final ServerPlayer player, final Entity entity) {
        if (this.subscribedPlayers.contains(player.getUUID())) {
            sendInitialEntity(player, entity);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void clear() {
    }

    protected void pollAndSendUpdates(final ServerLevel level) {
    }

    protected void sendInitialChunk(final ServerPlayer player, final ChunkPos chunkPos) {
    }

    protected void sendInitialEntity(final ServerPlayer player, final Entity entity) {
    }

    /* loaded from: client (1).jar:net/minecraft/util/debug/TrackingDebugSynchronizer$SourceSynchronizer.class */
    public static class SourceSynchronizer<T> extends TrackingDebugSynchronizer<T> {
        private final Map<ChunkPos, ValueSource<T>> chunkSources;
        private final Map<BlockPos, ValueSource<T>> blockEntitySources;
        private final Map<UUID, ValueSource<T>> entitySources;

        public SourceSynchronizer(final DebugSubscription<T> subscription) {
            super(subscription);
            this.chunkSources = new HashMap();
            this.blockEntitySources = new HashMap();
            this.entitySources = new HashMap();
        }

        @Override // net.minecraft.util.debug.TrackingDebugSynchronizer
        protected void clear() {
            this.chunkSources.clear();
            this.blockEntitySources.clear();
            this.entitySources.clear();
        }

        @Override // net.minecraft.util.debug.TrackingDebugSynchronizer
        protected void pollAndSendUpdates(final ServerLevel level) {
            for (Map.Entry<ChunkPos, ValueSource<T>> entry : this.chunkSources.entrySet()) {
                DebugSubscription.Update<T> update = entry.getValue().pollUpdate(this.subscription);
                if (update != null) {
                    ChunkPos chunkPos = entry.getKey();
                    sendToPlayersTrackingChunk(level, chunkPos, new ClientboundDebugChunkValuePacket(chunkPos, update));
                }
            }
            for (Map.Entry<BlockPos, ValueSource<T>> entry2 : this.blockEntitySources.entrySet()) {
                DebugSubscription.Update<T> update2 = entry2.getValue().pollUpdate(this.subscription);
                if (update2 != null) {
                    BlockPos blockPos = entry2.getKey();
                    sendToPlayersTrackingChunk(level, ChunkPos.containing(blockPos), new ClientboundDebugBlockValuePacket(blockPos, update2));
                }
            }
            for (Map.Entry<UUID, ValueSource<T>> entry3 : this.entitySources.entrySet()) {
                DebugSubscription.Update<T> update3 = entry3.getValue().pollUpdate(this.subscription);
                if (update3 != null) {
                    Entity entity = (Entity) Objects.requireNonNull(level.getEntity(entry3.getKey()));
                    sendToPlayersTrackingEntity(level, entity, new ClientboundDebugEntityValuePacket(entity.getId(), update3));
                }
            }
        }

        public void registerChunk(final ChunkPos chunkPos, final DebugValueSource.ValueGetter<T> getter) {
            this.chunkSources.put(chunkPos, new ValueSource<>(getter));
        }

        public void registerBlockEntity(final BlockPos blockPos, final DebugValueSource.ValueGetter<T> getter) {
            this.blockEntitySources.put(blockPos, new ValueSource<>(getter));
        }

        public void registerEntity(final UUID entityId, final DebugValueSource.ValueGetter<T> getter) {
            this.entitySources.put(entityId, new ValueSource<>(getter));
        }

        public void dropChunk(final ChunkPos chunkPos) {
            this.chunkSources.remove(chunkPos);
            Set<BlockPos> keySet = this.blockEntitySources.keySet();
            Objects.requireNonNull(chunkPos);
            keySet.removeIf(this::contains);
        }

        public void dropBlockEntity(final ServerLevel level, final BlockPos blockPos) {
            ValueSource<T> source = this.blockEntitySources.remove(blockPos);
            if (source != null) {
                ChunkPos chunkPos = ChunkPos.containing(blockPos);
                sendToPlayersTrackingChunk(level, chunkPos, new ClientboundDebugBlockValuePacket(blockPos, this.subscription.emptyUpdate()));
            }
        }

        public void dropEntity(final Entity entity) {
            this.entitySources.remove(entity.getUUID());
        }

        @Override // net.minecraft.util.debug.TrackingDebugSynchronizer
        protected void sendInitialChunk(final ServerPlayer player, final ChunkPos chunkPos) {
            ValueSource<T> chunkSource = this.chunkSources.get(chunkPos);
            if (chunkSource != null && ((ValueSource) chunkSource).lastSyncedValue != null) {
                player.connection.send(new ClientboundDebugChunkValuePacket(chunkPos, this.subscription.packUpdate(((ValueSource) chunkSource).lastSyncedValue)));
            }
            for (Map.Entry<BlockPos, ValueSource<T>> entry : this.blockEntitySources.entrySet()) {
                T lastValue = ((ValueSource) entry.getValue()).lastSyncedValue;
                if (lastValue != null) {
                    BlockPos blockPos = entry.getKey();
                    if (chunkPos.contains(blockPos)) {
                        player.connection.send(new ClientboundDebugBlockValuePacket(blockPos, this.subscription.packUpdate(lastValue)));
                    }
                }
            }
        }

        @Override // net.minecraft.util.debug.TrackingDebugSynchronizer
        protected void sendInitialEntity(final ServerPlayer player, final Entity entity) {
            ValueSource<T> source = this.entitySources.get(entity.getUUID());
            if (source != null && ((ValueSource) source).lastSyncedValue != null) {
                player.connection.send(new ClientboundDebugEntityValuePacket(entity.getId(), this.subscription.packUpdate(((ValueSource) source).lastSyncedValue)));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/debug/TrackingDebugSynchronizer$ValueSource.class */
    public static class ValueSource<T> {
        private final DebugValueSource.ValueGetter<T> getter;
        private T lastSyncedValue;

        private ValueSource(final DebugValueSource.ValueGetter<T> getter) {
            this.getter = getter;
        }

        public DebugSubscription.Update<T> pollUpdate(final DebugSubscription<T> subscription) {
            T newValue = this.getter.get();
            if (!Objects.equals(newValue, this.lastSyncedValue)) {
                this.lastSyncedValue = newValue;
                return subscription.packUpdate(newValue);
            }
            return null;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/debug/TrackingDebugSynchronizer$PoiSynchronizer.class */
    public static class PoiSynchronizer extends TrackingDebugSynchronizer<DebugPoiInfo> {
        public PoiSynchronizer() {
            super(DebugSubscriptions.POIS);
        }

        @Override // net.minecraft.util.debug.TrackingDebugSynchronizer
        protected void sendInitialChunk(final ServerPlayer player, final ChunkPos chunkPos) {
            ServerLevel level = player.level();
            PoiManager poiManager = level.getPoiManager();
            poiManager.getInChunk(t -> {
                return true;
            }, chunkPos, PoiManager.Occupancy.ANY).forEach(record -> {
                player.connection.send(new ClientboundDebugBlockValuePacket(record.getPos(), this.subscription.packUpdate(new DebugPoiInfo(record))));
            });
        }

        public void onPoiAdded(final ServerLevel level, final PoiRecord record) {
            sendToPlayersTrackingChunk(level, ChunkPos.containing(record.getPos()), new ClientboundDebugBlockValuePacket(record.getPos(), this.subscription.packUpdate(new DebugPoiInfo(record))));
        }

        public void onPoiRemoved(final ServerLevel level, final BlockPos poiPos) {
            sendToPlayersTrackingChunk(level, ChunkPos.containing(poiPos), new ClientboundDebugBlockValuePacket(poiPos, this.subscription.emptyUpdate()));
        }

        public void onPoiTicketCountChanged(final ServerLevel level, final BlockPos poiPos) {
            sendToPlayersTrackingChunk(level, ChunkPos.containing(poiPos), new ClientboundDebugBlockValuePacket(poiPos, this.subscription.packUpdate(level.getPoiManager().getDebugPoiInfo(poiPos))));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/debug/TrackingDebugSynchronizer$VillageSectionSynchronizer.class */
    public static class VillageSectionSynchronizer extends TrackingDebugSynchronizer<Unit> {
        public VillageSectionSynchronizer() {
            super(DebugSubscriptions.VILLAGE_SECTIONS);
        }

        @Override // net.minecraft.util.debug.TrackingDebugSynchronizer
        protected void sendInitialChunk(final ServerPlayer player, final ChunkPos chunkPos) {
            ServerLevel level = player.level();
            PoiManager poiManager = level.getPoiManager();
            poiManager.getInChunk(t -> {
                return true;
            }, chunkPos, PoiManager.Occupancy.ANY).forEach(record -> {
                SectionPos centerSection = SectionPos.of(record.getPos());
                forEachVillageSectionUpdate(level, centerSection, sectionPos, isVillage -> {
                    BlockPos sectionBlockPos = sectionPos.center();
                    player.connection.send(new ClientboundDebugBlockValuePacket(sectionBlockPos, this.subscription.packUpdate(isVillage.booleanValue() ? Unit.INSTANCE : null)));
                });
            });
        }

        public void onPoiAdded(final ServerLevel level, final PoiRecord record) {
            sendVillageSectionsPacket(level, record.getPos());
        }

        public void onPoiRemoved(final ServerLevel level, final BlockPos poiPos) {
            sendVillageSectionsPacket(level, poiPos);
        }

        private void sendVillageSectionsPacket(final ServerLevel level, final BlockPos poiPos) {
            forEachVillageSectionUpdate(level, SectionPos.of(poiPos), sectionPos, isVillage -> {
                BlockPos sectionBlockPos = sectionPos.center();
                if (isVillage.booleanValue()) {
                    sendToPlayersTrackingChunk(level, ChunkPos.containing(sectionBlockPos), new ClientboundDebugBlockValuePacket(sectionBlockPos, this.subscription.packUpdate(Unit.INSTANCE)));
                } else {
                    sendToPlayersTrackingChunk(level, ChunkPos.containing(sectionBlockPos), new ClientboundDebugBlockValuePacket(sectionBlockPos, this.subscription.emptyUpdate()));
                }
            });
        }

        private static void forEachVillageSectionUpdate(final ServerLevel level, final SectionPos centerSection, final BiConsumer<SectionPos, Boolean> consumer) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                for (int offsetX = -1; offsetX <= 1; offsetX++) {
                    for (int offsetY = -1; offsetY <= 1; offsetY++) {
                        SectionPos sectionPos = centerSection.offset(offsetX, offsetY, offsetZ);
                        if (level.isVillage(sectionPos.center())) {
                            consumer.accept(sectionPos, true);
                        } else {
                            consumer.accept(sectionPos, false);
                        }
                    }
                }
            }
        }
    }
}
