package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/effect/WitherMobEffect.class */
public class WitherMobEffect extends MobEffect {
    public static final int DAMAGE_INTERVAL = 40;

    /* JADX INFO: Access modifiers changed from: protected */
    public WitherMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity mob, final int amplification) {
        mob.hurtServer(level, mob.damageSources().wither(), 1.0f);
        return true;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean shouldApplyEffectTickThisTick(final int tickCount, final int amplification) {
        int interval = 40 >> amplification;
        return interval <= 0 || tickCount % interval == 0;
    }
}
