package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/VillagerSetVillagerDataFinalized.class */
public class VillagerSetVillagerDataFinalized extends NamedEntityFix {
    private static final String VILLAGER_DATA_FINALIZED = "VillagerDataFinalized";

    public VillagerSetVillagerDataFinalized(final Schema outputSchema) {
        super(outputSchema, true, "Villager VillagerDataFinalized default value", References.ENTITY, "minecraft:villager");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), VillagerSetVillagerDataFinalized::fixValue);
    }

    private static Dynamic<?> fixValue(final Dynamic<?> tag) {
        return tag.set(VILLAGER_DATA_FINALIZED, tag.createBoolean(true));
    }
}
