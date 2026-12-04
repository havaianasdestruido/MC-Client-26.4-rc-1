package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityShulkerColorFix.class */
public class EntityShulkerColorFix extends NamedEntityFix {
    public EntityShulkerColorFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "EntityShulkerColorFix", References.ENTITY, "minecraft:shulker");
    }

    public Dynamic<?> fixTag(final Dynamic<?> input) {
        if (input.get(DefaultVertexFormat.COLOR_SEMANTIC_NAME).map((v0) -> {
            return v0.asNumber();
        }).result().isEmpty()) {
            return input.set(DefaultVertexFormat.COLOR_SEMANTIC_NAME, input.createByte((byte) 10));
        }
        return input;
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fixTag);
    }
}
