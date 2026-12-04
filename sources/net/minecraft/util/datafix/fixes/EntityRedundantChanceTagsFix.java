package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Codec;
import com.mojang.serialization.OptionalDynamic;
import java.util.List;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityRedundantChanceTagsFix.class */
public class EntityRedundantChanceTagsFix extends DataFix {
    private static final Codec<List<Float>> FLOAT_LIST_CODEC = Codec.FLOAT.listOf();

    public EntityRedundantChanceTagsFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("EntityRedundantChanceTagsFix", getInputSchema().getType(References.ENTITY), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                if (isZeroList(tag.get("HandDropChances"), 2)) {
                    tag = tag.remove("HandDropChances");
                }
                if (isZeroList(tag.get("ArmorDropChances"), 4)) {
                    tag = tag.remove("ArmorDropChances");
                }
                return tag;
            });
        });
    }

    private static boolean isZeroList(final OptionalDynamic<?> element, final int size) {
        Codec<List<Float>> codec = FLOAT_LIST_CODEC;
        Objects.requireNonNull(codec);
        return ((Boolean) element.flatMap(this::parse).map(floats -> {
            return Boolean.valueOf(floats.size() == size && floats.stream().allMatch(f -> {
                return f.floatValue() == 0.0f;
            }));
        }).result().orElse(false)).booleanValue();
    }
}
