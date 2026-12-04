package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.util.datafix.ExtraDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ProjectileStoredWeaponFix.class */
public class ProjectileStoredWeaponFix extends DataFix {
    public ProjectileStoredWeaponFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> inputEntityType = getInputSchema().getType(References.ENTITY);
        Type<?> outputEntityType = getOutputSchema().getType(References.ENTITY);
        return fixTypeEverywhereTyped("Fix Arrow stored weapon", inputEntityType, outputEntityType, ExtraDataFixUtils.chainAllFilters(fixChoice("minecraft:arrow"), fixChoice("minecraft:spectral_arrow")));
    }

    private Function<Typed<?>, Typed<?>> fixChoice(final String entityName) {
        Type<?> inputEntityChoiceType = getInputSchema().getChoiceType(References.ENTITY, entityName);
        Type<?> outputEntityChoiceType = getOutputSchema().getChoiceType(References.ENTITY, entityName);
        return fixChoiceCap(entityName, inputEntityChoiceType, outputEntityChoiceType);
    }

    private static <T> Function<Typed<?>, Typed<?>> fixChoiceCap(final String entityName, final Type<?> inputEntityChoiceType, final Type<T> outputEntityChoiceType) {
        OpticFinder<?> entityF = DSL.namedChoice(entityName, inputEntityChoiceType);
        return input -> {
            return input.updateTyped(entityF, outputEntityChoiceType, typed -> {
                return ExtraDataFixUtils.writeAndReadTypedOrThrow(typed, outputEntityChoiceType, UnaryOperator.identity());
            });
        };
    }
}
