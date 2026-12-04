package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ForcedChunkToTicketFix.class */
public class ForcedChunkToTicketFix extends DataFix {
    public ForcedChunkToTicketFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("ForcedChunkToTicketFix", getInputSchema().getType(References.SAVED_DATA_TICKETS), input -> {
            return input.update(DSL.remainderFinder(), remainder -> {
                return remainder.update("data", data -> {
                    return data.renameAndFixField("Forced", "tickets", forcedChunks -> {
                        return forcedChunks.createList(forcedChunks.asLongStream().mapToObj(l -> {
                            return remainder.emptyMap().set(ChunkRegionIoEvent.Fields.TYPE, remainder.createString("minecraft:forced")).set("level", remainder.createInt(31)).set("ticks_left", remainder.createLong(0L)).set("chunk_pos", remainder.createLong(l));
                        }));
                    });
                });
            });
        });
    }
}
