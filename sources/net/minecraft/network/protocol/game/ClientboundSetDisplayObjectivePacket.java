package net.minecraft.network.protocol.game;

import java.util.Objects;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundSetDisplayObjectivePacket.class */
public class ClientboundSetDisplayObjectivePacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetDisplayObjectivePacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundSetDisplayObjectivePacket::new);
    private final DisplaySlot slot;
    private final String objectiveName;

    public ClientboundSetDisplayObjectivePacket(final DisplaySlot slot, final Objective objective) {
        this.slot = slot;
        if (objective == null) {
            this.objectiveName = LocalTime.ROOT_LOCALE;
        } else {
            this.objectiveName = objective.getName();
        }
    }

    private ClientboundSetDisplayObjectivePacket(final FriendlyByteBuf input) {
        this.slot = (DisplaySlot) input.readById(DisplaySlot.BY_ID);
        this.objectiveName = input.readUtf();
    }

    private void write(final FriendlyByteBuf output) {
        output.writeById((v0) -> {
            return v0.id();
        }, this.slot);
        output.writeUtf(this.objectiveName);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_SET_DISPLAY_OBJECTIVE;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleSetDisplayObjective(this);
    }

    public DisplaySlot getSlot() {
        return this.slot;
    }

    public String getObjectiveName() {
        if (Objects.equals(this.objectiveName, LocalTime.ROOT_LOCALE)) {
            return null;
        }
        return this.objectiveName;
    }
}
