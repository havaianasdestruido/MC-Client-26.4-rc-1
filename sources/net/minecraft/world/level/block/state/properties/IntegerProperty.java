package net.minecraft.world.level.block.state.properties;

import it.unimi.dsi.fastutil.ints.IntImmutableList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/properties/IntegerProperty.class */
public final class IntegerProperty extends Property<Integer> {
    private final IntImmutableList values;
    private final int min;
    private final int max;

    private IntegerProperty(final String name, final int min, final int max) {
        super(name, Integer.class);
        if (min < 0) {
            throw new IllegalArgumentException("Min value of " + name + " must be 0 or greater");
        }
        if (max <= min) {
            throw new IllegalArgumentException("Max value of " + name + " must be greater than min (" + min + ")");
        }
        this.min = min;
        this.max = max;
        this.values = IntImmutableList.toList(IntStream.range(min, max + 1));
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public List<Integer> getPossibleValues() {
        return this.values;
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof IntegerProperty) {
            IntegerProperty that = (IntegerProperty) o;
            if (super.equals(o)) {
                return this.values.equals(that.values);
            }
            return false;
        }
        return false;
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public int generateHashCode() {
        return (31 * super.generateHashCode()) + this.values.hashCode();
    }

    public static IntegerProperty create(final String name, final int min, final int max) {
        return new IntegerProperty(name, min, max);
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public Optional<Integer> getValue(final String name) {
        try {
            int value = Integer.parseInt(name);
            return (value < this.min || value > this.max) ? Optional.empty() : Optional.of(Integer.valueOf(value));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public String getName(final Integer value) {
        return value.toString();
    }

    @Override // net.minecraft.world.level.block.state.properties.Property
    public int getInternalIndex(final Integer value) {
        if (value.intValue() <= this.max) {
            return value.intValue() - this.min;
        }
        return -1;
    }
}
