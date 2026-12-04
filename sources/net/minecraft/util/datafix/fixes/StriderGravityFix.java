package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/StriderGravityFix.class */
public class StriderGravityFix extends NamedEntityFix {
    public StriderGravityFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "StriderGravityFix", References.ENTITY, "minecraft:strider");
    }

    public Dynamic<?> fixTag(final Dynamic<?> input) {
        if (input.get(Entity.TAG_NO_GRAVITY).asBoolean(false)) {
            return input.set(Entity.TAG_NO_GRAVITY, input.createBoolean(false));
        }
        return input;
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fixTag);
    }
}
