package net.minecraft.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ByIdMap;

/* loaded from: client (1).jar:net/minecraft/client/PrioritizeChunkUpdates.class */
public enum PrioritizeChunkUpdates {
    NONE(0, "options.prioritizeChunkUpdates.none"),
    PLAYER_AFFECTED(1, "options.prioritizeChunkUpdates.byPlayer"),
    NEARBY(2, "options.prioritizeChunkUpdates.nearby");
    
    private static final IntFunction<PrioritizeChunkUpdates> BY_ID = ByIdMap.continuous(p -> {
        return p.id;
    }, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final Codec<PrioritizeChunkUpdates> LEGACY_CODEC;
    private final int id;
    private final Component caption;

    static {
        PrimitiveCodec primitiveCodec = Codec.INT;
        IntFunction<PrioritizeChunkUpdates> intFunction = BY_ID;
        Objects.requireNonNull(intFunction);
        LEGACY_CODEC = primitiveCodec.xmap((v1) -> {
            return r1.apply(v1);
        }, p -> {
            return Integer.valueOf(p.id);
        });
    }

    PrioritizeChunkUpdates(final int id, final String key) {
        this.id = id;
        this.caption = Component.translatable(key);
    }

    public Component caption() {
        return this.caption;
    }
}
