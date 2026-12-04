package net.minecraft.server.level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.util.ByIdMap;

/* loaded from: client (1).jar:net/minecraft/server/level/ParticleStatus.class */
public enum ParticleStatus {
    ALL(0, "options.particles.all"),
    DECREASED(1, "options.particles.decreased"),
    MINIMAL(2, "options.particles.minimal");
    
    public static final EnumStreamCodec<ParticleStatus> STREAM_CODEC = ByteBufCodecs.enumCodec(ParticleStatus.class, s -> {
        return s.id;
    }, ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final Codec<ParticleStatus> LEGACY_CODEC;
    private final int id;
    private final Component caption;

    static {
        PrimitiveCodec primitiveCodec = Codec.INT;
        EnumStreamCodec<ParticleStatus> enumStreamCodec = STREAM_CODEC;
        Objects.requireNonNull(enumStreamCodec);
        LEGACY_CODEC = primitiveCodec.xmap((v1) -> {
            return r1.byId(v1);
        }, s -> {
            return Integer.valueOf(s.id);
        });
    }

    ParticleStatus(final int id, final String key) {
        this.id = id;
        this.caption = Component.translatable(key);
    }

    public Component caption() {
        return this.caption;
    }
}
