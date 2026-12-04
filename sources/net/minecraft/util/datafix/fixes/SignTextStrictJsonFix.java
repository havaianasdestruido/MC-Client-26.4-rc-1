package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/SignTextStrictJsonFix.class */
public class SignTextStrictJsonFix extends NamedEntityFix {
    private static final List<String> LINE_FIELDS = List.of("Text1", "Text2", "Text3", "Text4");

    public SignTextStrictJsonFix(final Schema outputSchema) {
        super(outputSchema, false, "SignTextStrictJsonFix", References.BLOCK_ENTITY, "Sign");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(Typed<?> entity) {
        for (String lineField : LINE_FIELDS) {
            OpticFinder<?> lineF = entity.getType().findField(lineField);
            OpticFinder<Pair<String, String>> textComponentF = DSL.typeFinder(getInputSchema().getType(References.TEXT_COMPONENT));
            entity = entity.updateTyped(lineF, line -> {
                return line.update(textComponentF, textComponent -> {
                    return textComponent.mapSecond(LegacyComponentDataFixUtils::rewriteFromLenient);
                });
            });
        }
        return entity;
    }
}
