package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/AdvancementsRenameFix.class */
public class AdvancementsRenameFix extends DataFix {
    private final String name;
    private final Function<String, String> renamer;

    public AdvancementsRenameFix(final Schema outputSchema, final boolean changesType, final String name, final Function<String, String> renamer) {
        super(outputSchema, changesType);
        this.name = name;
        this.renamer = renamer;
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped(this.name, getInputSchema().getType(References.ADVANCEMENTS), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.updateMapValues(entry -> {
                    String id = ((Dynamic) entry.getFirst()).asString(LocalTime.ROOT_LOCALE);
                    return entry.mapFirst(f -> {
                        return tag.createString(this.renamer.apply(id));
                    });
                });
            });
        });
    }
}
