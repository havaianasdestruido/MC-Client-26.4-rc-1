package net.minecraft.network.protocol;

import net.minecraft.network.PacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/BundleDelimiterPacket.class */
public abstract class BundleDelimiterPacket<T extends PacketListener> implements Packet<T> {
    @Override // net.minecraft.network.protocol.Packet
    public abstract PacketType<? extends BundleDelimiterPacket<T>> type();

    @Override // net.minecraft.network.protocol.Packet
    public final void handle(final T listener) {
        throw new AssertionError("This packet should be handled by pipeline");
    }
}
