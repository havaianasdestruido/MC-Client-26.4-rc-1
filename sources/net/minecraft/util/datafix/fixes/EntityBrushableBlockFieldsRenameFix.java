package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.RandomizableContainer;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/EntityBrushableBlockFieldsRenameFix.class */
public class EntityBrushableBlockFieldsRenameFix extends NamedEntityFix {
    public EntityBrushableBlockFieldsRenameFix(final Schema outputSchema) {
        super(outputSchema, false, "EntityBrushableBlockFieldsRenameFix", References.BLOCK_ENTITY, "minecraft:brushable_block");
    }

    public Dynamic<?> fixTag(final Dynamic<?> input) {
        return input.renameField("loot_table", RandomizableContainer.LOOT_TABLE_TAG).renameField("loot_table_seed", RandomizableContainer.LOOT_TABLE_SEED_TAG);
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), this::fixTag);
    }
}
