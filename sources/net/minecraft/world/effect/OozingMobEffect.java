package net.minecraft.world.effect;

import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayList;
import java.util.function.ToIntFunction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/effect/OozingMobEffect.class */
class OozingMobEffect extends MobEffect {
    private static final int RADIUS_TO_CHECK_SLIMES = 2;
    public static final int SLIME_SIZE = 2;
    private final ToIntFunction<RandomSource> spawnedCount;

    /* JADX INFO: Access modifiers changed from: protected */
    public OozingMobEffect(final MobEffectCategory category, final int color, final ToIntFunction<RandomSource> spawnedCount) {
        super(category, color, ParticleTypes.ITEM_SLIME);
        this.spawnedCount = spawnedCount;
    }

    @VisibleForTesting
    protected static int numberOfSlimesToSpawn(final int maxEntityCramming, final NearbySlimes nearbySlimes, final int numberRequested) {
        if (maxEntityCramming < 1) {
            return numberRequested;
        }
        int maxCount = Math.max(0, maxEntityCramming - nearbySlimes.count(maxEntityCramming));
        return Math.clamp(numberRequested, 0, maxCount);
    }

    @Override // net.minecraft.world.effect.MobEffect
    public void onMobRemoved(final ServerLevel level, final LivingEntity mob, final int amplifier, final Entity.RemovalReason reason) {
        if (reason != Entity.RemovalReason.KILLED) {
            return;
        }
        int requestedSlimesToSpawn = this.spawnedCount.applyAsInt(mob.getRandom());
        int maxEntityCramming = ((Integer) level.getGameRules().get(GameRules.MAX_ENTITY_CRAMMING)).intValue();
        int numberOfSlimesToSpawn = numberOfSlimesToSpawn(maxEntityCramming, NearbySlimes.closeTo(mob), requestedSlimesToSpawn);
        for (int i = 0; i < numberOfSlimesToSpawn; i++) {
            spawnSlimeOffspring(mob.level(), mob.getX(), mob.getY() + 0.5d, mob.getZ());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/effect/OozingMobEffect$NearbySlimes.class */
    public interface NearbySlimes {
        int count(final int maxResults);

        private static NearbySlimes closeTo(final LivingEntity mob) {
            return maxResults -> {
                ArrayList arrayList = new ArrayList();
                mob.level().getEntities(EntityTypes.SLIME, mob.getBoundingBox().inflate(2.0d), slime -> {
                    return slime != mob;
                }, arrayList, maxResults);
                return arrayList.size();
            };
        }
    }

    private void spawnSlimeOffspring(final Level level, final double x, final double y, final double z) {
        Slime slime = EntityTypes.SLIME.create(level, EntitySpawnReason.TRIGGERED);
        if (slime == null) {
            return;
        }
        slime.setSize(2, true);
        slime.snapTo(x, y, z, level.getRandom().nextFloat() * 360.0f, 0.0f);
        level.addFreshEntity(slime);
    }
}
