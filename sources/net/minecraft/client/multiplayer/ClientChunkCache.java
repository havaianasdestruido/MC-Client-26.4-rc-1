package net.minecraft.client.multiplayer;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientChunkCache.class */
public class ClientChunkCache extends ChunkSource {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final LevelChunk emptyChunk;
    private final LevelLightEngine lightEngine;
    private volatile Storage storage;
    private final ClientLevel level;

    public ClientChunkCache(final ClientLevel level, final int serverChunkRadius) {
        this.level = level;
        this.emptyChunk = new EmptyLevelChunk(level, new ChunkPos(0, 0), level.registryAccess().lookupOrThrow((ResourceKey) Registries.BIOME).getOrThrow(Biomes.PLAINS));
        this.lightEngine = new LevelLightEngine(this, true, level.dimensionType().hasSkyLight());
        this.storage = new Storage(this, calculateStorageRange(serverChunkRadius));
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public LevelLightEngine getLightEngine() {
        return this.lightEngine;
    }

    private static boolean isValidChunk(final LevelChunk chunk, final int x, final int z) {
        if (chunk == null) {
            return false;
        }
        ChunkPos pos = chunk.getPos();
        return pos.x() == x && pos.z() == z;
    }

    public void drop(final ChunkPos pos) {
        if (!this.storage.inRange(pos.x(), pos.z())) {
            return;
        }
        int index = this.storage.getIndex(pos.x(), pos.z());
        LevelChunk currentChunk = this.storage.getChunk(index);
        if (isValidChunk(currentChunk, pos.x(), pos.z())) {
            this.storage.drop(index, currentChunk);
        }
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public LevelChunk getChunk(final int x, final int z, final ChunkStatus targetStatus, final boolean loadOrGenerate) {
        if (this.storage.inRange(x, z)) {
            LevelChunk chunk = this.storage.getChunk(this.storage.getIndex(x, z));
            if (isValidChunk(chunk, x, z)) {
                return chunk;
            }
        }
        if (loadOrGenerate) {
            return this.emptyChunk;
        }
        return null;
    }

    @Override // net.minecraft.world.level.chunk.LightChunkGetter
    public BlockGetter getLevel() {
        return this.level;
    }

    public void replaceBiomes(final int chunkX, final int chunkZ, final FriendlyByteBuf readBuffer) {
        if (!this.storage.inRange(chunkX, chunkZ)) {
            LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", Integer.valueOf(chunkX), Integer.valueOf(chunkZ));
            return;
        }
        int index = this.storage.getIndex(chunkX, chunkZ);
        LevelChunk chunk = this.storage.chunks.get(index);
        if (!isValidChunk(chunk, chunkX, chunkZ)) {
            LOGGER.warn("Ignoring chunk since it's not present: {}, {}", Integer.valueOf(chunkX), Integer.valueOf(chunkZ));
        } else {
            chunk.replaceBiomes(readBuffer);
        }
    }

    public LevelChunk replaceWithPacketData(final int chunkX, final int chunkZ, final ClientboundLevelChunkPacketData chunkData) {
        if (!this.storage.inRange(chunkX, chunkZ)) {
            LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", Integer.valueOf(chunkX), Integer.valueOf(chunkZ));
            return null;
        }
        int index = this.storage.getIndex(chunkX, chunkZ);
        LevelChunk chunk = this.storage.chunks.get(index);
        ChunkPos pos = new ChunkPos(chunkX, chunkZ);
        if (!isValidChunk(chunk, chunkX, chunkZ)) {
            chunk = new LevelChunk(this.level, pos);
            chunk.replaceWithPacketData(chunkX, chunkZ, chunkData);
            this.storage.replace(index, chunk);
        } else {
            chunk.replaceWithPacketData(chunkX, chunkZ, chunkData);
            this.storage.refreshEmptySections(chunk);
        }
        this.level.onChunkLoaded(pos);
        return chunk;
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public void tick(final BooleanSupplier haveTime, final boolean tickChunks) {
    }

    public void updateViewCenter(final int x, final int z) {
        this.storage.viewCenterX = x;
        this.storage.viewCenterZ = z;
    }

    public void updateViewRadius(final int viewRange) {
        int chunkRadius = this.storage.chunkRadius;
        int newChunkRadius = calculateStorageRange(viewRange);
        if (chunkRadius != newChunkRadius) {
            Storage newStorage = new Storage(this, newChunkRadius);
            newStorage.viewCenterX = this.storage.viewCenterX;
            newStorage.viewCenterZ = this.storage.viewCenterZ;
            for (int i = 0; i < this.storage.chunks.length(); i++) {
                LevelChunk chunk = this.storage.chunks.get(i);
                if (chunk != null) {
                    ChunkPos pos = chunk.getPos();
                    if (newStorage.inRange(pos.x(), pos.z())) {
                        newStorage.replace(newStorage.getIndex(pos.x(), pos.z()), chunk);
                    }
                }
            }
            this.storage = newStorage;
        }
    }

    private static int calculateStorageRange(final int viewRange) {
        return Math.max(2, viewRange) + 3;
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public String gatherStats() {
        return this.storage.chunks.length() + ", " + getLoadedChunksCount();
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public int getLoadedChunksCount() {
        return this.storage.chunkCount;
    }

    public int getMaxChunksCount() {
        return this.storage.chunks.length();
    }

    @Override // net.minecraft.world.level.chunk.LightChunkGetter
    public void onLightUpdate(final LightLayer layer, final SectionPos pos) {
        Minecraft.getInstance().levelExtractor.setSectionDirty(pos.x(), pos.y(), pos.z());
    }

    public LongOpenHashSet addedEmptySections() {
        return this.storage.addedEmptySections[this.storage.updatingSetsIndex];
    }

    public LongOpenHashSet removedEmptySections() {
        return this.storage.removedEmptySections[this.storage.updatingSetsIndex];
    }

    public LongOpenHashSet addedLoadedChunks() {
        return this.storage.addedLoadedChunks[this.storage.updatingSetsIndex];
    }

    public LongOpenHashSet removedLoadedChunks() {
        return this.storage.removedLoadedChunks[this.storage.updatingSetsIndex];
    }

    public void flipUpdateTrackingSets() {
        this.storage.updatingSetsIndex = (this.storage.updatingSetsIndex + 1) % 2;
        this.storage.addedEmptySections[this.storage.updatingSetsIndex].clear();
        this.storage.removedEmptySections[this.storage.updatingSetsIndex].clear();
        this.storage.addedLoadedChunks[this.storage.updatingSetsIndex].clear();
        this.storage.removedLoadedChunks[this.storage.updatingSetsIndex].clear();
    }

    @Override // net.minecraft.world.level.chunk.ChunkSource
    public void onSectionEmptinessChanged(final int sectionX, final int sectionY, final int sectionZ, final boolean empty) {
        this.storage.onSectionEmptinessChanged(sectionX, sectionY, sectionZ, empty);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientChunkCache$Storage.class */
    public final class Storage {
        private static final int UPDATE_TRACKING_BUFFERS = 2;
        private final AtomicReferenceArray<LevelChunk> chunks;
        private final LongOpenHashSet[] addedEmptySections;
        private final LongOpenHashSet[] removedEmptySections;
        private final LongOpenHashSet[] addedLoadedChunks;
        private final LongOpenHashSet[] removedLoadedChunks;
        private int updatingSetsIndex;
        private final int chunkRadius;
        private final int viewRange;
        private volatile int viewCenterX;
        private volatile int viewCenterZ;
        private int chunkCount;
        final /* synthetic */ ClientChunkCache this$0;

        private Storage(final ClientChunkCache this$0, final int chunkRadius) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.addedEmptySections = new LongOpenHashSet[2];
            this.removedEmptySections = new LongOpenHashSet[2];
            this.addedLoadedChunks = new LongOpenHashSet[2];
            this.removedLoadedChunks = new LongOpenHashSet[2];
            this.chunkRadius = chunkRadius;
            this.viewRange = (chunkRadius * 2) + 1;
            this.chunks = new AtomicReferenceArray<>(this.viewRange * this.viewRange);
            for (int i = 0; i < 2; i++) {
                this.addedEmptySections[i] = new LongOpenHashSet();
                this.removedEmptySections[i] = new LongOpenHashSet();
                this.addedLoadedChunks[i] = new LongOpenHashSet();
                this.removedLoadedChunks[i] = new LongOpenHashSet();
            }
        }

        private int getIndex(final int chunkX, final int chunkZ) {
            return (Math.floorMod(chunkZ, this.viewRange) * this.viewRange) + Math.floorMod(chunkX, this.viewRange);
        }

        private void replace(final int index, final LevelChunk newChunk) {
            LevelChunk removedChunk = this.chunks.getAndSet(index, newChunk);
            if (removedChunk != null) {
                this.chunkCount--;
                onChunkRemoved(removedChunk);
                this.this$0.level.unload(removedChunk);
            }
            if (newChunk != null) {
                this.chunkCount++;
                onChunkAdded(newChunk);
            }
        }

        private void drop(final int index, final LevelChunk oldChunk) {
            if (this.chunks.compareAndSet(index, oldChunk, null)) {
                this.chunkCount--;
                onChunkRemoved(oldChunk);
            }
            this.this$0.level.unload(oldChunk);
        }

        public void onSectionEmptinessChanged(final int sectionX, final int sectionY, final int sectionZ, final boolean empty) {
            if (!inRange(sectionX, sectionZ)) {
                return;
            }
            long sectionNode = SectionPos.asLong(sectionX, sectionY, sectionZ);
            if (empty) {
                markSectionEmpty(sectionNode);
            } else {
                markSectionNotEmpty(sectionNode);
            }
        }

        private void onChunkRemoved(final LevelChunk chunk) {
            ChunkPos chunkPos = chunk.getPos();
            long chunkNode = chunkPos.pack();
            this.addedLoadedChunks[this.updatingSetsIndex].remove(chunkNode);
            this.removedLoadedChunks[this.updatingSetsIndex].add(chunkNode);
            LevelChunkSection[] sections = chunk.getSections();
            for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                markSectionEmpty(SectionPos.asLong(chunkPos.x(), chunk.getSectionYFromSectionIndex(sectionIndex), chunkPos.z()));
            }
        }

        private void onChunkAdded(final LevelChunk chunk) {
            ChunkPos chunkPos = chunk.getPos();
            long chunkNode = chunkPos.pack();
            this.removedLoadedChunks[this.updatingSetsIndex].remove(chunkNode);
            this.addedLoadedChunks[this.updatingSetsIndex].add(chunkNode);
            LevelChunkSection[] sections = chunk.getSections();
            for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                LevelChunkSection section = sections[sectionIndex];
                long sectionNode = SectionPos.asLong(chunkPos.x(), chunk.getSectionYFromSectionIndex(sectionIndex), chunkPos.z());
                if (section.hasOnlyAir()) {
                    markSectionEmpty(sectionNode);
                } else {
                    markSectionNotEmpty(sectionNode);
                }
            }
        }

        private void refreshEmptySections(final LevelChunk chunk) {
            ChunkPos chunkPos = chunk.getPos();
            LevelChunkSection[] sections = chunk.getSections();
            for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                LevelChunkSection section = sections[sectionIndex];
                long sectionNode = SectionPos.asLong(chunkPos.x(), chunk.getSectionYFromSectionIndex(sectionIndex), chunkPos.z());
                if (section.hasOnlyAir()) {
                    markSectionEmpty(sectionNode);
                } else {
                    markSectionNotEmpty(sectionNode);
                }
            }
        }

        private void markSectionEmpty(final long sectionNode) {
            this.removedEmptySections[this.updatingSetsIndex].remove(sectionNode);
            this.addedEmptySections[this.updatingSetsIndex].add(sectionNode);
        }

        private void markSectionNotEmpty(final long sectionNode) {
            this.addedEmptySections[this.updatingSetsIndex].remove(sectionNode);
            this.removedEmptySections[this.updatingSetsIndex].add(sectionNode);
        }

        private boolean inRange(final int chunkX, final int chunkZ) {
            return Math.abs(chunkX - this.viewCenterX) <= this.chunkRadius && Math.abs(chunkZ - this.viewCenterZ) <= this.chunkRadius;
        }

        public LevelChunk getChunk(final int index) {
            return this.chunks.get(index);
        }

        private void dumpChunks(final String file) {
            try {
                FileOutputStream stream = new FileOutputStream(file);
                int chunkRadius = this.this$0.storage.chunkRadius;
                for (int z = this.viewCenterZ - chunkRadius; z <= this.viewCenterZ + chunkRadius; z++) {
                    for (int x = this.viewCenterX - chunkRadius; x <= this.viewCenterX + chunkRadius; x++) {
                        LevelChunk chunk = this.this$0.storage.chunks.get(this.this$0.storage.getIndex(x, z));
                        if (chunk != null) {
                            ChunkPos pos = chunk.getPos();
                            stream.write((pos.x() + "\t" + pos.z() + "\t" + chunk.isEmpty() + "\n").getBytes(StandardCharsets.UTF_8));
                        }
                    }
                }
                stream.close();
            } catch (IOException e) {
                ClientChunkCache.LOGGER.error("Failed to dump chunks to file {}", file, e);
            }
        }
    }
}
