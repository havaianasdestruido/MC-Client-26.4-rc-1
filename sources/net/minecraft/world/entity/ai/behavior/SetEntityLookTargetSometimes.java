package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

@Deprecated
/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SetEntityLookTargetSometimes.class */
public class SetEntityLookTargetSometimes {
    public static BehaviorControl<LivingEntity> create(final float maxDist, final UniformInt interval) {
        return create(maxDist, interval, mob -> {
            return true;
        });
    }

    public static BehaviorControl<LivingEntity> create(final EntityType<?> type, final float maxDist, final UniformInt interval) {
        return create(maxDist, interval, mob -> {
            return mob.is((LivingEntity) type);
        });
    }

    private static BehaviorControl<LivingEntity> create(final float maxDist, final UniformInt interval, final Predicate<LivingEntity> predicate) {
        float maxDistSqr = maxDist * maxDist;
        Ticker ticker = new Ticker(interval);
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.LOOK_TARGET), i.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)).apply(i, lookTarget, nearestEntities -> {
                return level, body, timestamp -> {
                    Optional<LivingEntity> target = ((NearestVisibleLivingEntities) i.get(nearestEntities)).findClosest(predicate.and(mob -> {
                        return mob.distanceToSqr(body) <= ((double) maxDistSqr);
                    }));
                    if (target.isEmpty() || !ticker.tickDownAndCheck(level.getRandom())) {
                        return false;
                    }
                    lookTarget.set(new EntityTracker(target.get(), true));
                    return true;
                };
            });
        });
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SetEntityLookTargetSometimes$Ticker.class */
    public static final class Ticker {
        private final UniformInt interval;
        private int ticksUntilNextStart;

        public Ticker(final UniformInt interval) {
            if (interval.minInclusive() <= 1) {
                throw new IllegalArgumentException();
            }
            this.interval = interval;
        }

        public boolean tickDownAndCheck(final RandomSource random) {
            if (this.ticksUntilNextStart == 0) {
                this.ticksUntilNextStart = this.interval.sample(random) - 1;
                return false;
            }
            int i = this.ticksUntilNextStart - 1;
            this.ticksUntilNextStart = i;
            return i == 0;
        }
    }
}
