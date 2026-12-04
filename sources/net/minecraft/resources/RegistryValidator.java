package net.minecraft.resources;

import java.util.Map;
import net.minecraft.core.Registry;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/resources/RegistryValidator.class */
public interface RegistryValidator<T> {
    public static final RegistryValidator<?> NONE = registry, map -> {
    };
    public static final RegistryValidator<?> NON_EMPTY = registry, loadingErrors -> {
        if (registry.size() == 0) {
            loadingErrors.put(registry.key(), new IllegalStateException("Registry must be non-empty: " + String.valueOf(registry.key().identifier())));
        }
    };

    void validate(Registry<T> registry, Map<ResourceKey<?>, Exception> loadingErrors);

    static <T> RegistryValidator<T> none() {
        return (RegistryValidator<T>) NONE;
    }

    static <T> RegistryValidator<T> nonEmpty() {
        return (RegistryValidator<T>) NON_EMPTY;
    }
}
