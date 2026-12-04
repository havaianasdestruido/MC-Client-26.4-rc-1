package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/CopperGolemWeatherStateFix.class */
public class CopperGolemWeatherStateFix extends NamedEntityFix {
    public CopperGolemWeatherStateFix(final Schema outputSchema) {
        super(outputSchema, false, "CopperGolemWeatherStateFix", References.ENTITY, "minecraft:copper_golem");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), tag -> {
            return tag.update("weather_state", CopperGolemWeatherStateFix::fixWeatherState);
        });
    }

    private static Dynamic<?> fixWeatherState(final Dynamic<?> value) {
        switch (value.asInt(0)) {
            case 1:
                return value.createString("exposed");
            case 2:
                return value.createString("weathered");
            case 3:
                return value.createString("oxidized");
            default:
                return value.createString("unaffected");
        }
    }
}
