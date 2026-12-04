package net.minecraft.world.level.entity;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.entity.EntityAccess;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/TransientEntitySectionManager.class */
public class TransientEntitySectionManager<T extends EntityAccess> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final LevelCallback<T> callbacks;
    private final EntitySectionStorage<T> sectionStorage;
    private final LevelEntityGetter<T> entityGetter;
    private final LongSet tickingChunks = new LongOpenHashSet();
    private final EntityLookup<T> entityStorage = new EntityLookup<>();

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/entity/TransientEntitySectionManager$Callback.class */
    public class Callback implements EntityInLevelCallback {
        private final T entity;
        private long currentSectionKey;
        private EntitySection<T> currentSection;
        final /* synthetic */ TransientEntitySectionManager this$0;

        private Callback(final TransientEntitySectionManager this$0, final T entity, final long currentSectionKey, final EntitySection<T> currentSection) {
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
                    TransientEntitySectionManager.LOGGER.warn("Entity {} wasn't found in section {} (moving to {})", new Object[]{this.entity, SectionPos.of(this.currentSectionKey), Long.valueOf(newSectionPos)});
                }
                this.this$0.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
                EntitySection<T> newSection = this.this$0.sectionStorage.getOrCreateSection(newSectionPos);
                newSection.add(this.entity);
                this.currentSection = newSection;
                this.currentSectionKey = newSectionPos;
                this.this$0.callbacks.onSectionChange(this.entity);
                if (!this.entity.isAlwaysTicking()) {
                    boolean wasTicking = previousStatus.isTicking();
                    boolean isTicking = newSection.getStatus().isTicking();
                    if (wasTicking && !isTicking) {
                        this.this$0.callbacks.onTickingEnd(this.entity);
                    } else if (!wasTicking && isTicking) {
                        this.this$0.callbacks.onTickingStart(this.entity);
                    }
                }
            }
        }

        @Override // net.minecraft.world.level.entity.EntityInLevelCallback
        public void onRemove(final Entity.RemovalReason reason) {
            if (!this.currentSection.remove(this.entity)) {
                TransientEntitySectionManager.LOGGER.warn("Entity {} wasn't found in section {} (destroying due to {})", new Object[]{this.entity, SectionPos.of(this.currentSectionKey), reason});
            }
            Visibility status = this.currentSection.getStatus();
            if (status.isTicking() || this.entity.isAlwaysTicking()) {
                this.this$0.callbacks.onTickingEnd(this.entity);
            }
            this.this$0.callbacks.onTrackingEnd(this.entity);
            this.this$0.callbacks.onDestroyed(this.entity);
            this.this$0.entityStorage.remove(this.entity);
            this.entity.setLevelCallback(NULL);
            this.this$0.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
        }
    }

    public TransientEntitySectionManager(final Class<T> entityClass, final LevelCallback<T> callbacks) {
        this.sectionStorage = new EntitySectionStorage<>(entityClass, key -> {
            return this.tickingChunks.contains(key) ? Visibility.TICKING : Visibility.TRACKED;
        });
        this.callbacks = callbacks;
        this.entityGetter = new LevelEntityGetterAdapter(this.entityStorage, this.sectionStorage);
    }

    public void startTicking(final ChunkPos pos) {
        long chunkKey = pos.pack();
        this.tickingChunks.add(chunkKey);
        this.sectionStorage.getExistingSectionsInChunk(chunkKey).forEach(section -> {
            Visibility previousStatus = section.updateChunkStatus(Visibility.TICKING);
            if (!previousStatus.isTicking()) {
                Stream<T> filter = section.getEntities().filter(e -> {
                    return !e.isAlwaysTicking();
                });
                LevelCallback<T> levelCallback = this.callbacks;
                Objects.requireNonNull(levelCallback);
                filter.forEach((v1) -> {
                    r1.onTickingStart(v1);
                });
            }
        });
    }

    public void stopTicking(final ChunkPos pos) {
        long chunkKey = pos.pack();
        this.tickingChunks.remove(chunkKey);
        this.sectionStorage.getExistingSectionsInChunk(chunkKey).forEach(section -> {
            Visibility previousStatus = section.updateChunkStatus(Visibility.TRACKED);
            if (previousStatus.isTicking()) {
                Stream<T> filter = section.getEntities().filter(e -> {
                    return !e.isAlwaysTicking();
                });
                LevelCallback<T> levelCallback = this.callbacks;
                Objects.requireNonNull(levelCallback);
                filter.forEach((v1) -> {
                    r1.onTickingEnd(v1);
                });
            }
        });
    }

    public LevelEntityGetter<T> getEntityGetter() {
        return this.entityGetter;
    }

    public void addEntity(final T entity) {
        this.entityStorage.add(entity);
        long sectionKey = SectionPos.asLong(entity.blockPosition());
        EntitySection<T> entitySection = this.sectionStorage.getOrCreateSection(sectionKey);
        entitySection.add(entity);
        entity.setLevelCallback(new Callback(this, entity, sectionKey, entitySection));
        this.callbacks.onCreated(entity);
        this.callbacks.onTrackingStart(entity);
        if (entity.isAlwaysTicking() || entitySection.getStatus().isTicking()) {
            this.callbacks.onTickingStart(entity);
        }
    }

    @VisibleForDebug
    public int count() {
        return this.entityStorage.count();
    }

    @VisibleForDebug
    public int sectionCount() {
        return this.sectionStorage.count();
    }

    @VisibleForDebug
    public int tickingCount() {
        return this.tickingChunks.size();
    }

    private void removeSectionIfEmpty(final long sectionPos, final EntitySection<T> section) {
        if (section.isEmpty()) {
            this.sectionStorage.remove(sectionPos);
        }
    }
}
