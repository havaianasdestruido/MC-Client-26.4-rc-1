package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.HolderSetCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.ItemLike;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/Ingredient.class */
public final class Ingredient implements Predicate<ItemStack>, StackedContents.IngredientInfo<Holder<Item>> {
    public static final StreamCodec<RegistryFriendlyByteBuf, Ingredient> CONTENTS_STREAM_CODEC = ByteBufCodecs.holderSet(Registries.ITEM).map(Ingredient::new, i -> {
        return i.values;
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> OPTIONAL_CONTENTS_STREAM_CODEC = ByteBufCodecs.holderSet(Registries.ITEM).map(ingredient -> {
        return ingredient.size() == 0 ? Optional.empty() : Optional.of(new Ingredient(ingredient));
    }, ingredient2 -> {
        return (HolderSet) ingredient2.map(i -> {
            return i.values;
        }).orElse(HolderSet.empty());
    });
    public static final Codec<HolderSet<Item>> NON_AIR_HOLDER_SET_CODEC = HolderSetCodec.create(Registries.ITEM, Item.CODEC, false);
    public static final Codec<Ingredient> CODEC = ExtraCodecs.nonEmptyHolderSet(NON_AIR_HOLDER_SET_CODEC).xmap(Ingredient::new, i -> {
        return i.values;
    });
    private final HolderSet<Item> values;

    private Ingredient(final HolderSet<Item> values) {
        values.unwrap().ifRight(directValues -> {
            if (directValues.isEmpty()) {
                throw new UnsupportedOperationException("Ingredients can't be empty");
            }
            if (directValues.contains(Items.AIR.builtInRegistryHolder())) {
                throw new UnsupportedOperationException("Ingredient can't contain air");
            }
        });
        this.values = values;
    }

    public static boolean testOptionalIngredient(final Optional<Ingredient> ingredient, final ItemStack stack) {
        Optional<U> map = ingredient.map(value -> {
            return Boolean.valueOf(value.test(stack));
        });
        Objects.requireNonNull(stack);
        return ((Boolean) map.orElseGet(this::isEmpty)).booleanValue();
    }

    @Deprecated
    public Stream<Holder<Item>> items() {
        return this.values.stream();
    }

    public boolean isEmpty() {
        return this.values.size() == 0;
    }

    @Override // java.util.function.Predicate
    public boolean test(final ItemStack input) {
        return input.is((HolderSet) this.values);
    }

    @Override // net.minecraft.world.entity.player.StackedContents.IngredientInfo
    public boolean acceptsItem(final Holder<Item> item) {
        return this.values.contains(item);
    }

    public boolean equals(final Object o) {
        if (o instanceof Ingredient) {
            Ingredient other = (Ingredient) o;
            return Objects.equals(this.values, other.values);
        }
        return false;
    }

    public int hashCode() {
        return Objects.hashCode(this.values);
    }

    public static Ingredient of(final ItemLike itemLike) {
        return new Ingredient(HolderSet.direct(itemLike.asItem().builtInRegistryHolder()));
    }

    public static Ingredient of(final ItemLike... items) {
        return of(Arrays.stream(items));
    }

    public static Ingredient of(final Holder<Item> item) {
        return new Ingredient(HolderSet.direct(item));
    }

    @SafeVarargs
    public static Ingredient of(final Holder<Item>... items) {
        return new Ingredient(HolderSet.direct(items));
    }

    public static Ingredient of(final Stream<? extends ItemLike> items) {
        return new Ingredient(HolderSet.direct(items.map(e -> {
            return e.asItem().builtInRegistryHolder();
        }).toList()));
    }

    public static Ingredient of(final HolderSet<Item> tag) {
        return new Ingredient(tag);
    }

    public SlotDisplay display() {
        return new SlotDisplay.TagSlotDisplay(this.values);
    }

    public static SlotDisplay optionalIngredientToDisplay(final Optional<Ingredient> ingredient) {
        return (SlotDisplay) ingredient.map((v0) -> {
            return v0.display();
        }).orElse(SlotDisplay.Empty.INSTANCE);
    }

    private static SlotDisplay displayForSingleItem(final Holder<Item> item) {
        SlotDisplay inputDisplay = new SlotDisplay.ItemSlotDisplay(item);
        ItemStackTemplate remainderStack = item.value().getCraftingRemainder();
        if (remainderStack != null) {
            SlotDisplay remainderDisplay = new SlotDisplay.ItemStackSlotDisplay(remainderStack);
            return new SlotDisplay.WithRemainder(inputDisplay, remainderDisplay);
        }
        return inputDisplay;
    }

    public Optional<Holder<Item>> getSingleItem() {
        if (this.values.size() != 1) {
            return Optional.empty();
        }
        return Optional.of(this.values.get(0));
    }
}
