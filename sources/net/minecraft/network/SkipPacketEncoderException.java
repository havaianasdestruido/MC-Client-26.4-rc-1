package net.minecraft.network;

import io.netty.handler.codec.EncoderException;
import net.minecraft.network.codec.IdDispatchCodec;

/* loaded from: client (1).jar:net/minecraft/network/SkipPacketEncoderException.class */
public class SkipPacketEncoderException extends EncoderException implements IdDispatchCodec.DontDecorateException, SkipPacketException {
    public SkipPacketEncoderException(final String message) {
        super(message);
    }

    public SkipPacketEncoderException(final Throwable cause) {
        super(cause);
    }
}
