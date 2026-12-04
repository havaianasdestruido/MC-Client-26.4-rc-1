package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/DebugProfileLookingAtSplitFix.class */
public class DebugProfileLookingAtSplitFix extends DataFix {
    public DebugProfileLookingAtSplitFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("DebugProfileLookingAtSplitFix", getInputSchema().getType(References.DEBUG_PROFILE), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.update("custom", DebugProfileLookingAtSplitFix::updateOptions);
            });
        });
    }

    private static <T> Dynamic<T> updateOptions(final Dynamic<T> custom) {
        return (Dynamic) DataFixUtils.orElse(custom.getMapValues().map(map -> {
            HashMap hashMap = new HashMap();
            map.forEach(key, value -> {
                renamedKey(key).ifPresentOrElse(newKey -> {
                    hashMap.putIfAbsent(newKey, value);
                }, () -> {
                    hashMap.put(key, value);
                });
            });
            return custom.createMap(hashMap);
        }).result(), custom);
    }

    private static <T> Optional<Dynamic<T>> renamedKey(final Dynamic<T> keyDynamic) {
        Optional flatMap = keyDynamic.asString().result().flatMap(key -> {
            int tmp1$ = -1;
            switch (key.hashCode()) {
                case 1832676234:
                    if (key.equals("minecraft:looking_at_block")) {
                        tmp1$ = 0;
                        break;
                    }
                    break;
                case 1836376263:
                    if (key.equals("minecraft:looking_at_fluid")) {
                        tmp1$ = 1;
                        break;
                    }
                    break;
            }
            switch (tmp1$) {
                case 0:
                    return Optional.of("minecraft:looking_at_block_state");
                case 1:
                    return Optional.of("minecraft:looking_at_fluid_state");
                default:
                    return Optional.empty();
            }
        });
        Objects.requireNonNull(keyDynamic);
        return flatMap.map(this::createString);
    }
}
