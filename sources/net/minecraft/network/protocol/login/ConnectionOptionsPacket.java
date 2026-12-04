package net.minecraft.network.protocol.login;

import io.netty.buffer.ByteBuf;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/network/protocol/login/ConnectionOptionsPacket.class */
public interface ConnectionOptionsPacket {
    public static final StreamCodec<ByteBuf, Byte> FLAG_FIELD_STREAM_CODEC = ByteBufCodecs.BYTE;
    public static final byte FLAG_ENCRYPTION = 1;
    public static final byte FLAG_COMPRESSION = 2;

    @Target({ElementType.TYPE_USE})
    @Retention(RetentionPolicy.CLASS)
    /* loaded from: client (1).jar:net/minecraft/network/protocol/login/ConnectionOptionsPacket$Flags.class */
    public @interface Flags {
    }

    byte options();

    static boolean isEncryption(final byte value) {
        return (value & 1) != 0;
    }

    static boolean isCompression(final byte value) {
        return (value & 2) != 0;
    }
}
