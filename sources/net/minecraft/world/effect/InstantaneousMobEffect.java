package net.minecraft.world.effect;

/* loaded from: client (1).jar:net/minecraft/world/effect/InstantaneousMobEffect.class */
public class InstantaneousMobEffect extends MobEffect {
    public InstantaneousMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean isInstantaneous() {
        return true;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean shouldApplyEffectTickThisTick(final int remainingDuration, final int amplification) {
        return remainingDuration >= 1;
    }
}
