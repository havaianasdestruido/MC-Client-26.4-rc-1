package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V3439_1.class */
public class V3439_1 extends NamespacedSchema {
    public V3439_1(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerBlockEntities(schema);
        register(map, "minecraft:hanging_sign", () -> {
            return V3439.sign(schema);
        });
        return map;
    }
}
