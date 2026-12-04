package net.minecraft.util.context;

import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import org.jetbrains.annotations.Contract;

/* loaded from: client (1).jar:net/minecraft/util/context/ContextMap.class */
public final class ContextMap {
    public static final ContextMap EMPTY = new ContextMap(Map.of());
    private final Map<ContextKey<?>, Object> params;

    private ContextMap(final Map<ContextKey<?>, Object> params) {
        this.params = params;
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean has(final ContextKey<?> key) {
        return this.params.containsKey(key);
    }

    public <T> T getOrThrow(final ContextKey<T> key) {
        T value = (T) get(key);
        if (value == null) {
            throw new NoSuchElementException(key.name().toString());
        }
        return value;
    }

    public <T> T get(final ContextKey<T> key) {
        return (T) this.params.get(key);
    }

    @Contract("_,!null->!null; _,_->_")
    public <T> T getOrDefault(final ContextKey<T> param, final T _default) {
        return (T) this.params.getOrDefault(param, _default);
    }

    /* loaded from: client (1).jar:net/minecraft/util/context/ContextMap$Builder.class */
    public static class Builder {
        private final Map<ContextKey<?>, Object> params = new Reference2ObjectOpenHashMap();

        private Builder() {
        }

        public <T> Builder set(final ContextKey<T> param, final T value) {
            if (value == null) {
                this.params.remove(param);
            } else {
                this.params.put(param, value);
            }
            return this;
        }

        public <T> T get(final ContextKey<T> param) {
            return (T) this.params.get(param);
        }

        public ContextMap build() {
            if (this.params.isEmpty()) {
                return ContextMap.EMPTY;
            }
            return new ContextMap(new Reference2ObjectOpenHashMap(this.params));
        }

        public ContextMap buildAndValidate(final ContextKeySet paramSet) {
            Sets.SetView difference = Sets.difference(this.params.keySet(), paramSet.allowed());
            if (!difference.isEmpty()) {
                throw new IllegalArgumentException("Parameters not allowed in this parameter set: " + String.valueOf(difference));
            }
            Sets.SetView difference2 = Sets.difference(paramSet.required(), this.params.keySet());
            if (!difference2.isEmpty()) {
                throw new IllegalArgumentException("Missing required parameters: " + String.valueOf(difference2));
            }
            return build();
        }
    }
}
