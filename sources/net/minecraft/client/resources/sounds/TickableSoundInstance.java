package net.minecraft.client.resources.sounds;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/TickableSoundInstance.class */
public interface TickableSoundInstance extends SoundInstance {
    boolean isStopped();

    void tick();
}
