package net.minecraft.network.codec;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/network/codec/StreamMemberEncoder.class */
public interface StreamMemberEncoder<O, T> {
    void encode(T value, O output);
}
