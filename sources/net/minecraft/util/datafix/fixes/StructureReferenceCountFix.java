package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/StructureReferenceCountFix.class */
public class StructureReferenceCountFix extends DataFix {
    public StructureReferenceCountFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> structureInfo = getInputSchema().getType(References.STRUCTURE_FEATURE);
        return fixTypeEverywhereTyped("Structure Reference Fix", structureInfo, input -> {
            return input.update(DSL.remainderFinder(), StructureReferenceCountFix::setCountToAtLeastOne);
        });
    }

    private static <T> Dynamic<T> setCountToAtLeastOne(final Dynamic<T> structureTag) {
        return structureTag.update("references", references -> {
            return references.createInt(((Integer) references.asNumber().map((v0) -> {
                return v0.intValue();
            }).result().filter(number -> {
                return number.intValue() > 0;
            }).orElse(1)).intValue());
        });
    }
}
