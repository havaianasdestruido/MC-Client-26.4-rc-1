package net.minecraft.world.level.entity;

import com.google.common.collect.Iterables;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.level.entity.EntityAccess;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/EntityLookup.class */
public class EntityLookup<T extends EntityAccess> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Int2ObjectMap<T> byId = new Int2ObjectLinkedOpenHashMap();
    private final Map<UUID, T> byUuid = new HashMap();

    /* JADX WARN: Multi-variable type inference failed */
    public <U extends T> void getEntities(final EntityTypeTest<T, U> type, final AbortableIterationConsumer<U> consumer) {
        ObjectIterator it = this.byId.values().iterator();
        while (it.hasNext()) {
            EntityAccess entityAccess = (EntityAccess) type.tryCast((EntityAccess) it.next());
            if (entityAccess != null && consumer.accept(entityAccess).shouldAbort()) {
                return;
            }
        }
    }

    public Iterable<T> getAllEntities() {
        return Iterables.unmodifiableIterable(this.byId.values());
    }

    public void add(final T entity) {
        UUID uuid = entity.getUUID();
        if (this.byUuid.containsKey(uuid)) {
            LOGGER.warn("Duplicate entity UUID {}: {}", uuid, entity);
            return;
        }
        this.byUuid.put(uuid, entity);
        this.byId.put(entity.getId(), entity);
    }

    public void remove(final T entity) {
        this.byUuid.remove(entity.getUUID());
        this.byId.remove(entity.getId());
    }

    public T getEntity(final int id) {
        return (T) this.byId.get(id);
    }

    public T getEntity(final UUID id) {
        return this.byUuid.get(id);
    }

    public int count() {
        return this.byUuid.size();
    }
}
