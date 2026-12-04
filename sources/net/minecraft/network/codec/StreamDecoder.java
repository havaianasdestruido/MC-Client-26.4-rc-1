package net.minecraft.network.codec;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/network/codec/StreamDecoder.class */
public interface StreamDecoder<I, T> {
    T decode(I input);
}
