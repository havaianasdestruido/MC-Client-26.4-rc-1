package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raid;

/* loaded from: client (1).jar:net/minecraft/world/effect/BadOmenMobEffect.class */
class BadOmenMobEffect extends MobEffect {
    /* JADX INFO: Access modifiers changed from: protected */
    public BadOmenMobEffect(final MobEffectCategory category, final int color) {
        super(category, color);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean shouldApplyEffectTickThisTick(final int remainingDuration, final int amplification) {
        return true;
    }

    @Override // net.minecraft.world.effect.MobEffect
    public boolean applyEffectTick(final ServerLevel level, final LivingEntity mob, final int amplification) {
        if (mob instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) mob;
            if (!player.isSpectator() && level.getDifficulty() != Difficulty.PEACEFUL && level.isVillage(player.blockPosition())) {
                Raid raid = level.getRaidAt(player.blockPosition());
                if (raid == null || raid.getRaidOmenLevel() < raid.getMaxRaidOmenLevel()) {
                    player.addEffect(new MobEffectInstance(MobEffects.RAID_OMEN, 600, amplification));
                    player.setRaidOmenPosition(player.blockPosition());
                    return false;
                }
                return true;
            }
            return true;
        }
        return true;
    }
}
