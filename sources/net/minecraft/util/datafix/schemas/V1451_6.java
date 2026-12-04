package net.minecraft.util.datafix.schemas;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.Hook;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V1451_6.class */
public class V1451_6 extends NamespacedSchema {
    public static final String SPECIAL_OBJECTIVE_MARKER = "_special";
    protected static final Hook.HookFunction UNPACK_OBJECTIVE_ID = new Hook.HookFunction() { // from class: net.minecraft.util.datafix.schemas.V1451_6.1
        public <T> T apply(final DynamicOps<T> ops, final T value) {
            Dynamic<T> input = new Dynamic<>(ops, value);
            return (T) ((Dynamic) DataFixUtils.orElse(input.get("CriteriaName").asString().result().map(name -> {
                String statType;
                String statId;
                int colonPos = name.indexOf(58);
                if (colonPos < 0) {
                    statType = V1451_6.SPECIAL_OBJECTIVE_MARKER;
                    statId = name;
                } else {
                    statType = NamespacedSchema.namespacedStringBySeparator(name.substring(0, colonPos), '.');
                    statId = NamespacedSchema.namespacedStringBySeparator(name.substring(colonPos + 1), '.');
                }
                return input.set("CriteriaType", input.createMap(ImmutableMap.of(input.createString(ChunkRegionIoEvent.Fields.TYPE), input.createString(statType), input.createString("id"), input.createString(statId))));
            }), input)).getValue();
        }
    };
    protected static final Hook.HookFunction REPACK_OBJECTIVE_ID = new Hook.HookFunction() { // from class: net.minecraft.util.datafix.schemas.V1451_6.2
        public <T> T apply(final DynamicOps<T> ops, final T value) {
            Dynamic<T> input = new Dynamic<>(ops, value);
            Optional<Dynamic<T>> repackedId = input.get("CriteriaType").get().result().flatMap(type -> {
                Optional<String> statType = type.get(ChunkRegionIoEvent.Fields.TYPE).asString().result();
                Optional<String> statId = type.get("id").asString().result();
                if (statType.isPresent() && statId.isPresent()) {
                    String unpackedType = statType.get();
                    if (unpackedType.equals(V1451_6.SPECIAL_OBJECTIVE_MARKER)) {
                        return Optional.of(input.createString(statId.get()));
                    }
                    return Optional.of(type.createString(NamespacedSchema.packNamespacedWithDot(unpackedType) + ":" + NamespacedSchema.packNamespacedWithDot(statId.get())));
                }
                return Optional.empty();
            });
            return (T) ((Dynamic) DataFixUtils.orElse(repackedId.map(id -> {
                return input.set("CriteriaName", id).remove("CriteriaType");
            }), input)).getValue();
        }
    };

    public V1451_6(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        Supplier<TypeTemplate> ITEM_STATS = () -> {
            return DSL.compoundList(References.ITEM_NAME.in(schema), DSL.constType(DSL.intType()));
        };
        schema.registerType(false, References.STATS, () -> {
            return DSL.optionalFields("stats", DSL.optionalFields(new Pair[]{Pair.of("minecraft:mined", DSL.compoundList(References.BLOCK_NAME.in(schema), DSL.constType(DSL.intType()))), Pair.of("minecraft:crafted", (TypeTemplate) ITEM_STATS.get()), Pair.of("minecraft:used", (TypeTemplate) ITEM_STATS.get()), Pair.of("minecraft:broken", (TypeTemplate) ITEM_STATS.get()), Pair.of("minecraft:picked_up", (TypeTemplate) ITEM_STATS.get()), Pair.of("minecraft:dropped", (TypeTemplate) ITEM_STATS.get()), Pair.of("minecraft:killed", DSL.compoundList(References.ENTITY_NAME.in(schema), DSL.constType(DSL.intType()))), Pair.of("minecraft:killed_by", DSL.compoundList(References.ENTITY_NAME.in(schema), DSL.constType(DSL.intType()))), Pair.of("minecraft:custom", DSL.compoundList(DSL.constType(namespacedString()), DSL.constType(DSL.intType())))}));
        });
        Map<String, Supplier<TypeTemplate>> criterionTypes = createCriterionTypes(schema);
        schema.registerType(false, References.OBJECTIVE, () -> {
            return DSL.hook(DSL.optionalFields("CriteriaType", DSL.taggedChoiceLazy(ChunkRegionIoEvent.Fields.TYPE, DSL.string(), criterionTypes), "DisplayName", References.TEXT_COMPONENT.in(schema)), UNPACK_OBJECTIVE_ID, REPACK_OBJECTIVE_ID);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Map<String, Supplier<TypeTemplate>> createCriterionTypes(final Schema schema) {
        Supplier<TypeTemplate> itemCriterion = () -> {
            return DSL.optionalFields("id", References.ITEM_NAME.in(schema));
        };
        Supplier<TypeTemplate> blockCriterion = () -> {
            return DSL.optionalFields("id", References.BLOCK_NAME.in(schema));
        };
        Supplier<TypeTemplate> entityCriterion = () -> {
            return DSL.optionalFields("id", References.ENTITY_NAME.in(schema));
        };
        Map<String, Supplier<TypeTemplate>> criterionTypes = new HashMap<>();
        criterionTypes.put("minecraft:mined", blockCriterion);
        criterionTypes.put("minecraft:crafted", itemCriterion);
        criterionTypes.put("minecraft:used", itemCriterion);
        criterionTypes.put("minecraft:broken", itemCriterion);
        criterionTypes.put("minecraft:picked_up", itemCriterion);
        criterionTypes.put("minecraft:dropped", itemCriterion);
        criterionTypes.put("minecraft:killed", entityCriterion);
        criterionTypes.put("minecraft:killed_by", entityCriterion);
        criterionTypes.put("minecraft:custom", () -> {
            return DSL.optionalFields("id", DSL.constType(namespacedString()));
        });
        criterionTypes.put(SPECIAL_OBJECTIVE_MARKER, () -> {
            return DSL.optionalFields("id", DSL.constType(DSL.string()));
        });
        return criterionTypes;
    }
}
