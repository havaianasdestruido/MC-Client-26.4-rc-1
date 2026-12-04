package net.minecraft.world.entity.animal.equine;

import java.util.EnumSet;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/TraderLlama.class */
public class TraderLlama extends Llama {
    private static final int DEFAULT_DESPAWN_DELAY = 47999;
    private int despawnDelay;

    public TraderLlama(final EntityType<? extends TraderLlama> type, final Level level) {
        super(type, level);
        this.despawnDelay = DEFAULT_DESPAWN_DELAY;
    }

    @Override // net.minecraft.world.entity.animal.equine.Llama
    public boolean isTraderLlama() {
        return true;
    }

    @Override // net.minecraft.world.entity.animal.equine.Llama
    protected Llama makeNewLlama() {
        TraderLlama baby = EntityTypes.TRADER_LLAMA.create(level(), EntitySpawnReason.BREEDING);
        if (baby != null) {
            baby.setPersistenceRequired();
        }
        return baby;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.Llama, net.minecraft.world.entity.animal.equine.AbstractChestedHorse, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("DespawnDelay", this.despawnDelay);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.Llama, net.minecraft.world.entity.animal.equine.AbstractChestedHorse, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.despawnDelay = input.getIntOr("DespawnDelay", DEFAULT_DESPAWN_DELAY);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.Llama, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0d));
        this.targetSelector.addGoal(1, new TraderLlamaDefendWanderingTraderGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal((Mob) this, Zombie.class, true, target, level -> {
            return !target.is((LivingEntity) EntityTypes.ZOMBIFIED_PIGLIN);
        }));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, AbstractIllager.class, true));
    }

    public void setDespawnDelay(final int despawnDelay) {
        this.despawnDelay = despawnDelay;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public void doPlayerRide(final Player player) {
        Entity leashHolder = getLeashHolder();
        if (leashHolder instanceof WanderingTrader) {
            return;
        }
        super.doPlayerRide(player);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) {
            maybeDespawn();
        }
    }

    private void maybeDespawn() {
        if (!canDespawn()) {
            return;
        }
        this.despawnDelay = isLeashedToWanderingTrader() ? ((WanderingTrader) getLeashHolder()).getDespawnDelay() - 1 : this.despawnDelay - 1;
        if (this.despawnDelay <= 0) {
            removeLeash();
            discard();
        }
    }

    private boolean canDespawn() {
        return (isTamed() || isLeashedToSomethingOtherThanTheWanderingTrader() || hasExactlyOnePlayerPassenger() || isAgeLocked() || isPersistenceRequired()) ? false : true;
    }

    private boolean isLeashedToWanderingTrader() {
        return getLeashHolder() instanceof WanderingTrader;
    }

    private boolean isLeashedToSomethingOtherThanTheWanderingTrader() {
        return isLeashed() && !isLeashedToWanderingTrader();
    }

    @Override // net.minecraft.world.entity.animal.equine.Llama, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        if (spawnReason == EntitySpawnReason.EVENT) {
            setAge(0);
        }
        if (groupData == null) {
            groupData = new AgeableMob.AgeableMobGroupData(false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/TraderLlama$TraderLlamaDefendWanderingTraderGoal.class */
    protected static class TraderLlamaDefendWanderingTraderGoal extends TargetGoal {
        private final Llama llama;
        private LivingEntity ownerLastHurtBy;
        private int timestamp;

        public TraderLlamaDefendWanderingTraderGoal(final Llama tameAnimal) {
            super(tameAnimal, false);
            this.llama = tameAnimal;
            setFlags(EnumSet.of(Goal.Flag.TARGET));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (!this.llama.isLeashed()) {
                return false;
            }
            Entity leashHolder = this.llama.getLeashHolder();
            if (!(leashHolder instanceof WanderingTrader)) {
                return false;
            }
            WanderingTrader owner = (WanderingTrader) leashHolder;
            this.ownerLastHurtBy = owner.getLastHurtByMob();
            int timeStamp = owner.getLastHurtByMobTimestamp();
            return timeStamp != this.timestamp && canAttack(this.ownerLastHurtBy, TargetingConditions.DEFAULT);
        }

        @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.mob.setTarget(this.ownerLastHurtBy);
            Entity leashHolder = this.llama.getLeashHolder();
            if (leashHolder instanceof WanderingTrader) {
                WanderingTrader wanderingTrader = (WanderingTrader) leashHolder;
                this.timestamp = wanderingTrader.getLastHurtByMobTimestamp();
            }
            super.start();
        }
    }
}
