package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntitySalmonSizeFix.class */
public class EntitySalmonSizeFix extends NamedEntityFix {
    public EntitySalmonSizeFix(final Schema outputSchema) {
        super(outputSchema, false, "EntitySalmonSizeFix", References.ENTITY, "minecraft:salmon");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), tag -> {
            String type = tag.get(ChunkRegionIoEvent.Fields.TYPE).asString("medium");
            if (type.equals("large")) {
                return tag;
            }
            return tag.set(ChunkRegionIoEvent.Fields.TYPE, tag.createString("medium"));
        });
    }
}
