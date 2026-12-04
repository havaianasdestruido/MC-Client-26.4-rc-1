package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/FireworkRocketRecipe.class */
public class FireworkRocketRecipe extends CustomRecipe {
    public static final MapCodec<FireworkRocketRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Ingredient.CODEC.fieldOf(PartNames.SHELL).forGetter(o -> {
            return o.shell;
        }), Ingredient.CODEC.fieldOf("fuel").forGetter(o2 -> {
            return o2.fuel;
        }), Ingredient.CODEC.fieldOf("star").forGetter(o3 -> {
            return o3.star;
        }), ItemStackTemplate.CODEC.fieldOf("result").forGetter(o4 -> {
            return o4.result;
        })).apply(i, FireworkRocketRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, FireworkRocketRecipe> STREAM_CODEC = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, o -> {
        return o.shell;
    }, Ingredient.CONTENTS_STREAM_CODEC, o2 -> {
        return o2.fuel;
    }, Ingredient.CONTENTS_STREAM_CODEC, o3 -> {
        return o3.star;
    }, ItemStackTemplate.STREAM_CODEC, o4 -> {
        return o4.result;
    }, FireworkRocketRecipe::new);
    public static final RecipeSerializer<FireworkRocketRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Ingredient shell;
    private final Ingredient fuel;
    private final Ingredient star;
    private final ItemStackTemplate result;

    public FireworkRocketRecipe(final Ingredient shell, final Ingredient fuel, final Ingredient star, final ItemStackTemplate result) {
        this.shell = shell;
        this.fuel = fuel;
        this.star = star;
        this.result = result;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() < 2) {
            return false;
        }
        boolean hasShell = false;
        int fuelCount = 0;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                if (this.shell.test(itemStack)) {
                    if (hasShell) {
                        return false;
                    }
                    hasShell = true;
                } else if (this.fuel.test(itemStack)) {
                    fuelCount++;
                    if (fuelCount > 3) {
                        return false;
                    }
                } else if (!this.star.test(itemStack)) {
                    return false;
                }
            }
        }
        return hasShell && fuelCount >= 1;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        FireworkExplosion explosion;
        List<FireworkExplosion> explosions = new ArrayList<>();
        int fuelCount = 0;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                if (this.fuel.test(itemStack)) {
                    fuelCount++;
                } else if (this.star.test(itemStack) && (explosion = (FireworkExplosion) itemStack.get(DataComponents.FIREWORK_EXPLOSION)) != null) {
                    explosions.add(explosion);
                }
            }
        }
        DataComponentPatch components = DataComponentPatch.builder().set(DataComponents.FIREWORKS, new Fireworks(fuelCount, explosions)).build();
        return this.result.apply(components);
    }

    @Override // net.minecraft.world.item.crafting.CustomRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }
}
