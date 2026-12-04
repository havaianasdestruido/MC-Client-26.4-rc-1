package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.player.Abilities;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundPlayerAbilitiesPacket.class */
public class ClientboundPlayerAbilitiesPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerAbilitiesPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundPlayerAbilitiesPacket::new);
    private static final int FLAG_INVULNERABLE = 1;
    private static final int FLAG_FLYING = 2;
    private static final int FLAG_CAN_FLY = 4;
    private static final int FLAG_INSTABUILD = 8;
    private final boolean invulnerable;
    private final boolean isFlying;
    private final boolean canFly;
    private final boolean instabuild;
    private final float flyingSpeed;
    private final float walkingSpeed;

    public ClientboundPlayerAbilitiesPacket(final Abilities abilities) {
        this.invulnerable = abilities.invulnerable;
        this.isFlying = abilities.flying;
        this.canFly = abilities.mayfly;
        this.instabuild = abilities.instabuild;
        this.flyingSpeed = abilities.getFlyingSpeed();
        this.walkingSpeed = abilities.getWalkingSpeed();
    }

    private ClientboundPlayerAbilitiesPacket(final FriendlyByteBuf input) {
        byte bitfield = input.readByte();
        this.invulnerable = (bitfield & 1) != 0;
        this.isFlying = (bitfield & 2) != 0;
        this.canFly = (bitfield & 4) != 0;
        this.instabuild = (bitfield & 8) != 0;
        this.flyingSpeed = input.readFloat();
        this.walkingSpeed = input.readFloat();
    }

    private void write(final FriendlyByteBuf output) {
        byte bitfield = 0;
        if (this.invulnerable) {
            bitfield = (byte) (0 | 1);
        }
        if (this.isFlying) {
            bitfield = (byte) (bitfield | 2);
        }
        if (this.canFly) {
            bitfield = (byte) (bitfield | 4);
        }
        if (this.instabuild) {
            bitfield = (byte) (bitfield | 8);
        }
        output.m1853writeByte((int) bitfield);
        output.m1843writeFloat(this.flyingSpeed);
        output.m1843writeFloat(this.walkingSpeed);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_PLAYER_ABILITIES;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handlePlayerAbilities(this);
    }

    public boolean isInvulnerable() {
        return this.invulnerable;
    }

    public boolean isFlying() {
        return this.isFlying;
    }

    public boolean canFly() {
        return this.canFly;
    }

    public boolean canInstabuild() {
        return this.instabuild;
    }

    public float getFlyingSpeed() {
        return this.flyingSpeed;
    }

    public float getWalkingSpeed() {
        return this.walkingSpeed;
    }
}
