package net.minecraft.util.datafix.fixes;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BlockEntityBannerColorFix.class */
public class BlockEntityBannerColorFix extends NamedEntityFix {
    public BlockEntityBannerColorFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "BlockEntityBannerColorFix", References.BLOCK_ENTITY, "minecraft:banner");
    }

    public Dynamic<?> fixTag(Dynamic<?> input) {
        return input.update("Base", base -> {
            return base.createInt(15 - base.asInt(0));
        }).update("Patterns", list -> {
            DataResult map = list.asStreamOpt().map(stream -> {
                return stream.map(pattern -> {
                    return pattern.update(DefaultVertexFormat.COLOR_SEMANTIC_NAME, color -> {
                        return color.createInt(15 - color.asInt(0));
                    });
                });
            });
            Objects.requireNonNull(list);
            return (Dynamic) DataFixUtils.orElse(map.map(this::createList).result(), list);
        });
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fixTag);
    }
}
