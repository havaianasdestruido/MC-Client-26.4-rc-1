package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.raid.Raider;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/target/NearestAttackableWitchTargetGoal.class */
public class NearestAttackableWitchTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    private boolean canAttack;

    public NearestAttackableWitchTargetGoal(final Raider raider, final Class<T> targetType, final int randomInterval, final boolean mustSee, final boolean mustReach, final TargetingConditions.Selector subselector) {
        super(raider, targetType, randomInterval, mustSee, mustReach, subselector);
        this.canAttack = true;
    }

    public void setCanAttack(final boolean canAttack) {
        this.canAttack = canAttack;
    }

    @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return this.canAttack && super.canUse();
    }
}
