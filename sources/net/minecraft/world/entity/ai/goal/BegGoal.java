package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/BegGoal.class */
public class BegGoal extends Goal {
    private final Wolf wolf;
    private Player player;
    private final ServerLevel level;
    private final float lookDistance;
    private int lookTime;
    private final TargetingConditions begTargeting;

    public BegGoal(final Wolf wolf, final float lookDistance) {
        this.wolf = wolf;
        this.level = getServerLevel(wolf);
        this.lookDistance = lookDistance;
        this.begTargeting = TargetingConditions.forNonCombat().range(lookDistance);
        setFlags(EnumSet.of(Goal.Flag.LOOK));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        this.player = this.level.getNearestPlayer(this.begTargeting, this.wolf);
        if (this.player == null) {
            return false;
        }
        return playerHoldingInteresting(this.player);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return this.player.isAlive() && this.wolf.distanceToSqr(this.player) <= ((double) (this.lookDistance * this.lookDistance)) && this.lookTime > 0 && playerHoldingInteresting(this.player);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.wolf.setIsInterested(true);
        this.lookTime = adjustedTickDelay(40 + this.wolf.getRandom().nextInt(40));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.wolf.setIsInterested(false);
        this.player = null;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        this.wolf.getLookControl().setLookAt(this.player.getX(), this.player.getEyeY(), this.player.getZ(), 10.0f, this.wolf.getMaxHeadXRot());
        this.lookTime--;
    }

    private boolean playerHoldingInteresting(final Player player) {
        InteractionHand[] values;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack itemStack = player.getItemInHand(hand);
            if (itemStack.is((ItemStack) Items.BONE) || this.wolf.isFood(itemStack)) {
                return true;
            }
        }
        return false;
    }
}
