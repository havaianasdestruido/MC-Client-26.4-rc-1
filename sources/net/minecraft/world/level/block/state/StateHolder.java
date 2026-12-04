package net.minecraft.world.level.block.state;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Contract;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/StateHolder.class */
public abstract class StateHolder<O, S> {
    private static final int VALUE_NOT_FOUND = -1;
    public static final String ID_TAG = "id";
    public static final String PROPERTIES_TAG = "properties";
    protected final O owner;
    private final Property<?>[] propertyKeys;
    private final Comparable<?>[] propertyValues;
    private S[][] neighbors;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !StateHolder.class.desiredAssertionStatus();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public StateHolder(final O owner, final Property<?>[] propertyKeys, final Comparable<?>[] propertyValues) {
        if (!$assertionsDisabled && propertyKeys.length != propertyValues.length) {
            throw new AssertionError();
        }
        this.owner = owner;
        this.propertyKeys = propertyKeys;
        this.propertyValues = propertyValues;
    }

    public <T extends Comparable<T>> S cycle(final Property<T> property) {
        return setValue(property, (Comparable) findNextInCollection(property.getPossibleValues(), getValue(property)));
    }

    protected static <T> T findNextInCollection(final List<T> values, final T current) {
        int nextIndex = values.indexOf(current) + 1;
        return nextIndex == values.size() ? (T) values.getFirst() : values.get(nextIndex);
    }

    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(this.owner);
        if (!isSingletonState()) {
            builder.append('[');
            builder.append((String) getValues().map((v0) -> {
                return v0.toString();
            }).collect(Collectors.joining(",")));
            builder.append(']');
        }
        return builder.toString();
    }

    public final boolean equals(final Object obj) {
        return super.equals(obj);
    }

    public int hashCode() {
        return super.hashCode();
    }

    public Collection<Property<?>> getProperties() {
        return List.of((Object[]) this.propertyKeys);
    }

    private int valueIndex(final Property<?> property) {
        for (int i = 0; i < this.propertyKeys.length; i++) {
            if (this.propertyKeys[i] == property) {
                return i;
            }
        }
        return -1;
    }

    public boolean hasProperty(final Property<?> property) {
        return valueIndex(property) != -1;
    }

    private <T extends Comparable<T>> T getNullableValue(final Property<T> property) {
        int index = valueIndex(property);
        if (index == -1) {
            return null;
        }
        return property.getValueClass().cast(this.propertyValues[index]);
    }

    public <T extends Comparable<T>> T getValue(final Property<T> property) {
        T value = (T) getNullableValue(property);
        if (value == null) {
            throw new IllegalArgumentException("Cannot get property " + String.valueOf(property) + " as it does not exist in " + String.valueOf(this.owner));
        }
        return value;
    }

    public <T extends Comparable<T>> Optional<T> getOptionalValue(final Property<T> property) {
        return Optional.ofNullable(getNullableValue(property));
    }

    @Contract("_,!null->!null;_,null->_")
    public <T extends Comparable<T>> T getValueOrElse(final Property<T> property, final T defaultValue) {
        T value = (T) getNullableValue(property);
        return value != null ? value : defaultValue;
    }

    public <T extends Comparable<T>> S setValue(final Property<T> property, final T value) {
        int index = valueIndex(property);
        if (index == -1) {
            throw new IllegalArgumentException("Cannot set property " + String.valueOf(property) + " as it does not exist in " + String.valueOf(this.owner));
        }
        return setValueInternal(property, index, value);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T extends Comparable<T>> S trySetValue(final Property<T> property, final T value) {
        int index = valueIndex(property);
        if (index == -1) {
            return this;
        }
        return (S) setValueInternal(property, index, value);
    }

    private <T extends Comparable<T>> S setValueInternal(final Property<T> property, final int propertyIndex, final T value) {
        int valueIndex = property.getInternalIndex(value);
        if (valueIndex < 0) {
            throw new IllegalArgumentException("Cannot set property " + String.valueOf(property) + " to " + String.valueOf(value) + " on " + String.valueOf(this.owner) + ", it is not an allowed value");
        }
        return this.neighbors[propertyIndex][valueIndex];
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void initializeNeighbors(final S[][] neighbors) {
        if (this.neighbors != null) {
            throw new IllegalStateException();
        }
        this.neighbors = neighbors;
    }

    public boolean isSingletonState() {
        return this.propertyKeys.length == 0;
    }

    public Stream<Property.Value<?>> getValues() {
        int length = this.propertyKeys.length;
        if (length == 0) {
            return Stream.empty();
        }
        return IntStream.range(0, length).mapToObj(i -> {
            return createValue(this.propertyKeys[i], this.propertyValues[i]);
        });
    }

    private static <T extends Comparable<T>> Property.Value<T> createValue(final Property<T> propertyKey, final Comparable<?> propertyValue) {
        return new Property.Value<>(propertyKey, propertyValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <O, S extends StateHolder<O, S>> Codec<S> codec(final Codec<O> ownerCodec, final Function<O, S> defaultState, final Function<O, StateDefinition<O, S>> stateDefinition) {
        return ownerCodec.dispatch("id", s -> {
            return s.owner;
        }, o -> {
            StateDefinition<O, S> definition = (StateDefinition) stateDefinition.apply(o);
            StateHolder stateHolder = (StateHolder) defaultState.apply(o);
            if (definition.isSingletonState()) {
                return MapCodec.unit(stateHolder);
            }
            return definition.propertiesCodec().codec().lenientOptionalFieldOf(PROPERTIES_TAG).xmap(oo -> {
                return (StateHolder) oo.orElse(stateHolder);
            }, (v0) -> {
                return Optional.of(v0);
            });
        });
    }
}
