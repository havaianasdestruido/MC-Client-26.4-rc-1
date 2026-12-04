package net.minecraft.world.inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.DevUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;

/* loaded from: client (1).jar:net/minecraft/world/inventory/EnchantmentMenu.class */
public class EnchantmentMenu extends AbstractContainerMenu {
    private static final Identifier EMPTY_SLOT_LAPIS_LAZULI = Identifier.withDefaultNamespace("container/slot/lapis_lazuli");
    private final Container enchantSlots;
    private final ContainerLevelAccess access;
    private final RandomSource random;
    private final DataSlot enchantmentSeed;
    public final int[] costs;
    public final int[] enchantClue;
    public final int[] levelClue;

    public EnchantmentMenu(final int containerId, final Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public EnchantmentMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
        super(MenuType.ENCHANTMENT, containerId);
        this.enchantSlots = new SimpleContainer(this, 2) { // from class: net.minecraft.world.inventory.EnchantmentMenu.1
            final /* synthetic */ EnchantmentMenu this$0;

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
        this.random = RandomSource.create();
        this.enchantmentSeed = DataSlot.standalone();
        this.costs = new int[3];
        this.enchantClue = new int[]{-1, -1, -1};
        this.levelClue = new int[]{-1, -1, -1};
        this.access = access;
        addSlot(new Slot(this, this.enchantSlots, 0, 15, 47, Slot.Section.INPUT) { // from class: net.minecraft.world.inventory.EnchantmentMenu.2
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public int getMaxStackSize() {
                return 1;
            }
        });
        addSlot(new Slot(this, this.enchantSlots, 1, 35, 47, Slot.Section.INPUT) { // from class: net.minecraft.world.inventory.EnchantmentMenu.3
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return itemStack.is((ItemStack) Items.LAPIS_LAZULI);
            }

            @Override // net.minecraft.world.inventory.Slot
            public Identifier getNoItemIcon() {
                return EnchantmentMenu.EMPTY_SLOT_LAPIS_LAZULI;
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlot(DataSlot.shared(this.costs, 0));
        addDataSlot(DataSlot.shared(this.costs, 1));
        addDataSlot(DataSlot.shared(this.costs, 2));
        addDataSlot(this.enchantmentSeed).set(inventory.player.getEnchantmentSeed());
        addDataSlot(DataSlot.shared(this.enchantClue, 0));
        addDataSlot(DataSlot.shared(this.enchantClue, 1));
        addDataSlot(DataSlot.shared(this.enchantClue, 2));
        addDataSlot(DataSlot.shared(this.levelClue, 0));
        addDataSlot(DataSlot.shared(this.levelClue, 1));
        addDataSlot(DataSlot.shared(this.levelClue, 2));
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void slotsChanged(final Container container) {
        if (container == this.enchantSlots) {
            ItemStack itemStack = container.getItem(0);
            if (itemStack.isEmpty() || !itemStack.isEnchantable()) {
                for (int i = 0; i < 3; i++) {
                    this.costs[i] = 0;
                    this.enchantClue[i] = -1;
                    this.levelClue[i] = -1;
                }
                return;
            }
            this.access.execute(level, pos -> {
                IdMap<Holder<Enchantment>> holders = level.registryAccess().lookupOrThrow((ResourceKey) Registries.ENCHANTMENT).asHolderIdMap();
                int bookcases = 0;
                for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
                    if (EnchantingTableBlock.isValidBookShelf(level, pos, offset)) {
                        bookcases++;
                    }
                }
                this.random.setSeed(this.enchantmentSeed.get());
                for (int i2 = 0; i2 < 3; i2++) {
                    this.costs[i2] = EnchantmentHelper.getEnchantmentCost(this.random, i2, bookcases, itemStack);
                    this.enchantClue[i2] = -1;
                    this.levelClue[i2] = -1;
                    if (this.costs[i2] < i2 + 1) {
                        this.costs[i2] = 0;
                    }
                }
                for (int i3 = 0; i3 < 3; i3++) {
                    if (this.costs[i3] > 0) {
                        List<EnchantmentInstance> list = getEnchantmentList(level.registryAccess(), itemStack, i3, this.costs[i3]);
                        if (!list.isEmpty()) {
                            EnchantmentInstance ench = list.get(this.random.nextInt(list.size()));
                            this.enchantClue[i3] = holders.getId(ench.enchantment());
                            this.levelClue[i3] = ench.level();
                        }
                    }
                }
                broadcastChanges();
            });
        }
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean clickMenuButton(final Player player, final int buttonId) {
        if (buttonId < 0 || buttonId >= this.costs.length) {
            DevUtil.logAndPauseIfInIde(player.getPlainTextName() + " pressed invalid button id: " + buttonId);
            return false;
        }
        ItemStack itemStack = this.enchantSlots.getItem(0);
        ItemStack currency = this.enchantSlots.getItem(1);
        int enchantmentCost = buttonId + 1;
        if (((currency.isEmpty() || currency.getCount() < enchantmentCost) && !player.hasInfiniteMaterials()) || this.costs[buttonId] <= 0 || itemStack.isEmpty()) {
            return false;
        }
        if ((player.experienceLevel >= enchantmentCost && player.experienceLevel >= this.costs[buttonId]) || player.hasInfiniteMaterials()) {
            this.access.execute(level, pos -> {
                ItemStack enchantmentItem = itemStack;
                List<EnchantmentInstance> newEnchantment = getEnchantmentList(level.registryAccess(), enchantmentItem, buttonId, this.costs[buttonId]);
                if (!newEnchantment.isEmpty()) {
                    player.onEnchantmentPerformed(enchantmentItem, enchantmentCost);
                    if (enchantmentItem.is((ItemStack) Items.BOOK)) {
                        enchantmentItem = itemStack.transmuteCopy(Items.ENCHANTED_BOOK);
                        this.enchantSlots.setItem(0, enchantmentItem);
                    }
                    for (EnchantmentInstance enchantment : newEnchantment) {
                        enchantmentItem.enchant(enchantment.enchantment(), enchantment.level());
                    }
                    currency.consume(enchantmentCost, player);
                    if (currency.isEmpty()) {
                        this.enchantSlots.setItem(1, ItemStack.EMPTY);
                    }
                    player.awardStat(Stats.ENCHANT_ITEM);
                    if (player instanceof ServerPlayer) {
                        ServerPlayer serverPlayer = (ServerPlayer) player;
                        CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, enchantmentItem, enchantmentCost);
                    }
                    this.enchantSlots.setChanged();
                    this.enchantmentSeed.set(player.getEnchantmentSeed());
                    slotsChanged(this.enchantSlots);
                    level.playSound((Entity) null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0f, (level.getRandom().nextFloat() * 0.1f) + 0.9f);
                }
            });
            return true;
        }
        return false;
    }

    private List<EnchantmentInstance> getEnchantmentList(final HolderGetter.Provider access, final ItemStack itemStack, final int slot, final int enchantmentCost) {
        this.random.setSeed(this.enchantmentSeed.get() + slot);
        Optional<HolderSet.Named<Enchantment>> tag = access.lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (tag.isEmpty()) {
            return List.of();
        }
        List<EnchantmentInstance> list = EnchantmentHelper.selectEnchantment(this.random, itemStack, enchantmentCost, tag.get().stream());
        if (itemStack.is((ItemStack) Items.BOOK) && list.size() > 1) {
            list.remove(this.random.nextInt(list.size()));
        }
        return list;
    }

    public int getGoldCount() {
        ItemStack goldStack = this.enchantSlots.getItem(1);
        if (goldStack.isEmpty()) {
            return 0;
        }
        return goldStack.getCount();
    }

    public int getEnchantmentSeed() {
        return this.enchantmentSeed.get();
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void removed(final Player player) {
        super.removed(player);
        this.access.execute(level, pos -> {
            clearContainer(player, this.enchantSlots);
        });
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean stillValid(final Player player) {
        return stillValid(this.access, player, Blocks.ENCHANTING_TABLE);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex == 0) {
                if (!moveItemStackTo(stack, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex == 1) {
                if (!moveItemStackTo(stack, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.is((ItemStack) Items.LAPIS_LAZULI)) {
                if (!moveItemStackTo(stack, 1, 2, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.slots.get(0).hasItem() && this.slots.get(0).mayPlace(stack)) {
                ItemStack singleItem = stack.copyWithCount(1);
                stack.shrink(1);
                this.slots.get(0).setByPlayer(singleItem);
            } else {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == clicked.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return clicked;
    }
}
