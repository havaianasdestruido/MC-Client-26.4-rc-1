package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/PlayerRespawnDataFix.class */
public class PlayerRespawnDataFix extends DataFix {
    public PlayerRespawnDataFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("PlayerRespawnDataFix", getInputSchema().getType(References.PLAYER), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.update("respawn", respawnTag -> {
                    return respawnTag.set(ChunkRegionIoEvent.Fields.DIMENSION, respawnTag.createString(respawnTag.get(ChunkRegionIoEvent.Fields.DIMENSION).asString("minecraft:overworld"))).set("yaw", respawnTag.createFloat(respawnTag.get("angle").asFloat(0.0f))).set("pitch", respawnTag.createFloat(0.0f)).remove("angle");
                });
            });
        });
    }
}
