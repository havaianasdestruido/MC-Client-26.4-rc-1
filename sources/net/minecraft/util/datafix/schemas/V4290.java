package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V4290.class */
public class V4290 extends NamespacedSchema {
    public V4290(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(true, References.TEXT_COMPONENT, () -> {
            return DSL.or(DSL.or(DSL.constType(DSL.string()), DSL.list(References.TEXT_COMPONENT.in(schema))), DSL.optionalFields("extra", DSL.list(References.TEXT_COMPONENT.in(schema)), "separator", References.TEXT_COMPONENT.in(schema), "hoverEvent", DSL.taggedChoice("action", DSL.string(), Map.of("show_text", DSL.optionalFields("contents", References.TEXT_COMPONENT.in(schema)), "show_item", DSL.optionalFields("contents", DSL.or(References.ITEM_STACK.in(schema), References.ITEM_NAME.in(schema))), "show_entity", DSL.optionalFields(ChunkRegionIoEvent.Fields.TYPE, References.ENTITY_NAME.in(schema), JigsawBlockEntity.NAME, References.TEXT_COMPONENT.in(schema))))));
        });
    }
}
