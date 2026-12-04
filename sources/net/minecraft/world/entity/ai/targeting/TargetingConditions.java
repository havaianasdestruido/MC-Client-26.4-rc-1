package net.minecraft.world.entity.ai.targeting;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/targeting/TargetingConditions.class */
public class TargetingConditions {
    public static final TargetingConditions DEFAULT = forCombat();
    private static final double MIN_VISIBILITY_DISTANCE_FOR_INVISIBLE_TARGET = 2.0d;
    private final boolean isCombat;
    private double range = -1.0d;
    private boolean checkLineOfSight = true;
    private boolean testInvisible = true;
    private Selector selector;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/targeting/TargetingConditions$Selector.class */
    public interface Selector {
        boolean test(LivingEntity target, ServerLevel level);
    }

    private TargetingConditions(final boolean isCombat) {
        this.isCombat = isCombat;
    }

    public static TargetingConditions forCombat() {
        return new TargetingConditions(true);
    }

    public static TargetingConditions forNonCombat() {
        return new TargetingConditions(false);
    }

    public TargetingConditions copy() {
        TargetingConditions clone = this.isCombat ? forCombat() : forNonCombat();
        clone.range = this.range;
        clone.checkLineOfSight = this.checkLineOfSight;
        clone.testInvisible = this.testInvisible;
        clone.selector = this.selector;
        return clone;
    }

    public TargetingConditions range(final double range) {
        this.range = range;
        return this;
    }

    public TargetingConditions ignoreLineOfSight() {
        this.checkLineOfSight = false;
        return this;
    }

    public TargetingConditions ignoreInvisibilityTesting() {
        this.testInvisible = false;
        return this;
    }

    public TargetingConditions selector(final Selector selector) {
        this.selector = selector;
        return this;
    }

    public boolean test(final ServerLevel level, final LivingEntity targeter, final LivingEntity target) {
        if (targeter == target || !target.canBeSeenByAnyone()) {
            return false;
        }
        if (this.selector != null && !this.selector.test(target, level)) {
            return false;
        }
        if (targeter == null) {
            if (this.isCombat) {
                if (!target.canBeSeenAsEnemy() || level.getDifficulty() == Difficulty.PEACEFUL) {
                    return false;
                }
                return true;
            }
            return true;
        } else if (this.isCombat && (!targeter.canAttack(target) || targeter.isAlliedTo(target))) {
            return false;
        } else {
            if (this.range > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double modifier = this.testInvisible ? target.getVisibilityPercent(level, targeter) : 1.0d;
                double visibilityDistance = Math.max(this.range * modifier, (double) MIN_VISIBILITY_DISTANCE_FOR_INVISIBLE_TARGET);
                double distanceToSqr = targeter.distanceToSqr(target.getX(), target.getY(), target.getZ());
                if (distanceToSqr > visibilityDistance * visibilityDistance) {
                    return false;
                }
            }
            if (this.checkLineOfSight && (targeter instanceof Mob)) {
                Mob mob = (Mob) targeter;
                if (!mob.getSensing().hasLineOfSight(target)) {
                    return false;
                }
                return true;
            }
            return true;
        }
    }
}
