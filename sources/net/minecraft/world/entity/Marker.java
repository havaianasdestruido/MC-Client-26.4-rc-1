package net.minecraft.world.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/Marker.class */
public class Marker extends Entity {
    public Marker(final EntityType<?> type, final Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
    }

    @Override // net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
    }

    @Override // net.minecraft.world.entity.Entity
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
        throw new IllegalStateException("Markers should never be sent");
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean canAddPassenger(final Entity passenger) {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean couldAcceptPassenger() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void addPassenger(final Entity passenger) {
        throw new IllegalStateException("Should never addPassenger without checking couldAcceptPassenger()");
    }

    @Override // net.minecraft.world.entity.Entity
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        return false;
    }
}
