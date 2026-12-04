package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.stream.IntStream;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkTicketUnpackPosFix.class */
public class ChunkTicketUnpackPosFix extends DataFix {
    private static final long CHUNK_COORD_BITS = 32;
    private static final long CHUNK_COORD_MASK = 4294967295L;

    public ChunkTicketUnpackPosFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("ChunkTicketUnpackPosFix", getInputSchema().getType(References.SAVED_DATA_TICKETS), input -> {
            return input.update(DSL.remainderFinder(), remainder -> {
                return remainder.update("data", data -> {
                    return data.update("tickets", tickets -> {
                        return tickets.createList(tickets.asStream().map(ticket -> {
                            return ticket.update("chunk_pos", chunkPos -> {
                                long key = chunkPos.asLong(0L);
                                int x = (int) (key & CHUNK_COORD_MASK);
                                int z = (int) ((key >>> CHUNK_COORD_BITS) & CHUNK_COORD_MASK);
                                return chunkPos.createIntList(IntStream.of(x, z));
                            });
                        }));
                    });
                });
            });
        });
    }
}
