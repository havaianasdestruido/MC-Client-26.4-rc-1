package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/MapIdFix.class */
public class MapIdFix extends DataFix {
    public MapIdFix(final Schema schema) {
        super(schema, false);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("Map id fix", getInputSchema().getType(References.SAVED_DATA_MAP_INDEX), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.createMap(Map.of(tag.createString("data"), tag));
            });
        });
    }
}
