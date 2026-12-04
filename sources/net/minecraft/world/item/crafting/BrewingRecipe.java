package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/BrewingRecipe.class */
public class BrewingRecipe implements Recipe<BrewingInput> {
    public static final MapCodec<BrewingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(PotionIngredient.MAP_CODEC.fieldOf("input").forGetter(o -> {
            return o.input;
        }), PotionIngredient.MAP_CODEC.fieldOf("reagent").forGetter(o2 -> {
            return o2.reagent;
        }), ItemStackTemplate.CODEC.fieldOf("output").forGetter(o3 -> {
            return o3.output;
        })).apply(i, BrewingRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, BrewingRecipe> STREAM_CODEC = StreamCodec.composite(PotionIngredient.STREAM_CODEC, o -> {
        return o.input;
    }, PotionIngredient.STREAM_CODEC, o2 -> {
        return o2.reagent;
    }, ItemStackTemplate.STREAM_CODEC, o3 -> {
        return o3.output;
    }, BrewingRecipe::new);
    public static final RecipeSerializer<BrewingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final PotionIngredient input;
    private final PotionIngredient reagent;
    private final ItemStackTemplate output;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/item/crafting/BrewingRecipe$Factory.class */
    public interface Factory<T extends BrewingRecipe> {
        T create(final Recipe.CommonInfo commonInfo, final PotionIngredient input, final PotionIngredient reagent, final ItemStackTemplate output);
    }

    public BrewingRecipe(final PotionIngredient input, final PotionIngredient reagent, final ItemStackTemplate output) {
        this.input = input;
        this.reagent = reagent;
        this.output = output;
    }

    public PotionIngredient getInput() {
        return this.input;
    }

    public PotionIngredient getReagent() {
        return this.reagent;
    }

    public ItemStackTemplate getOutput() {
        return this.output;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final BrewingInput brewingInput, final Level level) {
        return matches(brewingInput);
    }

    public boolean matches(final BrewingInput brewingInput) {
        return this.input.test(brewingInput.input()) && this.reagent.test(brewingInput.reagent());
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final BrewingInput input) {
        return this.output.create();
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public RecipeType<? extends Recipe<BrewingInput>> getType() {
        return RecipeType.BREWING;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean isSpecial() {
        return true;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean showNotification() {
        return false;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public String group() {
        return LocalTime.ROOT_LOCALE;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<BrewingInput>> getSerializer() {
        return SERIALIZER;
    }
}
