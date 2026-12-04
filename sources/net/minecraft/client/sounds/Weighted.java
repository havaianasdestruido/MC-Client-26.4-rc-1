package net.minecraft.client.sounds;

import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/sounds/Weighted.class */
public interface Weighted<T> {
    int getWeight();

    T getSound(RandomSource random);

    void preloadIfRequired(SoundEngine soundEngine);
}
