package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundSetCameraPacket.class */
public class ClientboundSetCameraPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetCameraPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundSetCameraPacket::new);
    private final int cameraId;

    public ClientboundSetCameraPacket(final Entity camera) {
        this.cameraId = camera.getId();
    }

    private ClientboundSetCameraPacket(final FriendlyByteBuf input) {
        this.cameraId = input.readVarInt();
    }

    private void write(final FriendlyByteBuf output) {
        output.writeVarInt(this.cameraId);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_SET_CAMERA;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleSetCamera(this);
    }

    public Entity getEntity(final Level level) {
        return level.getEntity(this.cameraId);
    }
}
