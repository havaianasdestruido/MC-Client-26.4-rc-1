package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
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

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/TransmuteRecipe.class */
public class TransmuteRecipe extends NormalCraftingRecipe {
    private static final int MIN_MATERIAL_COUNT = 1;
    private static final int MAX_MATERIAL_COUNT = 8;
    public static final MinMaxBounds.Ints DEFAULT_MATERIAL_COUNT = MinMaxBounds.Ints.exactly(1);
    public static final MinMaxBounds.Ints FULL_RANGE_MATERIAL_COUNT = MinMaxBounds.Ints.between(1, 8);
    public static final Codec<MinMaxBounds.Ints> MATERIAL_COUNT_BOUNDS = MinMaxBounds.Ints.CODEC.validate(MinMaxBounds.validateContainedInRange(FULL_RANGE_MATERIAL_COUNT));
    public static final MapCodec<TransmuteRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Recipe.CommonInfo.MAP_CODEC.forGetter(o -> {
            return o.commonInfo;
        }), CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o2 -> {
            return o2.bookInfo;
        }), Ingredient.CODEC.fieldOf("input").forGetter(o3 -> {
            return o3.input;
        }), Ingredient.CODEC.fieldOf("material").forGetter(o4 -> {
            return o4.material;
        }), MATERIAL_COUNT_BOUNDS.optionalFieldOf("material_count", DEFAULT_MATERIAL_COUNT).forGetter(o5 -> {
            return o5.materialCount;
        }), TransmuteResult.CODEC.fieldOf("result").forGetter(o6 -> {
            return o6.result;
        }), Codec.BOOL.optionalFieldOf("add_material_count_to_result", false).forGetter(o7 -> {
            return Boolean.valueOf(o7.addMaterialCountToResult);
        })).apply(i, (v1, v2, v3, v4, v5, v6, v7) -> {
            return new TransmuteRecipe(v1, v2, v3, v4, v5, v6, v7);
        });
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, TransmuteRecipe> STREAM_CODEC = StreamCodec.composite(Recipe.CommonInfo.STREAM_CODEC, o -> {
        return o.commonInfo;
    }, CraftingRecipe.CraftingBookInfo.STREAM_CODEC, o2 -> {
        return o2.bookInfo;
    }, Ingredient.CONTENTS_STREAM_CODEC, o3 -> {
        return o3.input;
    }, Ingredient.CONTENTS_STREAM_CODEC, o4 -> {
        return o4.material;
    }, MinMaxBounds.Ints.STREAM_CODEC, o5 -> {
        return o5.materialCount;
    }, TransmuteResult.STREAM_CODEC, o6 -> {
        return o6.result;
    }, ByteBufCodecs.BOOL, o7 -> {
        return Boolean.valueOf(o7.addMaterialCountToResult);
    }, (v1, v2, v3, v4, v5, v6, v7) -> {
        return new TransmuteRecipe(v1, v2, v3, v4, v5, v6, v7);
    });
    public static final RecipeSerializer<TransmuteRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Ingredient input;
    private final Ingredient material;
    private final MinMaxBounds.Ints materialCount;
    private final TransmuteResult result;
    private final boolean addMaterialCountToResult;

    public TransmuteRecipe(final Recipe.CommonInfo commonInfo, final CraftingRecipe.CraftingBookInfo bookInfo, final Ingredient input, final Ingredient material, final MinMaxBounds.Ints materialCount, final TransmuteResult result, final boolean addMaterialCountToResult) {
        super(commonInfo, bookInfo);
        this.input = input;
        this.material = material;
        this.materialCount = materialCount;
        this.result = result;
        this.addMaterialCountToResult = addMaterialCountToResult;
    }

    public static ItemStack createWithOriginalComponents(final ItemStackTemplate target, final ItemStack input) {
        return createWithOriginalComponents(target, input, 0);
    }

    public static ItemStack createWithOriginalComponents(final ItemStackTemplate target, final ItemStack input, final int extraCount) {
        return target.apply(target.count() + extraCount, input.getComponentsPatch());
    }

    private int computeResultSize(final int materialCount) {
        return this.addMaterialCountToResult ? materialCount + this.result.count() : this.result.count();
    }

    private ItemStack computeResult(final ItemStack inputIngredient, final int materialCount) {
        return createWithOriginalComponents(this.result.resolve(inputIngredient.typeHolder()), inputIngredient, materialCount);
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        int minMaterialCount = minMaterialCount();
        int maxMaterialCount = maxMaterialCount();
        if (input.ingredientCount() < minMaterialCount + 1 || input.ingredientCount() > maxMaterialCount + 1) {
            return false;
        }
        ItemStack foundInput = null;
        int materialCount = 0;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (!stack.isEmpty()) {
                if (this.input.test(stack)) {
                    if (foundInput != null) {
                        return false;
                    }
                    foundInput = stack;
                } else if (this.material.test(stack)) {
                    materialCount++;
                    if (materialCount > maxMaterialCount) {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }
        if (foundInput == null || foundInput.isEmpty() || !this.materialCount.matches(materialCount)) {
            return false;
        }
        int resultCount = computeResultSize(materialCount);
        if (resultCount != 1) {
            return true;
        }
        ItemStack result = computeResult(foundInput, 0);
        return (result.isEmpty() || ItemStack.isSameItemSameComponents(foundInput, result)) ? false : true;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        if (this.addMaterialCountToResult) {
            int materialCount = 0;
            ItemStack inputIngredient = ItemStack.EMPTY;
            for (int slot = 0; slot < input.size(); slot++) {
                ItemStack itemStack = input.getItem(slot);
                if (!itemStack.isEmpty()) {
                    if (this.input.test(itemStack)) {
                        inputIngredient = itemStack;
                    } else if (this.material.test(itemStack)) {
                        materialCount++;
                    }
                }
            }
            return computeResult(inputIngredient, materialCount);
        }
        for (int slot2 = 0; slot2 < input.size(); slot2++) {
            ItemStack itemStack2 = input.getItem(slot2);
            if (!itemStack2.isEmpty() && this.input.test(itemStack2)) {
                return computeResult(itemStack2, 0);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public List<RecipeDisplay> display() {
        List<RecipeDisplay> displays = new ArrayList<>();
        List<SlotDisplay> ingredientSlots = new ArrayList<>();
        ingredientSlots.add(this.input.display());
        SlotDisplay materialDisplay = this.material.display();
        int maxMaterialCount = maxMaterialCount();
        int minMaterialCount = minMaterialCount();
        for (int materialCount = minMaterialCount; materialCount <= maxMaterialCount; materialCount++) {
            ingredientSlots.add(materialDisplay);
            displays.add(new ShapelessCraftingRecipeDisplay(List.copyOf(ingredientSlots), resultDisplay(computeResultSize(materialCount)), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
        }
        return displays;
    }

    private SlotDisplay resultDisplay(final int resultCount) {
        return (SlotDisplay) this.result.item().map(item -> {
            return stackDisplay(item, resultCount);
        }).orElseGet(() -> {
            return new SlotDisplay.Composite(this.input.items().map(item2 -> {
                return stackDisplay(item2, resultCount);
            }).toList());
        });
    }

    private SlotDisplay stackDisplay(final Holder<Item> item, final int resultCount) {
        return new SlotDisplay.ItemStackSlotDisplay(this.result.resolve(item, resultCount));
    }

    private int minMaterialCount() {
        return this.materialCount.min().orElse(1).intValue();
    }

    private int maxMaterialCount() {
        return this.materialCount.max().orElse(8).intValue();
    }

    @Override // net.minecraft.world.item.crafting.NormalCraftingRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }

    @Override // net.minecraft.world.item.crafting.NormalCraftingRecipe
    protected PlacementInfo createPlacementInfo() {
        int maxMaterialCount = maxMaterialCount();
        List<Ingredient> ingredients = new ArrayList<>(1 + maxMaterialCount);
        ingredients.add(this.input);
        ingredients.addAll(Collections.nCopies(maxMaterialCount, this.material));
        return PlacementInfo.create(ingredients);
    }
}
