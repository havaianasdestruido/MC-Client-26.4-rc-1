package net.minecraft.world.entity.monster;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom.class */
public class Phantom extends Mob implements Enemy {
    public static final float FLAP_DEGREES_PER_TICK = 7.448451f;
    public static final int TICKS_PER_FLAP = Mth.ceil(24.166098f);
    private static final EntityDataAccessor<Integer> ID_SIZE = SynchedEntityData.defineId(Phantom.class, EntityDataSerializers.INT);
    private Vec3 moveTargetPoint;
    private BlockPos anchorPoint;
    private AttackPhase attackPhase;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom$AttackPhase.class */
    public enum AttackPhase {
        CIRCLE,
        SWOOP
    }

    public Phantom(final EntityType<? extends Phantom> type, final Level level) {
        super(type, level);
        this.moveTargetPoint = Vec3.ZERO;
        this.attackPhase = AttackPhase.CIRCLE;
        this.xpReward = 5;
        this.moveControl = new PhantomMoveControl(this, this);
        this.lookControl = new PhantomLookControl(this);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isFlapping() {
        return (getUniqueFlapTickOffset() + this.tickCount) % TICKS_PER_FLAP == 0;
    }

    @Override // net.minecraft.world.entity.Mob
    protected BodyRotationControl createBodyControl() {
        return new PhantomBodyRotationControl(this, this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(1, new PhantomAttackStrategyGoal(this));
        this.goalSelector.addGoal(2, new PhantomSweepAttackGoal(this));
        this.goalSelector.addGoal(3, new PhantomCircleAroundAnchorGoal(this));
        this.targetSelector.addGoal(1, new PhantomAttackPlayerTargetGoal(this));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(ID_SIZE, 0);
    }

    public void setPhantomSize(final int size) {
        this.entityData.set(ID_SIZE, Integer.valueOf(Math.clamp(size, 0, 64)));
    }

    private void updatePhantomSizeInfo() {
        refreshDimensions();
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6 + getPhantomSize());
    }

    public int getPhantomSize() {
        return ((Integer) this.entityData.get(ID_SIZE)).intValue();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (ID_SIZE.equals(accessor)) {
            updatePhantomSizeInfo();
        }
        super.onSyncedDataUpdated(accessor);
    }

    public int getUniqueFlapTickOffset() {
        return getId() * 3;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            float anim = Mth.cos(((getUniqueFlapTickOffset() + this.tickCount) * 7.448451f * 0.017453292f) + 3.1415927f);
            float nextAnim = Mth.cos(((getUniqueFlapTickOffset() + this.tickCount + 1) * 7.448451f * 0.017453292f) + 3.1415927f);
            if (anim > 0.0f && nextAnim <= 0.0f) {
                level().playLocalSound(this, SoundEvents.PHANTOM_FLAP, getSoundSource(), 0.95f + (this.random.nextFloat() * 0.05f), 0.95f + (this.random.nextFloat() * 0.05f));
            }
            float width = getBbWidth() * 1.48f;
            float c = Mth.cos(getYRot() * 0.017453292f) * width;
            float s = Mth.sin(getYRot() * 0.017453292f) * width;
            float h = (0.3f + (anim * 0.45f)) * getBbHeight() * 2.5f;
            level().addParticle(ParticleTypes.MYCELIUM, getX() + c, getY() + h, getZ() + s, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            level().addParticle(ParticleTypes.MYCELIUM, getX() - c, getY() + h, getZ() - s, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean onClimbable() {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void travel(final Vec3 input) {
        travelFlying(input, 0.2f);
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        this.anchorPoint = blockPosition().above(5);
        setPhantomSize(0);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.anchorPoint = (BlockPos) input.read("anchor_pos", BlockPos.CODEC).orElse(null);
        setPhantomSize(input.getIntOr(StructureTemplate.SIZE_TAG, 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("anchor_pos", BlockPos.CODEC, this.anchorPoint);
        output.putInt(StructureTemplate.SIZE_TAG, getPhantomSize());
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        int size = getPhantomSize();
        EntityDimensions originalDimensions = super.getDefaultDimensions(pose);
        return originalDimensions.scale(1.0f + (0.15f * size));
    }

    private boolean canAttack(final ServerLevel level, final LivingEntity target, final TargetingConditions targetConditions) {
        return targetConditions.test(level, this, target);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom$PhantomMoveControl.class */
    private class PhantomMoveControl<T extends Mob> extends MoveControl<T> {
        private float speed;
        final /* synthetic */ Phantom this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public PhantomMoveControl(final Phantom this$0, final T mob) {
            super(mob);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.speed = 0.1f;
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (this.this$0.horizontalCollision) {
                this.this$0.setYRot(this.this$0.getYRot() + 180.0f);
                this.speed = 0.1f;
            }
            double tdx = this.this$0.moveTargetPoint.x - this.this$0.getX();
            double tdy = this.this$0.moveTargetPoint.y - this.this$0.getY();
            double tdz = this.this$0.moveTargetPoint.z - this.this$0.getZ();
            double sd = Math.sqrt((tdx * tdx) + (tdz * tdz));
            if (Math.abs(sd) > 9.999999747378752E-6d) {
                double yRelativeScale = 1.0d - (Math.abs(tdy * 0.699999988079071d) / sd);
                double tdx2 = tdx * yRelativeScale;
                double tdz2 = tdz * yRelativeScale;
                double sd2 = Math.sqrt((tdx2 * tdx2) + (tdz2 * tdz2));
                double sd22 = Math.sqrt((tdx2 * tdx2) + (tdz2 * tdz2) + (tdy * tdy));
                float prev = this.this$0.getYRot();
                float angle = (float) Mth.atan2(tdz2, tdx2);
                float a = Mth.wrapDegrees(this.this$0.getYRot() + 90.0f);
                float b = Mth.wrapDegrees(angle * 57.295776f);
                this.this$0.setYRot(Mth.approachDegrees(a, b, 4.0f) - 90.0f);
                this.this$0.yBodyRot = this.this$0.getYRot();
                if (Mth.degreesDifferenceAbs(prev, this.this$0.getYRot()) < 3.0f) {
                    this.speed = Mth.approach(this.speed, 1.8f, 0.005f * (1.8f / this.speed));
                } else {
                    this.speed = Mth.approach(this.speed, 0.2f, 0.025f);
                }
                float xRotD = (float) (-(Mth.atan2(-tdy, sd2) * 57.2957763671875d));
                this.this$0.setXRot(xRotD);
                float moveAngle = this.this$0.getYRot() + 90.0f;
                double txd = this.speed * Mth.cos(moveAngle * 0.017453292f) * Math.abs(tdx2 / sd22);
                double tzd = this.speed * Mth.sin(moveAngle * 0.017453292f) * Math.abs(tdz2 / sd22);
                double tyd = this.speed * Mth.sin(xRotD * 0.017453292f) * Math.abs(tdy / sd22);
                Vec3 movement = this.this$0.getDeltaMovement();
                this.this$0.addDeltaMovement(new Vec3(txd, tyd, tzd).subtract(movement).scale(0.2d));
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom$PhantomBodyRotationControl.class */
    private class PhantomBodyRotationControl extends BodyRotationControl {
        final /* synthetic */ Phantom this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public PhantomBodyRotationControl(final Phantom this$0, final Mob mob) {
            super(mob);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.BodyRotationControl
        public void clientTick() {
            this.this$0.yHeadRot = this.this$0.yBodyRot;
            this.this$0.yBodyRot = this.this$0.getYRot();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom$PhantomLookControl.class */
    private static class PhantomLookControl extends StandardLookControl {
        public PhantomLookControl(final Mob mob) {
            super(mob);
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl, net.minecraft.world.entity.ai.control.LookControl
        public void tick() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom$PhantomMoveTargetGoal.class */
    private abstract class PhantomMoveTargetGoal extends Goal {
        final /* synthetic */ Phantom this$0;

        public PhantomMoveTargetGoal(final Phantom this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        protected boolean touchingTarget() {
            return this.this$0.moveTargetPoint.distanceToSqr(this.this$0.getX(), this.this$0.getY(), this.this$0.getZ()) < 4.0d;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom$PhantomCircleAroundAnchorGoal.class */
    private class PhantomCircleAroundAnchorGoal extends PhantomMoveTargetGoal {
        private float angle;
        private float distance;
        private float height;
        private float clockwise;
        final /* synthetic */ Phantom this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private PhantomCircleAroundAnchorGoal(final Phantom this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.this$0.getTarget() == null || this.this$0.attackPhase == AttackPhase.CIRCLE;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.distance = 5.0f + (this.this$0.random.nextFloat() * 10.0f);
            this.height = (-4.0f) + (this.this$0.random.nextFloat() * 9.0f);
            this.clockwise = this.this$0.random.nextBoolean() ? 1.0f : -1.0f;
            selectNext();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.this$0.random.nextInt(adjustedTickDelay(350)) == 0) {
                this.height = (-4.0f) + (this.this$0.random.nextFloat() * 9.0f);
            }
            if (this.this$0.random.nextInt(adjustedTickDelay(250)) == 0) {
                this.distance += 1.0f;
                if (this.distance > 15.0f) {
                    this.distance = 5.0f;
                    this.clockwise = -this.clockwise;
                }
            }
            if (this.this$0.random.nextInt(adjustedTickDelay(450)) == 0) {
                this.angle = this.this$0.random.nextFloat() * 2.0f * 3.1415927f;
                selectNext();
            }
            if (touchingTarget()) {
                selectNext();
            }
            if (this.this$0.moveTargetPoint.y < this.this$0.getY() && !this.this$0.level().isEmptyBlock(this.this$0.blockPosition().below(1))) {
                this.height = Math.max(1.0f, this.height);
                selectNext();
            }
            if (this.this$0.moveTargetPoint.y > this.this$0.getY() && !this.this$0.level().isEmptyBlock(this.this$0.blockPosition().above(1))) {
                this.height = Math.min(-1.0f, this.height);
                selectNext();
            }
        }

        private void selectNext() {
            if (this.this$0.anchorPoint == null) {
                this.this$0.anchorPoint = this.this$0.blockPosition();
            }
            this.angle += this.clockwise * 15.0f * 0.017453292f;
            this.this$0.moveTargetPoint = Vec3.atLowerCornerOf(this.this$0.anchorPoint).add(this.distance * Mth.cos(this.angle), (-4.0f) + this.height, this.distance * Mth.sin(this.angle));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom$PhantomSweepAttackGoal.class */
    private class PhantomSweepAttackGoal extends PhantomMoveTargetGoal {
        private static final int CAT_SEARCH_TICK_DELAY = 20;
        private boolean isScaredOfCat;
        private int catSearchTick;
        final /* synthetic */ Phantom this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private PhantomSweepAttackGoal(final Phantom this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.this$0.getTarget() != null && this.this$0.attackPhase == AttackPhase.SWOOP;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            LivingEntity target = this.this$0.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            if (target instanceof Player) {
                Player player = (Player) target;
                if (target.isSpectator() || player.isCreative()) {
                    return false;
                }
            }
            if (!canUse()) {
                return false;
            }
            if (this.this$0.tickCount > this.catSearchTick) {
                this.catSearchTick = this.this$0.tickCount + 20;
                List<Cat> cats = this.this$0.level().getEntitiesOfClass(Cat.class, this.this$0.getBoundingBox().inflate(16.0d), EntitySelector.ENTITY_STILL_ALIVE);
                for (Cat cat : cats) {
                    cat.hiss();
                }
                this.isScaredOfCat = !cats.isEmpty();
            }
            return !this.isScaredOfCat;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.this$0.setTarget(null);
            this.this$0.attackPhase = AttackPhase.CIRCLE;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            LivingEntity target = this.this$0.getTarget();
            if (target == null) {
                return;
            }
            this.this$0.moveTargetPoint = new Vec3(target.getX(), target.getY(0.5d), target.getZ());
            if (this.this$0.getBoundingBox().inflate(0.20000000298023224d).intersects(target.getBoundingBox())) {
                this.this$0.attackPhase = AttackPhase.CIRCLE;
                if (this.this$0.hasLineOfSight(target)) {
                    this.this$0.doHurtTarget(getServerLevel(this.this$0.level()), target);
                    if (!this.this$0.isSilent()) {
                        this.this$0.level().levelEvent(LevelEvent.SOUND_PHANTOM_BITE, this.this$0.blockPosition(), 0);
                    }
                }
            } else if (this.this$0.horizontalCollision || this.this$0.wasHurtRecently()) {
                this.this$0.attackPhase = AttackPhase.CIRCLE;
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom$PhantomAttackStrategyGoal.class */
    private class PhantomAttackStrategyGoal extends Goal {
        private int nextSweepTick;
        final /* synthetic */ Phantom this$0;

        private PhantomAttackStrategyGoal(final Phantom this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity target = this.this$0.getTarget();
            if (target != null) {
                return this.this$0.canAttack(getServerLevel(this.this$0.level()), target, TargetingConditions.DEFAULT);
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.nextSweepTick = adjustedTickDelay(10);
            this.this$0.attackPhase = AttackPhase.CIRCLE;
            setAnchorAboveTarget();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            if (this.this$0.anchorPoint != null) {
                this.this$0.anchorPoint = this.this$0.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, this.this$0.anchorPoint).above(10 + this.this$0.random.nextInt(20));
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.this$0.attackPhase == AttackPhase.CIRCLE) {
                this.nextSweepTick--;
                if (this.nextSweepTick <= 0) {
                    this.this$0.attackPhase = AttackPhase.SWOOP;
                    setAnchorAboveTarget();
                    this.nextSweepTick = adjustedTickDelay((8 + this.this$0.random.nextInt(4)) * 20);
                    this.this$0.playSound(SoundEvents.PHANTOM_SWOOP, 10.0f, 0.95f + (this.this$0.random.nextFloat() * 0.1f));
                }
            }
        }

        private void setAnchorAboveTarget() {
            if (this.this$0.anchorPoint == null) {
                return;
            }
            this.this$0.anchorPoint = this.this$0.getTarget().blockPosition().above(20 + this.this$0.random.nextInt(20));
            if (this.this$0.anchorPoint.getY() < this.this$0.level().getSeaLevel()) {
                this.this$0.anchorPoint = new BlockPos(this.this$0.anchorPoint.getX(), this.this$0.level().getSeaLevel() + 1, this.this$0.anchorPoint.getZ());
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Phantom$PhantomAttackPlayerTargetGoal.class */
    private class PhantomAttackPlayerTargetGoal extends Goal {
        private final TargetingConditions attackTargeting;
        private int nextScanTick;
        final /* synthetic */ Phantom this$0;

        private PhantomAttackPlayerTargetGoal(final Phantom this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.attackTargeting = TargetingConditions.forCombat().range(64.0d);
            this.nextScanTick = reducedTickDelay(20);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.nextScanTick > 0) {
                this.nextScanTick--;
                return false;
            }
            this.nextScanTick = reducedTickDelay(60);
            ServerLevel level = getServerLevel(this.this$0.level());
            List<Player> players = level.getNearbyPlayers(this.attackTargeting, this.this$0, this.this$0.getBoundingBox().inflate(16.0d, 64.0d, 16.0d));
            if (!players.isEmpty()) {
                players.sort(Comparator.comparing((v0) -> {
                    return v0.getY();
                }).reversed());
                for (Player player : players) {
                    if (this.this$0.canAttack(level, player, TargetingConditions.DEFAULT)) {
                        this.this$0.setTarget(player);
                        return true;
                    }
                }
                return false;
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            LivingEntity target = this.this$0.getTarget();
            if (target != null) {
                return this.this$0.canAttack(getServerLevel(this.this$0.level()), target, TargetingConditions.DEFAULT);
            }
            return false;
        }
    }
}
