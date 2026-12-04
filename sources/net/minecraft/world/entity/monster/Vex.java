package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Targeting;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/Vex.class */
public class Vex extends Monster implements TraceableEntity, OwnableEntity {
    public static final float FLAP_DEGREES_PER_TICK = 45.836624f;
    public static final int TICKS_PER_FLAP = Mth.ceil(3.9269907f);
    protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Vex.class, EntityDataSerializers.BYTE);
    private static final int FLAG_IS_CHARGING = 1;
    private EntityReference<LivingEntity> owner;
    private BlockPos boundOrigin;
    private boolean hasLimitedLife;
    private int limitedLifeTicks;

    public Vex(final EntityType<? extends Vex> type, final Level level) {
        super(type, level);
        this.moveControl = new VexMoveControl(this, this);
        this.xpReward = 3;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isFlapping() {
        return this.tickCount % TICKS_PER_FLAP == 0;
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean isAffectedByBlocks() {
        return !isRemoved();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        this.noPhysics = true;
        super.tick();
        this.noPhysics = false;
        setNoGravity(true);
        if (this.hasLimitedLife) {
            int i = this.limitedLifeTicks - 1;
            this.limitedLifeTicks = i;
            if (i <= 0) {
                this.limitedLifeTicks = 20;
                hurt(damageSources().starve(), 1.0f);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(4, new VexChargeAttackGoal(this));
        this.goalSelector.addGoal(8, new VexRandomMoveGoal(this));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0f, 1.0f));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(2, new VexCopyOwnerTargetGoal(this, this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14.0d).add(Attributes.ATTACK_DAMAGE, 4.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_FLAGS_ID, (byte) 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.boundOrigin = (BlockPos) input.read("bound_pos", BlockPos.CODEC).orElse(null);
        input.getInt("life_ticks").ifPresentOrElse((v1) -> {
            setLimitedLife(v1);
        }, () -> {
            this.hasLimitedLife = false;
        });
        this.owner = EntityReference.read(input, "owner");
    }

    @Override // net.minecraft.world.entity.Entity
    public void restoreFrom(final Entity oldEntity) {
        super.restoreFrom(oldEntity);
        if (oldEntity instanceof Vex) {
            Vex vex = (Vex) oldEntity;
            this.owner = vex.owner;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("bound_pos", BlockPos.CODEC, this.boundOrigin);
        if (this.hasLimitedLife) {
            output.putInt("life_ticks", this.limitedLifeTicks);
        }
        EntityReference.store(this.owner, output, "owner");
    }

    @Override // net.minecraft.world.entity.TraceableEntity
    public LivingEntity getOwner() {
        return super.getOwner();
    }

    @Override // net.minecraft.world.entity.OwnableEntity
    public EntityReference<LivingEntity> getOwnerReference() {
        return this.owner;
    }

    public BlockPos getBoundOrigin() {
        return this.boundOrigin;
    }

    public void setBoundOrigin(final BlockPos boundOrigin) {
        this.boundOrigin = boundOrigin;
    }

    private boolean getVexFlag(final int flag) {
        int flags = ((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue();
        return (flags & flag) != 0;
    }

    private void setVexFlag(final int flag, final boolean value) {
        int flags;
        int flags2 = ((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue();
        if (value) {
            flags = flags2 | flag;
        } else {
            flags = flags2 & (flag ^ (-1));
        }
        this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (flags & 255)));
    }

    public boolean isCharging() {
        return getVexFlag(1);
    }

    public void setIsCharging(final boolean value) {
        setVexFlag(1, value);
    }

    public void setOwner(final Mob owner) {
        this.owner = EntityReference.of(owner);
    }

    public void setLimitedLife(final int lifeTicks) {
        this.hasLimitedLife = true;
        this.limitedLifeTicks = lifeTicks;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.VEX_AMBIENT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.VEX_HURT;
    }

    @Override // net.minecraft.world.entity.Entity
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Vex$VexMoveControl.class */
    private class VexMoveControl<T extends Mob> extends MoveControl<T> {
        final /* synthetic */ Vex this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public VexMoveControl(final Vex this$0, final T vex) {
            super(vex);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (this.operation != MoveControl.Operation.MOVE_TO) {
                return;
            }
            Vec3 delta = new Vec3(this.wantedX - this.this$0.getX(), this.wantedY - this.this$0.getY(), this.wantedZ - this.this$0.getZ());
            double deltaLength = delta.length();
            if (deltaLength < this.this$0.getBoundingBox().getSize()) {
                this.operation = MoveControl.Operation.WAIT;
                this.this$0.setDeltaMovement(this.this$0.getDeltaMovement().scale(0.5d));
                return;
            }
            this.this$0.addDeltaMovement(delta.scale((this.speedModifier * 0.05d) / deltaLength));
            if (this.this$0.getTarget() == null) {
                Vec3 movement = this.this$0.getDeltaMovement();
                this.this$0.setYRot((-((float) Mth.atan2(movement.x, movement.z))) * 57.295776f);
                this.this$0.yBodyRot = this.this$0.getYRot();
                return;
            }
            double tx = this.this$0.getTarget().getX() - this.this$0.getX();
            double tz = this.this$0.getTarget().getZ() - this.this$0.getZ();
            this.this$0.setYRot((-((float) Mth.atan2(tx, tz))) * 57.295776f);
            this.this$0.yBodyRot = this.this$0.getYRot();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Vex$VexChargeAttackGoal.class */
    private class VexChargeAttackGoal extends Goal {
        final /* synthetic */ Vex this$0;

        public VexChargeAttackGoal(final Vex this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity target = this.this$0.getTarget();
            return target != null && target.isAlive() && !this.this$0.getMoveControl().hasWanted() && this.this$0.random.nextInt(reducedTickDelay(7)) == 0 && this.this$0.distanceToSqr(target) > 4.0d;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return this.this$0.getMoveControl().hasWanted() && this.this$0.isCharging() && this.this$0.getTarget() != null && this.this$0.getTarget().isAlive();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            LivingEntity attackTarget = this.this$0.getTarget();
            if (attackTarget != null) {
                Vec3 eyePosition = attackTarget.getEyePosition();
                this.this$0.moveControl.setWantedPosition(eyePosition.x, eyePosition.y, eyePosition.z, 1.0d);
            }
            this.this$0.setIsCharging(true);
            this.this$0.playSound(SoundEvents.VEX_CHARGE);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.this$0.setIsCharging(false);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            LivingEntity attackTarget = this.this$0.getTarget();
            if (attackTarget == null) {
                return;
            }
            if (this.this$0.getBoundingBox().intersects(attackTarget.getBoundingBox())) {
                this.this$0.doHurtTarget(getServerLevel(this.this$0.level()), attackTarget);
                this.this$0.setIsCharging(false);
                return;
            }
            double distance = this.this$0.distanceToSqr(attackTarget);
            if (distance < 9.0d) {
                Vec3 eyePosition = attackTarget.getEyePosition();
                this.this$0.moveControl.setWantedPosition(eyePosition.x, eyePosition.y, eyePosition.z, 1.0d);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Vex$VexRandomMoveGoal.class */
    private class VexRandomMoveGoal extends Goal {
        final /* synthetic */ Vex this$0;

        public VexRandomMoveGoal(final Vex this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return !this.this$0.getMoveControl().hasWanted() && this.this$0.random.nextInt(reducedTickDelay(7)) == 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            BlockPos boundOrigin = this.this$0.getBoundOrigin();
            if (boundOrigin == null) {
                boundOrigin = this.this$0.blockPosition();
            }
            for (int attempts = 0; attempts < 3; attempts++) {
                BlockPos testPos = boundOrigin.offset(this.this$0.random.nextInt(15) - 7, this.this$0.random.nextInt(11) - 5, this.this$0.random.nextInt(15) - 7);
                if (this.this$0.level().isEmptyBlock(testPos)) {
                    this.this$0.moveControl.setWantedPosition(testPos.getX() + 0.5d, testPos.getY() + 0.5d, testPos.getZ() + 0.5d, 0.25d);
                    if (this.this$0.getTarget() == null) {
                        this.this$0.getLookControl().setLookAt(testPos.getX() + 0.5d, testPos.getY() + 0.5d, testPos.getZ() + 0.5d, 180.0f, 20.0f);
                        return;
                    }
                    return;
                }
            }
        }
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        RandomSource random = level.getRandom();
        populateDefaultEquipmentSlots(random, difficulty);
        populateDefaultEquipmentEnchantments(level, random, difficulty);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        setDropChance(EquipmentSlot.MAINHAND, 0.0f);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Vex$VexCopyOwnerTargetGoal.class */
    private class VexCopyOwnerTargetGoal extends TargetGoal {
        private final TargetingConditions copyOwnerTargeting;
        final /* synthetic */ Vex this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public VexCopyOwnerTargetGoal(final Vex this$0, final PathfinderMob mob) {
            super(mob, false);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.copyOwnerTargeting = TargetingConditions.forNonCombat().ignoreLineOfSight().ignoreInvisibilityTesting();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity owner = this.this$0.getOwner();
            if (owner instanceof Targeting) {
                Targeting owner2 = (Targeting) owner;
                if (owner2.getTarget() != null && canAttack(owner2.getTarget(), this.copyOwnerTargeting)) {
                    return true;
                }
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            LivingEntity livingEntity;
            Vex vex = this.this$0;
            LivingEntity owner = this.this$0.getOwner();
            if (owner instanceof Targeting) {
                Targeting owner2 = (Targeting) owner;
                livingEntity = owner2.getTarget();
            } else {
                livingEntity = null;
            }
            vex.setTarget(livingEntity);
            super.start();
        }
    }
}
