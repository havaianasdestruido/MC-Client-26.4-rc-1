package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/* loaded from: client (1).jar:net/minecraft/world/effect/SaturationMobEffect.class */
class SaturationMobEffect extends InstantaneousMobEffect {
    /* JADX INFO: Access modifiers changed from: protected */
    public SaturationMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity mob, final int amplification) {
        if (mob instanceof Player) {
            Player player = (Player) mob;
            player.getFoodData().eat(amplification + 1, 1.0f);
            return true;
        }
        return true;
    }
}
