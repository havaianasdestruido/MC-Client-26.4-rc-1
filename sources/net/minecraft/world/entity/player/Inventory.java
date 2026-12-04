package net.minecraft.world.entity.player;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/player/Inventory.class */
public class Inventory implements Container, Nameable {
    public static final int POP_TIME_DURATION = 5;
    public static final int INVENTORY_SIZE = 36;
    public static final int SELECTION_SIZE = 9;
    public static final int SLOT_OFFHAND = 40;
    public static final int SLOT_BODY_ARMOR = 41;
    public static final int SLOT_SADDLE = 42;
    public static final int NOT_FOUND_INDEX = -1;
    public static final Int2ObjectMap<EquipmentSlot> EQUIPMENT_SLOT_MAPPING = new Int2ObjectArrayMap(Map.of(Integer.valueOf(EquipmentSlot.FEET.getIndex(36)), EquipmentSlot.FEET, Integer.valueOf(EquipmentSlot.LEGS.getIndex(36)), EquipmentSlot.LEGS, Integer.valueOf(EquipmentSlot.CHEST.getIndex(36)), EquipmentSlot.CHEST, Integer.valueOf(EquipmentSlot.HEAD.getIndex(36)), EquipmentSlot.HEAD, 40, EquipmentSlot.OFFHAND, 41, EquipmentSlot.BODY, 42, EquipmentSlot.SADDLE));
    private static final Component DEFAULT_NAME = Component.translatable("container.inventory");
    private final NonNullList<ItemStack> items = NonNullList.withSize(36, ItemStack.EMPTY);
    private int selected;
    public final Player player;
    private final EntityEquipment equipment;
    private int timesChanged;

    public Inventory(final Player player, final EntityEquipment equipment) {
        this.player = player;
        this.equipment = equipment;
    }

    public int getSelectedSlot() {
        return this.selected;
    }

    public void setSelectedSlot(final int selected) {
        if (!isHotbarSlot(selected)) {
            throw new IllegalArgumentException("Invalid selected slot");
        }
        this.selected = selected;
    }

    public ItemStack getSelectedItem() {
        return this.items.get(this.selected);
    }

    public ItemStack setSelectedItem(final ItemStack itemStack) {
        return this.items.set(this.selected, itemStack);
    }

    public static int getSelectionSize() {
        return 9;
    }

    public NonNullList<ItemStack> getNonEquipmentItems() {
        return this.items;
    }

    private boolean hasRemainingSpaceForItem(final ItemStack slotItemStack, final ItemStack newItemStack) {
        return !slotItemStack.isEmpty() && ItemStack.isSameItemSameComponents(slotItemStack, newItemStack) && slotItemStack.isStackable() && slotItemStack.getCount() < getMaxStackSize(slotItemStack);
    }

    public int getFreeSlot() {
        for (int i = 0; i < this.items.size(); i++) {
            if (this.items.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    public void addAndPickItem(final ItemStack itemStack) {
        int freeSlot;
        setSelectedSlot(getSuitableHotbarSlot());
        if (!this.items.get(this.selected).isEmpty() && (freeSlot = getFreeSlot()) != -1) {
            this.items.set(freeSlot, this.items.get(this.selected));
        }
        this.items.set(this.selected, itemStack);
    }

    public void pickSlot(final int slot) {
        setSelectedSlot(getSuitableHotbarSlot());
        ItemStack tmp = this.items.get(this.selected);
        this.items.set(this.selected, this.items.get(slot));
        this.items.set(slot, tmp);
    }

    public static boolean isHotbarSlot(final int slot) {
        return slot >= 0 && slot < 9;
    }

    public int findSlotMatchingItem(final ItemStack itemStack) {
        for (int i = 0; i < this.items.size(); i++) {
            if (!this.items.get(i).isEmpty() && ItemStack.isSameItemSameComponents(itemStack, this.items.get(i))) {
                return i;
            }
        }
        return -1;
    }

    public static boolean isUsableForCrafting(final ItemStack item) {
        return (item.isDamaged() || item.isEnchanted() || item.has(DataComponents.CUSTOM_NAME)) ? false : true;
    }

    public int findSlotMatchingCraftingIngredient(final Holder<Item> item, final ItemStack existingItem) {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack inventoryItemStack = this.items.get(i);
            if (!inventoryItemStack.isEmpty() && inventoryItemStack.is((Holder) item) && isUsableForCrafting(inventoryItemStack) && (existingItem.isEmpty() || ItemStack.isSameItemSameComponents(existingItem, inventoryItemStack))) {
                return i;
            }
        }
        return -1;
    }

    public int getSuitableHotbarSlot() {
        for (int slot = 0; slot < 9; slot++) {
            int index = (this.selected + slot) % 9;
            if (this.items.get(index).isEmpty()) {
                return index;
            }
        }
        for (int slot2 = 0; slot2 < 9; slot2++) {
            int index2 = (this.selected + slot2) % 9;
            if (!this.items.get(index2).isEnchanted()) {
                return index2;
            }
        }
        return this.selected;
    }

    public int clearOrCountMatchingItems(final Predicate<ItemStack> predicate, final boolean countingOnly, final int amountToRemove, final Container craftSlots) {
        int count = 0 + ContainerHelper.clearOrCountMatchingItems(this, predicate, amountToRemove - 0, countingOnly);
        int count2 = count + ContainerHelper.clearOrCountMatchingItems(craftSlots, predicate, amountToRemove - count, countingOnly);
        ItemStack carried = this.player.containerMenu.getCarried();
        int count3 = count2 + ContainerHelper.clearOrCountMatchingItems(carried, predicate, amountToRemove - count2, countingOnly);
        if (!countingOnly && carried.isEmpty()) {
            this.player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        return count3;
    }

    private int addResource(final ItemStack itemStack) {
        int slot = getSlotWithRemainingSpace(itemStack);
        if (slot == -1) {
            slot = getFreeSlot();
        }
        if (slot == -1) {
            return itemStack.getCount();
        }
        return addResource(slot, itemStack);
    }

    private int addResource(final int slot, final ItemStack itemStack) {
        int count = itemStack.getCount();
        ItemStack itemStackInSlot = getItem(slot);
        if (itemStackInSlot.isEmpty()) {
            itemStackInSlot = itemStack.copyWithCount(0);
            setItem(slot, itemStackInSlot);
        }
        int maxToAdd = getMaxStackSize(itemStackInSlot) - itemStackInSlot.getCount();
        int toAdd = Math.min(count, maxToAdd);
        if (toAdd == 0) {
            return count;
        }
        int count2 = count - toAdd;
        itemStackInSlot.grow(toAdd);
        itemStackInSlot.setPopTime(5);
        return count2;
    }

    public int getSlotWithRemainingSpace(final ItemStack newItemStack) {
        if (hasRemainingSpaceForItem(getItem(this.selected), newItemStack)) {
            return this.selected;
        }
        if (hasRemainingSpaceForItem(getItem(40), newItemStack)) {
            return 40;
        }
        for (int i = 0; i < this.items.size(); i++) {
            if (hasRemainingSpaceForItem(this.items.get(i), newItemStack)) {
                return i;
            }
        }
        return -1;
    }

    public void tick() {
        int i = 0;
        while (i < this.items.size()) {
            ItemStack itemStack = getItem(i);
            if (!itemStack.isEmpty()) {
                itemStack.inventoryTick(this.player.level(), this.player, i == this.selected ? EquipmentSlot.MAINHAND : null);
            }
            i++;
        }
    }

    public boolean add(final ItemStack itemStack) {
        return add(-1, itemStack);
    }

    public boolean add(int slot, final ItemStack itemStack) {
        int lastSize;
        if (itemStack.isEmpty()) {
            return false;
        }
        try {
            if (!itemStack.isDamaged()) {
                do {
                    lastSize = itemStack.getCount();
                    if (slot == -1) {
                        itemStack.setCount(addResource(itemStack));
                    } else {
                        itemStack.setCount(addResource(slot, itemStack));
                    }
                    if (itemStack.isEmpty()) {
                        break;
                    }
                } while (itemStack.getCount() < lastSize);
                if (itemStack.getCount() != lastSize || !this.player.hasInfiniteMaterials()) {
                    return itemStack.getCount() < lastSize;
                }
                itemStack.setCount(0);
                return true;
            }
            if (slot == -1) {
                slot = getFreeSlot();
            }
            if (slot >= 0) {
                this.items.set(slot, itemStack.copyAndClear());
                this.items.get(slot).setPopTime(5);
                return true;
            } else if (this.player.hasInfiniteMaterials()) {
                itemStack.setCount(0);
                return true;
            } else {
                return false;
            }
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Adding item to inventory");
            CrashReportCategory category = report.addCategory("Item being added");
            category.setDetail("Item ID", Integer.valueOf(Item.getId(itemStack.getItem())));
            category.setDetail("Item data", Integer.valueOf(itemStack.getDamageValue()));
            category.setDetail("Item name", () -> {
                return itemStack.getHoverName().getString();
            });
            throw new ReportedException(report);
        }
    }

    public void placeItemBackInInventory(final ItemStack itemStack, final Prediction prediction) {
        placeItemBackInInventory(itemStack, true, prediction);
    }

    public void placeItemBackInInventory(final ItemStack itemStack, final boolean shouldSendSetSlotPacket, final Prediction prediction) {
        while (!itemStack.isEmpty()) {
            int slot = getSlotWithRemainingSpace(itemStack);
            if (slot == -1) {
                slot = getFreeSlot();
            }
            if (slot == -1) {
                this.player.drop(itemStack, false, prediction);
                return;
            }
            int slotHasSpaceFor = itemStack.getMaxStackSize() - getItem(slot).getCount();
            if (add(slot, itemStack.split(slotHasSpaceFor)) && shouldSendSetSlotPacket) {
                Player player = this.player;
                if (player instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer) player;
                    serverPlayer.connection.send(createInventoryUpdatePacket(slot));
                }
            }
        }
    }

    public ClientboundSetPlayerInventoryPacket createInventoryUpdatePacket(final int slot) {
        return new ClientboundSetPlayerInventoryPacket(slot, getItem(slot).copy());
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItem(final int slot, final int count) {
        if (slot < this.items.size()) {
            return ContainerHelper.removeItem(this.items, slot, count);
        }
        EquipmentSlot equipmentSlot = (EquipmentSlot) EQUIPMENT_SLOT_MAPPING.get(slot);
        if (equipmentSlot != null) {
            ItemStack itemStack = this.equipment.get(equipmentSlot);
            if (!itemStack.isEmpty()) {
                return itemStack.split(count);
            }
        }
        return ItemStack.EMPTY;
    }

    public void removeItem(final ItemStack itemStack) {
        for (int slot = 0; slot < this.items.size(); slot++) {
            if (this.items.get(slot) == itemStack) {
                this.items.set(slot, ItemStack.EMPTY);
                return;
            }
        }
        ObjectIterator it = EQUIPMENT_SLOT_MAPPING.values().iterator();
        while (it.hasNext()) {
            EquipmentSlot equipmentSlot = (EquipmentSlot) it.next();
            ItemStack stackInSlot = this.equipment.get(equipmentSlot);
            if (stackInSlot == itemStack) {
                this.equipment.set(equipmentSlot, ItemStack.EMPTY);
                return;
            }
        }
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItemNoUpdate(final int slot) {
        if (slot < this.items.size()) {
            ItemStack itemStack = this.items.get(slot);
            this.items.set(slot, ItemStack.EMPTY);
            return itemStack;
        }
        EquipmentSlot equipmentSlot = (EquipmentSlot) EQUIPMENT_SLOT_MAPPING.get(slot);
        if (equipmentSlot != null) {
            return this.equipment.set(equipmentSlot, ItemStack.EMPTY);
        }
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        if (slot < this.items.size()) {
            this.items.set(slot, itemStack);
        }
        EquipmentSlot equipmentSlot = (EquipmentSlot) EQUIPMENT_SLOT_MAPPING.get(slot);
        if (equipmentSlot != null) {
            this.equipment.set(equipmentSlot, itemStack);
        }
    }

    public void save(final ValueOutput.TypedOutputList<ItemStackWithSlot> output) {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack item = this.items.get(i);
            if (!item.isEmpty()) {
                output.add(new ItemStackWithSlot(i, item));
            }
        }
    }

    public void load(final ValueInput.TypedInputList<ItemStackWithSlot> input) {
        this.items.clear();
        for (ItemStackWithSlot item : input) {
            if (item.isValidInContainer(this.items.size())) {
                setItem(item.slot(), item.stack());
            }
        }
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return this.items.size() + EQUIPMENT_SLOT_MAPPING.size();
    }

    @Override // net.minecraft.world.Container
    public boolean isEmpty() {
        Iterator<ItemStack> it = this.items.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        ObjectIterator it2 = EQUIPMENT_SLOT_MAPPING.values().iterator();
        while (it2.hasNext()) {
            EquipmentSlot slot = (EquipmentSlot) it2.next();
            if (!this.equipment.get(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.Container
    public ItemStack getItem(final int slot) {
        if (slot < this.items.size()) {
            return this.items.get(slot);
        }
        EquipmentSlot equipmentSlot = (EquipmentSlot) EQUIPMENT_SLOT_MAPPING.get(slot);
        if (equipmentSlot != null) {
            return this.equipment.get(equipmentSlot);
        }
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.Nameable
    public Component getName() {
        return DEFAULT_NAME;
    }

    public void dropAll() {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack itemStack = this.items.get(i);
            if (!itemStack.isEmpty()) {
                ItemEntity drop = this.player.createItemStackToDrop(itemStack, true, false);
                if (drop != null) {
                    this.player.level().addFreshEntity(drop);
                }
                this.items.set(i, ItemStack.EMPTY);
            }
        }
        this.equipment.dropAll(this.player);
    }

    @Override // net.minecraft.world.Container
    public void setChanged() {
        this.timesChanged++;
    }

    public int getTimesChanged() {
        return this.timesChanged;
    }

    @Override // net.minecraft.world.Container
    public boolean stillValid(final Player player) {
        return true;
    }

    public boolean contains(final ItemStack searchStack) {
        Iterator<ItemStack> it = iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            if (!itemStack.isEmpty() && ItemStack.isSameItemSameComponents(itemStack, searchStack)) {
                return true;
            }
        }
        return false;
    }

    public boolean contains(final TagKey<Item> tag) {
        Iterator<ItemStack> it = iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            if (!itemStack.isEmpty() && itemStack.is((TagKey) tag)) {
                return true;
            }
        }
        return false;
    }

    public boolean contains(final Predicate<ItemStack> predicate) {
        Iterator<ItemStack> it = iterator();
        while (it.hasNext()) {
            ItemStack stack = it.next();
            if (predicate.test(stack)) {
                return true;
            }
        }
        return false;
    }

    public void replaceWith(final Inventory other) {
        for (int i = 0; i < getContainerSize(); i++) {
            setItem(i, other.getItem(i));
        }
        setSelectedSlot(other.getSelectedSlot());
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        this.items.clear();
        this.equipment.clear();
    }

    public void fillStackedContents(final StackedItemContents contents) {
        Iterator<ItemStack> it = this.items.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            contents.accountSimpleStack(itemStack);
        }
    }

    public ItemStack removeFromSelected(final boolean all) {
        ItemStack selectedItem = getSelectedItem();
        if (selectedItem.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return removeItem(this.selected, all ? selectedItem.getCount() : 1);
    }
}
