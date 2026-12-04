package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/TradeWithPlayerGoal.class */
public class TradeWithPlayerGoal extends Goal {
    private final AbstractVillager mob;

    public TradeWithPlayerGoal(final AbstractVillager mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        Player trader;
        if (!this.mob.isAlive() || this.mob.isInWater() || !this.mob.onGround() || this.mob.wasHurtRecently() || (trader = this.mob.getTradingPlayer()) == null || this.mob.distanceToSqr(trader) > 16.0d) {
            return false;
        }
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.mob.getNavigation().stop();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.mob.setTradingPlayer(null);
    }
}
