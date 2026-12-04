package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/AreaEffectCloudDurationScaleFix.class */
public class AreaEffectCloudDurationScaleFix extends NamedEntityFix {
    public AreaEffectCloudDurationScaleFix(final Schema outputSchema) {
        super(outputSchema, false, "AreaEffectCloudDurationScaleFix", References.ENTITY, "minecraft:area_effect_cloud");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), tag -> {
            return tag.set("potion_duration_scale", tag.createFloat(0.25f));
        });
    }
}
