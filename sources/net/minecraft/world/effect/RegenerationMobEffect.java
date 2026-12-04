package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/effect/RegenerationMobEffect.class */
class RegenerationMobEffect extends MobEffect {
    /* JADX INFO: Access modifiers changed from: protected */
    public RegenerationMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity mob, final int amplification) {
        if (mob.getHealth() < mob.getMaxHealth()) {
            mob.heal(1.0f);
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean shouldApplyEffectTickThisTick(final int tickCount, final int amplification) {
        int interval = 50 >> amplification;
        return interval <= 0 || tickCount % interval == 0;
    }
}
