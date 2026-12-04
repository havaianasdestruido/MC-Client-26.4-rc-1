package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/FireworkStarRecipe.class */
public class FireworkStarRecipe extends CustomRecipe {
    public static final MapCodec<FireworkStarRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.simpleMap(FireworkExplosion.Shape.CODEC, Ingredient.CODEC, StringRepresentable.keys(FireworkExplosion.Shape.values())).fieldOf("shapes").forGetter(o -> {
            return o.shapes;
        }), Ingredient.CODEC.fieldOf("trail").forGetter(o2 -> {
            return o2.trail;
        }), Ingredient.CODEC.fieldOf("twinkle").forGetter(o3 -> {
            return o3.twinkle;
        }), Ingredient.CODEC.fieldOf("fuel").forGetter(o4 -> {
            return o4.fuel;
        }), Ingredient.CODEC.fieldOf("dye").forGetter(o5 -> {
            return o5.dye;
        }), ItemStackTemplate.CODEC.fieldOf("result").forGetter(o6 -> {
            return o6.result;
        })).apply(i, FireworkStarRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, FireworkStarRecipe> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.map(HashMap::new, FireworkExplosion.Shape.STREAM_CODEC, Ingredient.CONTENTS_STREAM_CODEC), o -> {
        return o.shapes;
    }, Ingredient.CONTENTS_STREAM_CODEC, o2 -> {
        return o2.trail;
    }, Ingredient.CONTENTS_STREAM_CODEC, o3 -> {
        return o3.twinkle;
    }, Ingredient.CONTENTS_STREAM_CODEC, o4 -> {
        return o4.fuel;
    }, Ingredient.CONTENTS_STREAM_CODEC, o5 -> {
        return o5.dye;
    }, ItemStackTemplate.STREAM_CODEC, o6 -> {
        return o6.result;
    }, FireworkStarRecipe::new);
    public static final RecipeSerializer<FireworkStarRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Map<FireworkExplosion.Shape, Ingredient> shapes;
    private final Ingredient trail;
    private final Ingredient twinkle;
    private final Ingredient fuel;
    private final Ingredient dye;
    private final ItemStackTemplate result;

    public FireworkStarRecipe(final Map<FireworkExplosion.Shape, Ingredient> shapes, final Ingredient trail, final Ingredient twinkle, final Ingredient fuel, final Ingredient dye, final ItemStackTemplate result) {
        this.shapes = shapes;
        this.trail = trail;
        this.twinkle = twinkle;
        this.fuel = fuel;
        this.dye = dye;
        this.result = result;
    }

    private FireworkExplosion.Shape findShape(final ItemStack itemStack) {
        for (Map.Entry<FireworkExplosion.Shape, Ingredient> e : this.shapes.entrySet()) {
            if (e.getValue().test(itemStack)) {
                return e.getKey();
            }
        }
        return null;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() < 2) {
            return false;
        }
        boolean hasFuel = false;
        boolean hasDye = false;
        boolean hasShape = false;
        boolean hasTrail = false;
        boolean hasTwinkle = false;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                if (this.twinkle.test(itemStack)) {
                    if (hasTwinkle) {
                        return false;
                    }
                    hasTwinkle = true;
                } else if (this.trail.test(itemStack)) {
                    if (hasTrail) {
                        return false;
                    }
                    hasTrail = true;
                } else if (this.fuel.test(itemStack)) {
                    if (hasFuel) {
                        return false;
                    }
                    hasFuel = true;
                } else if (this.dye.test(itemStack) && itemStack.has(DataComponents.DYE)) {
                    hasDye = true;
                } else {
                    FireworkExplosion.Shape shape = findShape(itemStack);
                    if (shape == null || hasShape) {
                        return false;
                    }
                    hasShape = true;
                }
            }
        }
        return hasFuel && hasDye;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        FireworkExplosion.Shape shape = FireworkExplosion.Shape.SMALL_BALL;
        boolean hasTwinkle = false;
        boolean hasTrail = false;
        IntArrayList intArrayList = new IntArrayList();
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                FireworkExplosion.Shape maybeShape = findShape(itemStack);
                if (maybeShape != null) {
                    shape = maybeShape;
                } else if (this.twinkle.test(itemStack)) {
                    hasTwinkle = true;
                } else if (this.trail.test(itemStack)) {
                    hasTrail = true;
                } else if (this.dye.test(itemStack)) {
                    DyeColor dye = (DyeColor) itemStack.getOrDefault(DataComponents.DYE, DyeColor.WHITE);
                    intArrayList.add(FireworkExplosion.defaultFireworkTint(dye));
                }
            }
        }
        ItemStack star = this.result.create();
        star.set(DataComponents.FIREWORK_EXPLOSION, new FireworkExplosion(shape, intArrayList, IntList.of(), hasTrail, hasTwinkle));
        return star;
    }

    @Override // net.minecraft.world.item.crafting.CustomRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }
}
