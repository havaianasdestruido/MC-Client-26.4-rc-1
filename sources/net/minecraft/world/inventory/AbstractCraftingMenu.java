package net.minecraft.world.inventory;

import java.util.List;
import java.util.Objects;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

/* loaded from: client (1).jar:net/minecraft/world/inventory/AbstractCraftingMenu.class */
public abstract class AbstractCraftingMenu extends RecipeBookMenu {
    private final int width;
    private final int height;
    protected final CraftingContainer craftSlots;
    protected final ResultContainer resultSlots;

    public abstract Slot getResultSlot();

    public abstract List<Slot> getInputGridSlots();

    protected abstract Player owner();

    public AbstractCraftingMenu(final MenuType<?> menuType, final int containerId, final int width, final int height) {
        super(menuType, containerId);
        this.resultSlots = new ResultContainer();
        this.width = width;
        this.height = height;
        this.craftSlots = new TransientCraftingContainer(this, width, height);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Slot addResultSlot(final Player player, final int x, final int y) {
        return addSlot(new ResultSlot(player, this.craftSlots, this.resultSlots, 0, x, y));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addCraftingGridSlots(final int left, final int top) {
        for (int y = 0; y < this.width; y++) {
            for (int x = 0; x < this.height; x++) {
                addSlot(new Slot(this.craftSlots, x + (y * this.width), left + (x * 18), top + (y * 18), Slot.Section.INPUT));
            }
        }
    }

    @Override // net.minecraft.world.inventory.RecipeBookMenu
    public RecipeBookMenu.PostPlaceAction handlePlacement(final boolean useMaxItems, final boolean allowDroppingItemsToClear, final RecipeHolder<?> recipe, final ServerLevel level, final Inventory inventory) {
        beginPlacingRecipe();
        try {
            List<Slot> inputSlots = getInputGridSlots();
            RecipeBookMenu.PostPlaceAction placeRecipe = ServerPlaceRecipe.placeRecipe(new ServerPlaceRecipe.CraftingMenuAccess<CraftingRecipe>(this) { // from class: net.minecraft.world.inventory.AbstractCraftingMenu.1
                final /* synthetic */ AbstractCraftingMenu this$0;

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
                    this.this$0.resultSlots.clearContent();
                    this.this$0.craftSlots.clearContent();
                }

                @Override // net.minecraft.recipebook.ServerPlaceRecipe.CraftingMenuAccess
                public boolean recipeMatches(final RecipeHolder<CraftingRecipe> recipe2) {
                    return recipe2.value().matches(this.this$0.craftSlots.asCraftInput(), this.this$0.owner().level());
                }
            }, this.width, this.height, inputSlots, inputSlots, inventory, recipe, useMaxItems, allowDroppingItemsToClear);
            finishPlacingRecipe(level, recipe);
            return placeRecipe;
        } catch (Throwable th) {
            finishPlacingRecipe(level, recipe);
            throw th;
        }
    }

    protected void beginPlacingRecipe() {
    }

    protected void finishPlacingRecipe(final ServerLevel level, final RecipeHolder<CraftingRecipe> recipe) {
    }

    public int getGridWidth() {
        return this.width;
    }

    public int getGridHeight() {
        return this.height;
    }

    @Override // net.minecraft.world.inventory.RecipeBookMenu
    public void fillCraftSlotsStackedContents(final StackedItemContents stackedContents) {
        this.craftSlots.fillStackedContents(stackedContents);
    }
}
