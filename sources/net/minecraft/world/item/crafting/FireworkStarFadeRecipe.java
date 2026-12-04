package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/FireworkStarFadeRecipe.class */
public class FireworkStarFadeRecipe extends CustomRecipe {
    public static final MapCodec<FireworkStarFadeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Ingredient.CODEC.fieldOf(JigsawBlockEntity.TARGET).forGetter(o -> {
            return o.target;
        }), Ingredient.CODEC.fieldOf("dye").forGetter(o2 -> {
            return o2.dye;
        }), ItemStackTemplate.CODEC.fieldOf("result").forGetter(o3 -> {
            return o3.result;
        })).apply(i, FireworkStarFadeRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, FireworkStarFadeRecipe> STREAM_CODEC = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, o -> {
        return o.target;
    }, Ingredient.CONTENTS_STREAM_CODEC, o2 -> {
        return o2.dye;
    }, ItemStackTemplate.STREAM_CODEC, o3 -> {
        return o3.result;
    }, FireworkStarFadeRecipe::new);
    public static final RecipeSerializer<FireworkStarFadeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Ingredient target;
    private final Ingredient dye;
    private final ItemStackTemplate result;

    public FireworkStarFadeRecipe(final Ingredient target, final Ingredient dye, final ItemStackTemplate result) {
        this.target = target;
        this.dye = dye;
        this.result = result;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() < 2) {
            return false;
        }
        boolean hasDye = false;
        boolean hasTarget = false;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                if (this.dye.test(itemStack) && itemStack.has(DataComponents.DYE)) {
                    hasDye = true;
                } else if (!this.target.test(itemStack) || hasTarget) {
                    return false;
                } else {
                    hasTarget = true;
                }
            }
        }
        return hasTarget && hasDye;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        IntArrayList intArrayList = new IntArrayList();
        ItemStack targetStack = null;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (this.dye.test(itemStack)) {
                DyeColor dye = (DyeColor) itemStack.getOrDefault(DataComponents.DYE, DyeColor.WHITE);
                intArrayList.add(FireworkExplosion.defaultFireworkTint(dye));
            } else if (this.target.test(itemStack)) {
                targetStack = itemStack;
            }
        }
        if (targetStack == null || intArrayList.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = TransmuteRecipe.createWithOriginalComponents(this.result, targetStack);
        result.update(DataComponents.FIREWORK_EXPLOSION, FireworkExplosion.DEFAULT, intArrayList, (v0, v1) -> {
            return v0.withFadeColors(v1);
        });
        return result;
    }

    @Override // net.minecraft.world.item.crafting.CustomRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }
}
