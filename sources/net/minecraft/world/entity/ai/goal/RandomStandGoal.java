package net.minecraft.world.entity.ai.goal;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/RandomStandGoal.class */
public class RandomStandGoal extends Goal {
    private final AbstractHorse horse;
    private int nextStand;

    public RandomStandGoal(final AbstractHorse horse) {
        this.horse = horse;
        resetStandInterval(horse);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.horse.standIfPossible();
        playStandSound();
    }

    private void playStandSound() {
        SoundEvent ambientStandSound = this.horse.getAmbientStandSound();
        if (ambientStandSound != null) {
            this.horse.playSound(ambientStandSound);
        }
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return false;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        this.nextStand++;
        if (this.nextStand > 0 && this.horse.getRandom().nextInt(1000) < this.nextStand) {
            resetStandInterval(this.horse);
            return !this.horse.isImmobile() && this.horse.getRandom().nextInt(10) == 0;
        }
        return false;
    }

    private void resetStandInterval(final AbstractHorse horse) {
        this.nextStand = -horse.getAmbientStandInterval();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
