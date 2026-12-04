package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsSetGraphicsPresetToCustomFix.class */
public class OptionsSetGraphicsPresetToCustomFix extends DataFix {
    public OptionsSetGraphicsPresetToCustomFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("graphicsPreset set to \"custom\"", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.set("graphicsPreset", tag.createString("custom"));
            });
        });
    }
}
