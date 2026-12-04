package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.SnbtOperations;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsAmbientOcclusionFix.class */
public class OptionsAmbientOcclusionFix extends DataFix {
    public OptionsAmbientOcclusionFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("OptionsAmbientOcclusionFix", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return (Dynamic) DataFixUtils.orElse(tag.get("ao").asString().map(value -> {
                    return tag.set("ao", tag.createString(updateValue(value)));
                }).result(), tag);
            });
        });
    }

    private static String updateValue(final String value) {
        boolean z = true;
        switch (value.hashCode()) {
            case 48:
                if (value.equals("0")) {
                    z = false;
                    break;
                }
                break;
            case 49:
                if (value.equals("1")) {
                    z = true;
                    break;
                }
                break;
            case 50:
                if (value.equals("2")) {
                    z = true;
                    break;
                }
                break;
        }
        switch (z) {
            case false:
                return SnbtOperations.BUILTIN_FALSE;
            case true:
            case true:
                return SnbtOperations.BUILTIN_TRUE;
            default:
                return value;
        }
    }
}
