package net.minecraft.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ByIdMap;

/* loaded from: client (1).jar:net/minecraft/client/AttackIndicatorStatus.class */
public enum AttackIndicatorStatus {
    OFF(0, "options.off"),
    CROSSHAIR(1, "options.attack.crosshair"),
    HOTBAR(2, "options.attack.hotbar");
    
    private static final IntFunction<AttackIndicatorStatus> BY_ID = ByIdMap.continuous(s -> {
        return s.id;
    }, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final Codec<AttackIndicatorStatus> LEGACY_CODEC;
    private final int id;
    private final Component caption;

    static {
        PrimitiveCodec primitiveCodec = Codec.INT;
        IntFunction<AttackIndicatorStatus> intFunction = BY_ID;
        Objects.requireNonNull(intFunction);
        LEGACY_CODEC = primitiveCodec.xmap((v1) -> {
            return r1.apply(v1);
        }, s -> {
            return Integer.valueOf(s.id);
        });
    }

    AttackIndicatorStatus(final int id, final String key) {
        this.id = id;
        this.caption = Component.translatable(key);
    }

    public Component caption() {
        return this.caption;
    }
}
