package net.minecraft.world.level.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.ValueInput;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/ValueInputContextHelper.class */
public class ValueInputContextHelper {
    private final HolderGetter.Provider lookup;
    private final DynamicOps<Tag> ops;
    private final ValueInput.ValueInputList emptyChildList = new ValueInput.ValueInputList(this) { // from class: net.minecraft.world.level.storage.ValueInputContextHelper.1
        {
            Objects.requireNonNull(this);
        }

        @Override // net.minecraft.world.level.storage.ValueInput.ValueInputList
        public boolean isEmpty() {
            return true;
        }

        @Override // net.minecraft.world.level.storage.ValueInput.ValueInputList
        public Stream<ValueInput> stream() {
            return Stream.empty();
        }

        @Override // java.lang.Iterable
        public Iterator<ValueInput> iterator() {
            return Collections.emptyIterator();
        }
    };
    private final ValueInput.TypedInputList<Object> emptyTypedList = new ValueInput.TypedInputList<Object>(this) { // from class: net.minecraft.world.level.storage.ValueInputContextHelper.2
        {
            Objects.requireNonNull(this);
        }

        @Override // net.minecraft.world.level.storage.ValueInput.TypedInputList
        public boolean isEmpty() {
            return true;
        }

        @Override // net.minecraft.world.level.storage.ValueInput.TypedInputList
        public Stream<Object> stream() {
            return Stream.empty();
        }

        @Override // java.lang.Iterable
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }
    };
    private final ValueInput empty = new ValueInput(this) { // from class: net.minecraft.world.level.storage.ValueInputContextHelper.3
        final /* synthetic */ ValueInputContextHelper this$0;

        {
            Objects.requireNonNull(this);
            this.this$0 = this;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public <T> Optional<T> read(final String name, final Codec<T> codec) {
            return Optional.empty();
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public <T> Optional<T> read(final MapCodec<T> codec) {
            return Optional.empty();
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public Optional<ValueInput> child(final String name) {
            return Optional.empty();
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public ValueInput childOrEmpty(final String name) {
            return this;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public Optional<ValueInput.ValueInputList> childrenList(final String name) {
            return Optional.empty();
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public ValueInput.ValueInputList childrenListOrEmpty(final String name) {
            return this.this$0.emptyChildList;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public <T> Optional<ValueInput.TypedInputList<T>> list(final String name, final Codec<T> codec) {
            return Optional.empty();
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public <T> ValueInput.TypedInputList<T> listOrEmpty(final String name, final Codec<T> codec) {
            return this.this$0.emptyTypedList();
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public boolean getBooleanOr(final String name, final boolean defaultValue) {
            return defaultValue;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public byte getByteOr(final String name, final byte defaultValue) {
            return defaultValue;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public int getShortOr(final String name, final short defaultValue) {
            return defaultValue;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public Optional<Integer> getInt(final String name) {
            return Optional.empty();
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public int getIntOr(final String name, final int defaultValue) {
            return defaultValue;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public long getLongOr(final String name, final long defaultValue) {
            return defaultValue;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public Optional<Long> getLong(final String name) {
            return Optional.empty();
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public float getFloatOr(final String name, final float defaultValue) {
            return defaultValue;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public double getDoubleOr(final String name, final double defaultValue) {
            return defaultValue;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public Optional<String> getString(final String name) {
            return Optional.empty();
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public String getStringOr(final String name, final String defaultValue) {
            return defaultValue;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public HolderGetter.Provider lookup() {
            return this.this$0.lookup;
        }

        @Override // net.minecraft.world.level.storage.ValueInput
        public Optional<int[]> getIntArray(final String name) {
            return Optional.empty();
        }
    };

    public ValueInputContextHelper(final HolderGetter.Provider lookup, final DynamicOps<Tag> ops) {
        this.lookup = lookup;
        this.ops = lookup.createSerializationContext(ops);
    }

    public DynamicOps<Tag> ops() {
        return this.ops;
    }

    public HolderGetter.Provider lookup() {
        return this.lookup;
    }

    public ValueInput empty() {
        return this.empty;
    }

    public ValueInput.ValueInputList emptyList() {
        return this.emptyChildList;
    }

    public <T> ValueInput.TypedInputList<T> emptyTypedList() {
        return (ValueInput.TypedInputList<T>) this.emptyTypedList;
    }
}
