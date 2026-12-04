package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RemoveBlockTransformerComponentFix.class */
public class RemoveBlockTransformerComponentFix extends DataFix {
    public RemoveBlockTransformerComponentFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("Remove inline block transformer component", getInputSchema().getType(References.DATA_COMPONENTS), components -> {
            return components.update(DSL.remainderFinder(), remainder -> {
                return remainder.remove("minecraft:block_transformer");
            });
        });
    }
}
