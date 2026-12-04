package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityFallDistanceFloatToDoubleFix.class */
public class EntityFallDistanceFloatToDoubleFix extends DataFix {
    private final DSL.TypeReference type;

    public EntityFallDistanceFloatToDoubleFix(final Schema outputSchema, final DSL.TypeReference type) {
        super(outputSchema, false);
        this.type = type;
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("EntityFallDistanceFloatToDoubleFixFor" + this.type.typeName(), getOutputSchema().getType(this.type), EntityFallDistanceFloatToDoubleFix::fixEntity);
    }

    private static Typed<?> fixEntity(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), remainder -> {
            return remainder.renameAndFixField("FallDistance", Entity.TAG_FALL_DISTANCE, fallDistance -> {
                return fallDistance.createDouble(fallDistance.asFloat(0.0f));
            });
        });
    }
}
