package net.minecraft.client.resources.sounds;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.sniffer.Sniffer;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/SnifferSoundInstance.class */
public class SnifferSoundInstance extends AbstractTickableSoundInstance {
    private static final float VOLUME = 1.0f;
    private static final float PITCH = 1.0f;
    private final Sniffer sniffer;

    public SnifferSoundInstance(final Sniffer sniffer) {
        super(SoundEvents.SNIFFER_DIGGING, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.sniffer = sniffer;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
        this.looping = false;
        this.delay = 0;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public boolean canPlaySound() {
        return !this.sniffer.isSilent();
    }

    @Override // net.minecraft.client.resources.sounds.TickableSoundInstance
    public void tick() {
        if (this.sniffer.isRemoved() || this.sniffer.getTarget() != null || !this.sniffer.canPlayDiggingSound()) {
            stop();
            return;
        }
        this.x = (float) this.sniffer.getX();
        this.y = (float) this.sniffer.getY();
        this.z = (float) this.sniffer.getZ();
        this.volume = 1.0f;
        this.pitch = 1.0f;
    }
}
