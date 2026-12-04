package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V3818_3.class */
public class V3818_3 extends NamespacedSchema {
    public V3818_3(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public static SequencedMap<String, Supplier<TypeTemplate>> components(final Schema schema) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        linkedHashMap.put("minecraft:bees", () -> {
            return DSL.list(DSL.optionalFields("entity_data", References.ENTITY_TREE.in(schema)));
        });
        linkedHashMap.put("minecraft:block_entity_data", () -> {
            return References.BLOCK_ENTITY.in(schema);
        });
        linkedHashMap.put("minecraft:bundle_contents", () -> {
            return DSL.list(References.ITEM_STACK.in(schema));
        });
        linkedHashMap.put("minecraft:can_break", () -> {
            return DSL.optionalFields("predicates", DSL.list(DSL.optionalFields(StructureTemplate.BLOCKS_TAG, DSL.or(References.BLOCK_NAME.in(schema), DSL.list(References.BLOCK_NAME.in(schema))))));
        });
        linkedHashMap.put("minecraft:can_place_on", () -> {
            return DSL.optionalFields("predicates", DSL.list(DSL.optionalFields(StructureTemplate.BLOCKS_TAG, DSL.or(References.BLOCK_NAME.in(schema), DSL.list(References.BLOCK_NAME.in(schema))))));
        });
        linkedHashMap.put("minecraft:charged_projectiles", () -> {
            return DSL.list(References.ITEM_STACK.in(schema));
        });
        linkedHashMap.put("minecraft:container", () -> {
            return DSL.list(DSL.optionalFields(DecoratedPotBlockEntity.TAG_ITEM, References.ITEM_STACK.in(schema)));
        });
        linkedHashMap.put("minecraft:entity_data", () -> {
            return References.ENTITY_TREE.in(schema);
        });
        linkedHashMap.put("minecraft:pot_decorations", () -> {
            return DSL.list(References.ITEM_NAME.in(schema));
        });
        linkedHashMap.put("minecraft:food", () -> {
            return DSL.optionalFields("using_converts_to", References.ITEM_STACK.in(schema));
        });
        linkedHashMap.put("minecraft:custom_name", () -> {
            return References.TEXT_COMPONENT.in(schema);
        });
        linkedHashMap.put("minecraft:item_name", () -> {
            return References.TEXT_COMPONENT.in(schema);
        });
        linkedHashMap.put("minecraft:lore", () -> {
            return DSL.list(References.TEXT_COMPONENT.in(schema));
        });
        linkedHashMap.put("minecraft:written_book_content", () -> {
            return DSL.optionalFields("pages", DSL.list(DSL.or(DSL.optionalFields("raw", References.TEXT_COMPONENT.in(schema), "filtered", References.TEXT_COMPONENT.in(schema)), References.TEXT_COMPONENT.in(schema))));
        });
        return linkedHashMap;
    }

    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(true, References.DATA_COMPONENTS, () -> {
            return DSL.optionalFieldsLazy(components(schema));
        });
    }
}
