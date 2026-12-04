package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/PlayerEquipmentFix.class */
public class PlayerEquipmentFix extends DataFix {
    private static final Map<Integer, String> SLOT_TRANSLATIONS = Map.of(100, PartNames.FEET, 101, "legs", 102, "chest", 103, PartNames.HEAD, -106, "offhand");

    public PlayerEquipmentFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> oldPlayerType = getInputSchema().getTypeRaw(References.PLAYER);
        Type<?> newPlayerType = getOutputSchema().getTypeRaw(References.PLAYER);
        return writeFixAndRead("Player Equipment Fix", oldPlayerType, newPlayerType, tag -> {
            Map<Dynamic<?>, Dynamic<?>> equipment = new HashMap<>();
            Dynamic tag = tag.update(InventoryCarrier.TAG_INVENTORY, inventory -> {
                return inventory.createList(inventory.asStream().filter(item -> {
                    int inventorySlot = item.get("Slot").asInt(-1);
                    String equipmentSlot = SLOT_TRANSLATIONS.get(Integer.valueOf(inventorySlot));
                    if (equipmentSlot != null) {
                        equipment.put(inventory.createString(equipmentSlot), item.remove("Slot"));
                    }
                    return equipmentSlot == null;
                }));
            });
            return tag.set(LivingEntity.TAG_EQUIPMENT, tag.createMap(equipment));
        });
    }
}
