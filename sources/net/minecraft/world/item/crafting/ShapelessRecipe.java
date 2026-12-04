package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/ShapelessRecipe.class */
public class ShapelessRecipe extends NormalCraftingRecipe {
    public static final MapCodec<ShapelessRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Recipe.CommonInfo.MAP_CODEC.forGetter(o -> {
            return o.commonInfo;
        }), CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o2 -> {
            return o2.bookInfo;
        }), ItemStackTemplate.CODEC.fieldOf("result").forGetter(o3 -> {
            return o3.result;
        }), Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(o4 -> {
            return o4.ingredients;
        })).apply(i, ShapelessRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessRecipe> STREAM_CODEC = StreamCodec.composite(Recipe.CommonInfo.STREAM_CODEC, o -> {
        return o.commonInfo;
    }, CraftingRecipe.CraftingBookInfo.STREAM_CODEC, o2 -> {
        return o2.bookInfo;
    }, ItemStackTemplate.STREAM_CODEC, o3 -> {
        return o3.result;
    }, Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), o4 -> {
        return o4.ingredients;
    }, ShapelessRecipe::new);
    public static final RecipeSerializer<ShapelessRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final ItemStackTemplate result;
    private final List<Ingredient> ingredients;

    public ShapelessRecipe(final Recipe.CommonInfo commonInfo, final CraftingRecipe.CraftingBookInfo bookInfo, final ItemStackTemplate result, final List<Ingredient> ingredients) {
        super(commonInfo, bookInfo);
        this.result = result;
        this.ingredients = ingredients;
    }

    @Override // net.minecraft.world.item.crafting.NormalCraftingRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }

    @Override // net.minecraft.world.item.crafting.NormalCraftingRecipe
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.create(this.ingredients);
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() != this.ingredients.size()) {
            return false;
        }
        if (input.size() == 1 && this.ingredients.size() == 1) {
            return ((Ingredient) this.ingredients.getFirst()).test(input.getItem(0));
        }
        return input.stackedContents().canCraft(this, (StackedContents.Output<Holder<Item>>) null);
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        return this.result.create();
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public List<RecipeDisplay> display() {
        return List.of(new ShapelessCraftingRecipeDisplay(this.ingredients.stream().map((v0) -> {
            return v0.display();
        }).toList(), new SlotDisplay.ItemStackSlotDisplay(this.result), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }
}
