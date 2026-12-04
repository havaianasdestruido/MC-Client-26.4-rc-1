package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/* loaded from: client (1).jar:net/minecraft/world/effect/HungerMobEffect.class */
class HungerMobEffect extends MobEffect {
    /* JADX INFO: Access modifiers changed from: protected */
    public HungerMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel serverLevel, final LivingEntity mob, final int amplification) {
        if (mob instanceof Player) {
            Player player = (Player) mob;
            player.causeFoodExhaustion(0.005f * (amplification + 1));
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean shouldApplyEffectTickThisTick(final int tickCount, final int amplification) {
        return true;
    }
}
