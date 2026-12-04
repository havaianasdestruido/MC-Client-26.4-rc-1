package com.mojang.blaze3d.platform;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/DebugMemoryUntracker.class */
public class DebugMemoryUntracker {
    private static final MethodHandle UNTRACK = (MethodHandle) Util.make(() -> {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            Class<?> debugAllocator = Class.forName("org.lwjgl.system.MemoryManage$DebugAllocator");
            Method reflectionUntrack = debugAllocator.getDeclaredMethod("untrack", Long.TYPE);
            reflectionUntrack.setAccessible(true);
            Field allocatorField = Class.forName("org.lwjgl.system.MemoryUtil$LazyInit").getDeclaredField("ALLOCATOR");
            allocatorField.setAccessible(true);
            Object allocator = allocatorField.get(null);
            if (debugAllocator.isInstance(allocator)) {
                return lookup.unreflect(reflectionUntrack);
            }
            return null;
        } catch (ClassNotFoundException | IllegalAccessException | NoSuchFieldException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    });

    public static void untrack(final long address) {
        if (UNTRACK == null) {
            return;
        }
        try {
            (void) UNTRACK.invoke(address);
        } catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
    }
}
