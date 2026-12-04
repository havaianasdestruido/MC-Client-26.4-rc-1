package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V4648.class */
public class V4648 extends NamespacedSchema {
    public V4648(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public Map<String, Supplier<TypeTemplate>> registerEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        schema.registerSimple(map, "minecraft:nautilus");
        schema.registerSimple(map, "minecraft:zombie_nautilus");
        return map;
    }
}
