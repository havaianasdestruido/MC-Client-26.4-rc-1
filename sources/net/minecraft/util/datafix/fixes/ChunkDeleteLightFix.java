package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkDeleteLightFix.class */
public class ChunkDeleteLightFix extends DataFix {
    public ChunkDeleteLightFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> chunkType = getInputSchema().getType(References.CHUNK);
        OpticFinder<?> sectionsFinder = chunkType.findField(SerializableChunkData.SECTIONS_TAG);
        return fixTypeEverywhereTyped("ChunkDeleteLightFix for " + getOutputSchema().getVersionKey(), chunkType, chunk -> {
            return chunk.update(DSL.remainderFinder(), tag -> {
                return tag.remove(SerializableChunkData.IS_LIGHT_ON_TAG);
            }).updateTyped(sectionsFinder, section -> {
                return section.update(DSL.remainderFinder(), tag2 -> {
                    return tag2.remove(SerializableChunkData.BLOCK_LIGHT_TAG).remove(SerializableChunkData.SKY_LIGHT_TAG);
                });
            });
        });
    }
}
