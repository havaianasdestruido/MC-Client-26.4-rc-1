package net.minecraft.world.entity.ai.sensing;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/Sensor.class */
public abstract class Sensor<E extends LivingEntity> {
    private static final int DEFAULT_SCAN_RATE = 20;
    private static final int DEFAULT_TARGETING_RANGE = 16;
    private static final TargetingConditions TARGET_CONDITIONS = TargetingConditions.forNonCombat().range(16.0d);
    private static final TargetingConditions TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING = TargetingConditions.forNonCombat().range(16.0d).ignoreInvisibilityTesting();
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS = TargetingConditions.forCombat().range(16.0d);
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING = TargetingConditions.forCombat().range(16.0d).ignoreInvisibilityTesting();
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT = TargetingConditions.forCombat().range(16.0d).ignoreLineOfSight();
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT = TargetingConditions.forCombat().range(16.0d).ignoreLineOfSight().ignoreInvisibilityTesting();
    private final int scanRate;
    private long timeToTick;

    protected abstract void doTick(final ServerLevel level, final E body);

    public abstract Set<MemoryModuleType<?>> requires();

    public Sensor(final int scanRate) {
        this.scanRate = scanRate;
    }

    public Sensor() {
        this(20);
    }

    public void randomlyDelayStart(final RandomSource randomSource) {
        this.timeToTick = randomSource.nextInt(this.scanRate);
    }

    public final void tick(final ServerLevel level, final E body) {
        long j = this.timeToTick - 1;
        this.timeToTick = j;
        if (j <= 0) {
            this.timeToTick = this.scanRate;
            updateTargetingConditionRanges(body);
            doTick(level, body);
        }
    }

    private void updateTargetingConditionRanges(final E body) {
        double followRange = body.getAttributeValue(Attributes.FOLLOW_RANGE);
        TARGET_CONDITIONS.range(followRange);
        TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.range(followRange);
        ATTACK_TARGET_CONDITIONS.range(followRange);
        ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.range(followRange);
        ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT.range(followRange);
        ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT.range(followRange);
    }

    public static boolean isEntityTargetable(final ServerLevel level, final LivingEntity body, final LivingEntity entity) {
        if (body.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, entity)) {
            return TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.test(level, body, entity);
        }
        return TARGET_CONDITIONS.test(level, body, entity);
    }

    public static boolean isEntityAttackable(final ServerLevel level, final LivingEntity body, final LivingEntity target) {
        if (body.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target)) {
            return ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.test(level, body, target);
        }
        return ATTACK_TARGET_CONDITIONS.test(level, body, target);
    }

    public static BiPredicate<ServerLevel, LivingEntity> wasEntityAttackableLastNTicks(final LivingEntity body, final int ticks) {
        return rememberPositives(ticks, level, target -> {
            return isEntityAttackable(level, body, target);
        });
    }

    public static boolean isEntityAttackableIgnoringLineOfSight(final ServerLevel level, final LivingEntity body, final LivingEntity target) {
        if (body.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target)) {
            return ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT.test(level, body, target);
        }
        return ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT.test(level, body, target);
    }

    public static <T, U> BiPredicate<T, U> rememberPositives(final int invocations, final BiPredicate<T, U> predicate) {
        AtomicInteger positivesLeft = new AtomicInteger(0);
        return t, u -> {
            if (!predicate.test(t, u)) {
                return positivesLeft.decrementAndGet() >= 0;
            }
            positivesLeft.set(invocations);
            return true;
        };
    }
}
