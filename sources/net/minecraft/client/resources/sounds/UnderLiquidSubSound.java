package net.minecraft.client.resources.sounds;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/UnderLiquidSubSound.class */
public class UnderLiquidSubSound extends AbstractTickableSoundInstance {
    private final LocalPlayer player;

    /* JADX INFO: Access modifiers changed from: protected */
    public UnderLiquidSubSound(final LocalPlayer player, final SoundEvent event) {
        super(event, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
        this.player = player;
        this.looping = false;
        this.delay = 0;
        this.volume = 1.0f;
        this.relative = true;
    }

    @Override // net.minecraft.client.resources.sounds.TickableSoundInstance
    public void tick() {
        if (this.player.isRemoved() || !this.player.isUnderWater()) {
            stop();
        }
    }
}
