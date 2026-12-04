package net.minecraft.world.entity.boss.enderdragon;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/enderdragon/EnderDragonPart.class */
public class EnderDragonPart extends Entity {
    public final EnderDragon parentMob;
    public final String name;
    private final EntityDimensions size;

    public EnderDragonPart(final EnderDragon parentMob, final String name, final float w, final float h) {
        super(parentMob.getType(), parentMob.level());
        this.size = EntityDimensions.scalable(w, h);
        refreshDimensions();
        this.parentMob = parentMob;
        this.name = name;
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
    public boolean isPickable() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return this.parentMob.getPickResult();
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableToBase(source)) {
            return false;
        }
        return this.parentMob.hurt(level, this, source, damage);
    }

    @Override // net.minecraft.world.entity.Entity
    public Entity getGraphRoot() {
        return this.parentMob.getGraphRoot();
    }

    @Override // net.minecraft.world.entity.Entity
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
        throw new UnsupportedOperationException();
    }

    @Override // net.minecraft.world.entity.Entity
    public EntityDimensions getDimensions(final Pose pose) {
        return this.size;
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.level.entity.EntityAccess
    public boolean shouldBeSaved() {
        return false;
    }
}
