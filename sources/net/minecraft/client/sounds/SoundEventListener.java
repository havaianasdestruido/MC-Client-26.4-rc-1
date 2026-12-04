package net.minecraft.client.sounds;

import net.minecraft.client.resources.sounds.SoundInstance;

/* loaded from: client (1).jar:net/minecraft/client/sounds/SoundEventListener.class */
public interface SoundEventListener {
    void onPlaySound(SoundInstance sound, WeighedSoundEvents soundEvent, float range, boolean soundEngineLoaded);
}
