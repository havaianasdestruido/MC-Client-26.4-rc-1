package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundSelectAdvancementsTabPacket.class */
public class ClientboundSelectAdvancementsTabPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundSelectAdvancementsTabPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundSelectAdvancementsTabPacket::new);
    private final Identifier tab;

    public ClientboundSelectAdvancementsTabPacket(final Identifier tab) {
        this.tab = tab;
    }

    private ClientboundSelectAdvancementsTabPacket(final FriendlyByteBuf input) {
        this.tab = (Identifier) input.readNullable((v0) -> {
            return v0.readIdentifier();
        });
    }

    private void write(final FriendlyByteBuf output) {
        output.writeNullable(this.tab, (v0, v1) -> {
            v0.writeIdentifier(v1);
        });
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_SELECT_ADVANCEMENTS_TAB;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleSelectAdvancementsTab(this);
    }

    public Identifier getTab() {
        return this.tab;
    }
}
