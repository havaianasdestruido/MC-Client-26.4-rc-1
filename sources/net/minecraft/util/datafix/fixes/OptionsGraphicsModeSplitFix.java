package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsGraphicsModeSplitFix.class */
public class OptionsGraphicsModeSplitFix extends DataFix {
    private final String newFieldName;
    private final String valueIfFast;
    private final String valueIfFancy;
    private final String valueIfFabulous;

    public OptionsGraphicsModeSplitFix(final Schema outputSchema, final String newFieldName, final String valueIfFast, final String valueIfFancy, final String valueIfFabulous) {
        super(outputSchema, true);
        this.newFieldName = newFieldName;
        this.valueIfFast = valueIfFast;
        this.valueIfFancy = valueIfFancy;
        this.valueIfFabulous = valueIfFabulous;
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("graphicsMode split to " + this.newFieldName, getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return (Dynamic) DataFixUtils.orElseGet(tag.get("graphicsMode").asString().map(mode -> {
                    return tag.set(this.newFieldName, tag.createString(getValue(mode)));
                }).result(), () -> {
                    return tag.set(this.newFieldName, tag.createString(this.valueIfFancy));
                });
            });
        });
    }

    private String getValue(final String mode) {
        boolean z = true;
        switch (mode.hashCode()) {
            case 48:
                if (mode.equals("0")) {
                    z = true;
                    break;
                }
                break;
            case 50:
                if (mode.equals("2")) {
                    z = false;
                    break;
                }
                break;
        }
        switch (z) {
            case false:
                return this.valueIfFabulous;
            case true:
                return this.valueIfFast;
            default:
                return this.valueIfFancy;
        }
    }
}
