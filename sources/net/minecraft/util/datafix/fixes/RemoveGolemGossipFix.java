package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/RemoveGolemGossipFix.class */
public class RemoveGolemGossipFix extends NamedEntityFix {
    public RemoveGolemGossipFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "Remove Golem Gossip Fix", References.ENTITY, "minecraft:villager");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), RemoveGolemGossipFix::fixValue);
    }

    private static Dynamic<?> fixValue(final Dynamic<?> tag) {
        return tag.update("Gossips", gossips -> {
            return tag.createList(gossips.asStream().filter(attribute -> {
                return !attribute.get("Type").asString(LocalTime.ROOT_LOCALE).equals("golem");
            }));
        });
    }
}
