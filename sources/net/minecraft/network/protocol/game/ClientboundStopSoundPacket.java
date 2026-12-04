package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundStopSoundPacket.class */
public class ClientboundStopSoundPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundStopSoundPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundStopSoundPacket::new);
    private static final int HAS_SOURCE = 1;
    private static final int HAS_SOUND = 2;
    private final Identifier name;
    private final SoundSource source;

    public ClientboundStopSoundPacket(final Identifier name, final SoundSource source) {
        this.name = name;
        this.source = source;
    }

    private ClientboundStopSoundPacket(final FriendlyByteBuf input) {
        int flags = input.readByte();
        if ((flags & 1) > 0) {
            this.source = (SoundSource) input.readEnum(SoundSource.class);
        } else {
            this.source = null;
        }
        if ((flags & 2) > 0) {
            this.name = input.readIdentifier();
        } else {
            this.name = null;
        }
    }

    private void write(final FriendlyByteBuf output) {
        if (this.source != null) {
            if (this.name != null) {
                output.m1853writeByte(3);
                output.writeEnum(this.source);
                output.writeIdentifier(this.name);
                return;
            }
            output.m1853writeByte(1);
            output.writeEnum(this.source);
        } else if (this.name != null) {
            output.m1853writeByte(2);
            output.writeIdentifier(this.name);
        } else {
            output.m1853writeByte(0);
        }
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_STOP_SOUND;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleStopSoundEvent(this);
    }

    public Identifier getName() {
        return this.name;
    }

    public SoundSource getSource() {
        return this.source;
    }
}
