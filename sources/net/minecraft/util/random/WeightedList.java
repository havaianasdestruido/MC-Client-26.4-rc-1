package net.minecraft.util.random;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/util/random/WeightedList.class */
public final class WeightedList<E> {
    private static final int FLAT_THRESHOLD = 64;
    private final int totalWeight;
    private final List<Weighted<E>> items;
    private final Selector<E> selector;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/random/WeightedList$Selector.class */
    public interface Selector<E> {
        E get(int selection);
    }

    private WeightedList(final List<? extends Weighted<E>> items) {
        this.items = List.copyOf(items);
        this.totalWeight = WeightedRandom.getTotalWeight(items, (v0) -> {
            return v0.weight();
        });
        if (this.totalWeight == 0) {
            this.selector = null;
        } else if (this.totalWeight < 64) {
            this.selector = new Flat(this.items, this.totalWeight);
        } else {
            this.selector = new Compact(this.items);
        }
    }

    public static <E> WeightedList<E> of() {
        return new WeightedList<>(List.of());
    }

    public static <E> WeightedList<E> of(final E value) {
        return new WeightedList<>(List.of(new Weighted(value, 1)));
    }

    public static <E> WeightedList<E> of(final E... items) {
        Builder<E> builder = builder();
        for (E item : items) {
            builder.add(item);
        }
        return builder.build();
    }

    @SafeVarargs
    public static <E> WeightedList<E> of(final Weighted<E>... items) {
        return new WeightedList<>(List.of((Object[]) items));
    }

    public static <E> WeightedList<E> of(final List<Weighted<E>> items) {
        return new WeightedList<>(items);
    }

    public static <E> Builder<E> builder() {
        return new Builder<>();
    }

    public boolean isEmpty() {
        return this.selector == null;
    }

    public <T> WeightedList<T> map(final Function<E, T> mapper) {
        return new WeightedList<>(Lists.transform(this.items, e -> {
            return e.map(mapper);
        }));
    }

    public Optional<E> getRandom(final RandomSource random) {
        if (this.selector == null) {
            return Optional.empty();
        }
        int selection = random.nextInt(this.totalWeight);
        return Optional.of(this.selector.get(selection));
    }

    public E getRandomOrThrow(final RandomSource random) {
        if (this.selector == null) {
            throw new IllegalStateException("Weighted list has no elements");
        }
        int selection = random.nextInt(this.totalWeight);
        return this.selector.get(selection);
    }

    public List<Weighted<E>> unwrap() {
        return this.items;
    }

    private static <E> Codec<WeightedList<E>> entryToListCodec(final Codec<Weighted<E>> weightedElementCodec) {
        return weightedElementCodec.listOf().xmap(WeightedList::of, (v0) -> {
            return v0.unwrap();
        });
    }

    public static <E> Codec<WeightedList<E>> codec(final Codec<E> elementCodec) {
        return entryToListCodec(Weighted.codec(elementCodec));
    }

    public static <E> Codec<WeightedList<E>> codec(final MapCodec<E> elementCodec) {
        return entryToListCodec(Weighted.codec(elementCodec));
    }

    private static <E> Codec<WeightedList<E>> entryToNonEmptyListCodec(final Codec<Weighted<E>> weightedElementCodec) {
        return entryToListCodec(weightedElementCodec).validate(list -> {
            return list.isEmpty() ? DataResult.error(() -> {
                return "Weighted list must contain at least one entry with non-zero weight";
            }) : DataResult.success(list);
        });
    }

    public static <E> Codec<WeightedList<E>> nonEmptyCodec(final Codec<E> elementCodec) {
        return entryToNonEmptyListCodec(Weighted.codec(elementCodec));
    }

    public static <E> Codec<WeightedList<E>> nonEmptyCodec(final MapCodec<E> elementCodec) {
        return entryToNonEmptyListCodec(Weighted.codec(elementCodec));
    }

    public static <E, B extends ByteBuf> StreamCodec<B, WeightedList<E>> streamCodec(final StreamCodec<B, E> elementCodec) {
        return Weighted.streamCodec(elementCodec).apply(ByteBufCodecs.list()).map(WeightedList::of, (v0) -> {
            return v0.unwrap();
        });
    }

    public boolean contains(final E value) {
        for (Weighted<E> item : this.items) {
            if (item.value().equals(value)) {
                return true;
            }
        }
        return false;
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof WeightedList) {
            WeightedList<?> list = (WeightedList) obj;
            return this.totalWeight == list.totalWeight && Objects.equals(this.items, list.items);
        }
        return false;
    }

    public int hashCode() {
        int result = this.totalWeight;
        return (31 * result) + this.items.hashCode();
    }

    /* loaded from: client (1).jar:net/minecraft/util/random/WeightedList$Builder.class */
    public static class Builder<E> {
        private final ImmutableList.Builder<Weighted<E>> result = ImmutableList.builder();

        public Builder<E> add(final E item) {
            return add(item, 1);
        }

        public Builder<E> add(final E item, final int weight) {
            this.result.add(new Weighted(item, weight));
            return this;
        }

        public Builder<E> addAll(final WeightedList<E> other) {
            this.result.addAll(other.unwrap());
            return this;
        }

        public WeightedList<E> build() {
            return new WeightedList<>(this.result.build());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/random/WeightedList$Flat.class */
    private static class Flat<E> implements Selector<E> {
        private final Object[] entries;

        private Flat(final List<Weighted<E>> entries, final int totalWeight) {
            this.entries = new Object[totalWeight];
            int i = 0;
            for (Weighted<E> entry : entries) {
                int weight = entry.weight();
                Arrays.fill(this.entries, i, i + weight, entry.value());
                i += weight;
            }
        }

        @Override // net.minecraft.util.random.WeightedList.Selector
        public E get(final int selection) {
            return (E) this.entries[selection];
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/random/WeightedList$Compact.class */
    private static class Compact<E> implements Selector<E> {
        private final Weighted<?>[] entries;

        private Compact(final List<Weighted<E>> entries) {
            this.entries = (Weighted[]) entries.toArray(x$0 -> {
                return new Weighted[x$0];
            });
        }

        @Override // net.minecraft.util.random.WeightedList.Selector
        public E get(int selection) {
            Weighted<?>[] weightedArr;
            for (Weighted<?> entry : this.entries) {
                selection -= entry.weight();
                if (selection < 0) {
                    return (E) entry.value();
                }
            }
            throw new IllegalStateException(selection + " exceeded total weight");
        }
    }
}
