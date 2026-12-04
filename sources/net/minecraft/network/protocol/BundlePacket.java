package net.minecraft.network.protocol;

import net.minecraft.network.PacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/BundlePacket.class */
public abstract class BundlePacket<T extends PacketListener> implements Packet<T> {
    private final Iterable<Packet<? super T>> packets;

    @Override // net.minecraft.network.protocol.Packet
    public abstract PacketType<? extends BundlePacket<T>> type();

    /* JADX INFO: Access modifiers changed from: protected */
    public BundlePacket(final Iterable<Packet<? super T>> packets) {
        this.packets = packets;
    }

    public final Iterable<Packet<? super T>> subPackets() {
        return this.packets;
    }
}
