package net.minecraft.world.level.entity;

import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/world/level/entity/EntityInLevelCallback.class */
public interface EntityInLevelCallback {
    public static final EntityInLevelCallback NULL = new EntityInLevelCallback() { // from class: net.minecraft.world.level.entity.EntityInLevelCallback.1
        @Override // net.minecraft.world.level.entity.EntityInLevelCallback
        public void onMove() {
        }

        @Override // net.minecraft.world.level.entity.EntityInLevelCallback
        public void onRemove(final Entity.RemovalReason reason) {
        }
    };

    void onMove();

    void onRemove(final Entity.RemovalReason reason);
}
