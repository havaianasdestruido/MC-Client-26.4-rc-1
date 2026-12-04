package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V3325.class */
public class V3325 extends NamespacedSchema {
    public V3325(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public Map<String, Supplier<TypeTemplate>> registerEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        schema.register(map, "minecraft:item_display", name -> {
            return DSL.optionalFields(DecoratedPotBlockEntity.TAG_ITEM, References.ITEM_STACK.in(schema));
        });
        schema.register(map, "minecraft:block_display", name2 -> {
            return DSL.optionalFields(Display.BlockDisplay.TAG_BLOCK_STATE, References.BLOCK_STATE.in(schema));
        });
        schema.register(map, "minecraft:text_display", () -> {
            return DSL.optionalFields(Display.TextDisplay.TAG_TEXT, References.TEXT_COMPONENT.in(schema));
        });
        return map;
    }
}
