package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/SmithingTrimRecipe.class */
public class SmithingTrimRecipe extends SimpleSmithingRecipe {
    public static final MapCodec<SmithingTrimRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Recipe.CommonInfo.MAP_CODEC.forGetter(o -> {
            return o.commonInfo;
        }), Ingredient.CODEC.fieldOf("template").forGetter(o2 -> {
            return o2.template;
        }), Ingredient.CODEC.fieldOf("base").forGetter(o3 -> {
            return o3.base;
        }), Ingredient.CODEC.fieldOf("addition").forGetter(o4 -> {
            return o4.addition;
        }), TrimPattern.CODEC.fieldOf("pattern").forGetter(o5 -> {
            return o5.pattern;
        })).apply(i, SmithingTrimRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, SmithingTrimRecipe> STREAM_CODEC = StreamCodec.composite(Recipe.CommonInfo.STREAM_CODEC, o -> {
        return o.commonInfo;
    }, Ingredient.CONTENTS_STREAM_CODEC, o2 -> {
        return o2.template;
    }, Ingredient.CONTENTS_STREAM_CODEC, o3 -> {
        return o3.base;
    }, Ingredient.CONTENTS_STREAM_CODEC, o4 -> {
        return o4.addition;
    }, TrimPattern.STREAM_CODEC, o5 -> {
        return o5.pattern;
    }, SmithingTrimRecipe::new);
    public static final RecipeSerializer<SmithingTrimRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final Holder<TrimPattern> pattern;

    public SmithingTrimRecipe(final Recipe.CommonInfo commonInfo, final Ingredient template, final Ingredient base, final Ingredient addition, final Holder<TrimPattern> pattern) {
        super(commonInfo);
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.pattern = pattern;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final SmithingRecipeInput input) {
        return applyTrim(input.base(), input.addition(), this.pattern);
    }

    public static ItemStack applyTrim(final ItemStack baseItem, final ItemStack materialItem, final Holder<TrimPattern> pattern) {
        Holder<TrimMaterial> material = (Holder) materialItem.get(DataComponents.PROVIDES_TRIM_MATERIAL);
        if (material != null) {
            ArmorTrim existingTrim = (ArmorTrim) baseItem.get(DataComponents.TRIM);
            ArmorTrim newTrim = new ArmorTrim(material, pattern);
            if (Objects.equals(existingTrim, newTrim)) {
                return ItemStack.EMPTY;
            }
            ItemStack trimmedItem = baseItem.copyWithCount(1);
            trimmedItem.set(DataComponents.TRIM, newTrim);
            return trimmedItem;
        }
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.item.crafting.SmithingRecipe
    public Optional<Ingredient> templateIngredient() {
        return Optional.of(this.template);
    }

    @Override // net.minecraft.world.item.crafting.SmithingRecipe
    public Ingredient baseIngredient() {
        return this.base;
    }

    @Override // net.minecraft.world.item.crafting.SmithingRecipe
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(this.addition);
    }

    @Override // net.minecraft.world.item.crafting.SimpleSmithingRecipe, net.minecraft.world.item.crafting.SmithingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<SmithingRecipeInput>> getSerializer() {
        return SERIALIZER;
    }

    @Override // net.minecraft.world.item.crafting.SimpleSmithingRecipe
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.create(List.of(this.template, this.base, this.addition));
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public List<RecipeDisplay> display() {
        SlotDisplay base = this.base.display();
        SlotDisplay material = this.addition.display();
        SlotDisplay template = this.template.display();
        return List.of(new SmithingRecipeDisplay(template, base, material, new SlotDisplay.SmithingTrimDemoSlotDisplay(base, material, this.pattern), new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)));
    }
}
