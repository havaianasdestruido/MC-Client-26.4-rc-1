package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsAddTextBackgroundFix.class */
public class OptionsAddTextBackgroundFix extends DataFix {
    public OptionsAddTextBackgroundFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("OptionsAddTextBackgroundFix", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return (Dynamic) DataFixUtils.orElse(tag.get("chatOpacity").asString().map(value -> {
                    double opacity = calculateBackground(value);
                    return tag.set("textBackgroundOpacity", tag.createString(String.valueOf(opacity)));
                }).result(), tag);
            });
        });
    }

    private double calculateBackground(final String textOpacity) {
        try {
            double textAlpha = (0.9d * Double.parseDouble(textOpacity)) + 0.1d;
            return textAlpha / 2.0d;
        } catch (NumberFormatException e) {
            return 0.5d;
        }
    }
}
