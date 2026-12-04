package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/AbstractArrowPickupFix.class */
public class AbstractArrowPickupFix extends DataFix {
    public AbstractArrowPickupFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Schema inputSchema = getInputSchema();
        return fixTypeEverywhereTyped("AbstractArrowPickupFix", inputSchema.getType(References.ENTITY), this::updateProjectiles);
    }

    private Typed<?> updateProjectiles(Typed<?> input) {
        return updateEntity(updateEntity(updateEntity(input, "minecraft:arrow", AbstractArrowPickupFix::updatePickup), "minecraft:spectral_arrow", AbstractArrowPickupFix::updatePickup), "minecraft:trident", AbstractArrowPickupFix::updatePickup);
    }

    private static Dynamic<?> updatePickup(final Dynamic<?> tag) {
        if (tag.get("pickup").result().isPresent()) {
            return tag;
        }
        boolean fromPlayer = tag.get("player").asBoolean(true);
        return tag.set("pickup", tag.createByte((byte) (fromPlayer ? 1 : 0))).remove("player");
    }

    private Typed<?> updateEntity(final Typed<?> input, final String name, final Function<Dynamic<?>, Dynamic<?>> function) {
        Type<?> oldType = getInputSchema().getChoiceType(References.ENTITY, name);
        Type<?> newType = getOutputSchema().getChoiceType(References.ENTITY, name);
        return input.updateTyped(DSL.namedChoice(name, oldType), newType, entity -> {
            return entity.update(DSL.remainderFinder(), function);
        });
    }
}
