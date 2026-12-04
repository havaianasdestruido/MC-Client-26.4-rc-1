package net.minecraft.client.resources.sounds;

import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/SoundInstance.class */
public interface SoundInstance {

    /* loaded from: client (1).jar:net/minecraft/client/resources/sounds/SoundInstance$Attenuation.class */
    public enum Attenuation {
        NONE,
        LINEAR
    }

    Identifier getIdentifier();

    boolean resolveAndSelectSound(SoundManager soundManager);

    Sound getSound();

    WeighedSoundEvents getSoundEvent();

    SoundSource getSource();

    boolean isLooping();

    boolean isRelative();

    int getDelay();

    float getVolume();

    float getPitch();

    double getX();

    double getY();

    double getZ();

    Attenuation getAttenuation();

    default boolean canStartSilent() {
        return false;
    }

    default boolean canPlaySound() {
        return true;
    }

    static RandomSource createUnseededRandom() {
        return RandomSource.create();
    }
}
