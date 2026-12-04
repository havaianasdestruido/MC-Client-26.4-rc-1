package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.nbt.SnbtOperations;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsMusicToastFix.class */
public class OptionsMusicToastFix extends DataFix {
    public OptionsMusicToastFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("OptionsMusicToastFix", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.renameAndFixField("showNowPlayingToast", "musicToast", old -> {
                    return tag.createString(old.asString(SnbtOperations.BUILTIN_FALSE).equals(SnbtOperations.BUILTIN_FALSE) ? "never" : "pause_and_toast");
                });
            });
        });
    }
}
