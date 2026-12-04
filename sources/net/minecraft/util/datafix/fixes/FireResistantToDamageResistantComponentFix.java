package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/FireResistantToDamageResistantComponentFix.class */
public class FireResistantToDamageResistantComponentFix extends DataComponentRemainderFix {
    public FireResistantToDamageResistantComponentFix(final Schema outputSchema) {
        super(outputSchema, "FireResistantToDamageResistantComponentFix", "minecraft:fire_resistant", "minecraft:damage_resistant");
    }

    @Override // net.minecraft.util.datafix.fixes.DataComponentRemainderFix
    protected <T> Dynamic<T> fixComponent(final Dynamic<T> input) {
        return input.emptyMap().set("types", input.createString("#minecraft:is_fire"));
    }
}
