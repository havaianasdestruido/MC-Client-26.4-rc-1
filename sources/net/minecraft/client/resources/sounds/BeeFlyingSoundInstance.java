package net.minecraft.client.resources.sounds;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.bee.Bee;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/BeeFlyingSoundInstance.class */
public class BeeFlyingSoundInstance extends BeeSoundInstance {
    public BeeFlyingSoundInstance(final Bee bee) {
        super(bee, SoundEvents.BEE_LOOP, SoundSource.NEUTRAL);
    }

    @Override // net.minecraft.client.resources.sounds.BeeSoundInstance
    protected AbstractTickableSoundInstance getAlternativeSoundInstance() {
        return new BeeAggressiveSoundInstance(this.bee);
    }

    @Override // net.minecraft.client.resources.sounds.BeeSoundInstance
    protected boolean shouldSwitchSounds() {
        return this.bee.isAngry();
    }
}
