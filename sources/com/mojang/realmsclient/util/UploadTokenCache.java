package com.mojang.realmsclient.util;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

/* loaded from: client (1).jar:com/mojang/realmsclient/util/UploadTokenCache.class */
public class UploadTokenCache {
    private static final Long2ObjectMap<String> TOKEN_CACHE = new Long2ObjectOpenHashMap();

    public static String get(final long realmId) {
        return (String) TOKEN_CACHE.get(realmId);
    }

    public static void invalidate(final long realmId) {
        TOKEN_CACHE.remove(realmId);
    }

    public static void put(final long realmId, final String token) {
        TOKEN_CACHE.put(realmId, token);
    }
}
