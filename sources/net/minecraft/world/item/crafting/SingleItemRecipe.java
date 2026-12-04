package net.minecraft.world.item.crafting;

import com.mojang.datafixers.Products;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/SingleItemRecipe.class */
public abstract class SingleItemRecipe implements Recipe<SingleRecipeInput> {
    protected final Recipe.CommonInfo commonInfo;
    private final Ingredient input;
    private final ItemStackTemplate result;
    private PlacementInfo placementInfo;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/item/crafting/SingleItemRecipe$Factory.class */
    public interface Factory<T extends SingleItemRecipe> {
        T create(Recipe.CommonInfo commonInfo, Ingredient ingredient, ItemStackTemplate result);
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public abstract RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer();

    @Override // net.minecraft.world.item.crafting.Recipe
    public abstract RecipeType<? extends Recipe<SingleRecipeInput>> getType();

    public SingleItemRecipe(final Recipe.CommonInfo commonInfo, final Ingredient input, final ItemStackTemplate result) {
        this.commonInfo = commonInfo;
        this.input = input;
        this.result = result;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final SingleRecipeInput input, final Level level) {
        return this.input.test(input.item());
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean showNotification() {
        return this.commonInfo.showNotification();
    }

    public Ingredient input() {
        return this.input;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ItemStackTemplate result() {
        return this.result;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = PlacementInfo.create(this.input);
        }
        return this.placementInfo;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final SingleRecipeInput input) {
        return this.result.create();
    }

    public static <T extends SingleItemRecipe> MapCodec<T> simpleMapCodec(final Factory<T> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            Products.P3 group = i.group(Recipe.CommonInfo.MAP_CODEC.forGetter(o -> {
                return o.commonInfo;
            }), Ingredient.CODEC.fieldOf("ingredient").forGetter((v0) -> {
                return v0.input();
            }), ItemStackTemplate.CODEC.fieldOf("result").forGetter((v0) -> {
                return v0.result();
            }));
            Objects.requireNonNull(factory);
            return group.apply(i, this::create);
        });
    }

    public static <T extends SingleItemRecipe> StreamCodec<RegistryFriendlyByteBuf, T> simpleStreamCodec(final Factory<T> factory) {
        StreamCodec<RegistryFriendlyByteBuf, Recipe.CommonInfo> streamCodec = Recipe.CommonInfo.STREAM_CODEC;
        Function function = o -> {
            return o.commonInfo;
        };
        StreamCodec<RegistryFriendlyByteBuf, Ingredient> streamCodec2 = Ingredient.CONTENTS_STREAM_CODEC;
        Function function2 = (v0) -> {
            return v0.input();
        };
        StreamCodec<RegistryFriendlyByteBuf, ItemStackTemplate> streamCodec3 = ItemStackTemplate.STREAM_CODEC;
        Function function3 = (v0) -> {
            return v0.result();
        };
        Objects.requireNonNull(factory);
        return StreamCodec.composite(streamCodec, function, streamCodec2, function2, streamCodec3, function3, this::create);
    }
}
