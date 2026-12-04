package net.minecraft.world.inventory;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Objects;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/inventory/GrindstoneMenu.class */
public class GrindstoneMenu extends AbstractContainerMenu {
    public static final int MAX_NAME_LENGTH = 35;
    public static final int INPUT_SLOT = 0;
    public static final int ADDITIONAL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    private static final int INV_SLOT_START = 3;
    private static final int INV_SLOT_END = 30;
    private static final int USE_ROW_SLOT_START = 30;
    private static final int USE_ROW_SLOT_END = 39;
    private final Container resultSlots;
    private final Container repairSlots;
    private final ContainerLevelAccess access;

    public GrindstoneMenu(final int containerId, final Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public GrindstoneMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
        super(MenuType.GRINDSTONE, containerId);
        this.resultSlots = new ResultContainer();
        this.repairSlots = new SimpleContainer(this, 2) { // from class: net.minecraft.world.inventory.GrindstoneMenu.1
            final /* synthetic */ GrindstoneMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.SimpleContainer, net.minecraft.world.Container
            public void setChanged() {
                super.setChanged();
                this.this$0.slotsChanged(this);
            }
        };
        this.access = access;
        addSlot(new Slot(this, this.repairSlots, 0, 49, 19, Slot.Section.INPUT) { // from class: net.minecraft.world.inventory.GrindstoneMenu.2
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return itemStack.isDamageableItem() || EnchantmentHelper.hasAnyEnchantments(itemStack);
            }
        });
        addSlot(new Slot(this, this.repairSlots, 1, 49, 40, Slot.Section.INPUT) { // from class: net.minecraft.world.inventory.GrindstoneMenu.3
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return itemStack.isDamageableItem() || EnchantmentHelper.hasAnyEnchantments(itemStack);
            }
        });
        addSlot(new Slot(this, this.resultSlots, 2, SharedConstants.DATA_PACK_FORMAT_MAJOR, 34, Slot.Section.RESULT) { // from class: net.minecraft.world.inventory.GrindstoneMenu.4
            final /* synthetic */ GrindstoneMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return false;
            }

            @Override // net.minecraft.world.inventory.Slot
            public void onTake(final Player player, final ItemStack carried) {
                access.execute(level, pos -> {
                    if (level instanceof ServerLevel) {
                        ServerLevel serverLevel = (ServerLevel) level;
                        ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), getExperienceAmount(level));
                    }
                    level.levelEvent(LevelEvent.SOUND_GRINDSTONE_USED, pos, 0);
                });
                this.this$0.repairSlots.setItem(0, ItemStack.EMPTY);
                this.this$0.repairSlots.setItem(1, ItemStack.EMPTY);
            }

            private int getExperienceAmount(final Level level) {
                int amount = 0 + getExperienceFromItem(this.this$0.repairSlots.getItem(0)) + getExperienceFromItem(this.this$0.repairSlots.getItem(1));
                if (amount > 0) {
                    int halfAmount = (int) Math.ceil(amount / 2.0d);
                    return halfAmount + level.getRandom().nextInt(halfAmount);
                }
                return 0;
            }

            private int getExperienceFromItem(final ItemStack item) {
                int amount = 0;
                ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(item);
                for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
                    Holder<Enchantment> enchant = (Holder) entry.getKey();
                    int lvl = entry.getIntValue();
                    if (!enchant.is(EnchantmentTags.CURSE)) {
                        amount += enchant.value().getMinCost(lvl);
                    }
                }
                return amount;
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void slotsChanged(final Container container) {
        super.slotsChanged(container);
        if (container == this.repairSlots) {
            createResult();
        }
    }

    private void createResult() {
        this.resultSlots.setItem(0, computeResult(this.repairSlots.getItem(0), this.repairSlots.getItem(1)));
        broadcastChanges();
    }

    private ItemStack computeResult(final ItemStack input, final ItemStack additional) {
        boolean hasAnItem = (input.isEmpty() && additional.isEmpty()) ? false : true;
        if (!hasAnItem) {
            return ItemStack.EMPTY;
        }
        if (input.getCount() > 1 || additional.getCount() > 1) {
            return ItemStack.EMPTY;
        }
        boolean hasBothItems = (input.isEmpty() || additional.isEmpty()) ? false : true;
        if (!hasBothItems) {
            ItemStack item = !input.isEmpty() ? input : additional;
            if (!EnchantmentHelper.hasAnyEnchantments(item)) {
                return ItemStack.EMPTY;
            }
            return removeNonCursesFrom(item.copy());
        }
        return mergeItems(input, additional);
    }

    private ItemStack mergeItems(final ItemStack input, final ItemStack additional) {
        if (!input.is((ItemStack) additional.getItem())) {
            return ItemStack.EMPTY;
        }
        int durability = Math.max(input.getMaxDamage(), additional.getMaxDamage());
        int remaining1 = input.getMaxDamage() - input.getDamageValue();
        int remaining2 = additional.getMaxDamage() - additional.getDamageValue();
        int remaining = remaining1 + remaining2 + ((durability * 5) / 100);
        int count = 1;
        if (!input.isDamageableItem()) {
            if (input.getMaxStackSize() < 2 || !ItemStack.matches(input, additional)) {
                return ItemStack.EMPTY;
            }
            count = 2;
        }
        ItemStack newItem = input.copyWithCount(count);
        if (newItem.isDamageableItem()) {
            newItem.set(DataComponents.MAX_DAMAGE, Integer.valueOf(durability));
            newItem.setDamageValue(Math.max(durability - remaining, 0));
        }
        mergeEnchantsFrom(newItem, additional);
        return removeNonCursesFrom(newItem);
    }

    private void mergeEnchantsFrom(final ItemStack target, final ItemStack source) {
        EnchantmentHelper.updateEnchantments(target, newEnchantments -> {
            ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(source);
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
                Holder<Enchantment> enchant = (Holder) entry.getKey();
                if (!enchant.is(EnchantmentTags.CURSE) || newEnchantments.getLevel(enchant) == 0) {
                    newEnchantments.upgrade(enchant, entry.getIntValue());
                }
            }
        });
    }

    private ItemStack removeNonCursesFrom(ItemStack item) {
        ItemEnchantments newEnchantments = EnchantmentHelper.updateEnchantments(item, enchantments -> {
            enchantments.removeIf(enchantment -> {
                return !enchantment.is(EnchantmentTags.CURSE);
            });
        });
        if (item.is((ItemStack) Items.ENCHANTED_BOOK) && newEnchantments.isEmpty()) {
            item = item.transmuteCopy(Items.BOOK);
        }
        int repairCost = 0;
        for (int i = 0; i < newEnchantments.size(); i++) {
            repairCost = AnvilMenu.calculateIncreasedRepairCost(repairCost);
        }
        item.set(DataComponents.REPAIR_COST, Integer.valueOf(repairCost));
        return item;
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void removed(final Player player) {
        super.removed(player);
        this.access.execute(level, pos -> {
            clearContainer(player, this.repairSlots);
        });
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean stillValid(final Player player) {
        return stillValid(this.access, player, Blocks.GRINDSTONE);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack item = slot.getItem();
            clicked = item.copy();
            ItemStack input = this.repairSlots.getItem(0);
            ItemStack additional = this.repairSlots.getItem(1);
            if (slotIndex == 2) {
                if (!moveItemStackTo(item, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, clicked);
            } else if (slotIndex == 0 || slotIndex == 1) {
                if (!moveItemStackTo(item, 3, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (input.isEmpty() || additional.isEmpty()) {
                if (!moveItemStackTo(item, 0, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 3 && slotIndex < 30) {
                if (!moveItemStackTo(item, 30, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 30 && slotIndex < 39 && !moveItemStackTo(item, 3, 30, false)) {
                return ItemStack.EMPTY;
            }
            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (item.getCount() == clicked.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, item);
        }
        return clicked;
    }
}
