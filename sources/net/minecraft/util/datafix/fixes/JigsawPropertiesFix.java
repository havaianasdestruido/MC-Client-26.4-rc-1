package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/JigsawPropertiesFix.class */
public class JigsawPropertiesFix extends NamedEntityFix {
    public JigsawPropertiesFix(final Schema schema, final boolean changesType) {
        super(schema, changesType, "JigsawPropertiesFix", References.BLOCK_ENTITY, "minecraft:jigsaw");
    }

    private static Dynamic<?> fixTag(final Dynamic<?> tag) {
        String oldName = tag.get("attachement_type").asString("minecraft:empty");
        String oldPool = tag.get("target_pool").asString("minecraft:empty");
        return tag.set(JigsawBlockEntity.NAME, tag.createString(oldName)).set(JigsawBlockEntity.TARGET, tag.createString(oldName)).remove("attachement_type").set(JigsawBlockEntity.POOL, tag.createString(oldPool)).remove("target_pool");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), JigsawPropertiesFix::fixTag);
    }
}
