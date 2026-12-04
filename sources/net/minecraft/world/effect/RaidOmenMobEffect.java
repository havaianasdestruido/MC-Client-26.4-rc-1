package net.minecraft.world.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/world/effect/RaidOmenMobEffect.class */
class RaidOmenMobEffect extends MobEffect {
    /* JADX INFO: Access modifiers changed from: protected */
    public RaidOmenMobEffect(final MobEffectCategory category, final int color, final ParticleOptions particleOptions) {
        super(category, color, particleOptions);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean shouldApplyEffectTickThisTick(final int remainingDuration, final int amplification) {
        return remainingDuration == 1;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity mob, final int amplification) {
        BlockPos raidOmenPosition;
        if (mob instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) mob;
            if (!mob.isSpectator() && (raidOmenPosition = player.getRaidOmenPosition()) != null) {
                level.getRaids().createOrExtendRaid(player, raidOmenPosition);
                player.clearRaidOmenPosition();
                return false;
            }
            return true;
        }
        return true;
    }
}
