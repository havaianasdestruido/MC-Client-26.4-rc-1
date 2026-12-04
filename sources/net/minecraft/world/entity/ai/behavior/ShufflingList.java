package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.Iterators;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.OptionalDynamic;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/ShufflingList.class */
public class ShufflingList<U> implements Iterable<U> {
    protected final List<WeightedEntry<U>> entries;
    private final RandomSource random;

    public ShufflingList() {
        this.random = RandomSource.create();
        this.entries = new ArrayList();
    }

    private ShufflingList(final List<WeightedEntry<U>> entries) {
        this.random = RandomSource.create();
        this.entries = new ArrayList(entries);
    }

    public static <U> Codec<ShufflingList<U>> codec(final Codec<U> elementCodec) {
        return WeightedEntry.codec(elementCodec).listOf().xmap(ShufflingList::new, l -> {
            return l.entries;
        });
    }

    public ShufflingList<U> add(final U data, final int weight) {
        this.entries.add(new WeightedEntry<>(data, weight));
        return this;
    }

    public ShufflingList<U> shuffle() {
        this.entries.forEach(k -> {
            k.setRandom(this.random.nextFloat());
        });
        this.entries.sort(Comparator.comparingDouble((v0) -> {
            return v0.getRandWeight();
        }));
        return this;
    }

    public Stream<U> stream() {
        return (Stream<U>) this.entries.stream().map((v0) -> {
            return v0.getData();
        });
    }

    @Override // java.lang.Iterable
    public Iterator<U> iterator() {
        return Iterators.transform(this.entries.iterator(), (v0) -> {
            return v0.getData();
        });
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/ShufflingList$WeightedEntry.class */
    public static class WeightedEntry<T> {
        private final T data;
        private final int weight;
        private double randWeight;

        private WeightedEntry(final T data, final int weight) {
            this.weight = weight;
            this.data = data;
        }

        private double getRandWeight() {
            return this.randWeight;
        }

        private void setRandom(final float random) {
            this.randWeight = -Math.pow(random, 1.0f / this.weight);
        }

        public T getData() {
            return this.data;
        }

        public int getWeight() {
            return this.weight;
        }

        public String toString() {
            return this.weight + ":" + String.valueOf(this.data);
        }

        public static <E> Codec<WeightedEntry<E>> codec(final Codec<E> elementCodec) {
            return new Codec<WeightedEntry<E>>() { // from class: net.minecraft.world.entity.ai.behavior.ShufflingList.WeightedEntry.1
                public /* bridge */ /* synthetic */ DataResult encode(final Object input, final DynamicOps ops, final Object prefix) {
                    return encode((WeightedEntry) ((WeightedEntry) input), (DynamicOps<DynamicOps>) ops, (DynamicOps) prefix);
                }

                public <T> DataResult<Pair<WeightedEntry<E>, T>> decode(final DynamicOps<T> ops, final T input) {
                    Dynamic<T> map = new Dynamic<>(ops, input);
                    OptionalDynamic optionalDynamic = map.get("data");
                    Codec codec = elementCodec;
                    Objects.requireNonNull(codec);
                    return optionalDynamic.flatMap(this::parse).map(data -> {
                        return new WeightedEntry(data, map.get("weight").asInt(1));
                    }).map(r -> {
                        return Pair.of(r, ops.empty());
                    });
                }

                public <T> DataResult<T> encode(final WeightedEntry<E> input, final DynamicOps<T> ops, final T prefix) {
                    return ops.mapBuilder().add("weight", ops.createInt(((WeightedEntry) input).weight)).add("data", elementCodec.encodeStart(ops, ((WeightedEntry) input).data)).build(prefix);
                }
            };
        }
    }

    public String toString() {
        return "ShufflingList[" + String.valueOf(this.entries) + "]";
    }
}
