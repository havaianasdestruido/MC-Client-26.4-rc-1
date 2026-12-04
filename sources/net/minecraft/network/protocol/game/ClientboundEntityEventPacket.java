package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundEntityEventPacket.class */
public class ClientboundEntityEventPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundEntityEventPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundEntityEventPacket::new);
    private final int entityId;
    private final byte eventId;

    public ClientboundEntityEventPacket(final Entity entity, final byte eventId) {
        this.entityId = entity.getId();
        this.eventId = eventId;
    }

    private ClientboundEntityEventPacket(final FriendlyByteBuf input) {
        this.entityId = input.readInt();
        this.eventId = input.readByte();
    }

    private void write(final FriendlyByteBuf output) {
        output.m1848writeInt(this.entityId);
        output.m1853writeByte((int) this.eventId);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_ENTITY_EVENT;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleEntityEvent(this);
    }

    public Entity getEntity(final Level level) {
        return level.getEntity(this.entityId);
    }

    public byte getEventId() {
        return this.eventId;
    }
}
