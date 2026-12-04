package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundAnimatePacket.class */
public class ClientboundAnimatePacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundAnimatePacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundAnimatePacket::new);
    public static final int WAKE_UP = 0;
    public static final int CRITICAL_HIT = 1;
    public static final int MAGIC_CRITICAL_HIT = 2;
    private final int id;
    private final int action;

    public ClientboundAnimatePacket(final Entity entity, final int action) {
        this.id = entity.getId();
        this.action = action;
    }

    private ClientboundAnimatePacket(final FriendlyByteBuf input) {
        this.id = input.readVarInt();
        this.action = input.readUnsignedByte();
    }

    private void write(final FriendlyByteBuf output) {
        output.writeVarInt(this.id);
        output.m1853writeByte(this.action);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_ANIMATE;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleAnimate(this);
    }

    public int getId() {
        return this.id;
    }

    public int getAction() {
        return this.action;
    }
}
