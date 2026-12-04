package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsForceDefaultGraphicsApiFix.class */
public class OptionsForceDefaultGraphicsApiFix extends DataFix {
    public OptionsForceDefaultGraphicsApiFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("OptionsForceDefaultGraphicsApiFix", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.set("preferredGraphicsBackend", tag.createString("default"));
            });
        });
    }
}
