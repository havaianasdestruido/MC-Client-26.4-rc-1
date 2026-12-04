package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/BookCloningRecipe.class */
public class BookCloningRecipe extends CustomRecipe {
    public static final MinMaxBounds.Ints ALLOWED_BOOK_GENERATION_RANGES = MinMaxBounds.Ints.between(0, 2);
    public static final MinMaxBounds.Ints DEFAULT_BOOK_GENERATION_RANGES = MinMaxBounds.Ints.between(0, 1);
    private static final Codec<MinMaxBounds.Ints> ALLOWED_GENERATION_CODEC = MinMaxBounds.Ints.CODEC.validate(MinMaxBounds.validateContainedInRange(ALLOWED_BOOK_GENERATION_RANGES));
    public static final MapCodec<BookCloningRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Ingredient.CODEC.fieldOf("source").forGetter(o -> {
            return o.source;
        }), Ingredient.CODEC.fieldOf("material").forGetter(o2 -> {
            return o2.material;
        }), ALLOWED_GENERATION_CODEC.optionalFieldOf("allowed_generations", DEFAULT_BOOK_GENERATION_RANGES).forGetter(o3 -> {
            return o3.allowedGenerations;
        }), ItemStackTemplate.CODEC.fieldOf("result").forGetter(o4 -> {
            return o4.result;
        })).apply(i, BookCloningRecipe::new);
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, BookCloningRecipe> STREAM_CODEC = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, o -> {
        return o.source;
    }, Ingredient.CONTENTS_STREAM_CODEC, o2 -> {
        return o2.material;
    }, MinMaxBounds.Ints.STREAM_CODEC, o3 -> {
        return o3.allowedGenerations;
    }, ItemStackTemplate.STREAM_CODEC, o4 -> {
        return o4.result;
    }, BookCloningRecipe::new);
    public static final RecipeSerializer<BookCloningRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Ingredient source;
    private final Ingredient material;
    private final MinMaxBounds.Ints allowedGenerations;
    private final ItemStackTemplate result;

    public BookCloningRecipe(final Ingredient source, final Ingredient material, final MinMaxBounds.Ints allowedGenerations, final ItemStackTemplate result) {
        this.source = source;
        this.material = material;
        this.allowedGenerations = allowedGenerations;
        this.result = result;
    }

    private boolean canCraftCopy(final WrittenBookContent writtenBookContent) {
        return this.allowedGenerations.matches(writtenBookContent.generation());
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() < 2) {
            return false;
        }
        boolean hasMaterial = false;
        boolean hasSource = false;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                if (this.source.test(itemStack)) {
                    WrittenBookContent writtenBookContent = (WrittenBookContent) itemStack.get(DataComponents.WRITTEN_BOOK_CONTENT);
                    if (writtenBookContent == null || !canCraftCopy(writtenBookContent) || hasSource) {
                        return false;
                    }
                    hasSource = true;
                } else if (this.material.test(itemStack)) {
                    hasMaterial = true;
                } else {
                    return false;
                }
            }
        }
        return hasSource && hasMaterial;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public ItemStack assemble(final CraftingInput input) {
        int count = 0;
        ItemStack source = ItemStack.EMPTY;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack itemStack = input.getItem(slot);
            if (!itemStack.isEmpty()) {
                if (this.source.test(itemStack) && itemStack.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
                    if (!source.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                    source = itemStack;
                } else if (this.material.test(itemStack)) {
                    count++;
                } else {
                    return ItemStack.EMPTY;
                }
            }
        }
        WrittenBookContent sourceContent = (WrittenBookContent) source.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (sourceContent == null) {
            return ItemStack.EMPTY;
        }
        WrittenBookContent copiedContent = sourceContent.craftCopy();
        ItemStack result = TransmuteRecipe.createWithOriginalComponents(this.result, source, count - 1);
        result.set(DataComponents.WRITTEN_BOOK_CONTENT, copiedContent);
        return result;
    }

    @Override // net.minecraft.world.item.crafting.CraftingRecipe
    public NonNullList<ItemStack> getRemainingItems(final CraftingInput input) {
        NonNullList<ItemStack> result = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        int slot = 0;
        while (true) {
            if (slot >= result.size()) {
                break;
            }
            ItemStack itemStack = input.getItem(slot);
            ItemStackTemplate remainder = itemStack.getItem().getCraftingRemainder();
            if (remainder != null) {
                result.set(slot, remainder.create());
            } else if (itemStack.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
                result.set(slot, itemStack.copyWithCount(1));
                break;
            }
            slot++;
        }
        return result;
    }

    @Override // net.minecraft.world.item.crafting.CustomRecipe, net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer() {
        return SERIALIZER;
    }
}
