package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/SmeltingRecipe.class */
public class SmeltingRecipe extends AbstractCookingRecipe {
    public static final MapCodec<SmeltingRecipe> MAP_CODEC = cookingMapCodec(SmeltingRecipe::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, SmeltingRecipe> STREAM_CODEC = cookingStreamCodec(SmeltingRecipe::new);
    public static final RecipeSerializer<SmeltingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public SmeltingRecipe(final Recipe.CommonInfo commonInfo, final AbstractCookingRecipe.CookingBookInfo bookInfo, final Ingredient ingredient, final ItemStackTemplate result, final float experience, final int cookingTime) {
        super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
    }

    @Override // net.minecraft.world.item.crafting.AbstractCookingRecipe
    protected Item furnaceIcon() {
        return Items.FURNACE;
    }

    @Override // net.minecraft.world.item.crafting.AbstractCookingRecipe, net.minecraft.world.item.crafting.SingleItemRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() {
        return SERIALIZER;
    }

    @Override // net.minecraft.world.item.crafting.AbstractCookingRecipe, net.minecraft.world.item.crafting.SingleItemRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return RecipeType.SMELTING;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public RecipeBookCategory recipeBookCategory() {
        switch (category()) {
            case BLOCKS:
                return RecipeBookCategories.FURNACE_BLOCKS;
            case FOOD:
                return RecipeBookCategories.FURNACE_FOOD;
            case MISC:
                return RecipeBookCategories.FURNACE_MISC;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
