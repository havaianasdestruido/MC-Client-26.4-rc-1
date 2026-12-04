package net.minecraft.world.entity.monster.illager;

import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.PlayerTeam;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/Evoker.class */
public class Evoker extends SpellcasterIllager {
    private Sheep wololoTarget;

    public Evoker(final EntityType<? extends Evoker> type, final Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.illager.AbstractIllager, net.minecraft.world.entity.raid.Raider, net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new EvokerCastingSpellGoal(this));
        this.goalSelector.addGoal(2, new AvoidEntityGoal(this, Player.class, 8.0f, 0.6d, 1.0d));
        this.goalSelector.addGoal(3, new AvoidEntityGoal(this, Creaking.class, 8.0f, 0.6d, 1.0d));
        this.goalSelector.addGoal(4, new EvokerSummonSpellGoal(this));
        this.goalSelector.addGoal(5, new EvokerAttackSpellGoal(this));
        this.goalSelector.addGoal(6, new EvokerWololoSpellGoal(this));
        this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6d));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0f, 1.0f));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, false));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.5d).add(Attributes.FOLLOW_RANGE, 12.0d).add(Attributes.MAX_HEALTH, 24.0d);
    }

    @Override // net.minecraft.world.entity.raid.Raider
    public SoundEvent getCelebrateSound() {
        return SoundEvents.EVOKER_CELEBRATE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.illager.AbstractIllager, net.minecraft.world.entity.Entity
    public boolean considersEntityAsAlly(final Entity other) {
        if (other == this || super.considersEntityAsAlly(other)) {
            return true;
        }
        if (other instanceof Vex) {
            Vex vex = (Vex) other;
            LivingEntity rootOwner = vex.getRootOwner();
            if (rootOwner != null) {
                if (rootOwner == this || super.considersEntityAsAlly(rootOwner)) {
                    return true;
                }
                return false;
            }
            return false;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.EVOKER_HURT;
    }

    private void setWololoTarget(final Sheep wololoTarget) {
        this.wololoTarget = wololoTarget;
    }

    private Sheep getWololoTarget() {
        return this.wololoTarget;
    }

    @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager
    protected SoundEvent getCastingSoundEvent() {
        return SoundEvents.EVOKER_CAST_SPELL;
    }

    @Override // net.minecraft.world.entity.raid.Raider
    public void applyRaidBuffs(final ServerLevel level, final int wave, final boolean isCaptain) {
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/Evoker$EvokerCastingSpellGoal.class */
    private class EvokerCastingSpellGoal extends SpellcasterIllager.SpellcasterCastingSpellGoal {
        final /* synthetic */ Evoker this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private EvokerCastingSpellGoal(final Evoker this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterCastingSpellGoal, net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.this$0.getTarget() != null) {
                this.this$0.getLookControl().setLookAt(this.this$0.getTarget(), this.this$0.getMaxHeadYRot(), this.this$0.getMaxHeadXRot());
            } else if (this.this$0.getWololoTarget() != null) {
                this.this$0.getLookControl().setLookAt(this.this$0.getWololoTarget(), this.this$0.getMaxHeadYRot(), this.this$0.getMaxHeadXRot());
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/Evoker$EvokerAttackSpellGoal.class */
    private class EvokerAttackSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
        final /* synthetic */ Evoker this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private EvokerAttackSpellGoal(final Evoker this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingTime() {
            return 40;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingInterval() {
            return 100;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected void performSpellCasting() {
            LivingEntity target = this.this$0.getTarget();
            double minY = Math.min(target.getY(), this.this$0.getY());
            double maxY = Math.max(target.getY(), this.this$0.getY()) + 1.0d;
            float angleTowardsTarget = (float) Mth.atan2(target.getZ() - this.this$0.getZ(), target.getX() - this.this$0.getX());
            if (this.this$0.distanceToSqr(target) < 9.0d) {
                for (int i = 0; i < 5; i++) {
                    float angle = angleTowardsTarget + (i * 3.1415927f * 0.4f);
                    createSpellEntity(this.this$0.getX() + (Mth.cos(angle) * 1.5d), this.this$0.getZ() + (Mth.sin(angle) * 1.5d), minY, maxY, angle, 0);
                }
                for (int i2 = 0; i2 < 8; i2++) {
                    float angle2 = angleTowardsTarget + (((i2 * 3.1415927f) * 2.0f) / 8.0f) + 1.2566371f;
                    createSpellEntity(this.this$0.getX() + (Mth.cos(angle2) * 2.5d), this.this$0.getZ() + (Mth.sin(angle2) * 2.5d), minY, maxY, angle2, 3);
                }
                return;
            }
            for (int i3 = 0; i3 < 16; i3++) {
                double reach = 1.25d * (i3 + 1);
                int spellSpeed = 1 * i3;
                createSpellEntity(this.this$0.getX() + (Mth.cos(angleTowardsTarget) * reach), this.this$0.getZ() + (Mth.sin(angleTowardsTarget) * reach), minY, maxY, angleTowardsTarget, spellSpeed);
            }
        }

        private void createSpellEntity(final double x, final double z, final double minY, final double maxY, final float angle, final int delayTicks) {
            BlockPos pos = BlockPos.containing(x, maxY, z);
            boolean success = false;
            double topOffset = 0.0d;
            while (true) {
                BlockPos below = pos.below();
                BlockState belowState = this.this$0.level().getBlockState(below);
                if (belowState.isFaceSturdy(this.this$0.level(), below, Direction.UP)) {
                    if (!this.this$0.level().isEmptyBlock(pos)) {
                        BlockState blockState = this.this$0.level().getBlockState(pos);
                        VoxelShape shape = blockState.getCollisionShape(this.this$0.level(), pos);
                        if (!shape.isEmpty()) {
                            topOffset = shape.max(Direction.Axis.Y);
                        }
                    }
                    success = true;
                } else {
                    pos = pos.below();
                    if (pos.getY() < Mth.floor(minY) - 1) {
                        break;
                    }
                }
            }
            if (success) {
                this.this$0.level().addFreshEntity(new EvokerFangs(this.this$0.level(), x, pos.getY() + topOffset, z, angle, delayTicks, this.this$0));
                this.this$0.level().gameEvent(GameEvent.ENTITY_PLACE, new Vec3(x, pos.getY() + topOffset, z), GameEvent.Context.of(this.this$0));
            }
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_ATTACK;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SpellcasterIllager.IllagerSpell getSpell() {
            return SpellcasterIllager.IllagerSpell.FANGS;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/Evoker$EvokerSummonSpellGoal.class */
    private class EvokerSummonSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
        private final TargetingConditions vexCountTargeting;
        final /* synthetic */ Evoker this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private EvokerSummonSpellGoal(final Evoker this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.vexCountTargeting = TargetingConditions.forNonCombat().range(16.0d).ignoreLineOfSight().ignoreInvisibilityTesting();
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (!super.canUse()) {
                return false;
            }
            int vexes = getServerLevel(this.this$0.level()).getNearbyEntities(Vex.class, this.vexCountTargeting, this.this$0, this.this$0.getBoundingBox().inflate(16.0d)).size();
            return this.this$0.random.nextInt(8) + 1 > vexes;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingTime() {
            return 100;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingInterval() {
            return 340;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected void performSpellCasting() {
            ServerLevel serverLevel = (ServerLevel) this.this$0.level();
            PlayerTeam evokerTeam = this.this$0.getTeam();
            for (int i = 0; i < 3; i++) {
                BlockPos pos = this.this$0.blockPosition().offset((-2) + this.this$0.random.nextInt(5), 1, (-2) + this.this$0.random.nextInt(5));
                Vex vex = EntityTypes.VEX.create(this.this$0.level(), EntitySpawnReason.MOB_SUMMONED);
                if (vex != null) {
                    vex.snapTo(pos, 0.0f, 0.0f);
                    vex.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), EntitySpawnReason.MOB_SUMMONED, null);
                    vex.setOwner(this.this$0);
                    vex.setBoundOrigin(pos);
                    vex.setLimitedLife(20 * (30 + this.this$0.random.nextInt(90)));
                    if (evokerTeam != null) {
                        serverLevel.getScoreboard().addPlayerToTeam(vex.getScoreboardName(), evokerTeam);
                    }
                    serverLevel.addFreshEntityWithPassengers(vex);
                    serverLevel.gameEvent(GameEvent.ENTITY_PLACE, pos, GameEvent.Context.of(this.this$0));
                }
            }
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_SUMMON;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SpellcasterIllager.IllagerSpell getSpell() {
            return SpellcasterIllager.IllagerSpell.SUMMON_VEX;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/illager/Evoker$EvokerWololoSpellGoal.class */
    public class EvokerWololoSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
        private final TargetingConditions wololoTargeting;
        final /* synthetic */ Evoker this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public EvokerWololoSpellGoal(final Evoker this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.wololoTargeting = TargetingConditions.forNonCombat().range(16.0d).selector(target, level -> {
                return ((Sheep) target).getColor() == DyeColor.BLUE;
            });
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal, net.minecraft.world.entity.ai.goal.Goal
        public /* bridge */ /* synthetic */ void tick() {
            super.tick();
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal, net.minecraft.world.entity.ai.goal.Goal
        public /* bridge */ /* synthetic */ void start() {
            super.start();
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.this$0.getTarget() != null || this.this$0.isCastingSpell() || this.this$0.tickCount < this.nextAttackTickCount) {
                return false;
            }
            ServerLevel level = getServerLevel(this.this$0.level());
            if (!((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                return false;
            }
            List<Sheep> entities = level.getNearbyEntities(Sheep.class, this.wololoTargeting, this.this$0, this.this$0.getBoundingBox().inflate(16.0d, 4.0d, 16.0d));
            if (!entities.isEmpty()) {
                this.this$0.setWololoTarget(entities.get(this.this$0.random.nextInt(entities.size())));
                return true;
            }
            return false;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return this.this$0.getWololoTarget() != null && this.attackWarmupDelay > 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            super.stop();
            this.this$0.setWololoTarget(null);
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected void performSpellCasting() {
            Sheep wololoTarget = this.this$0.getWololoTarget();
            if (wololoTarget != null && wololoTarget.isAlive()) {
                wololoTarget.setColor(DyeColor.RED);
            }
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastWarmupTime() {
            return 40;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingTime() {
            return 60;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected int getCastingInterval() {
            return 140;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_WOLOLO;
        }

        @Override // net.minecraft.world.entity.monster.illager.SpellcasterIllager.SpellcasterUseSpellGoal
        protected SpellcasterIllager.IllagerSpell getSpell() {
            return SpellcasterIllager.IllagerSpell.WOLOLO;
        }
    }
}
