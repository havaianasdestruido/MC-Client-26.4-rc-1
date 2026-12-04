package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RandomSequenceSettingsFix.class */
public class RandomSequenceSettingsFix extends DataFix {
    public RandomSequenceSettingsFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("RandomSequenceSettingsFix", getInputSchema().getType(References.SAVED_DATA_RANDOM_SEQUENCES), input -> {
            return input.update(DSL.remainderFinder(), container -> {
                return container.update("data", tag -> {
                    return tag.emptyMap().set("sequences", tag);
                });
            });
        });
    }
}
