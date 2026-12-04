package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundClientCommandPacket.class */
public class ServerboundClientCommandPacket implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundClientCommandPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ServerboundClientCommandPacket::new);
    private final Action action;

    /* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundClientCommandPacket$Action.class */
    public enum Action {
        PERFORM_RESPAWN,
        REQUEST_STATS,
        REQUEST_GAMERULE_VALUES
    }

    public ServerboundClientCommandPacket(final Action action) {
        this.action = action;
    }

    private ServerboundClientCommandPacket(final FriendlyByteBuf input) {
        this.action = (Action) input.readEnum(Action.class);
    }

    private void write(final FriendlyByteBuf output) {
        output.writeEnum(this.action);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ServerGamePacketListener>> type() {
        return GamePacketTypes.SERVERBOUND_CLIENT_COMMAND;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ServerGamePacketListener listener) {
        listener.handleClientCommand(this);
    }

    public Action getAction() {
        return this.action;
    }
}
