package net.minecraft.network.protocol;

import net.minecraft.network.codec.StreamCodec;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/network/protocol/CodecModifier.class */
public interface CodecModifier<B, V, C> {
    StreamCodec<? super B, V> apply(StreamCodec<? super B, V> original, C context);
}
