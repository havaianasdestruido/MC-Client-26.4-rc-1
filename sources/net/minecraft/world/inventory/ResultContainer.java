package net.minecraft.world.inventory;

import java.util.Iterator;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/* loaded from: client (1).jar:net/minecraft/world/inventory/ResultContainer.class */
public class ResultContainer implements Container, RecipeCraftingHolder {
    private final NonNullList<ItemStack> itemStacks = NonNullList.withSize(1, ItemStack.EMPTY);
    private RecipeHolder<?> recipeUsed;

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return 1;
    }

    @Override // net.minecraft.world.Container
    public boolean isEmpty() {
        Iterator<ItemStack> it = this.itemStacks.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.Container
    public ItemStack getItem(final int slot) {
        return this.itemStacks.get(0);
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItem(final int slot, final int count) {
        return ContainerHelper.takeItem(this.itemStacks, 0);
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItemNoUpdate(final int slot) {
        return ContainerHelper.takeItem(this.itemStacks, 0);
    }

    @Override // net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        this.itemStacks.set(0, itemStack);
    }

    @Override // net.minecraft.world.Container
    public void setChanged() {
    }

    @Override // net.minecraft.world.Container
    public boolean stillValid(final Player player) {
        return true;
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        this.itemStacks.clear();
    }

    @Override // net.minecraft.world.inventory.RecipeCraftingHolder
    public void setRecipeUsed(final RecipeHolder<?> recipeUsed) {
        this.recipeUsed = recipeUsed;
    }

    @Override // net.minecraft.world.inventory.RecipeCraftingHolder
    public RecipeHolder<?> getRecipeUsed() {
        return this.recipeUsed;
    }
}
