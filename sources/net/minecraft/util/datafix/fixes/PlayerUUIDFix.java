package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/PlayerUUIDFix.class */
public class PlayerUUIDFix extends AbstractUUIDFix {
    public PlayerUUIDFix(final Schema outputSchema) {
        super(outputSchema, References.PLAYER);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("PlayerUUIDFix", getInputSchema().getType(this.typeReference), input -> {
            OpticFinder<?> rootVehicleFinder = input.getType().findField("RootVehicle");
            return input.updateTyped(rootVehicleFinder, rootVehicleFinder.type(), rootVehicle -> {
                return rootVehicle.update(DSL.remainderFinder(), tag -> {
                    return replaceUUIDLeastMost(tag, "Attach", "Attach").orElse(tag);
                });
            }).update(DSL.remainderFinder(), tag -> {
                return EntityUUIDFix.updateEntityUUID(EntityUUIDFix.updateLivingEntity(tag));
            });
        });
    }
}
