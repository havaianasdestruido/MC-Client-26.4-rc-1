package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundPlayerActionPacket.class */
public class ServerboundPlayerActionPacket implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundPlayerActionPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ServerboundPlayerActionPacket::new);
    private final BlockPos pos;
    private final Direction direction;
    private final Action action;
    private final int sequence;

    /* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundPlayerActionPacket$Action.class */
    public enum Action {
        START_DESTROY_BLOCK,
        CHANGE_DESTROY_DIRECTION,
        ABORT_DESTROY_BLOCK,
        STOP_DESTROY_BLOCK,
        DROP_ALL_ITEMS,
        DROP_ITEM,
        RELEASE_USE_ITEM,
        CANCEL_USE_ITEM,
        SWAP_ITEM_WITH_OFFHAND,
        STAB
    }

    public ServerboundPlayerActionPacket(final Action action, final BlockPos pos, final Direction direction, final int sequence) {
        this.action = action;
        this.pos = pos.immutable();
        this.direction = direction;
        this.sequence = sequence;
    }

    public ServerboundPlayerActionPacket(final Action action, final BlockPos pos, final Direction direction) {
        this(action, pos, direction, 0);
    }

    private ServerboundPlayerActionPacket(final FriendlyByteBuf input) {
        this.action = (Action) input.readEnum(Action.class);
        this.pos = input.readBlockPos();
        this.direction = Direction.from3DDataValue(input.readUnsignedByte());
        this.sequence = input.readVarInt();
    }

    private void write(final FriendlyByteBuf output) {
        output.writeEnum(this.action);
        output.writeBlockPos(this.pos);
        output.m1853writeByte(this.direction.get3DDataValue());
        output.writeVarInt(this.sequence);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ServerGamePacketListener>> type() {
        return GamePacketTypes.SERVERBOUND_PLAYER_ACTION;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ServerGamePacketListener listener) {
        listener.handlePlayerAction(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public Action getAction() {
        return this.action;
    }

    public int getSequence() {
        return this.sequence;
    }
}
