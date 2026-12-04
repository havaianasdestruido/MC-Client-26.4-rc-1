package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.world.RandomizableContainer;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/WeaponSmithChestLootTableFix.class */
public class WeaponSmithChestLootTableFix extends NamedEntityFix {
    public WeaponSmithChestLootTableFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "WeaponSmithChestLootTableFix", References.BLOCK_ENTITY, "minecraft:chest");
    }

    @Override // net.minecraft.util.datafix.fixes.NamedEntityFix
    protected Typed<?> fix(final Typed<?> entity) {
        return entity.update(DSL.remainderFinder(), tag -> {
            String lootTable = tag.get(RandomizableContainer.LOOT_TABLE_TAG).asString(LocalTime.ROOT_LOCALE);
            if (lootTable.equals("minecraft:chests/village_blacksmith")) {
                return tag.set(RandomizableContainer.LOOT_TABLE_TAG, tag.createString("minecraft:chests/village/village_weaponsmith"));
            }
            return tag;
        });
    }
}
