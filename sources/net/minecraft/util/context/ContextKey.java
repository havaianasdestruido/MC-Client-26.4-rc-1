package net.minecraft.util.context;

import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/util/context/ContextKey.class */
public class ContextKey<T> {
    private final Identifier name;

    public ContextKey(final Identifier name) {
        this.name = name;
    }

    public static <T> ContextKey<T> vanilla(final String name) {
        return new ContextKey<>(Identifier.withDefaultNamespace(name));
    }

    public Identifier name() {
        return this.name;
    }

    public String toString() {
        return "<parameter " + String.valueOf(this.name) + ">";
    }
}
