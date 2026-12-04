package net.minecraft.world.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/inventory/ResultSlot.class */
public class ResultSlot extends Slot {
    private final CraftingContainer craftSlots;
    private final Player player;
    private int removeCount;

    public ResultSlot(final Player player, final CraftingContainer craftSlots, final Container container, final int id, final int x, final int y) {
        super(container, id, x, y, Slot.Section.RESULT);
        this.player = player;
        this.craftSlots = craftSlots;
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPlace(final ItemStack itemStack) {
        return false;
    }

    @Override // net.minecraft.world.inventory.Slot
    public ItemStack remove(final int amount) {
        if (hasItem()) {
            this.removeCount += Math.min(amount, getItem().getCount());
        }
        return super.remove(amount);
    }

    @Override // net.minecraft.world.inventory.Slot
    protected void onQuickCraft(final ItemStack picked, final int count) {
        this.removeCount += count;
        checkTakeAchievements(picked);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.inventory.Slot
    public void onSwapCraft(final int count) {
        this.removeCount += count;
    }

    @Override // net.minecraft.world.inventory.Slot
    public ItemStack safeClone(final Player player) {
        ItemStack result = super.safeClone(player);
        result.getItem().onCraftedBy(result, player);
        return result;
    }

    @Override // net.minecraft.world.inventory.Slot
    protected void checkTakeAchievements(final ItemStack carried) {
        if (this.removeCount > 0) {
            carried.onCraftedBy(this.player, this.removeCount);
        }
        Container container = this.container;
        if (container instanceof RecipeCraftingHolder) {
            RecipeCraftingHolder recipeCraftingHolder = (RecipeCraftingHolder) container;
            recipeCraftingHolder.awardUsedRecipes(this.player, this.craftSlots.mo4007getItems());
        }
        this.removeCount = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static NonNullList<ItemStack> copyAllInputItems(final CraftingInput input) {
        NonNullList<ItemStack> result = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int slot = 0; slot < result.size(); slot++) {
            result.set(slot, input.getItem(slot));
        }
        return result;
    }

    private NonNullList<ItemStack> getRemainingItems(final CraftingInput input, final Level level) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            return (NonNullList) serverLevel.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, serverLevel).map(recipe -> {
                return ((CraftingRecipe) recipe.value()).getRemainingItems(input);
            }).orElseGet(() -> {
                return copyAllInputItems(input);
            });
        }
        return CraftingRecipe.defaultCraftingReminder(input);
    }

    @Override // net.minecraft.world.inventory.Slot
    public void onTake(final Player player, final ItemStack carried) {
        checkTakeAchievements(carried);
        CraftingInput.Positioned positionedRecipe = this.craftSlots.asPositionedCraftInput();
        CraftingInput input = positionedRecipe.input();
        int recipeLeft = positionedRecipe.left();
        int recipeTop = positionedRecipe.top();
        NonNullList<ItemStack> remaining = getRemainingItems(input, player.level());
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                int slot = x + recipeLeft + ((y + recipeTop) * this.craftSlots.getWidth());
                ItemStack itemStack = this.craftSlots.getItem(slot);
                ItemStack replacement = remaining.get(x + (y * input.width()));
                if (!itemStack.isEmpty()) {
                    this.craftSlots.removeItem(slot, 1);
                    itemStack = this.craftSlots.getItem(slot);
                }
                if (!replacement.isEmpty()) {
                    if (itemStack.isEmpty()) {
                        this.craftSlots.setItem(slot, replacement);
                    } else if (ItemStack.isSameItemSameComponents(itemStack, replacement)) {
                        replacement.grow(itemStack.getCount());
                        this.craftSlots.setItem(slot, replacement);
                    } else if (!this.player.getInventory().add(replacement)) {
                        this.player.drop(replacement, false, Prediction.PREDICTED);
                    }
                }
            }
        }
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean isFake() {
        return true;
    }
}
