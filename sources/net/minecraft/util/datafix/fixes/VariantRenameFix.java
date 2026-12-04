package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import net.minecraft.world.entity.variant.VariantUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/VariantRenameFix.class */
public class VariantRenameFix extends NamedEntityFix {
    private final Map<String, String> renames;

    public VariantRenameFix(final Schema outputSchema, final String name, final DSL.TypeReference type, final String entityName, final Map<String, String> renames) {
        super(outputSchema, false, name, type, entityName);
        this.renames = renames;
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), remainder -> {
            return remainder.update(VariantUtils.TAG_VARIANT, variant -> {
                return (Dynamic) DataFixUtils.orElse(variant.asString().map(v -> {
                    return variant.createString(this.renames.getOrDefault(v, v));
                }).result(), variant);
            });
        });
    }
}
