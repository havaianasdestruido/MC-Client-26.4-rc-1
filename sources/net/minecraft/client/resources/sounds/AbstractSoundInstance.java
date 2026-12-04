package net.minecraft.client.resources.sounds;

import java.util.Objects;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/AbstractSoundInstance.class */
public abstract class AbstractSoundInstance implements SoundInstance {
    protected Sound sound;
    protected WeighedSoundEvents soundEvent;
    protected final SoundSource source;
    protected final Identifier identifier;
    protected float volume;
    protected float pitch;
    protected double x;
    protected double y;
    protected double z;
    protected boolean looping;
    protected int delay;
    protected SoundInstance.Attenuation attenuation;
    protected boolean relative;
    protected final RandomSource random;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractSoundInstance(final SoundEvent event, final SoundSource source, final RandomSource random) {
        this(event.location(), source, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractSoundInstance(final Identifier identifier, final SoundSource source, final RandomSource random) {
        this.volume = 1.0f;
        this.pitch = 1.0f;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
        this.identifier = identifier;
        this.source = source;
        this.random = random;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public Identifier getIdentifier() {
        return this.identifier;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public boolean resolveAndSelectSound(final SoundManager soundManager) {
        Sound sound;
        WeighedSoundEvents soundEvent = soundManager.getSoundEvent(this.identifier);
        if (soundEvent == null || (sound = soundEvent.getSound(this.random)) == null) {
            return false;
        }
        this.soundEvent = soundEvent;
        this.sound = sound;
        return true;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public Sound getSound() {
        return (Sound) Objects.requireNonNull(this.sound, "Not resolved");
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public WeighedSoundEvents getSoundEvent() {
        return (WeighedSoundEvents) Objects.requireNonNull(this.soundEvent, "Not resolved");
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public SoundSource getSource() {
        return this.source;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public boolean isLooping() {
        return this.looping;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public int getDelay() {
        return this.delay;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public float getVolume() {
        return this.volume * getSound().getVolume().sample(this.random);
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public float getPitch() {
        return this.pitch * getSound().getPitch().sample(this.random);
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public double getX() {
        return this.x;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public double getY() {
        return this.y;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public double getZ() {
        return this.z;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public SoundInstance.Attenuation getAttenuation() {
        return this.attenuation;
    }

    @Override // net.minecraft.client.resources.sounds.SoundInstance
    public boolean isRelative() {
        return this.relative;
    }

    public String toString() {
        return "SoundInstance[" + String.valueOf(this.identifier) + "]";
    }
}
