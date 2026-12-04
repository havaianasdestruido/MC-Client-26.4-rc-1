package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.ContainerHelper;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V703.class */
public class V703 extends Schema {
    public V703(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public Map<String, Supplier<TypeTemplate>> registerEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        map.remove("EntityHorse");
        schema.register(map, "Horse", () -> {
            return DSL.optionalFields("ArmorItem", References.ITEM_STACK.in(schema), "SaddleItem", References.ITEM_STACK.in(schema));
        });
        schema.register(map, "Donkey", () -> {
            return DSL.optionalFields(ContainerHelper.TAG_ITEMS, DSL.list(References.ITEM_STACK.in(schema)), "SaddleItem", References.ITEM_STACK.in(schema));
        });
        schema.register(map, "Mule", () -> {
            return DSL.optionalFields(ContainerHelper.TAG_ITEMS, DSL.list(References.ITEM_STACK.in(schema)), "SaddleItem", References.ITEM_STACK.in(schema));
        });
        schema.register(map, "ZombieHorse", () -> {
            return DSL.optionalFields("SaddleItem", References.ITEM_STACK.in(schema));
        });
        schema.register(map, "SkeletonHorse", () -> {
            return DSL.optionalFields("SaddleItem", References.ITEM_STACK.in(schema));
        });
        return map;
    }
}
