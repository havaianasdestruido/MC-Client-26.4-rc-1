package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.CompoundList;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicLike;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/NewVillageFix.class */
public class NewVillageFix extends DataFix {
    public NewVillageFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    protected TypeRewriteRule makeRule() {
        CompoundList.CompoundListType<String, ?> startsType = DSL.compoundList(DSL.string(), getInputSchema().getType(References.STRUCTURE_FEATURE));
        startsType.finder();
        return cap(startsType);
    }

    private <SF> TypeRewriteRule cap(final CompoundList.CompoundListType<String, SF> startsType) {
        Type<?> chunkType = getInputSchema().getType(References.CHUNK);
        Type<?> structureType = getInputSchema().getType(References.STRUCTURE_FEATURE);
        OpticFinder<?> levelFinder = chunkType.findField("Level");
        OpticFinder<?> structuresFinder = levelFinder.type().findField("Structures");
        OpticFinder<?> startsFinder = structuresFinder.type().findField("Starts");
        OpticFinder<List<Pair<String, SF>>> listFinder = startsType.finder();
        return TypeRewriteRule.seq(fixTypeEverywhereTyped("NewVillageFix", chunkType, input -> {
            return input.updateTyped(levelFinder, level -> {
                return level.updateTyped(structuresFinder, structures -> {
                    return structures.updateTyped(startsFinder, starts -> {
                        return starts.update(listFinder, list -> {
                            return (List) list.stream().filter(pair -> {
                                return !Objects.equals(pair.getFirst(), "Village");
                            }).map(pair2 -> {
                                return pair2.mapFirst(name -> {
                                    return name.equals("New_Village") ? "Village" : name;
                                });
                            }).collect(Collectors.toList());
                        });
                    }).update(DSL.remainderFinder(), tag -> {
                        return tag.update("References", references -> {
                            Optional<? extends Dynamic<?>> village = references.get("New_Village").result();
                            return ((Dynamic) DataFixUtils.orElse(village.map(v -> {
                                return references.remove("New_Village").set("Village", v);
                            }), references)).remove("Village");
                        });
                    });
                });
            });
        }), fixTypeEverywhereTyped("NewVillageStartFix", structureType, input2 -> {
            return input2.update(DSL.remainderFinder(), tag -> {
                return tag.update("id", id -> {
                    return NamespacedSchema.namespacedIdMatches((DynamicLike<?>) id, "minecraft:new_village") ? id.createString("minecraft:village") : id;
                });
            });
        }));
    }
}
