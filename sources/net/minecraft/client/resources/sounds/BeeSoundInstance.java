package net.minecraft.client.resources.sounds;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.bee.Bee;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/BeeSoundInstance.class */
public abstract class BeeSoundInstance extends AbstractTickableSoundInstance {
    private static final float VOLUME_MIN = 0.0f;
    private static final float VOLUME_MAX = 1.2f;
    private static final float PITCH_MIN = 0.0f;
    protected final Bee bee;
    private boolean hasSwitched;

    protected abstract AbstractTickableSoundInstance getAlternativeSoundInstance();

    protected abstract boolean shouldSwitchSounds();

    public BeeSoundInstance(final Bee bee, final SoundEvent event, final SoundSource source) {
        super(event, source, SoundInstance.createUnseededRandom());
        this.bee = bee;
        this.x = (float) bee.getX();
        this.y = (float) bee.getY();
        this.z = (float) bee.getZ();
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0f;
    }

    @Override // net.minecraft.client.resources.sounds.TickableSoundInstance
    public void tick() {
        boolean shouldSwitchSounds = shouldSwitchSounds();
        if (shouldSwitchSounds && !isStopped()) {
            Minecraft.getInstance().getSoundManager().queueTickingSound(getAlternativeSoundInstance());
            this.hasSwitched = true;
        }
        if (this.bee.isRemoved() || this.hasSwitched) {
            stop();
            return;
        }
        this.x = (float) this.bee.getX();
        this.y = (float) this.bee.getY();
        this.z = (float) this.bee.getZ();
        float speed = (float) this.bee.getDeltaMovement().horizontalDistance();
        if (speed >= 0.01f) {
            this.pitch = Mth.lerp(Math.clamp(speed, getMinPitch(), getMaxPitch()), getMinPitch(), getMaxPitch());
            this.volume = Mth.lerp(Math.clamp(speed, 0.0f, 0.5f), 0.0f, 1.2f);
            return;
        }
        this.pitch = 0.0f;
        this.volume = 0.0f;
    }

    private float getMinPitch() {
        if (this.bee.isBaby()) {
            return 1.1f;
        }
        return 0.7f;
    }

    private float getMaxPitch() {
        if (this.bee.isBaby()) {
            return 1.5f;
        }
        return 1.1f;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public boolean canStartSilent() {
        return true;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public boolean canPlaySound() {
        return !this.bee.isSilent();
    }
}
