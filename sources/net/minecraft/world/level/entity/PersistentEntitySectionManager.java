package net.minecraft.world.level.entity;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.util.CsvOutput;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.entity.EntityAccess;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/PersistentEntitySectionManager.class */
public class PersistentEntitySectionManager<T extends EntityAccess> implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final LevelCallback<T> callbacks;
    private final EntityPersistentStorage<T> permanentStorage;
    private final EntitySectionStorage<T> sectionStorage;
    private final LevelEntityGetter<T> entityGetter;
    private final Set<UUID> knownUuids = new HashSet();
    private final Long2ObjectMap<Visibility> chunkVisibility = new Long2ObjectOpenHashMap();
    private final Long2ObjectMap<ChunkLoadStatus> chunkLoadStatuses = new Long2ObjectOpenHashMap();
    private final LongSet chunksToUnload = new LongOpenHashSet();
    private final Queue<ChunkEntities<T>> loadingInbox = new ConcurrentLinkedQueue();
    private final EntityLookup<T> visibleEntityStorage = new EntityLookup<>();

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/entity/PersistentEntitySectionManager$ChunkLoadStatus.class */
    public enum ChunkLoadStatus {
        FRESH,
        PENDING,
        LOADED
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/entity/PersistentEntitySectionManager$Callback.class */
    public class Callback implements EntityInLevelCallback {
        private final T entity;
        private long currentSectionKey;
        private EntitySection<T> currentSection;
        final /* synthetic */ PersistentEntitySectionManager this$0;

        private Callback(final PersistentEntitySectionManager this$0, final T entity, final long currentSectionKey, final EntitySection<T> currentSection) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.entity = entity;
            this.currentSectionKey = currentSectionKey;
            this.currentSection = currentSection;
        }

        @Override // net.minecraft.world.level.entity.EntityInLevelCallback
        public void onMove() {
            BlockPos pos = this.entity.blockPosition();
            long newSectionPos = SectionPos.asLong(pos);
            if (newSectionPos != this.currentSectionKey) {
                Visibility previousStatus = this.currentSection.getStatus();
                if (!this.currentSection.remove(this.entity)) {
                    PersistentEntitySectionManager.LOGGER.warn("Entity {} wasn't found in section {} (moving to {})", new Object[]{this.entity, SectionPos.of(this.currentSectionKey), Long.valueOf(newSectionPos)});
                }
                this.this$0.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
                EntitySection<T> newSection = this.this$0.sectionStorage.getOrCreateSection(newSectionPos);
                newSection.add(this.entity);
                this.currentSection = newSection;
                this.currentSectionKey = newSectionPos;
                updateStatus(previousStatus, newSection.getStatus());
            }
        }

        private void updateStatus(final Visibility previousStatus, final Visibility newStatus) {
            Visibility effectivePreviousStatus = PersistentEntitySectionManager.getEffectiveStatus(this.entity, previousStatus);
            Visibility effectiveNewStatus = PersistentEntitySectionManager.getEffectiveStatus(this.entity, newStatus);
            if (effectivePreviousStatus == effectiveNewStatus) {
                if (effectiveNewStatus.isAccessible()) {
                    this.this$0.callbacks.onSectionChange(this.entity);
                    return;
                }
                return;
            }
            boolean wasAccessible = effectivePreviousStatus.isAccessible();
            boolean isAccessible = effectiveNewStatus.isAccessible();
            if (wasAccessible && !isAccessible) {
                this.this$0.stopTracking(this.entity);
            } else if (!wasAccessible && isAccessible) {
                this.this$0.startTracking(this.entity);
            }
            boolean wasTicking = effectivePreviousStatus.isTicking();
            boolean isTicking = effectiveNewStatus.isTicking();
            if (wasTicking && !isTicking) {
                this.this$0.stopTicking(this.entity);
            } else if (!wasTicking && isTicking) {
                this.this$0.startTicking(this.entity);
            }
            if (isAccessible) {
                this.this$0.callbacks.onSectionChange(this.entity);
            }
        }

        @Override // net.minecraft.world.level.entity.EntityInLevelCallback
        public void onRemove(final Entity.RemovalReason reason) {
            if (!this.currentSection.remove(this.entity)) {
                PersistentEntitySectionManager.LOGGER.warn("Entity {} wasn't found in section {} (destroying due to {})", new Object[]{this.entity, SectionPos.of(this.currentSectionKey), reason});
            }
            Visibility status = PersistentEntitySectionManager.getEffectiveStatus(this.entity, this.currentSection.getStatus());
            if (status.isTicking()) {
                this.this$0.stopTicking(this.entity);
            }
            if (status.isAccessible()) {
                this.this$0.stopTracking(this.entity);
            }
            if (reason.shouldDestroy()) {
                this.this$0.callbacks.onDestroyed(this.entity);
            }
            this.this$0.knownUuids.remove(this.entity.getUUID());
            this.entity.setLevelCallback(NULL);
            this.this$0.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
        }
    }

    public PersistentEntitySectionManager(final Class<T> entityClass, final LevelCallback<T> callbacks, final EntityPersistentStorage<T> permanentStorage) {
        this.sectionStorage = new EntitySectionStorage<>(entityClass, this.chunkVisibility);
        this.chunkVisibility.defaultReturnValue(Visibility.HIDDEN);
        this.chunkLoadStatuses.defaultReturnValue(ChunkLoadStatus.FRESH);
        this.callbacks = callbacks;
        this.permanentStorage = permanentStorage;
        this.entityGetter = new LevelEntityGetterAdapter(this.visibleEntityStorage, this.sectionStorage);
    }

    private void removeSectionIfEmpty(final long sectionPos, final EntitySection<T> section) {
        if (section.isEmpty()) {
            this.sectionStorage.remove(sectionPos);
        }
    }

    private boolean addEntityUuid(final T entity) {
        if (!this.knownUuids.add(entity.getUUID())) {
            LOGGER.warn("UUID of added entity already exists: {}", entity);
            return false;
        }
        return true;
    }

    public boolean addNewEntity(final T entity) {
        return addEntity(entity, false);
    }

    private boolean addEntity(final T entity, final boolean loaded) {
        if (!addEntityUuid(entity)) {
            return false;
        }
        long sectionKey = SectionPos.asLong(entity.blockPosition());
        EntitySection<T> entitySection = this.sectionStorage.getOrCreateSection(sectionKey);
        entitySection.add(entity);
        entity.setLevelCallback(new Callback(this, entity, sectionKey, entitySection));
        if (!loaded) {
            this.callbacks.onCreated(entity);
        }
        Visibility status = getEffectiveStatus(entity, entitySection.getStatus());
        if (status.isAccessible()) {
            startTracking(entity);
        }
        if (status.isTicking()) {
            startTicking(entity);
            return true;
        }
        return true;
    }

    private static <T extends EntityAccess> Visibility getEffectiveStatus(final T entity, final Visibility status) {
        return entity.isAlwaysTicking() ? Visibility.TICKING : status;
    }

    public boolean isTicking(final ChunkPos pos) {
        return ((Visibility) this.chunkVisibility.get(pos.pack())).isTicking();
    }

    public void addLegacyChunkEntities(final Stream<T> entities) {
        entities.forEach(e -> {
            addEntity(e, true);
        });
    }

    public void addWorldGenChunkEntities(final Stream<T> entities) {
        entities.forEach(e -> {
            addEntity(e, false);
        });
    }

    private void startTicking(final T entity) {
        this.callbacks.onTickingStart(entity);
    }

    private void stopTicking(final T entity) {
        this.callbacks.onTickingEnd(entity);
    }

    private void startTracking(final T entity) {
        this.visibleEntityStorage.add(entity);
        this.callbacks.onTrackingStart(entity);
    }

    private void stopTracking(final T entity) {
        this.callbacks.onTrackingEnd(entity);
        this.visibleEntityStorage.remove(entity);
    }

    public void updateChunkStatus(final ChunkPos pos, final FullChunkStatus fullChunkStatus) {
        Visibility chunkStatus = Visibility.fromFullChunkStatus(fullChunkStatus);
        updateChunkStatus(pos, chunkStatus);
    }

    public void updateChunkStatus(final ChunkPos pos, final Visibility chunkStatus) {
        long chunkPosKey = pos.pack();
        if (chunkStatus == Visibility.HIDDEN) {
            this.chunkVisibility.remove(chunkPosKey);
            this.chunksToUnload.add(chunkPosKey);
        } else {
            this.chunkVisibility.put(chunkPosKey, chunkStatus);
            this.chunksToUnload.remove(chunkPosKey);
            ensureChunkQueuedForLoad(chunkPosKey);
        }
        this.sectionStorage.getExistingSectionsInChunk(chunkPosKey).forEach(section -> {
            Visibility previousStatus = section.updateChunkStatus(chunkStatus);
            boolean wasAccessible = previousStatus.isAccessible();
            boolean isAccessible = chunkStatus.isAccessible();
            boolean wasTicking = previousStatus.isTicking();
            boolean isTicking = chunkStatus.isTicking();
            if (wasTicking && !isTicking) {
                section.getEntities().filter(e -> {
                    return !e.isAlwaysTicking();
                }).forEach(this::stopTicking);
            }
            if (wasAccessible && !isAccessible) {
                section.getEntities().filter(e2 -> {
                    return !e2.isAlwaysTicking();
                }).forEach(this::stopTracking);
            } else if (!wasAccessible && isAccessible) {
                section.getEntities().filter(e3 -> {
                    return !e3.isAlwaysTicking();
                }).forEach(this::startTracking);
            }
            if (!wasTicking && isTicking) {
                section.getEntities().filter(e4 -> {
                    return !e4.isAlwaysTicking();
                }).forEach(this::startTicking);
            }
        });
    }

    private void ensureChunkQueuedForLoad(final long chunkPos) {
        ChunkLoadStatus chunkLoadStatus = (ChunkLoadStatus) this.chunkLoadStatuses.get(chunkPos);
        if (chunkLoadStatus == ChunkLoadStatus.FRESH) {
            requestChunkLoad(chunkPos);
        }
    }

    private boolean storeChunkSections(final long chunkPos, final Consumer<T> savedEntityVisitor) {
        ChunkLoadStatus chunkLoadStatus = (ChunkLoadStatus) this.chunkLoadStatuses.get(chunkPos);
        if (chunkLoadStatus == ChunkLoadStatus.PENDING) {
            return false;
        }
        List<T> rootEntitiesToSave = (List) this.sectionStorage.getExistingSectionsInChunk(chunkPos).flatMap(section -> {
            return section.getEntities().filter((v0) -> {
                return v0.shouldBeSaved();
            });
        }).collect(Collectors.toList());
        if (rootEntitiesToSave.isEmpty()) {
            if (chunkLoadStatus == ChunkLoadStatus.LOADED) {
                this.permanentStorage.storeEntities(new ChunkEntities<>(ChunkPos.unpack(chunkPos), ImmutableList.of()));
                return true;
            }
            return true;
        } else if (chunkLoadStatus == ChunkLoadStatus.FRESH) {
            requestChunkLoad(chunkPos);
            return false;
        } else {
            this.permanentStorage.storeEntities(new ChunkEntities<>(ChunkPos.unpack(chunkPos), rootEntitiesToSave));
            rootEntitiesToSave.forEach(savedEntityVisitor);
            return true;
        }
    }

    private void requestChunkLoad(final long chunkKey) {
        this.chunkLoadStatuses.put(chunkKey, ChunkLoadStatus.PENDING);
        ChunkPos pos = ChunkPos.unpack(chunkKey);
        CompletableFuture<ChunkEntities<T>> loadEntities = this.permanentStorage.loadEntities(pos);
        Queue<ChunkEntities<T>> queue = this.loadingInbox;
        Objects.requireNonNull(queue);
        loadEntities.thenAccept((v1) -> {
            r1.add(v1);
        }).exceptionally(t -> {
            LOGGER.error("Failed to read chunk {}", pos, t);
            return null;
        });
    }

    private boolean processChunkUnload(final long chunkKey) {
        boolean storeSuccessful = storeChunkSections(chunkKey, entity -> {
            entity.getPassengersAndSelf().forEach(this::unloadEntity);
        });
        if (!storeSuccessful) {
            return false;
        }
        this.chunkLoadStatuses.remove(chunkKey);
        return true;
    }

    private void unloadEntity(final EntityAccess e) {
        e.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        e.setLevelCallback(EntityInLevelCallback.NULL);
    }

    private void processUnloads() {
        this.chunksToUnload.removeIf(chunkKey -> {
            if (this.chunkVisibility.get(chunkKey) != Visibility.HIDDEN) {
                return true;
            }
            return processChunkUnload(chunkKey);
        });
    }

    public void processPendingLoads() {
        while (true) {
            ChunkEntities<T> loadedChunk = this.loadingInbox.poll();
            if (loadedChunk != null) {
                loadedChunk.getEntities().forEach(e -> {
                    addEntity(e, true);
                });
                this.chunkLoadStatuses.put(loadedChunk.getPos().pack(), ChunkLoadStatus.LOADED);
            } else {
                return;
            }
        }
    }

    public void tick() {
        processPendingLoads();
        processUnloads();
    }

    private LongSet getAllChunksToSave() {
        LongSet result = this.sectionStorage.getAllChunksWithExistingSections();
        ObjectIterator it = Long2ObjectMaps.fastIterable(this.chunkLoadStatuses).iterator();
        while (it.hasNext()) {
            Long2ObjectMap.Entry<ChunkLoadStatus> entry = (Long2ObjectMap.Entry) it.next();
            if (entry.getValue() == ChunkLoadStatus.LOADED) {
                result.add(entry.getLongKey());
            }
        }
        return result;
    }

    public void autoSave() {
        getAllChunksToSave().forEach(chunkKey -> {
            boolean shouldUnload = this.chunkVisibility.get(chunkKey) == Visibility.HIDDEN;
            if (shouldUnload) {
                processChunkUnload(chunkKey);
            } else {
                storeChunkSections(chunkKey, e -> {
                });
            }
        });
    }

    public void saveAll() {
        LongSet chunksToSave = getAllChunksToSave();
        while (!chunksToSave.isEmpty()) {
            this.permanentStorage.flush(false);
            processPendingLoads();
            chunksToSave.removeIf(chunkKey -> {
                boolean shouldUnload = this.chunkVisibility.get(chunkKey) == Visibility.HIDDEN;
                return shouldUnload ? processChunkUnload(chunkKey) : storeChunkSections(chunkKey, e -> {
                });
            });
        }
        this.permanentStorage.flush(true);
    }

    @Override // java.lang.AutoCloseable
    public void close() throws IOException {
        saveAll();
        this.permanentStorage.close();
    }

    public boolean isLoaded(final UUID uuid) {
        return this.knownUuids.contains(uuid);
    }

    public LevelEntityGetter<T> getEntityGetter() {
        return this.entityGetter;
    }

    public boolean canPositionTick(final BlockPos pos) {
        return ((Visibility) this.chunkVisibility.get(ChunkPos.pack(pos))).isTicking();
    }

    public boolean canPositionTick(final ChunkPos pos) {
        return ((Visibility) this.chunkVisibility.get(pos.pack())).isTicking();
    }

    public boolean areEntitiesLoaded(final long chunkKey) {
        return this.chunkLoadStatuses.get(chunkKey) == ChunkLoadStatus.LOADED;
    }

    public void dumpSections(final Writer output) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("y").addColumn("z").addColumn("visibility").addColumn("load_status").addColumn("entity_count").build(output);
        this.sectionStorage.getAllChunksWithExistingSections().forEach(chunkKey -> {
            ChunkLoadStatus loadStatus = (ChunkLoadStatus) this.chunkLoadStatuses.get(chunkKey);
            this.sectionStorage.getExistingSectionPositionsInChunk(chunkKey).forEach(sectionKey -> {
                EntitySection<T> section = this.sectionStorage.getSection(sectionKey);
                if (section != null) {
                    try {
                        csvOutput.writeRow(Integer.valueOf(SectionPos.x(sectionKey)), Integer.valueOf(SectionPos.y(sectionKey)), Integer.valueOf(SectionPos.z(sectionKey)), section.getStatus(), loadStatus, Integer.valueOf(section.size()));
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
            });
        });
    }

    @VisibleForDebug
    public String gatherStats() {
        return this.knownUuids.size() + "," + this.visibleEntityStorage.count() + "," + this.sectionStorage.count() + "," + this.chunkLoadStatuses.size() + "," + this.chunkVisibility.size() + "," + this.loadingInbox.size() + "," + this.chunksToUnload.size();
    }

    @VisibleForDebug
    public int count() {
        return this.visibleEntityStorage.count();
    }
}
