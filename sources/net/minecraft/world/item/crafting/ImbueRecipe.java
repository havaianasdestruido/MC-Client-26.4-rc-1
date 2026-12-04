package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/ImbueRecipe.class */
public class ImbueRecipe extends NormalCraftingRecipe {
    public static final MapCodec<ImbueRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Recipe.CommonInfo.MAP_CODEC.forGetter(o -> {
            return o.commonInfo;
        }), CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o2 -> {
            return o2.bookInfo;
        }), Ingredient.CODEC.fieldOf("source").forGetter(o3 -> {
            return o3.source;
        }), Ingredient.CODEC.fieldOf("material").forGetter(o4 -> {
            return o4.material;
        }), ItemStackTemplate.CODEC.fieldOf("result").forGetter(o5 -> {
            return o5.result;
        })).apply(i, ImbueRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, ImbueRecipe> STREAM_CODEC = StreamCodec.composite(Recipe.CommonInfo.STREAM_CODEC, o -> {
        return o.commonInfo;
    }, CraftingRecipe.CraftingBookInfo.STREAM_CODEC, o2 -> {
        return o2.bookInfo;
    }, Ingredient.CONTENTS_STREAM_CODEC, o3 -> {
        return o3.source;
    }, Ingredient.CONTENTS_STREAM_CODEC, o4 -> {
        return o4.material;
    }, ItemStackTemplate.STREAM_CODEC, o5 -> {
        return o5.result;
    }, ImbueRecipe::new);
    public static final RecipeSerializer<ImbueRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Ingredient source;
    private final Ingredient material;
    private final ItemStackTemplate result;

    public ImbueRecipe(final Recipe.CommonInfo commonInfo, final CraftingRecipe.CraftingBookInfo bookInfo, final Ingredient source, final Ingredient material, final ItemStackTemplate result) {
        super(commonInfo, bookInfo);
        this.source = source;
        this.material = material;
        this.result = result;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.width() != 3 || input.height() != 3 || input.ingredientCount() != 9) {
            return false;
        }
        int y = 0;
        while (y < input.height()) {
            int x = 0;
            while (x < input.width()) {
                ItemStack itemStack = input.getItem(x, y);
                if (itemStack.isEmpty()) {
                    return false;
                }
                Ingredient ingredient = (x == 1 && y == 1) ? this.source : this.material;
                if (ingredient.test(itemStack)) {
                    x++;
                } else {
                    return false;
                }
            }
            y++;
        }
        return true;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        ItemStack source = input.getItem(1, 1);
        ItemStack result = this.result.create();
        result.set(DataComponents.POTION_CONTENTS, (PotionContents) source.get(DataComponents.POTION_CONTENTS));
        return result;
    }

    @Override // net.minecraft.world.item.crafting.NormalCraftingRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }

    @Override // net.minecraft.world.item.crafting.NormalCraftingRecipe
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.create(List.of(this.material, this.material, this.material, this.material, this.source, this.material, this.material, this.material, this.material));
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public List<RecipeDisplay> display() {
        SlotDisplay material = this.material.display();
        SlotDisplay.WithAnyPotion source = new SlotDisplay.WithAnyPotion(this.source.display());
        return List.of(new ShapedCraftingRecipeDisplay(3, 3, List.of(material, material, material, material, source, material, material, material, material), new SlotDisplay.WithAnyPotion(new SlotDisplay.ItemStackSlotDisplay(this.result)), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }
}
