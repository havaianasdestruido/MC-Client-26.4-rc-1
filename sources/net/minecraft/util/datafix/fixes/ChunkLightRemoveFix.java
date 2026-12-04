package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkLightRemoveFix.class */
public class ChunkLightRemoveFix extends DataFix {
    public ChunkLightRemoveFix(final Schema schema, final boolean changesType) {
        super(schema, changesType);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> chunkType = getInputSchema().getType(References.CHUNK);
        Type<?> levelType = chunkType.findFieldType("Level");
        OpticFinder<?> levelF = DSL.fieldFinder("Level", levelType);
        return fixTypeEverywhereTyped("ChunkLightRemoveFix", chunkType, getOutputSchema().getType(References.CHUNK), input -> {
            return input.updateTyped(levelF, level -> {
                return level.update(DSL.remainderFinder(), tag -> {
                    return tag.remove(SerializableChunkData.IS_LIGHT_ON_TAG);
                });
            });
        });
    }
}
