package net.minecraft.world.item.crafting;

import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.world.item.crafting.Recipe;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/SimpleSmithingRecipe.class */
public abstract class SimpleSmithingRecipe implements SmithingRecipe {
    protected final Recipe.CommonInfo commonInfo;
    private PlacementInfo placementInfo;

    @Override // net.minecraft.world.item.crafting.SmithingRecipe, net.minecraft.world.item.crafting.Recipe
    public abstract RecipeSerializer<? extends Recipe<SmithingRecipeInput>> getSerializer();

    protected abstract PlacementInfo createPlacementInfo();

    /* JADX INFO: Access modifiers changed from: protected */
    public SimpleSmithingRecipe(final Recipe.CommonInfo commonInfo) {
        this.commonInfo = commonInfo;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = createPlacementInfo();
        }
        return this.placementInfo;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public String group() {
        return LocalTime.ROOT_LOCALE;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public final boolean showNotification() {
        return this.commonInfo.showNotification();
    }
}
