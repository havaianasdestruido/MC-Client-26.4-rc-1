package net.minecraft.network.protocol.game;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundMovePlayerPacket.class */
public abstract class ServerboundMovePlayerPacket implements Packet<ServerGamePacketListener> {
    private static final int FLAG_ON_GROUND = 1;
    private static final int FLAG_HORIZONTAL_COLLISION = 2;
    protected final double x;
    protected final double y;
    protected final double z;
    protected final float yRot;
    protected final float xRot;
    protected final boolean onGround;
    protected final boolean horizontalCollision;
    protected final boolean hasPos;
    protected final boolean hasRot;

    @Override // net.minecraft.network.protocol.Packet
    public abstract PacketType<? extends Packet<ServerGamePacketListener>> type();

    private static int packFlags(final boolean onGround, final boolean horizontalCollision) {
        int flags = 0;
        if (onGround) {
            flags = 0 | 1;
        }
        if (horizontalCollision) {
            flags |= 2;
        }
        return flags;
    }

    private static boolean unpackOnGround(final int flags) {
        return (flags & 1) != 0;
    }

    private static boolean unpackHorizontalCollision(final int flags) {
        return (flags & 2) != 0;
    }

    /* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundMovePlayerPacket$PosRot.class */
    public static class PosRot extends ServerboundMovePlayerPacket {
        public static final StreamCodec<FriendlyByteBuf, PosRot> STREAM_CODEC = Packet.codec((v0, v1) -> {
            v0.write(v1);
        }, PosRot::read);

        @Override // net.minecraft.network.protocol.game.ServerboundMovePlayerPacket, net.minecraft.network.protocol.Packet
        public /* bridge */ /* synthetic */ void handle(final ServerGamePacketListener listener) {
            super.handle(listener);
        }

        public PosRot(final Vec3 pos, final float yRot, final float xRot, final boolean onGround, final boolean horizontalCollision) {
            super(pos.x, pos.y, pos.z, yRot, xRot, onGround, horizontalCollision, true, true);
        }

        public PosRot(final double x, final double y, final double z, final float yRot, final float xRot, final boolean onGround, final boolean horizontalCollision) {
            super(x, y, z, yRot, xRot, onGround, horizontalCollision, true, true);
        }

        private static PosRot read(final FriendlyByteBuf input) {
            double x = input.readDouble();
            double y = input.readDouble();
            double z = input.readDouble();
            float yRot = input.readFloat();
            float xRot = input.readFloat();
            short flags = input.readUnsignedByte();
            boolean onGround = ServerboundMovePlayerPacket.unpackOnGround(flags);
            boolean horizontalCollision = ServerboundMovePlayerPacket.unpackHorizontalCollision(flags);
            return new PosRot(x, y, z, yRot, xRot, onGround, horizontalCollision);
        }

        private void write(final FriendlyByteBuf output) {
            output.m1842writeDouble(this.x);
            output.m1842writeDouble(this.y);
            output.m1842writeDouble(this.z);
            output.m1843writeFloat(this.yRot);
            output.m1843writeFloat(this.xRot);
            output.m1853writeByte(ServerboundMovePlayerPacket.packFlags(this.onGround, this.horizontalCollision));
        }

        @Override // net.minecraft.network.protocol.game.ServerboundMovePlayerPacket, net.minecraft.network.protocol.Packet
        public PacketType<? extends Packet<ServerGamePacketListener>> type() {
            return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_POS_ROT;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundMovePlayerPacket$Pos.class */
    public static class Pos extends ServerboundMovePlayerPacket {
        public static final StreamCodec<FriendlyByteBuf, Pos> STREAM_CODEC = Packet.codec((v0, v1) -> {
            v0.write(v1);
        }, Pos::read);

        @Override // net.minecraft.network.protocol.game.ServerboundMovePlayerPacket, net.minecraft.network.protocol.Packet
        public /* bridge */ /* synthetic */ void handle(final ServerGamePacketListener listener) {
            super.handle(listener);
        }

        public Pos(final Vec3 pos, final boolean onGround, final boolean horizontalCollision) {
            super(pos.x, pos.y, pos.z, 0.0f, 0.0f, onGround, horizontalCollision, true, false);
        }

        public Pos(final double x, final double y, final double z, final boolean onGround, final boolean horizontalCollision) {
            super(x, y, z, 0.0f, 0.0f, onGround, horizontalCollision, true, false);
        }

        private static Pos read(final FriendlyByteBuf input) {
            double x = input.readDouble();
            double y = input.readDouble();
            double z = input.readDouble();
            short flags = input.readUnsignedByte();
            boolean onGround = ServerboundMovePlayerPacket.unpackOnGround(flags);
            boolean horizontalCollision = ServerboundMovePlayerPacket.unpackHorizontalCollision(flags);
            return new Pos(x, y, z, onGround, horizontalCollision);
        }

        private void write(final FriendlyByteBuf output) {
            output.m1842writeDouble(this.x);
            output.m1842writeDouble(this.y);
            output.m1842writeDouble(this.z);
            output.m1853writeByte(ServerboundMovePlayerPacket.packFlags(this.onGround, this.horizontalCollision));
        }

        @Override // net.minecraft.network.protocol.game.ServerboundMovePlayerPacket, net.minecraft.network.protocol.Packet
        public PacketType<? extends Packet<ServerGamePacketListener>> type() {
            return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_POS;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundMovePlayerPacket$Rot.class */
    public static class Rot extends ServerboundMovePlayerPacket {
        public static final StreamCodec<FriendlyByteBuf, Rot> STREAM_CODEC = Packet.codec((v0, v1) -> {
            v0.write(v1);
        }, Rot::read);

        @Override // net.minecraft.network.protocol.game.ServerboundMovePlayerPacket, net.minecraft.network.protocol.Packet
        public /* bridge */ /* synthetic */ void handle(final ServerGamePacketListener listener) {
            super.handle(listener);
        }

        public Rot(final float yRot, final float xRot, final boolean onGround, final boolean horizontalCollision) {
            super(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, yRot, xRot, onGround, horizontalCollision, false, true);
        }

        private static Rot read(final FriendlyByteBuf input) {
            float yRot = input.readFloat();
            float xRot = input.readFloat();
            short flags = input.readUnsignedByte();
            boolean onGround = ServerboundMovePlayerPacket.unpackOnGround(flags);
            boolean horizontalCollision = ServerboundMovePlayerPacket.unpackHorizontalCollision(flags);
            return new Rot(yRot, xRot, onGround, horizontalCollision);
        }

        private void write(final FriendlyByteBuf output) {
            output.m1843writeFloat(this.yRot);
            output.m1843writeFloat(this.xRot);
            output.m1853writeByte(ServerboundMovePlayerPacket.packFlags(this.onGround, this.horizontalCollision));
        }

        @Override // net.minecraft.network.protocol.game.ServerboundMovePlayerPacket, net.minecraft.network.protocol.Packet
        public PacketType<? extends Packet<ServerGamePacketListener>> type() {
            return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_ROT;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/network/protocol/game/ServerboundMovePlayerPacket$StatusOnly.class */
    public static class StatusOnly extends ServerboundMovePlayerPacket {
        public static final StreamCodec<FriendlyByteBuf, StatusOnly> STREAM_CODEC = Packet.codec((v0, v1) -> {
            v0.write(v1);
        }, StatusOnly::read);

        @Override // net.minecraft.network.protocol.game.ServerboundMovePlayerPacket, net.minecraft.network.protocol.Packet
        public /* bridge */ /* synthetic */ void handle(final ServerGamePacketListener listener) {
            super.handle(listener);
        }

        public StatusOnly(final boolean onGround, final boolean horizontalCollision) {
            super(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.0f, 0.0f, onGround, horizontalCollision, false, false);
        }

        private static StatusOnly read(final FriendlyByteBuf input) {
            short flags = input.readUnsignedByte();
            boolean onGround = ServerboundMovePlayerPacket.unpackOnGround(flags);
            boolean horizontalCollision = ServerboundMovePlayerPacket.unpackHorizontalCollision(flags);
            return new StatusOnly(onGround, horizontalCollision);
        }

        private void write(final FriendlyByteBuf output) {
            output.m1853writeByte(ServerboundMovePlayerPacket.packFlags(this.onGround, this.horizontalCollision));
        }

        @Override // net.minecraft.network.protocol.game.ServerboundMovePlayerPacket, net.minecraft.network.protocol.Packet
        public PacketType<? extends Packet<ServerGamePacketListener>> type() {
            return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_STATUS_ONLY;
        }
    }

    protected ServerboundMovePlayerPacket(final double x, final double y, final double z, final float yRot, final float xRot, final boolean onGround, final boolean horizontalCollision, final boolean hasPos, final boolean hasRot) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yRot = yRot;
        this.xRot = xRot;
        this.onGround = onGround;
        this.horizontalCollision = horizontalCollision;
        this.hasPos = hasPos;
        this.hasRot = hasRot;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ServerGamePacketListener listener) {
        listener.handleMovePlayer(this);
    }

    public double getX(final double fallback) {
        return this.hasPos ? this.x : fallback;
    }

    public double getY(final double fallback) {
        return this.hasPos ? this.y : fallback;
    }

    public double getZ(final double fallback) {
        return this.hasPos ? this.z : fallback;
    }

    public float getYRot(final float fallback) {
        return this.hasRot ? this.yRot : fallback;
    }

    public float getXRot(final float fallback) {
        return this.hasRot ? this.xRot : fallback;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public boolean horizontalCollision() {
        return this.horizontalCollision;
    }

    public boolean hasPosition() {
        return this.hasPos;
    }

    public boolean hasRotation() {
        return this.hasRot;
    }
}
