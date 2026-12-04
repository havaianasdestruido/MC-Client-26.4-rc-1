package net.minecraft.core;

import com.mojang.serialization.Lifecycle;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/core/DefaultedMappedRegistry.class */
public class DefaultedMappedRegistry<T> extends MappedRegistry<T> implements DefaultedRegistry<T> {
    private final Identifier defaultKey;
    private Holder.Reference<T> defaultValue;

    public DefaultedMappedRegistry(final String defaultKey, final ResourceKey<? extends Registry<T>> key, final Lifecycle lifecycle, final boolean intrusiveHolders) {
        super(key, lifecycle, intrusiveHolders);
        this.defaultKey = Identifier.parse(defaultKey);
    }

    @Override // net.minecraft.core.MappedRegistry, net.minecraft.core.WritableRegistry
    public Holder.Reference<T> register(final ResourceKey<T> key, final T value, final RegistrationInfo registrationInfo) {
        Holder.Reference<T> result = super.register((ResourceKey<ResourceKey<T>>) key, (ResourceKey<T>) value, registrationInfo);
        if (this.defaultKey.equals(key.identifier())) {
            this.defaultValue = result;
        }
        return result;
    }

    @Override // net.minecraft.core.MappedRegistry, net.minecraft.core.Registry, net.minecraft.core.IdMap
    public int getId(final T thing) {
        int id = super.getId(thing);
        return id == -1 ? super.getId(this.defaultValue.value()) : id;
    }

    @Override // net.minecraft.core.MappedRegistry, net.minecraft.core.Registry, net.minecraft.core.DefaultedRegistry
    public Identifier getKey(final T thing) {
        Identifier k = super.getKey(thing);
        return k == null ? this.defaultKey : k;
    }

    @Override // net.minecraft.core.MappedRegistry, net.minecraft.core.Registry, net.minecraft.core.DefaultedRegistry
    public T getValue(final Identifier key) {
        T t = (T) super.getValue(key);
        return t == null ? this.defaultValue.value() : t;
    }

    @Override // net.minecraft.core.Registry
    public Optional<T> getOptional(final Identifier key) {
        return Optional.ofNullable(super.getValue(key));
    }

    @Override // net.minecraft.core.MappedRegistry, net.minecraft.core.Registry
    public Optional<Holder.Reference<T>> getAny() {
        return Optional.ofNullable(this.defaultValue);
    }

    @Override // net.minecraft.core.MappedRegistry, net.minecraft.core.IdMap, net.minecraft.core.DefaultedRegistry
    public T byId(final int id) {
        T t = (T) super.byId(id);
        return t == null ? this.defaultValue.value() : t;
    }

    @Override // net.minecraft.core.MappedRegistry, net.minecraft.core.Registry
    public Optional<Holder.Reference<T>> getRandom(final RandomSource random) {
        return super.getRandom(random).or(() -> {
            return Optional.of(this.defaultValue);
        });
    }

    @Override // net.minecraft.core.DefaultedRegistry
    public Identifier getDefaultKey() {
        return this.defaultKey;
    }
}
