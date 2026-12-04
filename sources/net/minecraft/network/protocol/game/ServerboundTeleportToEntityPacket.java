package net.minecraft.network.protocol.game;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundTeleportToEntityPacket.class */
public class ServerboundTeleportToEntityPacket implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundTeleportToEntityPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ServerboundTeleportToEntityPacket::new);
    private final UUID uuid;

    public ServerboundTeleportToEntityPacket(final UUID uuid) {
        this.uuid = uuid;
    }

    private ServerboundTeleportToEntityPacket(final FriendlyByteBuf input) {
        this.uuid = input.readUUID();
    }

    private void write(final FriendlyByteBuf output) {
        output.writeUUID(this.uuid);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ServerGamePacketListener>> type() {
        return GamePacketTypes.SERVERBOUND_TELEPORT_TO_ENTITY;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ServerGamePacketListener listener) {
        listener.handleTeleportToEntityPacket(this);
    }

    public Entity getEntity(final ServerLevel level) {
        return level.getEntity(this.uuid);
    }
}
