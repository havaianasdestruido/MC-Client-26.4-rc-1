package net.minecraft.world.level.entity;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/LevelCallback.class */
public interface LevelCallback<T> {
    void onCreated(T entity);

    void onDestroyed(T entity);

    void onTickingStart(T entity);

    void onTickingEnd(T entity);

    void onTrackingStart(T entity);

    void onTrackingEnd(T entity);

    void onSectionChange(T entity);
}
