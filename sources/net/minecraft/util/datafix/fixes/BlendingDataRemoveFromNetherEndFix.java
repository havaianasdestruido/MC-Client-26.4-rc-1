package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BlendingDataRemoveFromNetherEndFix.class */
public class BlendingDataRemoveFromNetherEndFix extends DataFix {
    public BlendingDataRemoveFromNetherEndFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> chunkType = getOutputSchema().getType(References.CHUNK);
        return fixTypeEverywhereTyped("BlendingDataRemoveFromNetherEndFix", chunkType, chunk -> {
            return chunk.update(DSL.remainderFinder(), chunkTag -> {
                return updateChunkTag(chunkTag, chunkTag.get(ChunkHeightAndBiomeFix.DATAFIXER_CONTEXT_TAG));
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Dynamic<?> updateChunkTag(final Dynamic<?> chunkTag, final OptionalDynamic<?> contextTag) {
        boolean isOverworld = "minecraft:overworld".equals(contextTag.get(ChunkRegionIoEvent.Fields.DIMENSION).asString().result().orElse(LocalTime.ROOT_LOCALE));
        return isOverworld ? chunkTag : chunkTag.remove("blending_data");
    }
}
