package net.minecraft.core;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.util.Either;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/core/HolderSet.class */
public interface HolderSet<T> extends Iterable<Holder<T>> {
    Stream<Holder<T>> stream();

    int size();

    boolean isBound();

    Either<TagKey<T>, List<Holder<T>>> unwrap();

    Optional<Holder<T>> getRandomElement(RandomSource random);

    Holder<T> get(int index);

    boolean contains(final Holder<T> value);

    boolean canSerializeIn(HolderOwner<T> owner);

    Optional<TagKey<T>> unwrapKey();

    /* loaded from: client (1).jar:net/minecraft/core/HolderSet$ListBacked.class */
    public static abstract class ListBacked<T> implements HolderSet<T> {
        protected abstract List<Holder<T>> contents();

        @Override // net.minecraft.core.HolderSet
        public int size() {
            return contents().size();
        }

        @Override // java.lang.Iterable
        public Spliterator<Holder<T>> spliterator() {
            return contents().spliterator();
        }

        @Override // java.lang.Iterable
        public Iterator<Holder<T>> iterator() {
            return contents().iterator();
        }

        @Override // net.minecraft.core.HolderSet
        public Stream<Holder<T>> stream() {
            return contents().stream();
        }

        @Override // net.minecraft.core.HolderSet
        public Optional<Holder<T>> getRandomElement(final RandomSource random) {
            return Util.getRandomSafe(contents(), random);
        }

        @Override // net.minecraft.core.HolderSet
        public Holder<T> get(final int index) {
            return contents().get(index);
        }

        @Override // net.minecraft.core.HolderSet
        public boolean canSerializeIn(final HolderOwner<T> owner) {
            return true;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/HolderSet$Direct.class */
    public static final class Direct<T> extends ListBacked<T> {
        private static final Direct<?> EMPTY = new Direct<>(List.of());
        private final List<Holder<T>> contents;
        private Set<Holder<T>> contentsSet;

        private Direct(final List<Holder<T>> contents) {
            this.contents = contents;
        }

        @Override // net.minecraft.core.HolderSet.ListBacked
        protected List<Holder<T>> contents() {
            return this.contents;
        }

        @Override // net.minecraft.core.HolderSet
        public boolean isBound() {
            return true;
        }

        @Override // net.minecraft.core.HolderSet
        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.right(this.contents);
        }

        @Override // net.minecraft.core.HolderSet
        public Optional<TagKey<T>> unwrapKey() {
            return Optional.empty();
        }

        @Override // net.minecraft.core.HolderSet
        public boolean contains(final Holder<T> value) {
            if (this.contentsSet == null) {
                this.contentsSet = Set.copyOf(this.contents);
            }
            return this.contentsSet.contains(value);
        }

        public String toString() {
            return "DirectSet[" + String.valueOf(this.contents) + "]";
        }

        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj instanceof Direct) {
                Direct<?> direct = (Direct) obj;
                if (this.contents.equals(direct.contents)) {
                    return true;
                }
            }
            return false;
        }

        public int hashCode() {
            return this.contents.hashCode();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/HolderSet$Named.class */
    public static class Named<T> extends ListBacked<T> {
        private final HolderOwner<T> owner;
        private final TagKey<T> key;
        private List<Holder<T>> contents;

        /* JADX INFO: Access modifiers changed from: protected */
        public Named(final HolderOwner<T> owner, final TagKey<T> key) {
            this.owner = owner;
            this.key = key;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public void bind(final List<Holder<T>> contents) {
            this.contents = List.copyOf(contents);
        }

        public TagKey<T> key() {
            return this.key;
        }

        @Override // net.minecraft.core.HolderSet.ListBacked
        protected List<Holder<T>> contents() {
            if (this.contents == null) {
                throw new IllegalStateException("Trying to access unbound tag '" + String.valueOf(this.key) + "' from registry " + String.valueOf(this.owner));
            }
            return this.contents;
        }

        @Override // net.minecraft.core.HolderSet
        public boolean isBound() {
            return this.contents != null;
        }

        @Override // net.minecraft.core.HolderSet
        public Either<TagKey<T>, List<Holder<T>>> unwrap() {
            return Either.left(this.key);
        }

        @Override // net.minecraft.core.HolderSet
        public Optional<TagKey<T>> unwrapKey() {
            return Optional.of(this.key);
        }

        @Override // net.minecraft.core.HolderSet
        public boolean contains(final Holder<T> value) {
            return value.is(this.key);
        }

        public String toString() {
            return "NamedSet(" + String.valueOf(this.key) + ")[" + String.valueOf(this.contents) + "]";
        }

        @Override // net.minecraft.core.HolderSet.ListBacked, net.minecraft.core.HolderSet
        public boolean canSerializeIn(final HolderOwner<T> context) {
            return context.canSerialize(this.owner);
        }
    }

    @VisibleForTesting
    @Deprecated
    static <T> Named<T> emptyNamed(final HolderOwner<T> owner, final TagKey<T> key) {
        return new Named<T>(owner, key) { // from class: net.minecraft.core.HolderSet.1
            @Override // net.minecraft.core.HolderSet.Named, net.minecraft.core.HolderSet.ListBacked
            protected List<Holder<T>> contents() {
                throw new UnsupportedOperationException("Tag " + String.valueOf(key()) + " can't be dereferenced during construction");
            }
        };
    }

    static <T> HolderSet<T> empty() {
        return Direct.EMPTY;
    }

    @SafeVarargs
    static <T> Direct<T> direct(final Holder<T>... values) {
        return new Direct<>(List.of((Object[]) values));
    }

    static <T> Direct<T> direct(final List<? extends Holder<T>> values) {
        return new Direct<>(List.copyOf(values));
    }

    @SafeVarargs
    static <E, T> Direct<T> direct(final Function<E, Holder<T>> holderGetter, final E... elements) {
        return direct(Stream.of((Object[]) elements).map(holderGetter).toList());
    }

    static <E, T> Direct<T> direct(final Function<E, Holder<T>> holderGetter, final Collection<E> elements) {
        return direct(elements.stream().map(holderGetter).toList());
    }
}
