package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityArmorStandSilentFix.class */
public class EntityArmorStandSilentFix extends NamedEntityFix {
    public EntityArmorStandSilentFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "EntityArmorStandSilentFix", References.ENTITY, "ArmorStand");
    }

    public Dynamic<?> fixTag(final Dynamic<?> input) {
        if (input.get(Entity.TAG_SILENT).asBoolean(false) && !input.get("Marker").asBoolean(false)) {
            return input.remove(Entity.TAG_SILENT);
        }
        return input;
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fixTag);
    }
}
