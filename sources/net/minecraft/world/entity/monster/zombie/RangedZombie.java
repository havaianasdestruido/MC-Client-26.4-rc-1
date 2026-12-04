package net.minecraft.world.entity.monster.zombie;

import com.google.common.annotations.VisibleForTesting;
import java.util.function.IntSupplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/RangedZombie.class */
public abstract class RangedZombie extends Zombie implements RangedAttackMob {
    private static final float MELEE_MODE_DISTANCE_SQR = 9.0f;
    private static final float RANGED_MODE_DISTANCE_SQR = 25.0f;
    private float rangedAttackUncertainty;
    private boolean isRanged;

    @VisibleForTesting
    public abstract Item getRangedWeaponType();

    protected abstract Projectile getProjectile(final Level level, final LivingEntity owner, final ItemStack item);

    protected abstract SoundEvent getRangedAttackSound();

    protected abstract float getMaxRangedAttackDistance();

    public RangedZombie(final EntityType<? extends Zombie> type, final Level level) {
        super(type, level);
        this.rangedAttackUncertainty = -1.0f;
    }

    @VisibleForTesting
    public boolean isRanged() {
        return this.isRanged;
    }

    @Override // net.minecraft.world.entity.monster.RangedAttackMob
    public float rangedAttackUncertainty(final Level level) {
        return this.rangedAttackUncertainty < 0.0f ? super.rangedAttackUncertainty(level) : this.rangedAttackUncertainty;
    }

    @VisibleForTesting
    public void setRangedAttackUncertainty(final float rangedAttackUncertainty) {
        this.rangedAttackUncertainty = rangedAttackUncertainty;
    }

    public void performRangedAttack(final LivingEntity target, final float power) {
        ItemStack mainHandItem = getMainHandItem();
        ItemStack itemStack = mainHandItem.is((ItemStack) getRangedWeaponType()) ? mainHandItem : new ItemStack(getRangedWeaponType());
        Projectile projectile = getProjectile(level(), this, itemStack);
        double xd = target.getX() - getX();
        double yd = target.getY(0.3333333333333333d) - projectile.getY();
        double zd = target.getZ() - getZ();
        double distanceToTarget = Math.sqrt((xd * xd) + (zd * zd));
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Projectile.spawnProjectileUsingShoot(projectile, serverLevel, itemStack, xd, yd + (distanceToTarget * projectile.getTrajectoryCorrectionFactor()), zd, 1.6f, rangedAttackUncertainty(serverLevel));
        }
        playSound(getRangedAttackSound(), 1.0f, 0.4f / ((getRandom().nextFloat() * 0.4f) + 0.8f));
    }

    protected boolean shouldDoRangedAttack() {
        LivingEntity target;
        if (!getMainHandItem().is((ItemStack) getRangedWeaponType()) || (target = getTarget()) == null || !target.isAlive()) {
            return false;
        }
        float maxRange = getMaxRangedAttackDistance();
        if (distanceToSqr(target) > maxRange * maxRange) {
            return false;
        }
        float rangeThreshold = this.isRanged ? 9.0f : 25.0f;
        if (distanceToSqr(target) >= rangeThreshold) {
            return true;
        }
        if (isWithinMeleeAttackRange(target)) {
            return false;
        }
        Path path = this.navigation.getPath() != null ? this.navigation.getPath() : this.navigation.createPath(target, 0);
        return (path == null || !path.getTarget().equals(target.blockPosition()) || path.canReach()) ? false : true;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/RangedZombie$RangedZombieRangedAttackGoal.class */
    protected static class RangedZombieRangedAttackGoal extends RangedAttackGoal {
        private final RangedZombie zombie;
        private final boolean chargeWeapon;
        private final boolean stopWhenInRange;

        public RangedZombieRangedAttackGoal(final RangedAttackMob mob, final double speedModifier, final IntSupplier attackIntervalMin, final IntSupplier attackIntervalMax, final float attackRadius, final boolean chargeWeapon, final boolean stopWhenInRange) {
            super(mob, speedModifier, attackIntervalMin, attackIntervalMax, attackRadius);
            this.zombie = (RangedZombie) mob;
            this.chargeWeapon = chargeWeapon;
            this.stopWhenInRange = stopWhenInRange;
        }

        @Override // net.minecraft.world.entity.ai.goal.RangedAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && this.zombie.shouldDoRangedAttack();
        }

        @Override // net.minecraft.world.entity.ai.goal.RangedAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return super.canContinueToUse() && this.zombie.shouldDoRangedAttack();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            super.start();
            this.zombie.setAggressive(true);
            if (this.chargeWeapon) {
                this.zombie.startUsingItem(InteractionHand.MAIN_HAND);
            }
            this.zombie.isRanged = true;
        }

        @Override // net.minecraft.world.entity.ai.goal.RangedAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            super.stop();
            this.zombie.setAggressive(false);
            if (this.chargeWeapon) {
                this.zombie.stopUsingItem();
            }
            this.zombie.isRanged = false;
        }

        @Override // net.minecraft.world.entity.ai.goal.RangedAttackGoal
        protected boolean stopWhenInRange() {
            return this.stopWhenInRange;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/RangedZombie$RangedZombieMeleeAttackGoal.class */
    protected static class RangedZombieMeleeAttackGoal extends ZombieAttackGoal {
        private final RangedZombie zombie;
        private final boolean chargeWeapon;

        public RangedZombieMeleeAttackGoal(final Zombie mob, final double speedModifier, final boolean trackTarget, final int attackInterval, final boolean chargeWeapon) {
            super(mob, speedModifier, trackTarget, attackInterval);
            this.zombie = (RangedZombie) mob;
            this.chargeWeapon = chargeWeapon;
        }

        @Override // net.minecraft.world.entity.ai.goal.ZombieAttackGoal, net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            super.start();
            if (this.chargeWeapon && this.zombie.getMainHandItem().has(DataComponents.WEAPON)) {
                this.zombie.startUsingItem(InteractionHand.MAIN_HAND);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.ZombieAttackGoal, net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            super.stop();
            if (this.chargeWeapon && this.zombie.getMainHandItem().has(DataComponents.WEAPON)) {
                this.zombie.stopUsingItem();
            }
        }
    }
}
