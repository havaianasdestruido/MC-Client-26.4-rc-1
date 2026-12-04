package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.SnbtOperations;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsFancyGraphicsToGraphicsModeFix.class */
public class OptionsFancyGraphicsToGraphicsModeFix extends DataFix {
    public OptionsFancyGraphicsToGraphicsModeFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("fancyGraphics to graphicsMode", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.renameAndFixField("fancyGraphics", "graphicsMode", OptionsFancyGraphicsToGraphicsModeFix::fixGraphicsMode);
            });
        });
    }

    private static <T> Dynamic<T> fixGraphicsMode(final Dynamic<T> field) {
        if (SnbtOperations.BUILTIN_TRUE.equals(field.asString(SnbtOperations.BUILTIN_TRUE))) {
            return field.createString("1");
        }
        return field.createString("0");
    }
}
