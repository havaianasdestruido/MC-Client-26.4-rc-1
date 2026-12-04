package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V1458.class */
public class V1458 extends NamespacedSchema {
    public V1458(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(true, References.ENTITY, () -> {
            return DSL.and(References.ENTITY_EQUIPMENT.in(schema), DSL.optionalFields(Entity.TAG_CUSTOM_NAME, References.TEXT_COMPONENT.in(schema), DSL.taggedChoiceLazy("id", namespacedString(), entityTypes)));
        });
    }

    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerBlockEntities(schema);
        schema.register(map, "minecraft:beacon", () -> {
            return nameable(schema);
        });
        schema.register(map, "minecraft:banner", () -> {
            return nameable(schema);
        });
        schema.register(map, "minecraft:brewing_stand", () -> {
            return nameableInventory(schema);
        });
        schema.register(map, "minecraft:chest", () -> {
            return nameableInventory(schema);
        });
        schema.register(map, "minecraft:trapped_chest", () -> {
            return nameableInventory(schema);
        });
        schema.register(map, "minecraft:dispenser", () -> {
            return nameableInventory(schema);
        });
        schema.register(map, "minecraft:dropper", () -> {
            return nameableInventory(schema);
        });
        schema.register(map, "minecraft:enchanting_table", () -> {
            return nameable(schema);
        });
        schema.register(map, "minecraft:furnace", () -> {
            return nameableInventory(schema);
        });
        schema.register(map, "minecraft:hopper", () -> {
            return nameableInventory(schema);
        });
        schema.register(map, "minecraft:shulker_box", () -> {
            return nameableInventory(schema);
        });
        return map;
    }

    public static TypeTemplate nameableInventory(final Schema schema) {
        return DSL.optionalFields(ContainerHelper.TAG_ITEMS, DSL.list(References.ITEM_STACK.in(schema)), Entity.TAG_CUSTOM_NAME, References.TEXT_COMPONENT.in(schema));
    }

    public static TypeTemplate nameable(final Schema schema) {
        return DSL.optionalFields(Entity.TAG_CUSTOM_NAME, References.TEXT_COMPONENT.in(schema));
    }
}
