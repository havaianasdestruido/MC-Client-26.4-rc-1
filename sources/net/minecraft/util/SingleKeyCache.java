package net.minecraft.util;

import java.util.Objects;
import java.util.function.Function;

/* loaded from: client (1).jar:net/minecraft/util/SingleKeyCache.class */
public class SingleKeyCache<K, V> {
    private final Function<K, V> computeValue;
    private K cacheKey = null;
    private V cachedValue;

    public SingleKeyCache(final Function<K, V> computeValue) {
        this.computeValue = computeValue;
    }

    public V getValue(final K cacheKey) {
        if (this.cachedValue == null || !Objects.equals(this.cacheKey, cacheKey)) {
            this.cachedValue = this.computeValue.apply(cacheKey);
            this.cacheKey = cacheKey;
        }
        return this.cachedValue;
    }
}
