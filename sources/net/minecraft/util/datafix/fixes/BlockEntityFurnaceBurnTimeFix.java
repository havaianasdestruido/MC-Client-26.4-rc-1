package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix.class */
public class BlockEntityFurnaceBurnTimeFix extends NamedEntityFix {
    public BlockEntityFurnaceBurnTimeFix(final Schema outputSchema, final String entityType) {
        super(outputSchema, false, "BlockEntityFurnaceBurnTimeFix" + entityType, References.BLOCK_ENTITY, entityType);
    }

    public Dynamic<?> fixBurnTime(Dynamic<?> data) {
        Dynamic<?> data2 = data.renameField("CookTime", "cooking_time_spent").renameField("CookTimeTotal", "cooking_total_time").renameField("BurnTime", "lit_time_remaining");
        return data2.setFieldIfPresent("lit_total_time", data2.get("lit_time_remaining").result());
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fixBurnTime);
    }
}
