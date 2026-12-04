package net.minecraft.world.level.entity;

import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.Iterator;
import java.util.stream.Stream;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.util.Continuation;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/EntitySection.class */
public class EntitySection<T extends EntityAccess> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ClassInstanceMultiMap<T> storage;
    private Visibility chunkStatus;

    public EntitySection(final Class<T> entityClass, final Visibility chunkStatus) {
        this.chunkStatus = chunkStatus;
        this.storage = new ClassInstanceMultiMap<>(entityClass);
    }

    public void add(final T entity) {
        this.storage.add(entity);
    }

    public boolean remove(final T entity) {
        return this.storage.remove(entity);
    }

    public Continuation getEntities(final AABB bb, final AbortableIterationConsumer<T> entities) {
        Iterator<T> it = this.storage.iterator();
        while (it.hasNext()) {
            T entity = it.next();
            if (entity.getBoundingBox().intersects(bb) && entities.accept(entity).shouldAbort()) {
                return Continuation.ABORT;
            }
        }
        return Continuation.CONTINUE;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <U extends T> Continuation getEntities(final EntityTypeTest<T, U> type, final AABB bb, final AbortableIterationConsumer<? super U> consumer) {
        Collection<S> find = this.storage.find(type.getBaseClass());
        if (find.isEmpty()) {
            return Continuation.CONTINUE;
        }
        for (S s : find) {
            EntityAccess entityAccess = (EntityAccess) type.tryCast(s);
            if (entityAccess != null && s.getBoundingBox().intersects(bb) && consumer.accept(entityAccess).shouldAbort()) {
                return Continuation.ABORT;
            }
        }
        return Continuation.CONTINUE;
    }

    public boolean isEmpty() {
        return this.storage.isEmpty();
    }

    public Stream<T> getEntities() {
        return this.storage.stream();
    }

    public Visibility getStatus() {
        return this.chunkStatus;
    }

    public Visibility updateChunkStatus(final Visibility chunkStatus) {
        Visibility prev = this.chunkStatus;
        this.chunkStatus = chunkStatus;
        return prev;
    }

    @VisibleForDebug
    public int size() {
        return this.storage.size();
    }
}
