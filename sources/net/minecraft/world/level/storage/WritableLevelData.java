package net.minecraft.world.level.storage;

import net.minecraft.world.level.storage.LevelData;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/WritableLevelData.class */
public interface WritableLevelData extends LevelData {
    void setSpawn(final LevelData.RespawnData respawnData);
}
