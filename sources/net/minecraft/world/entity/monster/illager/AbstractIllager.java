package net.minecraft.world.entity.monster.illager;

import java.util.Objects;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/AbstractIllager.class */
public abstract class AbstractIllager extends Raider {

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/AbstractIllager$IllagerArmPose.class */
    public enum IllagerArmPose {
        CROSSED,
        ATTACKING,
        SPELLCASTING,
        BOW_AND_ARROW,
        CROSSBOW_HOLD,
        CROSSBOW_CHARGE,
        CELEBRATING,
        NEUTRAL
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractIllager(final EntityType<? extends AbstractIllager> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
    }

    public IllagerArmPose getArmPose() {
        return IllagerArmPose.CROSSED;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canAttack(final LivingEntity target) {
        if ((target instanceof AbstractVillager) && target.isBaby()) {
            return false;
        }
        return super.canAttack(target);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/AbstractIllager$RaiderOpenDoorGoal.class */
    protected class RaiderOpenDoorGoal extends OpenDoorGoal {
        final /* synthetic */ AbstractIllager this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public RaiderOpenDoorGoal(final AbstractIllager this$0, final Raider raider) {
            super(raider, false);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.DoorInteractGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && this.this$0.hasActiveRaid();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public boolean considersEntityAsAlly(final Entity other) {
        if (super.considersEntityAsAlly(other)) {
            return true;
        }
        return other.is((TagKey) EntityTypeTags.ILLAGER_FRIENDS) && getTeam() == null && other.getTeam() == null;
    }
}
