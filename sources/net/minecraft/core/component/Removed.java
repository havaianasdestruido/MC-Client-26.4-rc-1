package net.minecraft.core.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:net/minecraft/core/component/Removed.class */
public final class Removed {
    public static final Removed INSTANCE = new Removed();
    public static final Codec<Removed> CODEC = MapCodec.unitCodec(INSTANCE);

    private Removed() {
    }

    public String toString() {
        return "<removed>";
    }

    public static boolean isNotRemoved(final Object value) {
        return value != INSTANCE;
    }

    public static boolean isRemoved(final Object value) {
        return value == INSTANCE;
    }

    public static Object nullToRemoved(final Object value) {
        return value == null ? INSTANCE : value;
    }

    public static Object removedToNull(final Object value) {
        if (value == INSTANCE) {
            return null;
        }
        return value;
    }
}
