package net.minecraft.util.context;

import com.google.common.base.Joiner;
import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.ComponentUtils;

/* loaded from: client (1).jar:net/minecraft/util/context/ContextKeySet.class */
public class ContextKeySet {
    private final Set<ContextKey<?>> required;
    private final Set<ContextKey<?>> allowed;

    private ContextKeySet(final Set<ContextKey<?>> required, final Set<ContextKey<?>> optional) {
        this.required = Set.copyOf(required);
        this.allowed = Set.copyOf(Sets.union(required, optional));
    }

    public Set<ContextKey<?>> required() {
        return this.required;
    }

    public Set<ContextKey<?>> allowed() {
        return this.allowed;
    }

    public String toString() {
        return "[" + Joiner.on(ComponentUtils.DEFAULT_SEPARATOR_TEXT).join(this.allowed.stream().map(k -> {
            return (this.required.contains(k) ? "!" : LocalTime.ROOT_LOCALE) + String.valueOf(k.name());
        }).iterator()) + "]";
    }

    /* loaded from: client (1).jar:net/minecraft/util/context/ContextKeySet$Builder.class */
    public static class Builder {
        private final Set<ContextKey<?>> required = Sets.newIdentityHashSet();
        private final Set<ContextKey<?>> optional = Sets.newIdentityHashSet();

        public Builder required(final ContextKey<?> param) {
            if (this.optional.contains(param)) {
                throw new IllegalArgumentException("Parameter " + String.valueOf(param.name()) + " is already optional");
            }
            this.required.add(param);
            return this;
        }

        public Builder optional(final ContextKey<?> param) {
            if (this.required.contains(param)) {
                throw new IllegalArgumentException("Parameter " + String.valueOf(param.name()) + " is already required");
            }
            this.optional.add(param);
            return this;
        }

        public ContextKeySet build() {
            return new ContextKeySet(this.required, this.optional);
        }
    }
}
