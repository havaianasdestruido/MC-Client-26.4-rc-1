package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V4420.class */
public class V4420 extends NamespacedSchema {
    public V4420(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public Map<String, Supplier<TypeTemplate>> registerEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        schema.register(map, "minecraft:area_effect_cloud", name -> {
            return DSL.optionalFields("custom_particle", References.PARTICLE.in(schema));
        });
        return map;
    }
}
