package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.nbt.SnbtOperations;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsAccessibilityOnboardFix.class */
public class OptionsAccessibilityOnboardFix extends DataFix {
    public OptionsAccessibilityOnboardFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("OptionsAccessibilityOnboardFix", getInputSchema().getType(References.OPTIONS), typed -> {
            return typed.update(DSL.remainderFinder(), value -> {
                return value.set("onboardAccessibility", value.createString(SnbtOperations.BUILTIN_FALSE));
            });
        });
    }
}
