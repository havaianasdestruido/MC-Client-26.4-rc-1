package net.minecraft;

import java.util.Objects;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/CharPredicate.class */
public interface CharPredicate {
    boolean test(char value);

    default CharPredicate and(final CharPredicate other) {
        Objects.requireNonNull(other);
        return value -> {
            return test(value) && other.test(value);
        };
    }

    default CharPredicate negate() {
        return value -> {
            return !test(value);
        };
    }

    default CharPredicate or(final CharPredicate other) {
        Objects.requireNonNull(other);
        return value -> {
            return test(value) || other.test(value);
        };
    }
}
