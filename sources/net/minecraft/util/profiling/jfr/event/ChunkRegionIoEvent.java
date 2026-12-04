package net.minecraft.util.profiling.jfr.event;

import jdk.jfr.Category;
import jdk.jfr.Enabled;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.StackTrace;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.profiling.jfr.JfrProfiler;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;

@Enabled(false)
@Category({JfrProfiler.ROOT_CATEGORY, JfrProfiler.STORAGE_CATEGORY})
@StackTrace(false)
/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/ChunkRegionIoEvent.class */
public abstract class ChunkRegionIoEvent extends Event {
    @Name(Fields.REGION_POS_X)
    @Label("Region X Position")
    public final int regionPosX;
    @Name(Fields.REGION_POS_Z)
    @Label("Region Z Position")
    public final int regionPosZ;
    @Name(Fields.LOCAL_POS_X)
    @Label("Local X Position")
    public final int localChunkPosX;
    @Name(Fields.LOCAL_POS_Z)
    @Label("Local Z Position")
    public final int localChunkPosZ;
    @Name("chunkPosX")
    @Label("Chunk X Position")
    public final int chunkPosX;
    @Name("chunkPosZ")
    @Label("Chunk Z Position")
    public final int chunkPosZ;
    @Name("level")
    @Label("Level Id")
    public final String levelId;
    @Name(Fields.DIMENSION)
    @Label(ServerPlayer.TAG_DIMENSION)
    public final String dimension;
    @Name(Fields.TYPE)
    @Label("Type")
    public final String type;
    @Name(Fields.COMPRESSION)
    @Label("Compression")
    public final String compression;
    @Name("bytes")
    @Label("Bytes")
    public final int bytes;

    /* JADX INFO: Access modifiers changed from: protected */
    public ChunkRegionIoEvent(final RegionStorageInfo info, final ChunkPos chunkPos, final RegionFileVersion version, final int bytes) {
        this.regionPosX = chunkPos.getRegionX();
        this.regionPosZ = chunkPos.getRegionZ();
        this.localChunkPosX = chunkPos.getRegionLocalX();
        this.localChunkPosZ = chunkPos.getRegionLocalZ();
        this.chunkPosX = chunkPos.x();
        this.chunkPosZ = chunkPos.z();
        this.levelId = info.level();
        this.dimension = info.dimension().identifier().toString();
        this.type = info.type();
        this.compression = "standard:" + version.getId();
        this.bytes = bytes;
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/ChunkRegionIoEvent$Fields.class */
    public static class Fields {
        public static final String REGION_POS_X = "regionPosX";
        public static final String REGION_POS_Z = "regionPosZ";
        public static final String LOCAL_POS_X = "localPosX";
        public static final String LOCAL_POS_Z = "localPosZ";
        public static final String CHUNK_POS_X = "chunkPosX";
        public static final String CHUNK_POS_Z = "chunkPosZ";
        public static final String LEVEL = "level";
        public static final String DIMENSION = "dimension";
        public static final String TYPE = "type";
        public static final String COMPRESSION = "compression";
        public static final String BYTES = "bytes";

        private Fields() {
        }
    }
}
