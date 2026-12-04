package net.minecraft.network.protocol.game;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundSeenAdvancementsPacket.class */
public class ServerboundSeenAdvancementsPacket implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundSeenAdvancementsPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ServerboundSeenAdvancementsPacket::new);
    private final Action action;
    private final Identifier tab;

    /* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundSeenAdvancementsPacket$Action.class */
    public enum Action {
        OPENED_TAB,
        CLOSED_SCREEN
    }

    public ServerboundSeenAdvancementsPacket(final Action action, final Identifier tab) {
        this.action = action;
        this.tab = tab;
    }

    public static ServerboundSeenAdvancementsPacket openedTab(final AdvancementHolder tab) {
        return new ServerboundSeenAdvancementsPacket(Action.OPENED_TAB, tab.id());
    }

    public static ServerboundSeenAdvancementsPacket closedScreen() {
        return new ServerboundSeenAdvancementsPacket(Action.CLOSED_SCREEN, null);
    }

    private ServerboundSeenAdvancementsPacket(final FriendlyByteBuf input) {
        this.action = (Action) input.readEnum(Action.class);
        if (this.action == Action.OPENED_TAB) {
            this.tab = input.readIdentifier();
        } else {
            this.tab = null;
        }
    }

    private void write(final FriendlyByteBuf output) {
        output.writeEnum(this.action);
        if (this.action == Action.OPENED_TAB) {
            output.writeIdentifier(this.tab);
        }
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ServerGamePacketListener>> type() {
        return GamePacketTypes.SERVERBOUND_SEEN_ADVANCEMENTS;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ServerGamePacketListener listener) {
        listener.handleSeenAdvancements(this);
    }

    public Action getAction() {
        return this.action;
    }

    public Identifier getTab() {
        return this.tab;
    }
}
