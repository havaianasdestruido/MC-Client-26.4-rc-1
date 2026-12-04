package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/DyeRecipe.class */
public class DyeRecipe extends NormalCraftingRecipe {
    public static final MapCodec<DyeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Recipe.CommonInfo.MAP_CODEC.forGetter(o -> {
            return o.commonInfo;
        }), CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o2 -> {
            return o2.bookInfo;
        }), Ingredient.CODEC.fieldOf(JigsawBlockEntity.TARGET).forGetter(o3 -> {
            return o3.target;
        }), Ingredient.CODEC.fieldOf("dye").forGetter(o4 -> {
            return o4.dye;
        }), ItemStackTemplate.CODEC.fieldOf("result").forGetter(o5 -> {
            return o5.result;
        })).apply(i, DyeRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, DyeRecipe> STREAM_CODEC = StreamCodec.composite(Recipe.CommonInfo.STREAM_CODEC, o -> {
        return o.commonInfo;
    }, CraftingRecipe.CraftingBookInfo.STREAM_CODEC, o2 -> {
        return o2.bookInfo;
    }, Ingredient.CONTENTS_STREAM_CODEC, o3 -> {
        return o3.target;
    }, Ingredient.CONTENTS_STREAM_CODEC, o4 -> {
        return o4.dye;
    }, ItemStackTemplate.STREAM_CODEC, o5 -> {
        return o5.result;
    }, DyeRecipe::new);
    public static final RecipeSerializer<DyeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Ingredient target;
    private final Ingredient dye;
    private final ItemStackTemplate result;

    public DyeRecipe(final Recipe.CommonInfo commonInfo, final CraftingRecipe.CraftingBookInfo bookInfo, final Ingredient target, final Ingredient dye, final ItemStackTemplate result) {
        super(commonInfo, bookInfo);
        this.target = target;
        this.dye = dye;
        this.result = result;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() < 2) {
            return false;
        }
        boolean hasTarget = false;
        boolean hasDyes = false;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                if (this.target.test(itemStack)) {
                    if (hasTarget) {
                        return false;
                    }
                    hasTarget = true;
                } else if (this.dye.test(itemStack) && itemStack.has(DataComponents.DYE)) {
                    hasDyes = true;
                } else {
                    return false;
                }
            }
        }
        return hasDyes && hasTarget;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        List<DyeColor> dyes = new ArrayList<>();
        ItemStack targetStack = ItemStack.EMPTY;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                if (this.target.test(itemStack)) {
                    if (!targetStack.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                    targetStack = itemStack;
                } else if (this.dye.test(itemStack)) {
                    DyeColor dye = (DyeColor) itemStack.getOrDefault(DataComponents.DYE, DyeColor.WHITE);
                    dyes.add(dye);
                } else {
                    return ItemStack.EMPTY;
                }
            }
        }
        if (targetStack.isEmpty() || dyes.isEmpty()) {
            return ItemStack.EMPTY;
        }
        DyedItemColor currentDye = (DyedItemColor) targetStack.get(DataComponents.DYED_COLOR);
        DyedItemColor newDyedColor = DyedItemColor.applyDyes(currentDye, dyes);
        ItemStack result = TransmuteRecipe.createWithOriginalComponents(this.result, targetStack);
        result.set(DataComponents.DYED_COLOR, newDyedColor);
        return result;
    }

    @Override // net.minecraft.world.item.crafting.NormalCraftingRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }

    @Override // net.minecraft.world.item.crafting.NormalCraftingRecipe
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.create(List.of(this.target, this.dye));
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public List<RecipeDisplay> display() {
        SlotDisplay.OnlyWithComponent dyesWithDyeComponent = new SlotDisplay.OnlyWithComponent(this.dye.display(), DataComponents.DYE);
        SlotDisplay targetDisplay = this.target.display();
        return List.of(new ShapelessCraftingRecipeDisplay(List.of(targetDisplay, dyesWithDyeComponent), new SlotDisplay.DyedSlotDemo(dyesWithDyeComponent, targetDisplay), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }
}
