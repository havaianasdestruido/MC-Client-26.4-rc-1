package net.minecraft.network.codec;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/network/codec/StreamEncoder.class */
public interface StreamEncoder<O, T> {
    void encode(O output, T value);
}
