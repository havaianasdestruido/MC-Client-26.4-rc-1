package net.minecraft.world.inventory;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.HashBasedTable;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.HashedStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.RemoteSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/inventory/AbstractContainerMenu.class */
public abstract class AbstractContainerMenu {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int SLOT_CLICKED_OUTSIDE = -999;
    public static final int CONTAINER_CLICK_PRIMARY = 0;
    public static final int CONTAINER_CLICK_SECONDARY = 1;
    public static final int QUICKCRAFT_TYPE_CHARITABLE = 0;
    public static final int QUICKCRAFT_TYPE_GREEDY = 1;
    public static final int QUICKCRAFT_TYPE_CLONE = 2;
    public static final int QUICKCRAFT_HEADER_START = 0;
    public static final int QUICKCRAFT_HEADER_CONTINUE = 1;
    public static final int QUICKCRAFT_HEADER_END = 2;
    public static final int CARRIED_SLOT_SIZE = Integer.MAX_VALUE;
    public static final int SLOTS_PER_ROW = 9;
    public static final int SLOT_SIZE = 18;
    private int stateId;
    private final MenuType<?> menuType;
    public final int containerId;
    private int quickcraftStatus;
    private ContainerSynchronizer synchronizer;
    private boolean suppressRemoteUpdates;
    private final NonNullList<ItemStack> lastSlots = NonNullList.create();
    public final NonNullList<Slot> slots = NonNullList.create();
    private final List<DataSlot> dataSlots = new ArrayList();
    private ItemStack carried = ItemStack.EMPTY;
    private final NonNullList<RemoteSlot> remoteSlots = NonNullList.create();
    private final IntList remoteDataSlots = new IntArrayList();
    private RemoteSlot remoteCarried = RemoteSlot.PLACEHOLDER;
    private int quickcraftType = -1;
    private final Set<Slot> quickcraftSlots = new HashSet();
    private final List<ContainerListener> containerListeners = new ArrayList();

    public abstract ItemStack quickMoveStack(final Player player, final int slotIndex);

    public abstract boolean stillValid(Player player);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractContainerMenu(final MenuType<?> menuType, final int containerId) {
        this.menuType = menuType;
        this.containerId = containerId;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addInventoryHotbarSlots(final Container inventory, final int left, final int top) {
        for (int x = 0; x < 9; x++) {
            addSlot(new Slot(inventory, x, left + (x * 18), top, Slot.Section.HOTBAR));
        }
    }

    protected void addInventoryExtendedSlots(final Container inventory, final int left, final int top) {
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 9; x++) {
                addSlot(new Slot(inventory, x + ((y + 1) * 9), left + (x * 18), top + (y * 18), Slot.Section.INVENTORY));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addStandardInventorySlots(final Container container, final int left, final int top) {
        addInventoryExtendedSlots(container, left, top);
        addInventoryHotbarSlots(container, left, top + 58);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean stillValid(final ContainerLevelAccess access, final Player player, final Block block) {
        return ((Boolean) access.evaluate(level, pos -> {
            if (!level.getBlockState(pos).is((BlockState) block)) {
                return false;
            }
            return Boolean.valueOf(player.isWithinBlockInteractionRange(pos, 4.0d));
        }, true)).booleanValue();
    }

    public MenuType<?> getType() {
        if (this.menuType == null) {
            throw new UnsupportedOperationException("Unable to construct this menu by type");
        }
        return this.menuType;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void checkContainerSize(final Container container, final int expected) {
        int actual = container.getContainerSize();
        if (actual < expected) {
            throw new IllegalArgumentException("Container size " + actual + " is smaller than expected " + expected);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void checkContainerDataCount(final ContainerData data, final int expected) {
        int actual = data.getCount();
        if (actual < expected) {
            throw new IllegalArgumentException("Container data count " + actual + " is smaller than expected " + expected);
        }
    }

    public boolean isValidSlotIndex(final int slotIndex) {
        return slotIndex == -1 || slotIndex == -999 || slotIndex < this.slots.size();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Slot addSlot(final Slot slot) {
        slot.index = this.slots.size();
        this.slots.add(slot);
        this.lastSlots.add(ItemStack.EMPTY);
        this.remoteSlots.add(this.synchronizer != null ? this.synchronizer.createSlot() : RemoteSlot.PLACEHOLDER);
        return slot;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public DataSlot addDataSlot(final DataSlot dataSlot) {
        this.dataSlots.add(dataSlot);
        this.remoteDataSlots.add(0);
        return dataSlot;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addDataSlots(final ContainerData container) {
        for (int i = 0; i < container.getCount(); i++) {
            addDataSlot(DataSlot.forContainer(container, i));
        }
    }

    public void addSlotListener(final ContainerListener listener) {
        if (this.containerListeners.contains(listener)) {
            return;
        }
        this.containerListeners.add(listener);
        broadcastChanges();
    }

    public void setSynchronizer(final ContainerSynchronizer synchronizer) {
        this.synchronizer = synchronizer;
        this.remoteCarried = synchronizer.createSlot();
        this.remoteSlots.replaceAll(ignored -> {
            return synchronizer.createSlot();
        });
        sendAllDataToRemote();
    }

    public void sendAllDataToRemote() {
        List<ItemStack> itemsToSend = new ArrayList<>(this.slots.size());
        int slotsSize = this.slots.size();
        for (int i = 0; i < slotsSize; i++) {
            ItemStack slotContents = this.slots.get(i).getItem();
            itemsToSend.add(slotContents.copy());
            this.remoteSlots.get(i).force(slotContents);
        }
        ItemStack carried = getCarried();
        this.remoteCarried.force(carried);
        int slotsSize2 = this.dataSlots.size();
        for (int i2 = 0; i2 < slotsSize2; i2++) {
            this.remoteDataSlots.set(i2, this.dataSlots.get(i2).get());
        }
        if (this.synchronizer != null) {
            this.synchronizer.sendInitialData(this, itemsToSend, carried.copy(), this.remoteDataSlots.toIntArray());
        }
    }

    public void removeSlotListener(final ContainerListener listener) {
        this.containerListeners.remove(listener);
    }

    public NonNullList<ItemStack> getItems() {
        NonNullList<ItemStack> itemStacks = NonNullList.create();
        Iterator<Slot> it = this.slots.iterator();
        while (it.hasNext()) {
            Slot slot = it.next();
            itemStacks.add(slot.getItem());
        }
        return itemStacks;
    }

    public void broadcastChanges() {
        for (int i = 0; i < this.slots.size(); i++) {
            ItemStack current = this.slots.get(i).getItem();
            Objects.requireNonNull(current);
            Supplier memoize = Suppliers.memoize(this::copy);
            triggerSlotListeners(i, current, memoize);
            synchronizeSlotToRemote(i, current, memoize);
        }
        synchronizeCarriedToRemote();
        for (int i2 = 0; i2 < this.dataSlots.size(); i2++) {
            DataSlot current2 = this.dataSlots.get(i2);
            int currentValue = current2.get();
            if (current2.checkAndClearUpdateFlag()) {
                updateDataSlotListeners(i2, currentValue);
            }
            synchronizeDataSlotToRemote(i2, currentValue);
        }
    }

    public void broadcastFullState() {
        for (int i = 0; i < this.slots.size(); i++) {
            ItemStack current = this.slots.get(i).getItem();
            Objects.requireNonNull(current);
            triggerSlotListeners(i, current, this::copy);
        }
        for (int i2 = 0; i2 < this.dataSlots.size(); i2++) {
            DataSlot current2 = this.dataSlots.get(i2);
            if (current2.checkAndClearUpdateFlag()) {
                updateDataSlotListeners(i2, current2.get());
            }
        }
        sendAllDataToRemote();
    }

    private void updateDataSlotListeners(final int id, final int currentValue) {
        for (ContainerListener containerListener : this.containerListeners) {
            containerListener.dataChanged(this, id, currentValue);
        }
    }

    private void triggerSlotListeners(final int i, final ItemStack current, final java.util.function.Supplier<ItemStack> currentCopy) {
        ItemStack localExpected = this.lastSlots.get(i);
        if (!ItemStack.matches(localExpected, current)) {
            ItemStack newItem = currentCopy.get();
            this.lastSlots.set(i, newItem);
            for (ContainerListener containerListener : this.containerListeners) {
                containerListener.slotChanged(this, i, newItem);
            }
        }
    }

    private void synchronizeSlotToRemote(final int i, final ItemStack current, final java.util.function.Supplier<ItemStack> currentCopy) {
        if (this.suppressRemoteUpdates) {
            return;
        }
        RemoteSlot remoteExpected = this.remoteSlots.get(i);
        if (!remoteExpected.matches(current)) {
            remoteExpected.force(current);
            if (this.synchronizer != null) {
                this.synchronizer.sendSlotChange(this, i, currentCopy.get());
            }
        }
    }

    private void synchronizeDataSlotToRemote(final int i, final int current) {
        if (this.suppressRemoteUpdates) {
            return;
        }
        int remoteExpected = this.remoteDataSlots.getInt(i);
        if (remoteExpected != current) {
            this.remoteDataSlots.set(i, current);
            if (this.synchronizer != null) {
                this.synchronizer.sendDataChange(this, i, current);
            }
        }
    }

    private void synchronizeCarriedToRemote() {
        if (this.suppressRemoteUpdates) {
            return;
        }
        ItemStack carriedItem = getCarried();
        if (!this.remoteCarried.matches(carriedItem)) {
            this.remoteCarried.force(carriedItem);
            if (this.synchronizer != null) {
                this.synchronizer.sendCarriedChange(this, carriedItem.copy());
            }
        }
    }

    public void setRemoteSlot(final int slot, final ItemStack itemStack) {
        this.remoteSlots.get(slot).force(itemStack);
    }

    public void setRemoteSlotUnsafe(final int slot, final HashedStack itemStack) {
        if (slot < 0 || slot >= this.remoteSlots.size()) {
            LOGGER.debug("Incorrect slot index: {} available slots: {}", Integer.valueOf(slot), Integer.valueOf(this.remoteSlots.size()));
        } else {
            this.remoteSlots.get(slot).receive(itemStack);
        }
    }

    public void setRemoteCarried(final HashedStack carriedItem) {
        this.remoteCarried.receive(carriedItem);
    }

    public boolean clickMenuButton(final Player player, final int buttonId) {
        return false;
    }

    public Slot getSlot(final int index) {
        return this.slots.get(index);
    }

    public void setSelectedBundleItemIndex(final int slotIndex, final int selectedItemIndex) {
        if (slotIndex >= 0 && slotIndex < this.slots.size()) {
            ItemStack itemStack = this.slots.get(slotIndex).getItem();
            BundleItem.toggleSelectedItem(itemStack, selectedItemIndex);
        }
    }

    public void clicked(final int slotIndex, final int buttonNum, final ContainerInput containerInput, final Player player) {
        try {
            doClick(slotIndex, buttonNum, containerInput, player);
        } catch (Exception e) {
            CrashReport report = CrashReport.forThrowable(e, "Container click");
            CrashReportCategory category = report.addCategory("Click info");
            category.setDetail("Menu Type", () -> {
                return this.menuType != null ? BuiltInRegistries.MENU.getKey(this.menuType).toString() : "<no type>";
            });
            category.setDetail("Menu Class", () -> {
                return getClass().getCanonicalName();
            });
            category.setDetail("Slot Count", Integer.valueOf(this.slots.size()));
            category.setDetail("Slot", Integer.valueOf(slotIndex));
            category.setDetail("Button", Integer.valueOf(buttonNum));
            category.setDetail("Type", containerInput);
            throw new ReportedException(report);
        }
    }

    private void doClick(final int slotIndex, final int buttonNum, final ContainerInput containerInput, final Player player) {
        Inventory inventory = player.getInventory();
        if (containerInput == ContainerInput.QUICK_CRAFT) {
            int expectedStatus = this.quickcraftStatus;
            this.quickcraftStatus = getQuickcraftHeader(buttonNum);
            if ((expectedStatus != 1 || this.quickcraftStatus != 2) && expectedStatus != this.quickcraftStatus) {
                resetQuickCraft();
            } else if (getCarried().isEmpty()) {
                resetQuickCraft();
            } else if (this.quickcraftStatus == 0) {
                this.quickcraftType = getQuickcraftType(buttonNum);
                if (isValidQuickcraftType(this.quickcraftType, player)) {
                    this.quickcraftStatus = 1;
                    this.quickcraftSlots.clear();
                    return;
                }
                resetQuickCraft();
            } else if (this.quickcraftStatus == 1) {
                Slot slot = this.slots.get(slotIndex);
                ItemStack carriedItemStack = getCarried();
                if (canItemQuickReplace(slot, carriedItemStack, true) && slot.mayPlace(carriedItemStack)) {
                    if ((this.quickcraftType == 2 || carriedItemStack.getCount() > this.quickcraftSlots.size()) && canDragTo(slot)) {
                        this.quickcraftSlots.add(slot);
                    }
                }
            } else if (this.quickcraftStatus == 2) {
                if (!this.quickcraftSlots.isEmpty()) {
                    if (this.quickcraftSlots.size() == 1) {
                        int slot2 = this.quickcraftSlots.iterator().next().index;
                        resetQuickCraft();
                        doClick(slot2, this.quickcraftType, ContainerInput.PICKUP, player);
                        return;
                    }
                    ItemStack source = getCarried().copy();
                    if (source.isEmpty()) {
                        resetQuickCraft();
                        return;
                    }
                    int remaining = getCarried().getCount();
                    for (Slot slot3 : this.quickcraftSlots) {
                        ItemStack carriedItemStack2 = getCarried();
                        if (slot3 != null && canItemQuickReplace(slot3, carriedItemStack2, true) && slot3.mayPlace(carriedItemStack2) && (this.quickcraftType == 2 || carriedItemStack2.getCount() >= this.quickcraftSlots.size())) {
                            if (canDragTo(slot3)) {
                                int carry = slot3.hasItem() ? slot3.getItem().getCount() : 0;
                                int maxSize = Math.min(source.getMaxStackSize(), slot3.getMaxStackSize(source));
                                int newCount = Math.min(getQuickCraftPlaceCount(this.quickcraftSlots.size(), this.quickcraftType, source) + carry, maxSize);
                                remaining -= newCount - carry;
                                slot3.setByPlayer(source.copyWithCount(newCount));
                            }
                        }
                    }
                    source.setCount(remaining);
                    setCarried(source);
                }
                resetQuickCraft();
            } else {
                resetQuickCraft();
            }
        } else if (this.quickcraftStatus != 0) {
            resetQuickCraft();
        } else if ((containerInput == ContainerInput.PICKUP || containerInput == ContainerInput.QUICK_MOVE) && isContainerClickButton(buttonNum)) {
            ClickAction clickAction = getClickAction(buttonNum);
            if (slotIndex == -999) {
                if (!getCarried().isEmpty()) {
                    if (clickAction == ClickAction.PRIMARY) {
                        player.drop(getCarried(), true, Prediction.PREDICTED);
                        setCarried(ItemStack.EMPTY);
                        return;
                    }
                    player.drop(getCarried().split(1), true, Prediction.PREDICTED);
                }
            } else if (containerInput == ContainerInput.QUICK_MOVE) {
                if (slotIndex < 0) {
                    return;
                }
                Slot slot4 = this.slots.get(slotIndex);
                if (!slot4.mayPickup(player)) {
                    return;
                }
                ItemStack quickMoveStack = quickMoveStack(player, slotIndex);
                while (true) {
                    ItemStack clicked = quickMoveStack;
                    if (!clicked.isEmpty() && ItemStack.isSameItem(slot4.getItem(), clicked)) {
                        quickMoveStack = quickMoveStack(player, slotIndex);
                    } else {
                        return;
                    }
                }
            } else if (slotIndex >= 0) {
                Slot slot5 = this.slots.get(slotIndex);
                ItemStack clicked2 = slot5.getItem();
                ItemStack carried = getCarried();
                player.updateTutorialInventoryAction(carried, slot5.getItem(), clickAction);
                if (!tryItemClickBehaviourOverride(player, clickAction, slot5, clicked2, carried)) {
                    if (clicked2.isEmpty()) {
                        if (!carried.isEmpty()) {
                            int amount = clickAction == ClickAction.PRIMARY ? carried.getCount() : 1;
                            setCarried(slot5.safeInsert(carried, amount));
                        }
                    } else if (slot5.mayPickup(player)) {
                        if (carried.isEmpty()) {
                            int amount2 = clickAction == ClickAction.PRIMARY ? clicked2.getCount() : (clicked2.getCount() + 1) / 2;
                            Optional<ItemStack> newCarried = slot5.tryRemove(amount2, Integer.MAX_VALUE, player);
                            newCarried.ifPresent(itemsTaken -> {
                                setCarried(itemsTaken);
                                slot5.onTake(player, itemsTaken);
                            });
                        } else if (slot5.mayPlace(carried)) {
                            if (ItemStack.isSameItemSameComponents(clicked2, carried)) {
                                int amount3 = clickAction == ClickAction.PRIMARY ? carried.getCount() : 1;
                                setCarried(slot5.safeInsert(carried, amount3));
                            } else if (carried.getCount() <= slot5.getMaxStackSize(carried)) {
                                setCarried(clicked2);
                                slot5.setByPlayer(carried);
                            }
                        } else if (ItemStack.isSameItemSameComponents(clicked2, carried)) {
                            Optional<ItemStack> newCarried2 = slot5.tryRemove(clicked2.getCount(), carried.getMaxStackSize() - carried.getCount(), player);
                            newCarried2.ifPresent(itemsTaken2 -> {
                                carried.grow(itemsTaken2.getCount());
                                slot5.onTake(player, itemsTaken2);
                            });
                        }
                    }
                }
                slot5.setChanged();
            }
        } else if (containerInput == ContainerInput.SWAP && ((buttonNum >= 0 && buttonNum < 9) || buttonNum == 40)) {
            ItemStack source2 = inventory.getItem(buttonNum);
            Slot target = this.slots.get(slotIndex);
            ItemStack targetItemStack = target.getItem();
            if (!source2.isEmpty() || !targetItemStack.isEmpty()) {
                if (source2.isEmpty()) {
                    if (target.mayPickup(player)) {
                        inventory.setItem(buttonNum, targetItemStack);
                        target.onSwapCraft(targetItemStack.getCount());
                        target.setByPlayer(ItemStack.EMPTY);
                        target.onTake(player, targetItemStack);
                    }
                } else if (targetItemStack.isEmpty()) {
                    if (target.mayPlace(source2)) {
                        int maxStackSize = target.getMaxStackSize(source2);
                        if (source2.getCount() > maxStackSize) {
                            target.setByPlayer(source2.split(maxStackSize));
                            return;
                        }
                        inventory.setItem(buttonNum, ItemStack.EMPTY);
                        target.setByPlayer(source2);
                    }
                } else if (target.mayPickup(player) && target.mayPlace(source2)) {
                    int maxStackSize2 = target.getMaxStackSize(source2);
                    if (source2.getCount() > maxStackSize2) {
                        target.setByPlayer(source2.split(maxStackSize2));
                        target.onTake(player, targetItemStack);
                        if (!inventory.add(targetItemStack)) {
                            player.drop(targetItemStack, true, Prediction.PREDICTED);
                            return;
                        }
                        return;
                    }
                    inventory.setItem(buttonNum, targetItemStack);
                    target.setByPlayer(source2);
                    target.onTake(player, targetItemStack);
                }
            }
        } else if (containerInput == ContainerInput.CLONE && player.hasInfiniteMaterials() && getCarried().isEmpty() && slotIndex >= 0) {
            Slot slot6 = this.slots.get(slotIndex);
            if (slot6.hasItem()) {
                setCarried(slot6.safeClone(player));
            }
        } else if (containerInput == ContainerInput.THROW && getCarried().isEmpty() && slotIndex >= 0) {
            Slot slot7 = this.slots.get(slotIndex);
            int amount4 = buttonNum == 0 ? 1 : slot7.getItem().getCount();
            if (!player.canDropItems()) {
                return;
            }
            ItemStack itemStack = slot7.safeTake(amount4, Integer.MAX_VALUE, player);
            player.drop(itemStack, true, Prediction.PREDICTED);
            player.handleCreativeModeItemDrop(itemStack);
            if (buttonNum == 1) {
                while (!itemStack.isEmpty() && ItemStack.isSameItem(slot7.getItem(), itemStack) && player.canDropItems()) {
                    itemStack = slot7.safeTake(amount4, Integer.MAX_VALUE, player);
                    player.drop(itemStack, true, Prediction.PREDICTED);
                    player.handleCreativeModeItemDrop(itemStack);
                }
            }
        } else if (containerInput == ContainerInput.PICKUP_ALL && slotIndex >= 0) {
            Slot slot8 = this.slots.get(slotIndex);
            ItemStack carried2 = getCarried();
            if (carried2.isEmpty()) {
                return;
            }
            if (!slot8.hasItem() || !slot8.mayPickup(player)) {
                int start = buttonNum == 0 ? 0 : this.slots.size() - 1;
                int step = buttonNum == 0 ? 1 : -1;
                for (int pass = 0; pass < 2; pass++) {
                    int i = start;
                    while (true) {
                        int i2 = i;
                        if (i2 >= 0 && i2 < this.slots.size() && carried2.getCount() < carried2.getMaxStackSize()) {
                            Slot target2 = this.slots.get(i2);
                            if (target2.hasItem() && canItemQuickReplace(target2, carried2, true) && target2.mayPickup(player) && canTakeItemForPickAll(carried2, target2)) {
                                ItemStack itemStack2 = target2.getItem();
                                if (pass != 0 || itemStack2.getCount() != itemStack2.getMaxStackSize()) {
                                    ItemStack removed = target2.safeTake(itemStack2.getCount(), carried2.getMaxStackSize() - carried2.getCount(), player);
                                    carried2.grow(removed.getCount());
                                }
                            }
                            i = i2 + step;
                        }
                    }
                }
            }
        }
    }

    private static boolean isContainerClickButton(final int buttonNum) {
        return buttonNum == 0 || buttonNum == 1;
    }

    private static ClickAction getClickAction(final int buttonNum) {
        switch (buttonNum) {
            case 0:
                return ClickAction.PRIMARY;
            case 1:
                return ClickAction.SECONDARY;
            default:
                throw new IllegalArgumentException("Not a container click button: " + buttonNum);
        }
    }

    private boolean tryItemClickBehaviourOverride(final Player player, final ClickAction clickAction, final Slot slot, final ItemStack clicked, final ItemStack carried) {
        FeatureFlagSet enabledFeatures = player.level().enabledFeatures();
        if (carried.isItemEnabled(enabledFeatures) && carried.overrideStackedOnOther(slot, clickAction, player)) {
            return true;
        }
        return clicked.isItemEnabled(enabledFeatures) && clicked.overrideOtherStackedOnMe(carried, slot, clickAction, player, createCarriedSlotAccess());
    }

    private SlotAccess createCarriedSlotAccess() {
        return new SlotAccess(this) { // from class: net.minecraft.world.inventory.AbstractContainerMenu.1
            final /* synthetic */ AbstractContainerMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.entity.SlotAccess
            public ItemStack get() {
                return this.this$0.getCarried();
            }

            @Override // net.minecraft.world.entity.SlotAccess
            public boolean set(final ItemStack itemStack) {
                this.this$0.setCarried(itemStack);
                return true;
            }
        };
    }

    public boolean canTakeItemForPickAll(final ItemStack carried, final Slot target) {
        return true;
    }

    public void removed(final Player player) {
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ItemStack carried = getCarried();
        if (!carried.isEmpty()) {
            dropOrPlaceInInventory(player, carried);
            setCarried(ItemStack.EMPTY);
        }
    }

    private static void dropOrPlaceInInventory(final Player player, final ItemStack carried) {
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer serverPlayer = (ServerPlayer) player;
        boolean playerRemovedNotChangingDimension = serverPlayer.isRemoved() && serverPlayer.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION;
        if (playerRemovedNotChangingDimension || serverPlayer.hasDisconnected()) {
            serverPlayer.drop(carried, false, Prediction.SERVER_ONLY);
        } else {
            serverPlayer.getInventory().placeItemBackInInventory(carried, Prediction.SERVER_ONLY);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void clearContainer(final Player player, final Container container) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            dropOrPlaceInInventory(player, container.removeItemNoUpdate(i));
        }
    }

    public void slotsChanged(final Container container) {
        broadcastChanges();
    }

    public void setItem(final int slot, final int stateId, final ItemStack itemStack) {
        getSlot(slot).set(itemStack);
        this.stateId = stateId;
    }

    public void initializeContents(final int stateId, final List<ItemStack> items, final ItemStack carried) {
        for (int i = 0; i < items.size(); i++) {
            getSlot(i).set(items.get(i));
        }
        this.carried = carried;
        this.stateId = stateId;
    }

    public void setData(final int id, final int value) {
        this.dataSlots.get(id).set(value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Removed duplicated region for block: B:22:0x0074  */
    /* JADX WARN: Removed duplicated region for block: B:23:0x008b  */
    /* JADX WARN: Removed duplicated region for block: B:58:0x00bb A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:60:0x00b5 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:67:0x0142 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:68:0x013c A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean moveItemStackTo(final net.minecraft.world.item.ItemStack r6, final int r7, final int r8, final boolean r9) {
        /*
            Method dump skipped, instructions count: 331
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.inventory.AbstractContainerMenu.moveItemStackTo(net.minecraft.world.item.ItemStack, int, int, boolean):boolean");
    }

    public static int getQuickcraftType(final int mask) {
        return (mask >> 2) & 3;
    }

    public static int getQuickcraftHeader(final int mask) {
        return mask & 3;
    }

    public static int getQuickcraftMask(final int header, final int type) {
        return (header & 3) | ((type & 3) << 2);
    }

    public static boolean isValidQuickcraftType(final int type, final Player player) {
        if (type == 0 || type == 1) {
            return true;
        }
        if (type == 2 && player.hasInfiniteMaterials()) {
            return true;
        }
        return false;
    }

    protected void resetQuickCraft() {
        this.quickcraftStatus = 0;
        this.quickcraftSlots.clear();
    }

    public static boolean canItemQuickReplace(final Slot slot, final ItemStack itemStack, final boolean ignoreSize) {
        boolean slotIsEmpty = slot == null || !slot.hasItem();
        if (slotIsEmpty || !ItemStack.isSameItemSameComponents(itemStack, slot.getItem())) {
            return slotIsEmpty;
        }
        return slot.getItem().getCount() + (ignoreSize ? 0 : itemStack.getCount()) <= itemStack.getMaxStackSize();
    }

    public static int getQuickCraftPlaceCount(final int quickCraftSlotsSize, final int quickCraftingType, final ItemStack itemStack) {
        switch (quickCraftingType) {
            case 0:
                return Mth.floor(itemStack.getCount() / quickCraftSlotsSize);
            case 1:
                return 1;
            case 2:
                return itemStack.getMaxStackSize();
            default:
                return itemStack.getCount();
        }
    }

    public boolean canDragTo(final Slot slot) {
        return true;
    }

    public static int getRedstoneSignalFromBlockEntity(final BlockEntity blockEntity) {
        if (blockEntity instanceof Container) {
            Container container = (Container) blockEntity;
            return getRedstoneSignalFromContainer(container);
        }
        return 0;
    }

    public static int getRedstoneSignalFromContainer(final Container container) {
        if (container == null) {
            return 0;
        }
        float totalPercent = 0.0f;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack itemStack = container.getItem(i);
            if (!itemStack.isEmpty()) {
                totalPercent += itemStack.getCount() / container.getMaxStackSize(itemStack);
            }
        }
        return Mth.lerpDiscrete(totalPercent / container.getContainerSize(), 0, 15);
    }

    public void setCarried(final ItemStack carried) {
        this.carried = carried;
    }

    public ItemStack getCarried() {
        return this.carried;
    }

    public void suppressRemoteUpdates() {
        this.suppressRemoteUpdates = true;
    }

    public void resumeRemoteUpdates() {
        this.suppressRemoteUpdates = false;
    }

    public void transferState(final AbstractContainerMenu otherContainer) {
        HashBasedTable create = HashBasedTable.create();
        for (int slotIndex = 0; slotIndex < otherContainer.slots.size(); slotIndex++) {
            Slot slot = otherContainer.slots.get(slotIndex);
            create.put(slot.container, Integer.valueOf(slot.getContainerSlot()), Integer.valueOf(slotIndex));
        }
        for (int slotIndex2 = 0; slotIndex2 < this.slots.size(); slotIndex2++) {
            Slot slot2 = this.slots.get(slotIndex2);
            Integer otherSlotIndex = (Integer) create.get(slot2.container, Integer.valueOf(slot2.getContainerSlot()));
            if (otherSlotIndex != null) {
                this.lastSlots.set(slotIndex2, otherContainer.lastSlots.get(otherSlotIndex.intValue()));
                RemoteSlot sourceRemoteSlot = otherContainer.remoteSlots.get(otherSlotIndex.intValue());
                RemoteSlot targetRemoteSlot = this.remoteSlots.get(slotIndex2);
                if (sourceRemoteSlot instanceof RemoteSlot.Synchronized) {
                    RemoteSlot.Synchronized synchronizedSource = (RemoteSlot.Synchronized) sourceRemoteSlot;
                    if (targetRemoteSlot instanceof RemoteSlot.Synchronized) {
                        RemoteSlot.Synchronized synchronizedTarget = (RemoteSlot.Synchronized) targetRemoteSlot;
                        synchronizedTarget.copyFrom(synchronizedSource);
                    }
                }
            }
        }
    }

    public OptionalInt findSlot(final Container inventory, final int slotIndex) {
        for (int i = 0; i < this.slots.size(); i++) {
            Slot slot = this.slots.get(i);
            if (slot.container == inventory && slotIndex == slot.getContainerSlot()) {
                return OptionalInt.of(i);
            }
        }
        return OptionalInt.empty();
    }

    public int getStateId() {
        return this.stateId;
    }

    public int incrementStateId() {
        this.stateId = (this.stateId + 1) & 32767;
        return this.stateId;
    }
}
