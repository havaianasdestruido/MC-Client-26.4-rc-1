package net.minecraft.world.level.entity;

import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/LevelEntityGetter.class */
public interface LevelEntityGetter<T extends EntityAccess> {
    T get(final int id);

    T get(final UUID id);

    Iterable<T> getAll();

    <U extends T> void get(final EntityTypeTest<T, U> type, final AbortableIterationConsumer<U> consumer);

    void get(final AABB bb, final Consumer<T> output);

    <U extends T> void get(final EntityTypeTest<T, U> type, final AABB bb, final AbortableIterationConsumer<U> consumer);
}
