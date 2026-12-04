package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Locale;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LocatorBarIconStyleFix.class */
public class LocatorBarIconStyleFix extends DataFix {
    private final DSL.TypeReference type;

    public LocatorBarIconStyleFix(final Schema outputSchema, final DSL.TypeReference type) {
        super(outputSchema, false);
        this.type = type;
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("Adding field `style` to type `" + this.type.typeName().toLowerCase(Locale.ROOT) + "`", getInputSchema().getType(this.type), input -> {
            return input.update(DSL.remainderFinder(), this::addField);
        });
    }

    private Dynamic<?> addField(final Dynamic<?> dynamic) {
        return dynamic.update("locator_bar_icon", field -> {
            return field.set("style", dynamic.createString("minecraft:default"));
        });
    }
}
