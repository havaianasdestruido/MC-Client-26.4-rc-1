package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.damagesource.CombatTracker;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundPlayerCombatEndPacket.class */
public class ClientboundPlayerCombatEndPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerCombatEndPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundPlayerCombatEndPacket::new);
    private final int duration;

    public ClientboundPlayerCombatEndPacket(final CombatTracker tracker) {
        this(tracker.getCombatDuration());
    }

    public ClientboundPlayerCombatEndPacket(final int duration) {
        this.duration = duration;
    }

    private ClientboundPlayerCombatEndPacket(final FriendlyByteBuf input) {
        this.duration = input.readVarInt();
    }

    private void write(final FriendlyByteBuf output) {
        output.writeVarInt(this.duration);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_PLAYER_COMBAT_END;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handlePlayerCombatEnd(this);
    }
}
