package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/target/NonTameRandomTargetGoal.class */
public class NonTameRandomTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    private final TamableAnimal tamableMob;

    public NonTameRandomTargetGoal(final TamableAnimal mob, final Class<T> targetType, final boolean mustSee, final TargetingConditions.Selector subselector) {
        super(mob, targetType, 10, mustSee, false, subselector);
        this.tamableMob = mob;
    }

    @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return !this.tamableMob.isTame() && super.canUse();
    }

    @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        if (this.targetConditions != null) {
            return this.targetConditions.test(getServerLevel(this.mob), this.mob, this.target);
        }
        return super.canContinueToUse();
    }
}
