package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.Display;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V3683.class */
public class V3683 extends NamespacedSchema {
    public V3683(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public Map<String, Supplier<TypeTemplate>> registerEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        schema.register(map, "minecraft:tnt", () -> {
            return DSL.optionalFields(Display.BlockDisplay.TAG_BLOCK_STATE, References.BLOCK_STATE.in(schema));
        });
        return map;
    }
}
