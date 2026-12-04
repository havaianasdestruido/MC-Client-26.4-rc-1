package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/target/HurtByTargetGoal.class */
public class HurtByTargetGoal extends TargetGoal {
    private static final TargetingConditions HURT_BY_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight().ignoreInvisibilityTesting();
    private static final int ALERT_RANGE_Y = 10;
    private boolean alertSameType;
    private int timestamp;
    private final Class<?>[] toIgnoreDamage;
    private Class<?>[] toIgnoreAlert;

    public HurtByTargetGoal(final PathfinderMob mob, final Class<?>... ignoreDamageFromTheseTypes) {
        super(mob, true);
        this.toIgnoreDamage = ignoreDamageFromTheseTypes;
        setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        Class<?>[] clsArr;
        int timestamp = this.mob.getLastHurtByMobTimestamp();
        LivingEntity lastHurtByMob = this.mob.getLastHurtByMob();
        if (timestamp == this.timestamp || lastHurtByMob == null) {
            return false;
        }
        if (lastHurtByMob.is((LivingEntity) EntityTypes.PLAYER) && ((Boolean) getServerLevel(this.mob).getGameRules().get(GameRules.UNIVERSAL_ANGER)).booleanValue()) {
            return false;
        }
        for (Class<?> ignoreClass : this.toIgnoreDamage) {
            if (ignoreClass.isAssignableFrom(lastHurtByMob.getClass())) {
                return false;
            }
        }
        return canAttack(lastHurtByMob, HURT_BY_TARGETING);
    }

    public HurtByTargetGoal setAlertOthers(final Class<?>... exceptTheseTypes) {
        this.alertSameType = true;
        this.toIgnoreAlert = exceptTheseTypes;
        return this;
    }

    @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.mob.setTarget(this.mob.getLastHurtByMob());
        this.targetMob = this.mob.getTarget();
        this.timestamp = this.mob.getLastHurtByMobTimestamp();
        this.unseenMemoryTicks = 300;
        if (this.alertSameType) {
            alertOthers();
        }
        super.start();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void alertOthers() {
        double within = getFollowDistance();
        AABB searchAabb = AABB.unitCubeFromLowerCorner(this.mob.position()).inflate(within, 10.0d, within);
        List<? extends Mob> nearby = this.mob.level().getEntitiesOfClass(this.mob.getClass(), searchAabb, EntitySelector.NO_SPECTATORS);
        for (Mob other : nearby) {
            if (this.mob != other && other.getTarget() == null) {
                Mob mob = this.mob;
                if (mob instanceof TamableAnimal) {
                    TamableAnimal tamableAnimal = (TamableAnimal) mob;
                    if (tamableAnimal.getOwner() != ((TamableAnimal) other).getOwner()) {
                    }
                }
                if (!other.isAlliedTo(this.mob.getLastHurtByMob())) {
                    if (this.toIgnoreAlert != null) {
                        boolean ignore = false;
                        Class<?>[] clsArr = this.toIgnoreAlert;
                        int length = clsArr.length;
                        int i = 0;
                        while (true) {
                            if (i >= length) {
                                break;
                            }
                            Class<?> ignoreClass = clsArr[i];
                            if (other.getClass() != ignoreClass) {
                                i++;
                            } else {
                                ignore = true;
                                break;
                            }
                        }
                        if (ignore) {
                        }
                    }
                    alertOther(other, this.mob.getLastHurtByMob());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void alertOther(final Mob other, final LivingEntity hurtByMob) {
        other.setTarget(hurtByMob);
    }
}
