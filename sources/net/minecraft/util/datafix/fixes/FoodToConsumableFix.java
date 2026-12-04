package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/FoodToConsumableFix.class */
public class FoodToConsumableFix extends DataFix {
    public FoodToConsumableFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        return writeFixAndRead("Food to consumable fix", getInputSchema().getType(References.DATA_COMPONENTS), getOutputSchema().getType(References.DATA_COMPONENTS), components -> {
            Optional<? extends Dynamic<?>> foodComponent = components.get("minecraft:food").result();
            if (foodComponent.isPresent()) {
                float eatSeconds = ((Dynamic) foodComponent.get()).get("eat_seconds").asFloat(1.6f);
                Stream<? extends Dynamic<?>> effects = ((Dynamic) foodComponent.get()).get("effects").asStream();
                Stream map = effects.map(effect -> {
                    return effect.emptyMap().set(ChunkRegionIoEvent.Fields.TYPE, effect.createString("minecraft:apply_effects")).set("effects", effect.createList(effect.get("effect").result().stream())).set("probability", effect.createFloat(effect.get("probability").asFloat(1.0f)));
                });
                Dynamic components = Dynamic.copyField((Dynamic) foodComponent.get(), "using_converts_to", components, "minecraft:use_remainder").set("minecraft:food", ((Dynamic) foodComponent.get()).remove("eat_seconds").remove("effects").remove("using_converts_to"));
                return components.set("minecraft:consumable", components.emptyMap().set("consume_seconds", components.createFloat(eatSeconds)).set("on_consume_effects", components.createList(map)));
            }
            return components;
        });
    }
}
