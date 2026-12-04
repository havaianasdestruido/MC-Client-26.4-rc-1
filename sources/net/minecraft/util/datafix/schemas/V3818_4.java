package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V3818_4.class */
public class V3818_4 extends NamespacedSchema {
    public V3818_4(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(true, References.PARTICLE, () -> {
            return DSL.optionalFields(DecoratedPotBlockEntity.TAG_ITEM, References.ITEM_STACK.in(schema), Display.BlockDisplay.TAG_BLOCK_STATE, References.BLOCK_STATE.in(schema));
        });
    }
}
