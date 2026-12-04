package net.minecraft.world.level.block.state.properties;

import com.google.common.collect.ImmutableMap;
import java.lang.Enum;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/properties/EnumProperty.class */
public final class EnumProperty<T extends Enum<T> & StringRepresentable> extends Property<T> {
    private final List<T> values;
    private final Map<String, T> names;
    private final int[] ordinalToIndex;

    private EnumProperty(final String name, final Class<T> clazz, final List<T> values) {
        super(name, clazz);
        if (values.isEmpty()) {
            throw new IllegalArgumentException("Trying to make empty EnumProperty '" + name + "'");
        }
        this.values = List.copyOf(values);
        Enum[] enumArr = (Enum[]) clazz.getEnumConstants();
        this.ordinalToIndex = new int[enumArr.length];
        for (Enum r0 : enumArr) {
            this.ordinalToIndex[r0.ordinal()] = values.indexOf(r0);
        }
        ImmutableMap.Builder<String, T> names = ImmutableMap.builder();
        for (T t : values) {
            String key = ((StringRepresentable) t).getSerializedName();
            names.put(key, t);
        }
        this.names = names.buildOrThrow();
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public List<T> getPossibleValues() {
        return this.values;
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public Optional<T> getValue(final String name) {
        return Optional.ofNullable((Enum) this.names.get(name));
    }

    /* JADX WARN: Incorrect types in method signature: (TT;)Ljava/lang/String; */
    @Override // net.minecraft.world.level.block.state.properties.Property
    public String getName(final Enum value) {
        return ((StringRepresentable) value).getSerializedName();
    }

    /* JADX WARN: Incorrect types in method signature: (TT;)I */
    @Override // net.minecraft.world.level.block.state.properties.Property
    public int getInternalIndex(final Enum value) {
        return this.ordinalToIndex[value.ordinal()];
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof EnumProperty) {
            EnumProperty<?> that = (EnumProperty) o;
            if (super.equals(o)) {
                return this.values.equals(that.values);
            }
            return false;
        }
        return false;
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public int generateHashCode() {
        int result = super.generateHashCode();
        return (31 * result) + this.values.hashCode();
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(final String name, final Class<T> clazz) {
        return create(name, clazz, t -> {
            return true;
        });
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(final String name, final Class<T> clazz, final Predicate<T> filter) {
        return create(name, clazz, (List) Arrays.stream((Enum[]) clazz.getEnumConstants()).filter(filter).collect(Collectors.toList()));
    }

    /* JADX WARN: Incorrect types in method signature: <T:Ljava/lang/Enum<TT;>;:Lnet/minecraft/util/StringRepresentable;>(Ljava/lang/String;Ljava/lang/Class<TT;>;[TT;)Lnet/minecraft/world/level/block/state/properties/EnumProperty<TT;>; */
    @SafeVarargs
    public static EnumProperty create(final String name, final Class clazz, final Enum... values) {
        return create(name, clazz, List.of((Object[]) values));
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(final String name, final Class<T> clazz, final List<T> values) {
        return new EnumProperty<>(name, clazz, values);
    }
}
