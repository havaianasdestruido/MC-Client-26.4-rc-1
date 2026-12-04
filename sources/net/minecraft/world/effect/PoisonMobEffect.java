package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/effect/PoisonMobEffect.class */
public class PoisonMobEffect extends MobEffect {
    public static final int DAMAGE_INTERVAL = 25;

    /* JADX INFO: Access modifiers changed from: protected */
    public PoisonMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity mob, final int amplification) {
        if (mob.getHealth() > 1.0f) {
            mob.hurtServer(level, mob.damageSources().magic(), 1.0f);
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean shouldApplyEffectTickThisTick(final int tickCount, final int amplification) {
        int interval = 25 >> amplification;
        return interval <= 0 || tickCount % interval == 0;
    }
}
