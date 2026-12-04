package net.minecraft.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/core/Cloner.class */
public class Cloner<T> {
    private final Codec<T> directCodec;

    private Cloner(final Codec<T> directCodec) {
        this.directCodec = directCodec;
    }

    public T clone(final T value, final HolderGetter.Provider from, final HolderGetter.Provider to) {
        DynamicOps<Object> sourceOps = from.createSerializationContext(JavaOps.INSTANCE);
        DynamicOps<Object> targetOps = to.createSerializationContext(JavaOps.INSTANCE);
        Object serialized = this.directCodec.encodeStart(sourceOps, value).getOrThrow(error -> {
            return new IllegalStateException("Failed to encode: " + error);
        });
        return (T) this.directCodec.parse(targetOps, serialized).getOrThrow(error2 -> {
            return new IllegalStateException("Failed to decode: " + error2);
        });
    }

    /* loaded from: client (1).jar:net/minecraft/core/Cloner$Factory.class */
    public static class Factory {
        private final Map<ResourceKey<? extends Registry<?>>, Cloner<?>> codecs = new HashMap();

        public <T> Factory addCodec(final ResourceKey<? extends Registry<? extends T>> key, final Codec<T> codec) {
            this.codecs.put(key, new Cloner<>(codec));
            return this;
        }

        public <T> Cloner<T> cloner(final ResourceKey<? extends Registry<? extends T>> key) {
            return (Cloner<T>) this.codecs.get(key);
        }
    }
}
