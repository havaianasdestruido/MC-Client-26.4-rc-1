package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.monster.zombie.Zombie;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/ZombieAttackGoal.class */
public class ZombieAttackGoal extends MeleeAttackGoal {
    private final Zombie zombie;
    private int raiseArmTicks;

    public ZombieAttackGoal(final Zombie zombie, final double speedModifier, final boolean trackTarget) {
        super(zombie, speedModifier, trackTarget);
        this.zombie = zombie;
    }

    public ZombieAttackGoal(final Zombie zombie, final double speedModifier, final boolean trackTarget, final int attackInterval) {
        super(zombie, speedModifier, trackTarget, attackInterval);
        this.zombie = zombie;
    }

    @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        super.start();
        this.raiseArmTicks = 0;
    }

    @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        super.stop();
        this.zombie.setAggressive(false);
    }

    @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        super.tick();
        this.raiseArmTicks++;
        if (this.raiseArmTicks >= 5 && getTicksUntilNextAttack() < getAttackInterval() / 2) {
            this.zombie.setAggressive(true);
        } else {
            this.zombie.setAggressive(false);
        }
    }
}
