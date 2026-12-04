package net.minecraft.world.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/effect/FreezingMobEffect.class */
public class FreezingMobEffect extends MobEffect {
    public static final int TICKS_ADDED = 1;
    public static final float DAMAGE_VALUE = 1.5f;

    /* JADX INFO: Access modifiers changed from: protected */
    public FreezingMobEffect(final MobEffectCategory category, final int color) {
        super(category, color, ParticleTypes.FREEZING);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel serverLevel, final LivingEntity mob, final int amplification) {
        mob.freezeForTicks(1);
        return true;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean shouldApplyEffectTickThisTick(final int tickCount, final int amplification) {
        return true;
    }
}
