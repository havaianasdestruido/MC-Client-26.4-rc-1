package net.minecraft.world.item.crafting;

import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/NormalCraftingRecipe.class */
public abstract class NormalCraftingRecipe implements CraftingRecipe {
    protected final Recipe.CommonInfo commonInfo;
    protected final CraftingRecipe.CraftingBookInfo bookInfo;
    private PlacementInfo placementInfo;

    @Override // net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public abstract RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer();

    protected abstract PlacementInfo createPlacementInfo();

    /* JADX INFO: Access modifiers changed from: protected */
    public NormalCraftingRecipe(final Recipe.CommonInfo commonInfo, final CraftingRecipe.CraftingBookInfo bookInfo) {
        this.commonInfo = commonInfo;
        this.bookInfo = bookInfo;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public final String group() {
        return this.bookInfo.group();
    }

    @Override // net.minecraft.world.item.crafting.CraftingRecipe
    public final CraftingBookCategory category() {
        return this.bookInfo.category();
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public final boolean showNotification() {
        return this.commonInfo.showNotification();
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public final PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = createPlacementInfo();
        }
        return this.placementInfo;
    }
}
