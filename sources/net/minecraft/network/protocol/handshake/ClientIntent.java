package net.minecraft.network.protocol.handshake;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/network/protocol/handshake/ClientIntent.class */
public enum ClientIntent {
    STATUS,
    LOGIN,
    TRANSFER;
    
    public static final StreamCodec<ByteBuf, ClientIntent> STREAM_CODEC = EnumStreamCodec.custom((v0) -> {
        return v0.id();
    }, ClientIntent::byId);
    private static final int STATUS_ID = 1;
    private static final int LOGIN_ID = 2;
    private static final int TRANSFER_ID = 3;

    private static ClientIntent byId(final int id) {
        switch (id) {
            case 1:
                return STATUS;
            case 2:
                return LOGIN;
            case 3:
                return TRANSFER;
            default:
                throw new DecoderException("Unknown connection intent: " + id);
        }
    }

    private int id() {
        switch (ordinal()) {
            case 0:
                return 1;
            case 1:
                return 2;
            case 2:
                return 3;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
