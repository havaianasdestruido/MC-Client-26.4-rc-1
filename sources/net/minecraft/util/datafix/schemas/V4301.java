package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V4301.class */
public class V4301 extends NamespacedSchema {
    public V4301(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(true, References.ENTITY_EQUIPMENT, () -> {
            return DSL.optional(DSL.field(LivingEntity.TAG_EQUIPMENT, DSL.optionalFields(new Pair[]{Pair.of("mainhand", References.ITEM_STACK.in(schema)), Pair.of("offhand", References.ITEM_STACK.in(schema)), Pair.of(PartNames.FEET, References.ITEM_STACK.in(schema)), Pair.of("legs", References.ITEM_STACK.in(schema)), Pair.of("chest", References.ITEM_STACK.in(schema)), Pair.of(PartNames.HEAD, References.ITEM_STACK.in(schema)), Pair.of(PartNames.BODY, References.ITEM_STACK.in(schema)), Pair.of("saddle", References.ITEM_STACK.in(schema))})));
        });
    }
}
