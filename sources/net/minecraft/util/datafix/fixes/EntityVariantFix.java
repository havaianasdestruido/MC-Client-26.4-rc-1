package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.world.entity.variant.VariantUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityVariantFix.class */
public class EntityVariantFix extends NamedEntityFix {
    private final String fieldName;
    private final IntFunction<String> idConversions;

    public EntityVariantFix(final Schema outputSchema, final String name, final DSL.TypeReference type, final String entityName, final String fieldName, final IntFunction<String> idConversions) {
        super(outputSchema, false, name, type, entityName);
        this.fieldName = fieldName;
        this.idConversions = idConversions;
    }

    private static <T> Dynamic<T> updateAndRename(final Dynamic<T> input, final String oldKey, final String newKey, final Function<Dynamic<T>, Dynamic<T>> function) {
        return input.map(v -> {
            DynamicOps ops = input.getOps();
            Function function2 = value -> {
                return ((Dynamic) function.apply(new Dynamic(ops, value))).getValue();
            };
            return ops.get(v, oldKey).map(fieldValue -> {
                return ops.set(v, newKey, function2.apply(fieldValue));
            }).result().orElse(v);
        });
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), remainder -> {
            return updateAndRename(remainder, this.fieldName, VariantUtils.TAG_VARIANT, catType -> {
                return (Dynamic) DataFixUtils.orElse(catType.asNumber().map(e -> {
                    return catType.createString(this.idConversions.apply(e.intValue()));
                }).result(), catType);
            });
        });
    }
}
