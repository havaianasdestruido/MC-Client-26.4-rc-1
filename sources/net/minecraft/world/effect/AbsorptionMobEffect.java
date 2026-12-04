package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/effect/AbsorptionMobEffect.class */
class AbsorptionMobEffect extends MobEffect {
    /* JADX INFO: Access modifiers changed from: protected */
    public AbsorptionMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity mob, final int amplification) {
        return mob.getAbsorptionAmount() > 0.0f;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean shouldApplyEffectTickThisTick(final int tickCount, final int amplification) {
        return true;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public void onEffectStarted(final LivingEntity mob, final int amplifier) {
        super.onEffectStarted(mob, amplifier);
        mob.setAbsorptionAmount(Math.max(mob.getAbsorptionAmount(), 4 * (1 + amplifier)));
    }
}
