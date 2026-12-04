package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/MapExtendingRecipe.class */
public class MapExtendingRecipe extends CustomRecipe {
    public static final MapCodec<MapExtendingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Ingredient.CODEC.fieldOf("map").forGetter(o -> {
            return o.map;
        }), Ingredient.CODEC.fieldOf("material").forGetter(o2 -> {
            return o2.material;
        }), TransmuteResult.CODEC.fieldOf("result").forGetter(o3 -> {
            return o3.result;
        })).apply(i, MapExtendingRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, MapExtendingRecipe> STREAM_CODEC = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, o -> {
        return o.map;
    }, Ingredient.CONTENTS_STREAM_CODEC, o2 -> {
        return o2.material;
    }, TransmuteResult.STREAM_CODEC, o3 -> {
        return o3.result;
    }, MapExtendingRecipe::new);
    public static final RecipeSerializer<MapExtendingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final ShapedRecipePattern pattern;
    private final Ingredient map;
    private final Ingredient material;
    private final TransmuteResult result;

    public MapExtendingRecipe(final Ingredient map, final Ingredient material, final TransmuteResult result) {
        this.map = map;
        this.material = material;
        this.result = result;
        this.pattern = ShapedRecipePattern.of(Map.of('#', material, 'x', map), "###", "#x#", "###");
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        MapItemSavedData data;
        if (!this.pattern.matches(input)) {
            return false;
        }
        ItemStack map = findFilledMap(input);
        return (map.isEmpty() || (data = MapItem.getSavedData(map, level)) == null || data.scale >= 4) ? false : true;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        ItemStack sourceMap = findFilledMap(input);
        ItemStack map = TransmuteRecipe.createWithOriginalComponents(this.result.resolve(sourceMap.typeHolder()), sourceMap);
        map.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.SCALE);
        return map;
    }

    private static ItemStack findFilledMap(final CraftingInput input) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack itemStack = input.getItem(i);
            if (itemStack.has(DataComponents.MAP_ID)) {
                return itemStack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.item.crafting.CustomRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }
}
