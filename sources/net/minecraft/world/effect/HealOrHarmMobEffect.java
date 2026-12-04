package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/effect/HealOrHarmMobEffect.class */
class HealOrHarmMobEffect extends InstantaneousMobEffect {
    private final boolean isHarm;

    public HealOrHarmMobEffect(final MobEffectCategory category, final int color, final boolean isHarm) {
        super(category, color);
        this.isHarm = isHarm;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity mob, final int amplification) {
        if (this.isHarm == mob.isInvertedHealAndHarm()) {
            mob.heal(Math.max(4 << amplification, 0));
            return true;
        }
        mob.hurtServer(level, mob.damageSources().magic(), 6 << amplification);
        return true;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public void applyInstantaneousEffect(final ServerLevel serverLevel, final Entity source, final Entity owner, final LivingEntity mob, final int amplification, final double scale) {
        if (this.isHarm == mob.isInvertedHealAndHarm()) {
            mob.heal((int) ((scale * (4 << amplification)) + 0.5d));
            return;
        }
        int amount = (int) ((scale * (6 << amplification)) + 0.5d);
        if (source == null) {
            mob.hurtServer(serverLevel, mob.damageSources().magic(), amount);
        } else {
            mob.hurtServer(serverLevel, mob.damageSources().indirectMagic(source, owner), amount);
        }
    }
}
