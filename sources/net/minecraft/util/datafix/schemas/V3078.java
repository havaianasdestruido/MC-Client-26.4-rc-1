package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V3078.class */
public class V3078 extends NamespacedSchema {
    public V3078(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    protected static void registerMob(final Schema schema, final Map<String, Supplier<TypeTemplate>> map, final String name) {
        schema.registerSimple(map, name);
    }

    public Map<String, Supplier<TypeTemplate>> registerEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        registerMob(schema, map, "minecraft:frog");
        registerMob(schema, map, "minecraft:tadpole");
        return map;
    }

    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerBlockEntities(schema);
        schema.register(map, "minecraft:sculk_shrieker", () -> {
            return DSL.optionalFields(VibrationSystem.Data.NBT_TAG_KEY, DSL.optionalFields("event", DSL.optionalFields("game_event", References.GAME_EVENT_NAME.in(schema))));
        });
        return map;
    }
}
