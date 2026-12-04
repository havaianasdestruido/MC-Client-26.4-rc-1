package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V3685.class */
public class V3685 extends NamespacedSchema {
    public V3685(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static TypeTemplate abstractArrow(final Schema schema) {
        return DSL.optionalFields("inBlockState", References.BLOCK_STATE.in(schema), DecoratedPotBlockEntity.TAG_ITEM, References.ITEM_STACK.in(schema));
    }

    public Map<String, Supplier<TypeTemplate>> registerEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        schema.register(map, "minecraft:trident", () -> {
            return abstractArrow(schema);
        });
        schema.register(map, "minecraft:spectral_arrow", () -> {
            return abstractArrow(schema);
        });
        schema.register(map, "minecraft:arrow", () -> {
            return abstractArrow(schema);
        });
        return map;
    }
}
