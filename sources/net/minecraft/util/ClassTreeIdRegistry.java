package net.minecraft.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

/* loaded from: client (1).jar:net/minecraft/util/ClassTreeIdRegistry.class */
public class ClassTreeIdRegistry {
    public static final int NO_ID_VALUE = -1;
    private final Object2IntMap<Class<?>> classToLastIdCache = (Object2IntMap) Util.make(new Object2IntOpenHashMap(), map -> {
        map.defaultReturnValue(-1);
    });

    public int getLastIdFor(final Class<?> clazz) {
        int newId;
        int id = this.classToLastIdCache.getInt(clazz);
        if (id != -1) {
            return id;
        }
        Class<?> superclass = clazz;
        do {
            Class<?> superclass2 = superclass.getSuperclass();
            superclass = superclass2;
            if (superclass2 != Object.class) {
                newId = this.classToLastIdCache.getInt(superclass);
            } else {
                return -1;
            }
        } while (newId == -1);
        return newId;
    }

    public int getCount(final Class<?> clazz) {
        return getLastIdFor(clazz) + 1;
    }

    public int define(final Class<?> clazz) {
        int id = getLastIdFor(clazz);
        int nextId = id == -1 ? 0 : id + 1;
        this.classToLastIdCache.put(clazz, nextId);
        return nextId;
    }
}
