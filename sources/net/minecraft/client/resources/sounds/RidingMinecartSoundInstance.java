package net.minecraft.client.resources.sounds;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/RidingMinecartSoundInstance.class */
public class RidingMinecartSoundInstance extends RidingEntitySoundInstance {
    private final LocalPlayer player;
    private final AbstractMinecart minecart;
    private final boolean underwaterSound;

    public RidingMinecartSoundInstance(final LocalPlayer player, final int ridingSoundId, final AbstractMinecart minecart, final boolean underwaterSound, final SoundEvent soundEvent, final float volumeMin, final float volumeMax, final float volumeAmplifier) {
        super(player, ridingSoundId, minecart, underwaterSound, soundEvent, SoundSource.NEUTRAL, volumeMin, volumeMax, volumeAmplifier);
        this.player = player;
        this.minecart = minecart;
        this.underwaterSound = underwaterSound;
    }

    @Override // net.minecraft.client.resources.sounds.RidingEntitySoundInstance
    protected boolean shouldNotPlayUnderwaterSound() {
        return this.underwaterSound != this.player.isUnderWater();
    }

    @Override // net.minecraft.client.resources.sounds.RidingEntitySoundInstance
    protected float getEntitySpeed() {
        return (float) this.minecart.getDeltaMovement().horizontalDistance();
    }

    @Override // net.minecraft.client.resources.sounds.RidingEntitySoundInstance
    protected boolean shoudlPlaySound() {
        return this.minecart.isOnRails() || !(this.minecart.getBehavior() instanceof NewMinecartBehavior);
    }
}
