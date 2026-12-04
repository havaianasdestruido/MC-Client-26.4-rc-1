package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/DebugProfileOverlayReferenceFix.class */
public class DebugProfileOverlayReferenceFix extends DataFix {
    public DebugProfileOverlayReferenceFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("DebugProfileOverlayReferenceFix", getInputSchema().getType(References.DEBUG_PROFILE), typed -> {
            return typed.update(DSL.remainderFinder(), file -> {
                return file.update("custom", custom -> {
                    return custom.updateMapValues(pair -> {
                        return pair.mapSecond(value -> {
                            if (value.asString(LocalTime.ROOT_LOCALE).equals("inF3")) {
                                return value.createString("inOverlay");
                            }
                            return value;
                        });
                    });
                });
            });
        });
    }
}
