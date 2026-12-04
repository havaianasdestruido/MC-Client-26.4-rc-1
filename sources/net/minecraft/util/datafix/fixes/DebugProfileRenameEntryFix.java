package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/DebugProfileRenameEntryFix.class */
public class DebugProfileRenameEntryFix extends DataFix {
    private final String oldName;
    private final String newName;

    public DebugProfileRenameEntryFix(final Schema outputSchema, final String oldName, final String newName) {
        super(outputSchema, false);
        this.oldName = oldName;
        this.newName = newName;
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("DebugProfilePostEffectsFix", getInputSchema().getType(References.DEBUG_PROFILE), input -> {
            return input.update(DSL.remainderFinder(), remainder -> {
                return remainder.update("custom", custom -> {
                    return custom.renameField(this.oldName, this.newName);
                });
            });
        });
    }
}
