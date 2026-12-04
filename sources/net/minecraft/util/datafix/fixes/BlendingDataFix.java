package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BlendingDataFix.class */
public class BlendingDataFix extends DataFix {
    private final String name;
    private static final Set<String> STATUSES_TO_SKIP_BLENDING = Set.of("minecraft:empty", "minecraft:structure_starts", "minecraft:structure_references", "minecraft:noise_biomes", "minecraft:biomes");
    private static final long SECTION_BITS = 4;

    public BlendingDataFix(final Schema outputSchema) {
        super(outputSchema, false);
        this.name = "Blending Data Fix v" + outputSchema.getVersionKey();
    }

    protected TypeRewriteRule makeRule() {
        Type<?> chunkType = getOutputSchema().getType(References.CHUNK);
        return fixTypeEverywhereTyped(this.name, chunkType, chunk -> {
            return chunk.update(DSL.remainderFinder(), chunkTag -> {
                return updateChunkTag(chunkTag, chunkTag.get(ChunkHeightAndBiomeFix.DATAFIXER_CONTEXT_TAG));
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Dynamic<?> updateChunkTag(Dynamic<?> chunkTag, final OptionalDynamic<?> contextTag) {
        Dynamic<?> chunkTag2 = chunkTag.remove("blending_data");
        boolean isOverworld = "minecraft:overworld".equals(contextTag.get(ChunkRegionIoEvent.Fields.DIMENSION).asString().result().orElse(LocalTime.ROOT_LOCALE));
        Optional<? extends Dynamic<?>> statusOpt = chunkTag2.get("status").result();
        if (isOverworld && statusOpt.isPresent()) {
            String status = NamespacedSchema.ensureNamespaced(((Dynamic) statusOpt.get()).asString("empty"));
            Optional<? extends Dynamic<?>> retroGenOpt = chunkTag2.get("retrogen").result();
            if (!STATUSES_TO_SKIP_BLENDING.contains(status)) {
                chunkTag2 = updateBlendingData(chunkTag2, 384, -64);
            } else if (retroGenOpt.isPresent()) {
                Dynamic<?> retroGen = retroGenOpt.get();
                String targetStatus = NamespacedSchema.ensureNamespaced(retroGen.get("target_status").asString("empty"));
                if (!STATUSES_TO_SKIP_BLENDING.contains(targetStatus)) {
                    boolean hasBelowZeroRetrogen = retroGen.get("has_below_zero_retrogen").asBoolean(false);
                    chunkTag2 = hasBelowZeroRetrogen ? updateBlendingData(chunkTag2, 256, 0) : updateBlendingData(chunkTag2, 384, -64);
                }
            }
        }
        return chunkTag2;
    }

    private static Dynamic<?> updateBlendingData(final Dynamic<?> chunkTag, final int height, final int minY) {
        return chunkTag.set("blending_data", chunkTag.createMap(Map.of(chunkTag.createString("min_section"), chunkTag.createInt(blockToSectionCoord(minY)), chunkTag.createString("max_section"), chunkTag.createInt(blockToSectionCoord(minY + height)))));
    }

    public static int blockToSectionCoord(final int blockCoord) {
        return blockCoord >> 4;
    }
}
