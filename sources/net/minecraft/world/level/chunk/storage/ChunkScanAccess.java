package net.minecraft.world.level.chunk.storage;

import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.world.level.ChunkPos;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/storage/ChunkScanAccess.class */
public interface ChunkScanAccess {
    CompletableFuture<Void> scanChunk(final ChunkPos pos, StreamTagVisitor visitor);
}
