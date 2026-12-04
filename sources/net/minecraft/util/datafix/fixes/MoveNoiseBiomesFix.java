package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicLike;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/MoveNoiseBiomesFix.class */
public class MoveNoiseBiomesFix extends DataFix {
    private static final Set<String> STATUSES_WITHOUT_BIOMES = Set.of("minecraft:empty", "minecraft:structure_starts", "minecraft:structure_references", "minecraft:noise_biomes");
    private static final List<String> ALL_STATUSES = List.of((Object[]) new String[]{"minecraft:empty", "minecraft:structure_starts", "minecraft:structure_references", "minecraft:noise_biomes", "minecraft:biomes", "minecraft:terrain", "minecraft:features", "minecraft:initialize_light", "minecraft:light", "minecraft:spawn", "minecraft:full"});

    public MoveNoiseBiomesFix(final Schema schema) {
        super(schema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> chunkType = getInputSchema().getType(References.CHUNK);
        OpticFinder<?> sectionsF = chunkType.findField(SerializableChunkData.SECTIONS_TAG);
        Type<?> sectionType = sectionsF.type().getElement();
        Type<?> biomesType = sectionType.findFieldType("biomes");
        Type<?> blockStatesType = sectionType.findFieldType("block_states");
        Type<?> chunkTypeOut = getOutputSchema().getType(References.CHUNK);
        List.ListType findFieldType = chunkTypeOut.findFieldType(SerializableChunkData.SECTIONS_TAG);
        Type<?> sectionTypeOut = findFieldType.getElement();
        return makeRule(chunkType, sectionsF, sectionType, biomesType, blockStatesType, chunkTypeOut, findFieldType, sectionTypeOut);
    }

    private <Biomes, BlockStates> TypeRewriteRule makeRule(final Type<?> chunkType, final OpticFinder<?> sectionsF, final Type<?> sectionType, final Type<Biomes> biomesType, final Type<BlockStates> blockStatesType, final Type<?> chunkTypeOut, final Type<?> sectionsTypeOut, final Type<?> sectionTypeOut) {
        Type<Pair<Either<Biomes, Unit>, Pair<Either<BlockStates, Unit>, Dynamic<?>>>> expectedSectionType = DSL.and(DSL.optional(DSL.field("biomes", biomesType)), DSL.optional(DSL.field("block_states", blockStatesType)), DSL.remainderType());
        if (!Objects.equals(sectionType, expectedSectionType)) {
            throw new IllegalStateException(String.valueOf(sectionType) + " did not match " + String.valueOf(expectedSectionType));
        }
        OpticFinder<Pair<Either<Biomes, Unit>, Pair<Either<BlockStates, Unit>, Dynamic<?>>>> sectionF = DSL.typeFinder(expectedSectionType);
        Type<Pair<Either<Biomes, Unit>, Pair<Either<Biomes, Unit>, Pair<Either<BlockStates, Unit>, Dynamic<?>>>>> expectedSectionTypeOut = DSL.and(DSL.optional(DSL.field("biomes", biomesType)), DSL.optional(DSL.field("noise_biomes", biomesType)), DSL.optional(DSL.field("block_states", blockStatesType)), DSL.remainderType());
        if (!Objects.equals(sectionTypeOut, expectedSectionTypeOut)) {
            throw new IllegalStateException(String.valueOf(sectionType) + " did not match " + String.valueOf(expectedSectionType));
        }
        return fixTypeEverywhereTyped("MoveNoiseBiomeFix", chunkType, chunkTypeOut, chunk -> {
            return updateChunkStatusAndRetrogen(moveBiomes(chunk, sectionsF, sectionF, sectionsTypeOut, expectedSectionTypeOut));
        });
    }

    private static <Biomes, BlockStates> Typed<?> moveBiomes(final Typed<?> chunk, final OpticFinder<?> sectionsF, final OpticFinder<Pair<Either<Biomes, Unit>, Pair<Either<BlockStates, Unit>, Dynamic<?>>>> sectionF, final Type<?> sectionsTypeOut, final Type<Pair<Either<Biomes, Unit>, Pair<Either<Biomes, Unit>, Pair<Either<BlockStates, Unit>, Dynamic<?>>>>> sectionTypeOut) {
        return chunk.updateTyped(sectionsF, sectionsTypeOut, sections -> {
            return sections.update(sectionF, sectionTypeOut, section -> {
                return new Pair(Either.right(Unit.INSTANCE), new Pair((Either) section.getFirst(), ((Pair) section.getSecond()).mapSecond(sectionRemainder -> {
                    return sectionRemainder.remove("biomes");
                })));
            });
        });
    }

    private Typed<?> updateChunkStatusAndRetrogen(final Typed<?> chunk) {
        return chunk.update(DSL.remainderFinder(), tag -> {
            Dynamic tag = tag.renameAndFixField("Status", "status", MoveNoiseBiomesFix::renameBiomesToNoiseBiomes).renameField("below_zero_retrogen", "retrogen");
            String status = NamespacedSchema.ensureNamespaced(tag.get("status").asString("minecraft:empty"));
            Optional<? extends Dynamic<?>> previousRetroGen = tag.get("retrogen").result();
            boolean needsBiomesFixing = !STATUSES_WITHOUT_BIOMES.contains(status);
            if (previousRetroGen.isPresent()) {
                Dynamic<?> retroGen = previousRetroGen.get();
                String targetStatus = NamespacedSchema.ensureNamespaced(retroGen.get("target_status").asString("minecraft:empty"));
                java.util.List<String> statusesToRerun = collectStatusesToRerun(status, targetStatus, needsBiomesFixing);
                if (needsBiomesFixing) {
                    tag = tag.set("status", tag.createString("minecraft:noise_biomes"));
                }
                Stream<String> stream = statusesToRerun.stream();
                Dynamic dynamic = tag;
                Objects.requireNonNull(dynamic);
                tag = tag.set("retrogen", retroGen.set("statuses_to_rerun", tag.createList(stream.map(this::createString))).set("has_below_zero_retrogen", tag.createBoolean(true)));
            } else if (needsBiomesFixing) {
                tag = tag.set("status", tag.createString("minecraft:noise_biomes")).set("retrogen", tag.createMap(Map.of(tag.createString("statuses_to_rerun"), tag.createList(Stream.of(tag.createString("minecraft:biomes"))), tag.createString("target_status"), tag.createString(status))));
            }
            return tag;
        });
    }

    private static Dynamic<?> renameBiomesToNoiseBiomes(final Dynamic<?> status) {
        if (NamespacedSchema.namespacedIdMatches((DynamicLike<?>) status, "minecraft:biomes")) {
            return status.createString("minecraft:noise_biomes");
        }
        return status;
    }

    private static java.util.List<String> collectStatusesToRerun(final String status, final String targetStatus, final boolean alwaysIncludeBiomes) {
        java.util.List<String> statusesToRerun = new ArrayList<>();
        boolean collect = false;
        for (String rerunStatus : ALL_STATUSES) {
            if (collect || (alwaysIncludeBiomes && rerunStatus.equals("minecraft:biomes"))) {
                statusesToRerun.add(rerunStatus);
            }
            if (rerunStatus.equals(targetStatus)) {
                break;
            } else if (rerunStatus.equals(status)) {
                collect = true;
            }
        }
        return statusesToRerun;
    }
}
