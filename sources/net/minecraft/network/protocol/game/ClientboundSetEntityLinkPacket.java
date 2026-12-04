package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundSetEntityLinkPacket.class */
public class ClientboundSetEntityLinkPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetEntityLinkPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundSetEntityLinkPacket::new);
    private final int sourceId;
    private final int destId;

    public ClientboundSetEntityLinkPacket(final Entity sourceEntity, final Entity destEntity) {
        this.sourceId = sourceEntity.getId();
        this.destId = destEntity != null ? destEntity.getId() : 0;
    }

    private ClientboundSetEntityLinkPacket(final FriendlyByteBuf input) {
        this.sourceId = input.readInt();
        this.destId = input.readInt();
    }

    private void write(final FriendlyByteBuf output) {
        output.m1848writeInt(this.sourceId);
        output.m1848writeInt(this.destId);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_SET_ENTITY_LINK;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleEntityLinkPacket(this);
    }

    public int getSourceId() {
        return this.sourceId;
    }

    public int getDestId() {
        return this.destId;
    }
}
