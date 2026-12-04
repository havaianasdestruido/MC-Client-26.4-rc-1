package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsMenuBlurrinessFix.class */
public class OptionsMenuBlurrinessFix extends DataFix {
    public OptionsMenuBlurrinessFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("OptionsMenuBlurrinessFix", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.update("menuBackgroundBlurriness", value -> {
                    int intValue = convertToIntRange(value.asString("0.5"));
                    return value.createString(String.valueOf(intValue));
                });
            });
        });
    }

    private int convertToIntRange(final String floatBlurriness) {
        try {
            return Math.round(Float.parseFloat(floatBlurriness) * 10.0f);
        } catch (NumberFormatException e) {
            return 5;
        }
    }
}
