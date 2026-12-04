package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/SignsOpFlagFix.class */
public class SignsOpFlagFix extends DataFix {
    public SignsOpFlagFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    private TypeRewriteRule makeRuleForType(final String entityName) {
        Type<?> entityType = getInputSchema().getChoiceType(References.BLOCK_ENTITY, entityName);
        OpticFinder<?> entityF = DSL.namedChoice(entityName, entityType);
        return fixTypeEverywhereTyped("Add allow-op flag to " + entityName, getInputSchema().getType(References.BLOCK_ENTITY), input -> {
            return input.updateTyped(entityF, entityType, entity -> {
                return entity.update(DSL.remainderFinder(), remainder -> {
                    return remainder.set("allow_op_features", remainder.createBoolean(true));
                });
            });
        });
    }

    protected TypeRewriteRule makeRule() {
        return TypeRewriteRule.seq(makeRuleForType("minecraft:sign"), makeRuleForType("minecraft:hanging_sign"));
    }
}
