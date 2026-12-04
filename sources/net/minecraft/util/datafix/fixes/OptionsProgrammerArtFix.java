package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsProgrammerArtFix.class */
public class OptionsProgrammerArtFix extends DataFix {
    public OptionsProgrammerArtFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("OptionsProgrammerArtFix", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.update("resourcePacks", this::fixList).update("incompatibleResourcePacks", this::fixList);
            });
        });
    }

    private <T> Dynamic<T> fixList(final Dynamic<T> entry) {
        return (Dynamic) entry.asString().result().map(s -> {
            return entry.createString(s.replace("\"programer_art\"", "\"programmer_art\""));
        }).orElse(entry);
    }
}
