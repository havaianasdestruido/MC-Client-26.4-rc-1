package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/SmithingTransformRecipe.class */
public class SmithingTransformRecipe extends SimpleSmithingRecipe {
    public static final MapCodec<SmithingTransformRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Recipe.CommonInfo.MAP_CODEC.forGetter(o -> {
            return o.commonInfo;
        }), Ingredient.CODEC.optionalFieldOf("template").forGetter(o2 -> {
            return o2.template;
        }), Ingredient.CODEC.fieldOf("base").forGetter(o3 -> {
            return o3.base;
        }), Ingredient.CODEC.optionalFieldOf("addition").forGetter(o4 -> {
            return o4.addition;
        }), ItemStackTemplate.CODEC.fieldOf("result").forGetter(o5 -> {
            return o5.result;
        })).apply(i, SmithingTransformRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, SmithingTransformRecipe> STREAM_CODEC = StreamCodec.composite(Recipe.CommonInfo.STREAM_CODEC, o -> {
        return o.commonInfo;
    }, Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, o2 -> {
        return o2.template;
    }, Ingredient.CONTENTS_STREAM_CODEC, o3 -> {
        return o3.base;
    }, Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, o4 -> {
        return o4.addition;
    }, ItemStackTemplate.STREAM_CODEC, o5 -> {
        return o5.result;
    }, SmithingTransformRecipe::new);
    public static final RecipeSerializer<SmithingTransformRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Optional<Ingredient> template;
    private final Ingredient base;
    private final Optional<Ingredient> addition;
    private final ItemStackTemplate result;

    public SmithingTransformRecipe(final Recipe.CommonInfo commonInfo, final Optional<Ingredient> template, final Ingredient base, final Optional<Ingredient> addition, final ItemStackTemplate result) {
        super(commonInfo);
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.result = result;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final SmithingRecipeInput input) {
        return TransmuteRecipe.createWithOriginalComponents(this.result, input.base());
    }

    @Override // net.minecraft.world.item.crafting.SmithingRecipe
    public Optional<Ingredient> templateIngredient() {
        return this.template;
    }

    @Override // net.minecraft.world.item.crafting.SmithingRecipe
    public Ingredient baseIngredient() {
        return this.base;
    }

    @Override // net.minecraft.world.item.crafting.SmithingRecipe
    public Optional<Ingredient> additionIngredient() {
        return this.addition;
    }

    @Override // net.minecraft.world.item.crafting.SimpleSmithingRecipe, net.minecraft.world.item.crafting.SmithingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<SmithingRecipeInput>> getSerializer() {
        return SERIALIZER;
    }

    @Override // net.minecraft.world.item.crafting.SimpleSmithingRecipe
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.createFromOptionals(List.of(this.template, Optional.of(this.base), this.addition));
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public List<RecipeDisplay> display() {
        return List.of(new SmithingRecipeDisplay(Ingredient.optionalIngredientToDisplay(this.template), this.base.display(), Ingredient.optionalIngredientToDisplay(this.addition), new SlotDisplay.ItemStackSlotDisplay(this.result), new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)));
    }
}
