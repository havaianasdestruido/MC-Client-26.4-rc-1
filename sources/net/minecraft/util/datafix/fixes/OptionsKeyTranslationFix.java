package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/OptionsKeyTranslationFix.class */
public class OptionsKeyTranslationFix extends DataFix {
    public OptionsKeyTranslationFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("OptionsKeyTranslationFix", getInputSchema().getType(References.OPTIONS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return (Dynamic) tag.getMapValues().map(map1 -> {
                    return tag.createMap((Map) map1.entrySet().stream().map(entry -> {
                        if (((Dynamic) entry.getKey()).asString(LocalTime.ROOT_LOCALE).startsWith("key_")) {
                            String oldValue = ((Dynamic) entry.getValue()).asString(LocalTime.ROOT_LOCALE);
                            if (!oldValue.startsWith("key.mouse") && !oldValue.startsWith("scancode.")) {
                                return Pair.of((Dynamic) entry.getKey(), tag.createString("key.keyboard." + oldValue.substring("key.".length())));
                            }
                        }
                        return Pair.of((Dynamic) entry.getKey(), (Dynamic) entry.getValue());
                    }).collect(Collectors.toMap((v0) -> {
                        return v0.getFirst();
                    }, (v0) -> {
                        return v0.getSecond();
                    })));
                }).result().orElse(tag);
            });
        });
    }
}
