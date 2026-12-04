package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundSetCommandMinecartPacket.class */
public class ServerboundSetCommandMinecartPacket implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundSetCommandMinecartPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ServerboundSetCommandMinecartPacket::new);
    private final int entity;
    private final String command;
    private final boolean trackOutput;

    public ServerboundSetCommandMinecartPacket(final int entity, final String command, final boolean trackOutput) {
        this.entity = entity;
        this.command = command;
        this.trackOutput = trackOutput;
    }

    private ServerboundSetCommandMinecartPacket(final FriendlyByteBuf input) {
        this.entity = input.readVarInt();
        this.command = input.readUtf();
        this.trackOutput = input.readBoolean();
    }

    private void write(final FriendlyByteBuf output) {
        output.writeVarInt(this.entity);
        output.writeUtf(this.command);
        output.m1854writeBoolean(this.trackOutput);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ServerGamePacketListener>> type() {
        return GamePacketTypes.SERVERBOUND_SET_COMMAND_MINECART;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ServerGamePacketListener listener) {
        listener.handleSetCommandMinecart(this);
    }

    public BaseCommandBlock getCommandBlock(final Level level) {
        Entity entity = level.getEntity(this.entity);
        if (entity instanceof MinecartCommandBlock) {
            MinecartCommandBlock minecartCommandBlock = (MinecartCommandBlock) entity;
            return minecartCommandBlock.getCommandBlock();
        }
        return null;
    }

    public String getCommand() {
        return this.command;
    }

    public boolean isTrackOutput() {
        return this.trackOutput;
    }
}
