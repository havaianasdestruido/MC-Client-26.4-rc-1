package net.minecraft.client.resources.sounds;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvents;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/UnderwaterAmbientSoundHandler.class */
public class UnderwaterAmbientSoundHandler implements AmbientSoundHandler {
    public static final float CHANCE_PER_TICK = 0.01f;
    public static final float RARE_CHANCE_PER_TICK = 0.001f;
    public static final float ULTRA_RARE_CHANCE_PER_TICK = 1.0E-4f;
    private static final int MINIMUM_TICK_DELAY = 0;
    private final LocalPlayer player;
    private final SoundManager soundManager;
    private int tickDelay = 0;

    public UnderwaterAmbientSoundHandler(final LocalPlayer player, final SoundManager soundManager) {
        this.player = player;
        this.soundManager = soundManager;
    }

    @Override // net.minecraft.client.resources.sounds.AmbientSoundHandler
    public void tick() {
        this.tickDelay--;
        if (this.tickDelay <= 0 && this.player.isUnderWater()) {
            float rand = this.player.level().getRandom().nextFloat();
            if (rand < 1.0E-4f) {
                this.tickDelay = 0;
                this.soundManager.play(new UnderLiquidSubSound(this.player, SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_ULTRA_RARE));
            } else if (rand < 0.001f) {
                this.tickDelay = 0;
                this.soundManager.play(new UnderLiquidSubSound(this.player, SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_RARE));
            } else if (rand < 0.01f) {
                this.tickDelay = 0;
                this.soundManager.play(new UnderLiquidSubSound(this.player, SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS));
            }
        }
    }
}
