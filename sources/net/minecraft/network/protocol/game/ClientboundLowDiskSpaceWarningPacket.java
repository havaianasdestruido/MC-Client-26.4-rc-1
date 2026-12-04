package net.minecraft.network.protocol.game;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundLowDiskSpaceWarningPacket.class */
public class ClientboundLowDiskSpaceWarningPacket implements Packet<ClientGamePacketListener> {
    public static final ClientboundLowDiskSpaceWarningPacket INSTANCE = new ClientboundLowDiskSpaceWarningPacket();
    public static final StreamCodec<ByteBuf, ClientboundLowDiskSpaceWarningPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private ClientboundLowDiskSpaceWarningPacket() {
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_LOW_DISK_SPACE_WARNING;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleLowDiskSpaceWarning(this);
    }
}
