package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkDeleteIgnoredLightDataFix.class */
public class ChunkDeleteIgnoredLightDataFix extends DataFix {
    public ChunkDeleteIgnoredLightDataFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> chunkType = getInputSchema().getType(References.CHUNK);
        OpticFinder<?> sectionsFinder = chunkType.findField(SerializableChunkData.SECTIONS_TAG);
        return fixTypeEverywhereTyped("ChunkDeleteIgnoredLightDataFix", chunkType, chunk -> {
            boolean isLightOn = ((Dynamic) chunk.get(DSL.remainderFinder())).get(SerializableChunkData.IS_LIGHT_ON_TAG).asBoolean(false);
            if (!isLightOn) {
                return chunk.updateTyped(sectionsFinder, section -> {
                    return section.update(DSL.remainderFinder(), tag -> {
                        return tag.remove(SerializableChunkData.BLOCK_LIGHT_TAG).remove(SerializableChunkData.SKY_LIGHT_TAG);
                    });
                });
            }
            return chunk;
        });
    }
}
