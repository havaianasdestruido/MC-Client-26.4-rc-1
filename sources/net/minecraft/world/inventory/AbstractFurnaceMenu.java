package net.minecraft.world.inventory;

import java.util.List;
import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/inventory/AbstractFurnaceMenu.class */
public abstract class AbstractFurnaceMenu extends RecipeBookMenu {
    public static final int INGREDIENT_SLOT = 0;
    public static final int FUEL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    public static final int SLOT_COUNT = 3;
    public static final int DATA_COUNT = 4;
    private static final int INV_SLOT_START = 3;
    private static final int INV_SLOT_END = 30;
    private static final int USE_ROW_SLOT_START = 30;
    private static final int USE_ROW_SLOT_END = 39;
    private final Container container;
    private final ContainerData data;
    protected final Level level;
    private final RecipePropertySet acceptedInputs;
    private final RecipeBookType recipeBookType;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractFurnaceMenu(final MenuType<?> menuType, final ResourceKey<RecipePropertySet> allowedInputs, final RecipeBookType recipeBookType, final int containerId, final Inventory inventory) {
        this(menuType, allowedInputs, recipeBookType, containerId, inventory, new SimpleContainer(3), new SimpleContainerData(4));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractFurnaceMenu(final MenuType<?> menuType, final ResourceKey<RecipePropertySet> allowedInputs, final RecipeBookType recipeBookType, final int containerId, final Inventory inventory, final Container container, final ContainerData data) {
        super(menuType, containerId);
        this.recipeBookType = recipeBookType;
        checkContainerSize(container, 3);
        checkContainerDataCount(data, 4);
        this.container = container;
        this.data = data;
        this.level = inventory.player.level();
        this.acceptedInputs = this.level.recipeAccess().propertySet(allowedInputs);
        addSlot(new Slot(this, container, 0, 56, 17, Slot.Section.INPUT) { // from class: net.minecraft.world.inventory.AbstractFurnaceMenu.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public Component getNarrationName() {
                return Component.translatable("narration.slot.name.ingredient");
            }
        });
        addSlot(new FurnaceFuelSlot(this, container, 1, 56, 53));
        addSlot(new FurnaceResultSlot(inventory.player, container, 2, 116, 35));
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlots(data);
    }

    @Override // net.minecraft.world.inventory.RecipeBookMenu
    public void fillCraftSlotsStackedContents(final StackedItemContents stackedContents) {
        Container container = this.container;
        if (container instanceof StackedContentsCompatible) {
            StackedContentsCompatible stackedContentsCompatible = (StackedContentsCompatible) container;
            stackedContentsCompatible.fillStackedContents(stackedContents);
        }
    }

    public Slot getResultSlot() {
        return this.slots.get(2);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean stillValid(final Player player) {
        return this.container.stillValid(player);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex == 2) {
                if (!moveItemStackTo(stack, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, clicked);
            } else if (slotIndex == 1 || slotIndex == 0) {
                if (!moveItemStackTo(stack, 3, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (canSmelt(stack)) {
                if (!moveItemStackTo(stack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (isFuel(stack)) {
                if (!moveItemStackTo(stack, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 3 && slotIndex < 30) {
                if (!moveItemStackTo(stack, 30, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 30 && slotIndex < 39 && !moveItemStackTo(stack, 3, 30, false)) {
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

    protected boolean canSmelt(final ItemStack itemStack) {
        return this.acceptedInputs.test(itemStack);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isFuel(final ItemStack itemStack) {
        return itemStack.has(DataComponents.COOKING_FUEL);
    }

    public float getBurnProgress() {
        int current = this.data.get(2);
        int total = this.data.get(3);
        if (total == 0 || current == 0) {
            return 0.0f;
        }
        return Math.clamp(current / total, 0.0f, 1.0f);
    }

    public float getLitProgress() {
        int litDuration = this.data.get(1);
        if (litDuration == 0) {
            litDuration = 200;
        }
        return Math.clamp(this.data.get(0) / litDuration, 0.0f, 1.0f);
    }

    public boolean isLit() {
        return this.data.get(0) > 0;
    }

    @Override // net.minecraft.world.inventory.RecipeBookMenu
    public RecipeBookType getRecipeBookType() {
        return this.recipeBookType;
    }

    @Override // net.minecraft.world.inventory.RecipeBookMenu
    public RecipeBookMenu.PostPlaceAction handlePlacement(final boolean useMaxItems, final boolean allowDroppingItemsToClear, final RecipeHolder<?> recipe, final ServerLevel level, final Inventory inventory) {
        final List<Slot> slotsToClear = List.of(getSlot(0), getSlot(2));
        return ServerPlaceRecipe.placeRecipe(new ServerPlaceRecipe.CraftingMenuAccess<AbstractCookingRecipe>(this) { // from class: net.minecraft.world.inventory.AbstractFurnaceMenu.2
            final /* synthetic */ AbstractFurnaceMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.recipebook.ServerPlaceRecipe.CraftingMenuAccess
            public void fillCraftSlotsStackedContents(final StackedItemContents stackedContents) {
                this.this$0.fillCraftSlotsStackedContents(stackedContents);
            }

            @Override // net.minecraft.recipebook.ServerPlaceRecipe.CraftingMenuAccess
            public void clearCraftingContent() {
                slotsToClear.forEach(s -> {
                    s.set(ItemStack.EMPTY);
                });
            }

            @Override // net.minecraft.recipebook.ServerPlaceRecipe.CraftingMenuAccess
            public boolean recipeMatches(final RecipeHolder<AbstractCookingRecipe> recipe2) {
                return recipe2.value().matches(new SingleRecipeInput(this.this$0.container.getItem(0)), (Level) level);
            }
        }, 1, 1, List.of(getSlot(0)), slotsToClear, inventory, recipe, useMaxItems, allowDroppingItemsToClear);
    }
}
