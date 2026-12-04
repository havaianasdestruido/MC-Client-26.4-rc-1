package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityStringUuidFix.class */
public class EntityStringUuidFix extends DataFix {
    public EntityStringUuidFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    public TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("EntityStringUuidFix", getInputSchema().getType(References.ENTITY), input -> {
            return input.update(DSL.remainderFinder(), tag -> {
                Optional<String> uuidString = tag.get(Entity.TAG_UUID).asString().result();
                if (uuidString.isPresent()) {
                    UUID uuid = UUID.fromString(uuidString.get());
                    return tag.remove(Entity.TAG_UUID).set("UUIDMost", tag.createLong(uuid.getMostSignificantBits())).set("UUIDLeast", tag.createLong(uuid.getLeastSignificantBits()));
                }
                return tag;
            });
        });
    }
}
