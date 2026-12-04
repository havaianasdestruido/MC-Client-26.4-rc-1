package net.minecraft.world.level.entity;

import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.ChunkPos;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/level/entity/ChunkStatusUpdateListener.class */
public interface ChunkStatusUpdateListener {
    void onChunkStatusChange(ChunkPos pos, FullChunkStatus chunkStatus);
}
