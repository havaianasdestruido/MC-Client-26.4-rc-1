package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.stream.IntStream;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/WorldSpawnDataFix.class */
public class WorldSpawnDataFix extends DataFix {
    public WorldSpawnDataFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("WorldSpawnDataFix", getInputSchema().getType(References.LEVEL), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                int spawnX = tag.get("SpawnX").asInt(0);
                int spawnY = tag.get("SpawnY").asInt(0);
                int spawnZ = tag.get("SpawnZ").asInt(0);
                float angle = tag.get("SpawnAngle").asFloat(0.0f);
                Dynamic<?> spawnData = tag.emptyMap().set(ChunkRegionIoEvent.Fields.DIMENSION, tag.createString("minecraft:overworld")).set("pos", tag.createIntList(IntStream.of(spawnX, spawnY, spawnZ))).set("yaw", tag.createFloat(angle)).set("pitch", tag.createFloat(0.0f));
                return tag.remove("SpawnX").remove("SpawnY").remove("SpawnZ").remove("SpawnAngle").set("spawn", spawnData);
            });
        });
    }
}
