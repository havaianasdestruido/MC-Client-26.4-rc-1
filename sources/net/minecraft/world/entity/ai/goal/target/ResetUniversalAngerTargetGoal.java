package net.minecraft.world.entity.ai.goal.target;

import java.util.List;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/target/ResetUniversalAngerTargetGoal.class */
public class ResetUniversalAngerTargetGoal<T extends Mob & NeutralMob> extends Goal {
    private static final int ALERT_RANGE_Y = 10;
    private final T mob;
    private final boolean alertOthersOfSameType;
    private int lastHurtByPlayerTimestamp;

    public ResetUniversalAngerTargetGoal(final T mob, final boolean alertOthersOfSameType) {
        this.mob = mob;
        this.alertOthersOfSameType = alertOthersOfSameType;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return ((Boolean) getServerLevel((T) this.mob).getGameRules().get(GameRules.UNIVERSAL_ANGER)).booleanValue() && wasHurtByPlayer();
    }

    private boolean wasHurtByPlayer() {
        return ((T) this.mob).getLastHurtByMob() != null && ((T) this.mob).getLastHurtByMob().is((LivingEntity) EntityTypes.PLAYER) && ((T) this.mob).getLastHurtByMobTimestamp() > this.lastHurtByPlayerTimestamp;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.lastHurtByPlayerTimestamp = ((T) this.mob).getLastHurtByMobTimestamp();
        this.mob.forgetCurrentTargetAndRefreshUniversalAnger();
        if (this.alertOthersOfSameType) {
            getNearbyMobsOfSameType().stream().filter(otherMob -> {
                return otherMob != this.mob;
            }).map(otherMob2 -> {
                return (NeutralMob) otherMob2;
            }).forEach((v0) -> {
                v0.forgetCurrentTargetAndRefreshUniversalAnger();
            });
        }
        super.start();
    }

    private List<? extends Mob> getNearbyMobsOfSameType() {
        double within = ((T) this.mob).getAttributeValue(Attributes.FOLLOW_RANGE);
        AABB searchAabb = AABB.unitCubeFromLowerCorner(((T) this.mob).position()).inflate(within, 10.0d, within);
        return ((T) this.mob).level().getEntitiesOfClass(this.mob.getClass(), searchAabb, EntitySelector.NO_SPECTATORS);
    }
}
