package net.minecraft.client.data.models.blockstates;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.client.renderer.block.dispatch.multipart.Condition;
import net.minecraft.client.renderer.block.dispatch.multipart.KeyValueCondition;
import net.minecraft.world.level.block.state.properties.Property;

/* loaded from: client (1).jar:net/minecraft/client/data/models/blockstates/ConditionBuilder.class */
public class ConditionBuilder {
    private final ImmutableMap.Builder<String, KeyValueCondition.Terms> terms = ImmutableMap.builder();

    private <T extends Comparable<T>> void putValue(final Property<T> property, final KeyValueCondition.Terms term) {
        this.terms.put(property.getName(), term);
    }

    public final <T extends Comparable<T>> ConditionBuilder term(final Property<T> property, final T value) {
        putValue(property, new KeyValueCondition.Terms(List.of(new KeyValueCondition.Term(property.getName(value), false))));
        return this;
    }

    @SafeVarargs
    public final <T extends Comparable<T>> ConditionBuilder term(final Property<T> property, final T value, final T... values) {
        Stream concat = Stream.concat(Stream.of(value), Stream.of((Object[]) values));
        Objects.requireNonNull(property);
        List<KeyValueCondition.Term> terms = concat.map(this::getName).sorted().distinct().map(v -> {
            return new KeyValueCondition.Term(v, false);
        }).toList();
        putValue(property, new KeyValueCondition.Terms(terms));
        return this;
    }

    public final <T extends Comparable<T>> ConditionBuilder negatedTerm(final Property<T> property, final T value) {
        putValue(property, new KeyValueCondition.Terms(List.of(new KeyValueCondition.Term(property.getName(value), true))));
        return this;
    }

    public Condition build() {
        return new KeyValueCondition(this.terms.buildOrThrow());
    }
}
