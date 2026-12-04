package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/LookAtTradingPlayerGoal.class */
public class LookAtTradingPlayerGoal extends LookAtPlayerGoal {
    private final AbstractVillager villager;

    public LookAtTradingPlayerGoal(final AbstractVillager villager) {
        super(villager, Player.class, 8.0f);
        this.villager = villager;
    }

    @Override // net.minecraft.world.entity.ai.goal.LookAtPlayerGoal, net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (this.villager.isTrading()) {
            this.lookAt = this.villager.getTradingPlayer();
            return true;
        }
        return false;
    }
}
