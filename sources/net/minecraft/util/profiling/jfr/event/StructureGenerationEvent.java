package net.minecraft.util.profiling.jfr.event;

import jdk.jfr.Category;
import jdk.jfr.Enabled;
import jdk.jfr.Event;
import jdk.jfr.EventType;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.StackTrace;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.profiling.jfr.JfrProfiler;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

@Category({JfrProfiler.ROOT_CATEGORY, JfrProfiler.WORLD_GEN_CATEGORY})
@Label("Structure Generation")
@StackTrace(false)
@Enabled(false)
@Name(StructureGenerationEvent.EVENT_NAME)
/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/StructureGenerationEvent.class */
public class StructureGenerationEvent extends Event {
    public static final String EVENT_NAME = "minecraft.StructureGeneration";
    public static final EventType TYPE = EventType.getEventType(StructureGenerationEvent.class);
    @Name("chunkPosX")
    @Label("Chunk X Position")
    public final int chunkPosX;
    @Name("chunkPosZ")
    @Label("Chunk Z Position")
    public final int chunkPosZ;
    @Name("structure")
    @Label("Structure")
    public final String structure;
    @Name("level")
    @Label("Level")
    public final String level;
    @Name(Fields.SUCCESS)
    @Label("Success")
    public boolean success;

    /* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/StructureGenerationEvent$Fields.class */
    public interface Fields {
        public static final String CHUNK_POS_X = "chunkPosX";
        public static final String CHUNK_POS_Z = "chunkPosZ";
        public static final String STRUCTURE = "structure";
        public static final String LEVEL = "level";
        public static final String SUCCESS = "success";
    }

    public StructureGenerationEvent(final ChunkPos sourceChunkPos, final Holder<Structure> structure, final ResourceKey<Level> level) {
        this.chunkPosX = sourceChunkPos.x();
        this.chunkPosZ = sourceChunkPos.z();
        this.structure = structure.getRegisteredName();
        this.level = level.identifier().toString();
    }
}
