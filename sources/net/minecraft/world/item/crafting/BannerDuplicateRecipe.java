package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/BannerDuplicateRecipe.class */
public class BannerDuplicateRecipe extends CustomRecipe {
    public static final MapCodec<BannerDuplicateRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Ingredient.CODEC.fieldOf("banner").forGetter(o -> {
            return o.banner;
        }), ItemStackTemplate.CODEC.fieldOf("result").forGetter(o2 -> {
            return o2.result;
        })).apply(i, BannerDuplicateRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, BannerDuplicateRecipe> STREAM_CODEC = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, o -> {
        return o.banner;
    }, ItemStackTemplate.STREAM_CODEC, o2 -> {
        return o2.result;
    }, BannerDuplicateRecipe::new);
    public static final RecipeSerializer<BannerDuplicateRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Ingredient banner;
    private final ItemStackTemplate result;

    public BannerDuplicateRecipe(final Ingredient banner, final ItemStackTemplate result) {
        this.banner = banner;
        this.result = result;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() != 2) {
            return false;
        }
        DyeColor color = null;
        boolean hasTarget = false;
        boolean hasSource = false;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                if (!this.banner.test(itemStack)) {
                    return false;
                }
                Item item = itemStack.getItem();
                if (item instanceof BannerItem) {
                    BannerItem banner = (BannerItem) item;
                    if (color == null) {
                        color = banner.getColor();
                    } else if (color != banner.getColor()) {
                        return false;
                    }
                    int patternCount = ((BannerPatternLayers) itemStack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)).layers().size();
                    if (patternCount > 6) {
                        return false;
                    }
                    if (patternCount > 0) {
                        if (hasSource) {
                            return false;
                        }
                        hasSource = true;
                    } else if (hasTarget) {
                        return false;
                    } else {
                        hasTarget = true;
                    }
                } else {
                    return false;
                }
            }
        }
        return hasSource && hasTarget;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        int patternCount;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty() && (patternCount = ((BannerPatternLayers) itemStack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)).layers().size()) > 0 && patternCount <= 6) {
                return TransmuteRecipe.createWithOriginalComponents(this.result, itemStack);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.item.crafting.CraftingRecipe
    public NonNullList<ItemStack> getRemainingItems(final CraftingInput input) {
        NonNullList<ItemStack> result = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int slot = 0; slot < result.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                ItemStackTemplate remainder = itemStack.getItem().getCraftingRemainder();
                if (remainder != null) {
                    result.set(slot, remainder.create());
                } else if (!((BannerPatternLayers) itemStack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)).layers().isEmpty()) {
                    result.set(slot, itemStack.copyWithCount(1));
                }
            }
        }
        return result;
    }

    @Override // net.minecraft.world.item.crafting.CustomRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }
}
