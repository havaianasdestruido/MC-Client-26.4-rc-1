package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/DecoratedPotFieldRenameFix.class */
public class DecoratedPotFieldRenameFix extends DataFix {
    private static final String DECORATED_POT_ID = "minecraft:decorated_pot";

    public DecoratedPotFieldRenameFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> oldDecoratedPot = getInputSchema().getChoiceType(References.BLOCK_ENTITY, DECORATED_POT_ID);
        Type<?> newDecoratedPot = getOutputSchema().getChoiceType(References.BLOCK_ENTITY, DECORATED_POT_ID);
        return convertUnchecked("DecoratedPotFieldRenameFix", oldDecoratedPot, newDecoratedPot);
    }
}
