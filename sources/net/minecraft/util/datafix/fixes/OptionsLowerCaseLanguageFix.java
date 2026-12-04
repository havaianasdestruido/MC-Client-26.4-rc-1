package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Locale;
import java.util.Optional;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsLowerCaseLanguageFix.class */
public class OptionsLowerCaseLanguageFix extends DataFix {
    public OptionsLowerCaseLanguageFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("OptionsLowerCaseLanguageFix", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                Optional<String> lang = tag.get("lang").asString().result();
                if (lang.isPresent()) {
                    return tag.set("lang", tag.createString(lang.get().toLowerCase(Locale.ROOT)));
                }
                return tag;
            });
        });
    }
}
