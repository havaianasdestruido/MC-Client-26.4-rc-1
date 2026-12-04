package net.minecraft.world.entity;

import com.mojang.serialization.Codec;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/entity/EntityEquipment.class */
public class EntityEquipment {
    public static final Codec<EntityEquipment> CODEC = Codec.unboundedMap(EquipmentSlot.CODEC, ItemStack.CODEC).xmap(items -> {
        EnumMap<EquipmentSlot, ItemStack> map = new EnumMap<>(EquipmentSlot.class);
        map.putAll(items);
        return new EntityEquipment(map);
    }, equipment -> {
        Map<EquipmentSlot, ItemStack> items2 = new EnumMap<>((EnumMap<K, ? extends ItemStack>) equipment.items);
        items2.values().removeIf((v0) -> {
            return v0.isEmpty();
        });
        return items2;
    });
    private final EnumMap<EquipmentSlot, ItemStack> items;

    private EntityEquipment(final EnumMap<EquipmentSlot, ItemStack> items) {
        this.items = items;
    }

    public EntityEquipment() {
        this(new EnumMap(EquipmentSlot.class));
    }

    public ItemStack set(final EquipmentSlot slot, final ItemStack itemStack) {
        return (ItemStack) Objects.requireNonNullElse(this.items.put((EnumMap<EquipmentSlot, ItemStack>) slot, (EquipmentSlot) itemStack), ItemStack.EMPTY);
    }

    public ItemStack get(final EquipmentSlot slot) {
        return (ItemStack) this.items.getOrDefault(slot, ItemStack.EMPTY);
    }

    public boolean isEmpty() {
        for (ItemStack item : this.items.values()) {
            if (!item.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public void tick(final Entity owner) {
        for (Map.Entry<EquipmentSlot, ItemStack> entry : this.items.entrySet()) {
            ItemStack item = entry.getValue();
            if (!item.isEmpty()) {
                item.inventoryTick(owner.level(), owner, entry.getKey());
            }
        }
    }

    public void setAll(final EntityEquipment equipment) {
        this.items.clear();
        this.items.putAll(equipment.items);
    }

    public void dropAll(final LivingEntity dropper) {
        for (ItemStack item : this.items.values()) {
            ItemEntity drop = dropper.createItemStackToDrop(item, true, false);
            if (drop != null) {
                dropper.level().addFreshEntity(drop);
            }
        }
        clear();
    }

    public void clear() {
        this.items.replaceAll(s, v -> {
            return ItemStack.EMPTY;
        });
    }
}
