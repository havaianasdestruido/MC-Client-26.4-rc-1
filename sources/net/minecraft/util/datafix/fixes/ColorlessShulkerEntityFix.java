package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ColorlessShulkerEntityFix.class */
public class ColorlessShulkerEntityFix extends NamedEntityFix {
    public ColorlessShulkerEntityFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "Colorless shulker entity fix", References.ENTITY, "minecraft:shulker");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), tag -> {
            if (tag.get(DefaultVertexFormat.COLOR_SEMANTIC_NAME).asInt(0) == 10) {
                return tag.set(DefaultVertexFormat.COLOR_SEMANTIC_NAME, tag.createByte((byte) 16));
            }
            return tag;
        });
    }
}
