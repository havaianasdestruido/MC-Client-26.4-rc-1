package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/target/DefendVillageTargetGoal.class */
public class DefendVillageTargetGoal extends TargetGoal {
    private final IronGolem golem;
    private LivingEntity potentialTarget;
    private final TargetingConditions attackTargeting;

    public DefendVillageTargetGoal(final IronGolem golem) {
        super(golem, false, true);
        this.attackTargeting = TargetingConditions.forCombat().range(64.0d);
        this.golem = golem;
        setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        AABB grow = this.golem.getBoundingBox().inflate(10.0d, 8.0d, 10.0d);
        ServerLevel level = getServerLevel(this.golem);
        List<? extends LivingEntity> villagers = level.getNearbyEntities(Villager.class, this.attackTargeting, this.golem, grow);
        List<Player> players = level.getNearbyPlayers(this.attackTargeting, this.golem, grow);
        for (LivingEntity livingEntity : villagers) {
            Villager villager = (Villager) livingEntity;
            for (Player player : players) {
                int reputation = villager.getPlayerReputation(player);
                if (reputation <= -100) {
                    this.potentialTarget = player;
                }
            }
        }
        if (this.potentialTarget == null) {
            return false;
        }
        LivingEntity livingEntity2 = this.potentialTarget;
        if (livingEntity2 instanceof Player) {
            Player player2 = (Player) livingEntity2;
            if (player2.isSpectator() || player2.isCreative()) {
                return false;
            }
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.golem.setTarget(this.potentialTarget);
        super.start();
    }
}
