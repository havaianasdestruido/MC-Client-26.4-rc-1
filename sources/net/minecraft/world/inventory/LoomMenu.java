package net.minecraft.world.inventory;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BannerPatternTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

/* loaded from: client (1).jar:net/minecraft/world/inventory/LoomMenu.class */
public class LoomMenu extends AbstractContainerMenu {
    private static final int PATTERN_NOT_SET = -1;
    private static final int INV_SLOT_START = 4;
    private static final int INV_SLOT_END = 31;
    private static final int USE_ROW_SLOT_START = 31;
    private static final int USE_ROW_SLOT_END = 40;
    private final ContainerLevelAccess access;
    private final DataSlot selectedBannerPatternIndex;
    private List<Holder<BannerPattern>> selectablePatterns;
    private Runnable slotUpdateListener;
    private final HolderGetter<BannerPattern> patternGetter;
    private final Slot bannerSlot;
    private final Slot dyeSlot;
    private final Slot patternSlot;
    private final Slot resultSlot;
    private long lastSoundTime;
    private final Container inputContainer;
    private final Container outputContainer;

    public LoomMenu(final int containerId, final Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public LoomMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
        super(MenuType.LOOM, containerId);
        this.selectedBannerPatternIndex = DataSlot.standalone();
        this.selectablePatterns = List.of();
        this.slotUpdateListener = () -> {
        };
        this.inputContainer = new SimpleContainer(this, 3) { // from class: net.minecraft.world.inventory.LoomMenu.1
            final /* synthetic */ LoomMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.SimpleContainer, net.minecraft.world.Container
            public void setChanged() {
                super.setChanged();
                this.this$0.slotsChanged(this);
                this.this$0.slotUpdateListener.run();
            }
        };
        this.outputContainer = new SimpleContainer(this, 1) { // from class: net.minecraft.world.inventory.LoomMenu.2
            final /* synthetic */ LoomMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.SimpleContainer, net.minecraft.world.Container
            public void setChanged() {
                super.setChanged();
                this.this$0.slotUpdateListener.run();
            }
        };
        this.access = access;
        this.bannerSlot = addSlot(new Slot(this, this.inputContainer, 0, 13, 26, Slot.Section.INPUT) { // from class: net.minecraft.world.inventory.LoomMenu.3
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return itemStack.getItem() instanceof BannerItem;
            }
        });
        this.dyeSlot = addSlot(new Slot(this, this.inputContainer, 1, 33, 26, Slot.Section.INPUT) { // from class: net.minecraft.world.inventory.LoomMenu.4
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return LoomMenu.isDyeItem(itemStack);
            }
        });
        this.patternSlot = addSlot(new Slot(this, this.inputContainer, 2, 23, 45, Slot.Section.INPUT) { // from class: net.minecraft.world.inventory.LoomMenu.5
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return LoomMenu.isPatternItem(itemStack);
            }
        });
        this.resultSlot = addSlot(new Slot(this, this.outputContainer, 0, 143, 57, Slot.Section.RESULT) { // from class: net.minecraft.world.inventory.LoomMenu.6
            final /* synthetic */ LoomMenu this$0;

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
                this.this$0.bannerSlot.remove(1);
                this.this$0.dyeSlot.remove(1);
                if (!this.this$0.bannerSlot.hasItem() || !this.this$0.dyeSlot.hasItem()) {
                    this.this$0.selectedBannerPatternIndex.set(-1);
                }
                access.execute(level, pos -> {
                    long gameTime = level.getGameTime();
                    if (this.this$0.lastSoundTime != gameTime) {
                        level.playSound((Entity) null, pos, SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.BLOCKS);
                        this.this$0.lastSoundTime = gameTime;
                    }
                });
                super.onTake(player, carried);
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlot(this.selectedBannerPatternIndex);
        this.patternGetter = inventory.player.registryAccess().lookupOrThrow((ResourceKey) Registries.BANNER_PATTERN);
    }

    private static boolean isPatternItem(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.LOOM_PATTERNS) && itemStack.has(DataComponents.PROVIDES_BANNER_PATTERNS);
    }

    private static boolean isDyeItem(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.LOOM_DYES) && itemStack.has(DataComponents.DYE);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean stillValid(final Player player) {
        return stillValid(this.access, player, Blocks.LOOM);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean clickMenuButton(final Player player, final int buttonId) {
        if (buttonId >= 0 && buttonId < this.selectablePatterns.size()) {
            this.selectedBannerPatternIndex.set(buttonId);
            setupResultSlot(this.selectablePatterns.get(buttonId));
            return true;
        }
        return false;
    }

    private List<Holder<BannerPattern>> getSelectablePatterns(final ItemStack patternStack) {
        if (patternStack.isEmpty()) {
            return (List) this.patternGetter.get(BannerPatternTags.NO_ITEM_REQUIRED).map((v0) -> {
                return ImmutableList.copyOf(v0);
            }).orElse(ImmutableList.of());
        }
        HolderSet<BannerPattern> itemPatterns = (HolderSet) patternStack.get(DataComponents.PROVIDES_BANNER_PATTERNS);
        return itemPatterns != null ? ImmutableList.copyOf(itemPatterns) : ImmutableList.of();
    }

    private boolean isValidPatternIndex(final int selectedPattern) {
        return selectedPattern >= 0 && selectedPattern < this.selectablePatterns.size();
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void slotsChanged(final Container container) {
        Holder<BannerPattern> patternToDisplay;
        ItemStack bannerStack = this.bannerSlot.getItem();
        ItemStack dyeStack = this.dyeSlot.getItem();
        ItemStack patternStack = this.patternSlot.getItem();
        if (bannerStack.isEmpty() || dyeStack.isEmpty()) {
            this.resultSlot.set(ItemStack.EMPTY);
            this.selectablePatterns = List.of();
            this.selectedBannerPatternIndex.set(-1);
            return;
        }
        int selectedPattern = this.selectedBannerPatternIndex.get();
        boolean validPatternIndex = isValidPatternIndex(selectedPattern);
        List<Holder<BannerPattern>> previousSelectablePatterns = this.selectablePatterns;
        this.selectablePatterns = getSelectablePatterns(patternStack);
        if (this.selectablePatterns.size() == 1) {
            this.selectedBannerPatternIndex.set(0);
            patternToDisplay = this.selectablePatterns.get(0);
        } else if (!validPatternIndex) {
            this.selectedBannerPatternIndex.set(-1);
            patternToDisplay = null;
        } else {
            Holder<BannerPattern> selectedValue = previousSelectablePatterns.get(selectedPattern);
            int newSelectedIndex = this.selectablePatterns.indexOf(selectedValue);
            if (newSelectedIndex != -1) {
                patternToDisplay = selectedValue;
                this.selectedBannerPatternIndex.set(newSelectedIndex);
            } else {
                patternToDisplay = null;
                this.selectedBannerPatternIndex.set(-1);
            }
        }
        if (patternToDisplay != null) {
            BannerPatternLayers patterns = (BannerPatternLayers) bannerStack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
            boolean hasMaxPatterns = patterns.layers().size() >= 6;
            if (hasMaxPatterns) {
                this.selectedBannerPatternIndex.set(-1);
                this.resultSlot.set(ItemStack.EMPTY);
            } else {
                setupResultSlot(patternToDisplay);
            }
        } else {
            this.resultSlot.set(ItemStack.EMPTY);
        }
        broadcastChanges();
    }

    public List<Holder<BannerPattern>> getSelectablePatterns() {
        return this.selectablePatterns;
    }

    public int getSelectedBannerPatternIndex() {
        return this.selectedBannerPatternIndex.get();
    }

    public void registerUpdateListener(final Runnable slotUpdateListener) {
        this.slotUpdateListener = slotUpdateListener;
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex == this.resultSlot.index) {
                if (!moveItemStackTo(stack, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, clicked);
            } else if (slotIndex == this.dyeSlot.index || slotIndex == this.bannerSlot.index || slotIndex == this.patternSlot.index) {
                if (!moveItemStackTo(stack, 4, 40, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.getItem() instanceof BannerItem) {
                if (!moveItemStackTo(stack, this.bannerSlot.index, this.bannerSlot.index + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (isDyeItem(stack)) {
                if (!moveItemStackTo(stack, this.dyeSlot.index, this.dyeSlot.index + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (isPatternItem(stack)) {
                if (!moveItemStackTo(stack, this.patternSlot.index, this.patternSlot.index + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 4 && slotIndex < 31) {
                if (!moveItemStackTo(stack, 31, 40, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 31 && slotIndex < 40 && !moveItemStackTo(stack, 4, 31, false)) {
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

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void removed(final Player player) {
        super.removed(player);
        this.access.execute(level, pos -> {
            clearContainer(player, this.inputContainer);
        });
    }

    private void setupResultSlot(final Holder<BannerPattern> pattern) {
        DyeColor patternColor;
        ItemStack bannerStack = this.bannerSlot.getItem();
        ItemStack dyeStack = this.dyeSlot.getItem();
        ItemStack result = ItemStack.EMPTY;
        if (!bannerStack.isEmpty() && !dyeStack.isEmpty() && (patternColor = (DyeColor) dyeStack.get(DataComponents.DYE)) != null) {
            result = bannerStack.copyWithCount(1);
            result.update(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY, layers -> {
                return new BannerPatternLayers.Builder().addAll(layers).add(pattern, patternColor).build();
            });
        }
        if (!ItemStack.matches(result, this.resultSlot.getItem())) {
            this.resultSlot.set(result);
        }
    }

    public Slot getBannerSlot() {
        return this.bannerSlot;
    }

    public Slot getDyeSlot() {
        return this.dyeSlot;
    }

    public Slot getPatternSlot() {
        return this.patternSlot;
    }

    public Slot getResultSlot() {
        return this.resultSlot;
    }
}
