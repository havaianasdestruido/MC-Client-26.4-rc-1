package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Streams;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkBedBlockEntityInjecterFix.class */
public class ChunkBedBlockEntityInjecterFix extends DataFix {
    public ChunkBedBlockEntityInjecterFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public TypeRewriteRule makeRule() {
        Type<?> chunkType = getOutputSchema().getType(References.CHUNK);
        Type<?> levelType = chunkType.findFieldType("Level");
        List.ListType<?> findFieldType = levelType.findFieldType("TileEntities");
        if (!(findFieldType instanceof List.ListType)) {
            throw new IllegalStateException("Tile entity type is not a list type.");
        }
        List.ListType<?> tileEntityListType = findFieldType;
        return cap(levelType, tileEntityListType);
    }

    private <TE> TypeRewriteRule cap(final Type<?> levelType, final List.ListType<TE> tileEntityListType) {
        Type<TE> tileEntityType = tileEntityListType.getElement();
        OpticFinder<?> levelF = DSL.fieldFinder("Level", levelType);
        OpticFinder<java.util.List<TE>> tileEntitiesF = DSL.fieldFinder("TileEntities", tileEntityListType);
        return TypeRewriteRule.seq(fixTypeEverywhere("InjectBedBlockEntityType", getInputSchema().findChoiceType(References.BLOCK_ENTITY), getOutputSchema().findChoiceType(References.BLOCK_ENTITY), ops -> {
            return v -> {
                return v;
            };
        }), fixTypeEverywhereTyped("BedBlockEntityInjecter", getOutputSchema().getType(References.CHUNK), input -> {
            Typed<?> level = input.getTyped(levelF);
            Dynamic<?> levelTag = (Dynamic) level.get(DSL.remainderFinder());
            int chunkX = levelTag.get(SerializableChunkData.X_POS_TAG).asInt(0);
            int chunkZ = levelTag.get(SerializableChunkData.Z_POS_TAG).asInt(0);
            ArrayList arrayList = new ArrayList((Collection) level.getOrCreate(tileEntitiesF));
            java.util.List<? extends Dynamic<?>> sectionTags = levelTag.get("Sections").asList(Function.identity());
            for (Dynamic<?> sectionTag : sectionTags) {
                int pos = sectionTag.get("Y").asInt(0);
                Streams.mapWithIndex(sectionTag.get("Blocks").asIntStream(), block, index -> {
                    if (416 == ((block & 255) << 4)) {
                        int p = (int) index;
                        int xx = p & 15;
                        int yy = (p >> 8) & 15;
                        int zz = (p >> 4) & 15;
                        Map<Dynamic<?>, Dynamic<?>> bedTag = new HashMap<>();
                        bedTag.put(sectionTag.createString("id"), sectionTag.createString("minecraft:bed"));
                        bedTag.put(sectionTag.createString("x"), sectionTag.createInt(xx + (chunkX << 4)));
                        bedTag.put(sectionTag.createString("y"), sectionTag.createInt(yy + (pos << 4)));
                        bedTag.put(sectionTag.createString("z"), sectionTag.createInt(zz + (chunkZ << 4)));
                        bedTag.put(sectionTag.createString("color"), sectionTag.createShort((short) 14));
                        return bedTag;
                    }
                    return null;
                }).forEachOrdered(bedTag -> {
                    if (bedTag != null) {
                        arrayList.add(((Pair) tileEntityType.read(sectionTag.createMap(bedTag)).result().orElseThrow(() -> {
                            return new IllegalStateException("Could not parse newly created bed block entity.");
                        })).getFirst());
                    }
                });
            }
            if (!arrayList.isEmpty()) {
                return input.set(levelF, level.set(tileEntitiesF, arrayList));
            }
            return input;
        }));
    }
}
