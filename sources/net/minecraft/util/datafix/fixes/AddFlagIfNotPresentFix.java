package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix.class */
public class AddFlagIfNotPresentFix extends DataFix {
    private final String name;
    private final boolean flagValue;
    private final String flagKey;
    private final DSL.TypeReference typeReference;

    public AddFlagIfNotPresentFix(final Schema outputSchema, final DSL.TypeReference typeReference, final String flagKey, final boolean flagValue) {
        super(outputSchema, true);
        this.flagValue = flagValue;
        this.flagKey = flagKey;
        this.name = "AddFlagIfNotPresentFix_" + this.flagKey + "=" + this.flagValue + " for " + outputSchema.getVersionKey();
        this.typeReference = typeReference;
    }

    protected TypeRewriteRule makeRule() {
        Type<?> worldGenSettingsType = getInputSchema().getType(this.typeReference);
        return fixTypeEverywhereTyped(this.name, worldGenSettingsType, settings -> {
            return settings.update(DSL.remainderFinder(), tag -> {
                return tag.set(this.flagKey, (Dynamic) DataFixUtils.orElseGet(tag.get(this.flagKey).result(), () -> {
                    return tag.createBoolean(this.flagValue);
                }));
            });
        });
    }
}
