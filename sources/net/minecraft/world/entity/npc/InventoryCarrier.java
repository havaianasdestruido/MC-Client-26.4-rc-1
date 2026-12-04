package net.minecraft.world.entity.npc;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/npc/InventoryCarrier.class */
public interface InventoryCarrier {
    public static final String TAG_INVENTORY = "Inventory";

    SimpleContainer getInventory();

    static void pickUpItem(final ServerLevel level, final Mob mob, final InventoryCarrier inventoryCarrier, final ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        if (mob.wantsToPickUp(level, itemStack)) {
            SimpleContainer inventory = inventoryCarrier.getInventory();
            boolean hasSpace = inventory.canAddItem(itemStack);
            if (!hasSpace) {
                return;
            }
            mob.onItemPickup(itemEntity);
            int count = itemStack.getCount();
            ItemStack remainder = inventory.addItem(itemStack);
            mob.take(itemEntity, count - remainder.getCount());
            if (remainder.isEmpty()) {
                itemEntity.discard();
            } else {
                itemStack.setCount(remainder.getCount());
            }
        }
    }

    default void readInventoryFromTag(final ValueInput input) {
        input.list(TAG_INVENTORY, ItemStack.CODEC).ifPresent(list -> {
            getInventory().fromItemList(list);
        });
    }

    default void writeInventoryToTag(final ValueOutput output) {
        getInventory().storeAsItemList(output.list(TAG_INVENTORY, ItemStack.CODEC));
    }
}
