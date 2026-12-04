package net.minecraft.world.entity.monster;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/Shulker.class */
public class Shulker extends AbstractGolem implements Enemy {
    private static final int TELEPORT_STEPS = 6;
    private static final byte NO_COLOR = 16;
    private static final byte DEFAULT_COLOR = 16;
    public static final int MAX_TELEPORT_DISTANCE = 8;
    private static final int OTHER_SHULKER_SCAN_RADIUS = 8;
    private static final int OTHER_SHULKER_LIMIT = 5;
    private static final float PEEK_PER_TICK = 0.05f;
    private static final byte DEFAULT_PEEK = 0;
    private static final float MAX_SCALE = 3.0f;
    private float currentPeekAmountO;
    private float currentPeekAmount;
    private BlockPos clientOldAttachPosition;
    private int clientSideTeleportInterpolation;
    private static final float MAX_LID_OPEN = 1.0f;
    private static final Identifier COVERED_ARMOR_MODIFIER_ID = Identifier.withDefaultNamespace("covered");
    private static final AttributeModifier COVERED_ARMOR_MODIFIER = new AttributeModifier(COVERED_ARMOR_MODIFIER_ID, 20.0d, AttributeModifier.Operation.ADD_VALUE);
    protected static final EntityDataAccessor<Direction> DATA_ATTACH_FACE_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.DIRECTION);
    protected static final EntityDataAccessor<Byte> DATA_PEEK_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.BYTE);
    protected static final EntityDataAccessor<Byte> DATA_COLOR_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.BYTE);
    private static final Direction DEFAULT_ATTACH_FACE = Direction.DOWN;
    private static final Vector3fc FORWARD = Direction.SOUTH.getUnitVec3f();

    public Shulker(final EntityType<? extends Shulker> type, final Level level) {
        super(type, level);
        this.xpReward = 5;
        this.lookControl = new ShulkerLookControl(this, this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0f, 0.02f, true));
        this.goalSelector.addGoal(4, new ShulkerAttackGoal(this));
        this.goalSelector.addGoal(7, new ShulkerPeekGoal(this));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, getClass()).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(2, new ShulkerNearestAttackGoal(this, this));
        this.targetSelector.addGoal(3, new ShulkerDefenseAttackGoal(this));
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Shulker$ShulkerLookControl.class */
    private class ShulkerLookControl extends StandardLookControl {
        final /* synthetic */ Shulker this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ShulkerLookControl(final Shulker this$0, final Mob mob) {
            super(mob);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl
        protected void clampHeadRotationToBody() {
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl
        protected Optional<Float> getYRotD() {
            Direction attachFace = this.this$0.getAttachFace().getOpposite();
            Vector3f forward = attachFace.getRotation().transform(new Vector3f(Shulker.FORWARD));
            Vec3i upNormal = attachFace.getUnitVec3i();
            Vector3f right = new Vector3f(upNormal.getX(), upNormal.getY(), upNormal.getZ());
            right.cross(forward);
            double xd = this.wantedX - this.mob.getX();
            double yd = this.wantedY - this.mob.getEyeY();
            double zd = this.wantedZ - this.mob.getZ();
            Vector3f out = new Vector3f((float) xd, (float) yd, (float) zd);
            float deltaRight = right.dot(out);
            float deltaForward = forward.dot(out);
            return (Math.abs(deltaRight) > 1.0E-5f || Math.abs(deltaForward) > 1.0E-5f) ? Optional.of(Float.valueOf((float) (Mth.atan2(-deltaRight, deltaForward) * 57.2957763671875d))) : Optional.empty();
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl
        protected Optional<Float> getXRotD() {
            return Optional.of(Float.valueOf(0.0f));
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    @Override // net.minecraft.world.entity.animal.golem.AbstractGolem, net.minecraft.world.entity.Mob
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHULKER_AMBIENT;
    }

    @Override // net.minecraft.world.entity.Mob
    public void playAmbientSound() {
        if (!isClosed()) {
            super.playAmbientSound();
        }
    }

    @Override // net.minecraft.world.entity.animal.golem.AbstractGolem, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHULKER_DEATH;
    }

    @Override // net.minecraft.world.entity.animal.golem.AbstractGolem, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        if (isClosed()) {
            return SoundEvents.SHULKER_HURT_CLOSED;
        }
        return SoundEvents.SHULKER_HURT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ATTACH_FACE_ID, DEFAULT_ATTACH_FACE);
        entityData.define(DATA_PEEK_ID, (byte) 0);
        entityData.define(DATA_COLOR_ID, (byte) 16);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30.0d);
    }

    @Override // net.minecraft.world.entity.Mob
    protected BodyRotationControl createBodyControl() {
        return new ShulkerBodyRotationControl(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setAttachFace((Direction) input.read("AttachFace", Direction.LEGACY_ID_CODEC).orElse(DEFAULT_ATTACH_FACE));
        this.entityData.set(DATA_PEEK_ID, Byte.valueOf(input.getByteOr("Peek", (byte) 0)));
        this.entityData.set(DATA_COLOR_ID, Byte.valueOf(input.getByteOr(DefaultVertexFormat.COLOR_SEMANTIC_NAME, (byte) 16)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("AttachFace", Direction.LEGACY_ID_CODEC, getAttachFace());
        output.putByte("Peek", ((Byte) this.entityData.get(DATA_PEEK_ID)).byteValue());
        output.putByte(DefaultVertexFormat.COLOR_SEMANTIC_NAME, ((Byte) this.entityData.get(DATA_COLOR_ID)).byteValue());
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (!level().isClientSide() && !isPassenger() && !canStayAt(blockPosition(), getAttachFace())) {
            findNewAttachment();
        }
        if (updatePeekAmount()) {
            onPeekAmountChange();
        }
        if (level().isClientSide()) {
            if (this.clientSideTeleportInterpolation > 0) {
                this.clientSideTeleportInterpolation--;
            } else {
                this.clientOldAttachPosition = null;
            }
        }
        if (!level().isClientSide() && getAttachFace() == Direction.DOWN) {
            BlockPos pos = blockPosition().below();
            BlockState state = level().getBlockState(pos);
            if (state.is((BlockState) Blocks.BRITTLE_ICE)) {
                state.getBlock().stepOn(level(), pos, state, this);
            }
        }
    }

    private void findNewAttachment() {
        Direction attachmentDirection = findAttachableSurface(blockPosition());
        if (attachmentDirection != null) {
            setAttachFace(attachmentDirection);
        } else {
            teleportSomewhere();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public AABB makeBoundingBox(final Vec3 position) {
        float physPeek = getPhysicalPeek(this.currentPeekAmount);
        Direction direction = getAttachFace().getOpposite();
        return getProgressAabb(getScale(), direction, physPeek, position);
    }

    private static float getPhysicalPeek(final float amount) {
        return 0.5f - (Mth.sin((0.5f + amount) * 3.1415927f) * 0.5f);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        EntityDimensions dimension = super.getDefaultDimensions(pose);
        if (getAttachFace() == Direction.DOWN && this.currentPeekAmount > 0.0f) {
            float heightScaleFactor = 1.0f + this.currentPeekAmount;
            return dimension.scale(1.0f, heightScaleFactor);
        }
        return dimension;
    }

    private boolean updatePeekAmount() {
        this.currentPeekAmountO = this.currentPeekAmount;
        float targetPeekAmount = getRawPeekAmount() * 0.01f;
        if (this.currentPeekAmount == targetPeekAmount) {
            return false;
        }
        this.currentPeekAmount = Mth.approach(this.currentPeekAmount, targetPeekAmount, 0.05f);
        return true;
    }

    private void onPeekAmountChange() {
        reapplyPosition();
        refreshDimensions();
        float physicalPeek = getPhysicalPeek(this.currentPeekAmount);
        float physicalPeekOld = getPhysicalPeek(this.currentPeekAmountO);
        Direction direction = getAttachFace().getOpposite();
        float push = (physicalPeek - physicalPeekOld) * getScale();
        if (push <= 0.0f) {
            return;
        }
        List<Entity> entities = level().getEntities(this, getProgressDeltaAabb(getScale(), direction, physicalPeekOld, physicalPeek, position()), EntitySelector.NO_SPECTATORS.and(e -> {
            return !e.isPassengerOfSameVehicle(this);
        }));
        for (Entity entity : entities) {
            if (!(entity instanceof Shulker) && !entity.noPhysics) {
                entity.move(MoverType.SHULKER, new Vec3(push * direction.getStepX(), push * direction.getStepY(), push * direction.getStepZ()));
            }
        }
    }

    public static AABB getProgressAabb(final float size, final Direction direction, final float progressTo, final Vec3 position) {
        return getProgressDeltaAabb(size, direction, -1.0f, progressTo, position);
    }

    public static AABB getProgressDeltaAabb(final float size, final Direction direction, final float progressFrom, final float progressTo, final Vec3 position) {
        AABB boundsAtBottomCenter = new AABB((-size) * 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (-size) * 0.5d, size * 0.5d, size, size * 0.5d);
        double maxMovement = Math.max(progressFrom, progressTo);
        double minMovement = Math.min(progressFrom, progressTo);
        AABB aabb = boundsAtBottomCenter.expandTowards(direction.getStepX() * maxMovement * size, direction.getStepY() * maxMovement * size, direction.getStepZ() * maxMovement * size).contract((-direction.getStepX()) * (1.0d + minMovement) * size, (-direction.getStepY()) * (1.0d + minMovement) * size, (-direction.getStepZ()) * (1.0d + minMovement) * size);
        return aabb.move(position.x, position.y, position.z);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public boolean startRiding(final Entity entity, final boolean force, final boolean sendEventAndTriggers) {
        if (level().isClientSide()) {
            this.clientOldAttachPosition = null;
            this.clientSideTeleportInterpolation = 0;
        }
        setAttachFace(Direction.DOWN);
        return super.startRiding(entity, force, sendEventAndTriggers);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void stopRiding() {
        super.stopRiding();
        if (level().isClientSide()) {
            this.clientOldAttachPosition = blockPosition();
        }
        this.yBodyRotO = 0.0f;
        this.yBodyRot = 0.0f;
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        setYRot(0.0f);
        this.yHeadRot = getYRot();
        setOldPosAndRot();
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.Entity
    public void move(final MoverType moverType, final Vec3 delta) {
        if (moverType == MoverType.SHULKER_BOX) {
            teleportSomewhere();
        } else {
            super.move(moverType, delta);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getDeltaMovement() {
        return Vec3.ZERO;
    }

    @Override // net.minecraft.world.entity.Entity
    public void setDeltaMovement(final Vec3 deltaMovement) {
    }

    @Override // net.minecraft.world.entity.Entity
    public void setPos(final double x, final double y, final double z) {
        BlockPos oldPos = blockPosition();
        if (isPassenger()) {
            super.setPos(x, y, z);
        } else {
            super.setPos(Mth.floor(x) + 0.5d, Mth.floor(y + 0.5d), Mth.floor(z) + 0.5d);
        }
        if (this.tickCount == 0) {
            return;
        }
        BlockPos pos = blockPosition();
        if (!pos.equals(oldPos)) {
            this.entityData.set(DATA_PEEK_ID, (byte) 0);
            this.needsSync = true;
            if (level().isClientSide() && !isPassenger() && !pos.equals(this.clientOldAttachPosition)) {
                this.clientOldAttachPosition = oldPos;
                this.clientSideTeleportInterpolation = 6;
                this.xOld = getX();
                this.yOld = getY();
                this.zOld = getZ();
            }
        }
    }

    protected Direction findAttachableSurface(final BlockPos target) {
        Direction[] values;
        for (Direction direction : Direction.values()) {
            if (canStayAt(target, direction)) {
                return direction;
            }
        }
        return null;
    }

    private boolean canStayAt(final BlockPos target, final Direction face) {
        if (isPositionBlocked(target)) {
            return false;
        }
        Direction oppositeFace = face.getOpposite();
        if (!level().loadedAndEntityCanStandOnFace(target.relative(face), this, oppositeFace)) {
            return false;
        }
        AABB fullyOpened = getProgressAabb(getScale(), oppositeFace, 1.0f, Vec3.atBottomCenterOf(target)).deflate(1.0E-6d);
        return level().noCollision(this, fullyOpened);
    }

    private boolean isPositionBlocked(final BlockPos target) {
        BlockState state = level().getBlockState(target);
        if (state.isAir()) {
            return false;
        }
        boolean movingPistonInOurCurrentPosition = state.is((BlockState) Blocks.MOVING_PISTON) && target.equals(blockPosition());
        return !movingPistonInOurCurrentPosition;
    }

    protected boolean teleportSomewhere() {
        Direction attachmentDirection;
        if (isNoAi() || !isAlive()) {
            return false;
        }
        BlockPos oldPos = blockPosition();
        Level level = level();
        for (int attempt = 0; attempt < 5; attempt++) {
            BlockPos target = oldPos.offset(Mth.randomBetweenInclusive(this.random, -8, 8), Mth.randomBetweenInclusive(this.random, -8, 8), Mth.randomBetweenInclusive(this.random, -8, 8));
            if (target.getY() > level.getMinY() && level.isEmptyBlock(target) && level.getWorldBorder().isWithinBounds(target) && level.noCollision(this, new AABB(target).deflate(1.0E-6d)) && (attachmentDirection = findAttachableSurface(target)) != null && !level().getBlockState(target.relative(attachmentDirection)).is((TagKey) BlockTags.SHULKER_DOES_NOT_TELEPORT_TO)) {
                unRide();
                setAttachFace(attachmentDirection);
                playSound(SoundEvents.SHULKER_TELEPORT);
                setPos(target.getX() + 0.5d, target.getY(), target.getZ() + 0.5d);
                level.gameEvent(GameEvent.TELEPORT, oldPos, GameEvent.Context.of(this));
                int packedDiff = BlockUtil.packDifferenceInPosition(oldPos, blockPosition(), 8, 8, 8);
                level.levelEvent(LevelEvent.PARTICLES_SHULKER_TELEPORT, oldPos, packedDiff);
                this.entityData.set(DATA_PEEK_ID, (byte) 0);
                setTarget(null);
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected InterpolationHandler createInterpolationHandler() {
        return InterpolationHandler.NO_OP;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        Entity directEntity;
        if ((!isClosed() || !(source.getDirectEntity() instanceof AbstractArrow)) && super.hurtServer(level, source, damage)) {
            if (getHealth() < getMaxHealth() * 0.5d && this.random.nextInt(4) == 0) {
                teleportSomewhere();
                return true;
            } else if (source.is(DamageTypeTags.IS_PROJECTILE) && (directEntity = source.getDirectEntity()) != null && directEntity.is((Entity) EntityTypes.SHULKER_BULLET)) {
                hitByShulkerBullet();
                return true;
            } else {
                return true;
            }
        }
        return false;
    }

    private boolean isClosed() {
        return getRawPeekAmount() == 0;
    }

    private void hitByShulkerBullet() {
        Shulker baby;
        Vec3 oldPosition = position();
        AABB oldAabb = getBoundingBox();
        if (isClosed() || !teleportSomewhere()) {
            return;
        }
        int shulkerCount = level().getEntities(EntityTypes.SHULKER, oldAabb.inflate(8.0d), (v0) -> {
            return v0.isAlive();
        }).size();
        float failureChance = (shulkerCount - 1) / 5.0f;
        if (level().getRandom().nextFloat() >= failureChance && (baby = EntityTypes.SHULKER.create(level(), EntitySpawnReason.BREEDING)) != null) {
            baby.setVariant(getVariant());
            baby.snapTo(oldPosition);
            level().addFreshEntity(baby);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canBeCollidedWith(final Entity other) {
        return isAlive();
    }

    public Direction getAttachFace() {
        return (Direction) this.entityData.get(DATA_ATTACH_FACE_ID);
    }

    private void setAttachFace(final Direction attachmentDirection) {
        this.entityData.set(DATA_ATTACH_FACE_ID, attachmentDirection);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_ATTACH_FACE_ID.equals(accessor)) {
            setBoundingBox(makeBoundingBox());
        }
        super.onSyncedDataUpdated(accessor);
    }

    private int getRawPeekAmount() {
        return ((Byte) this.entityData.get(DATA_PEEK_ID)).byteValue();
    }

    private void setRawPeekAmount(final int amount) {
        if (!level().isClientSide()) {
            getAttribute(Attributes.ARMOR).removeModifier(COVERED_ARMOR_MODIFIER_ID);
            if (amount == 0) {
                getAttribute(Attributes.ARMOR).addPermanentModifier(COVERED_ARMOR_MODIFIER);
                playSound(SoundEvents.SHULKER_CLOSE);
                gameEvent(GameEvent.CONTAINER_CLOSE);
            } else {
                playSound(SoundEvents.SHULKER_OPEN);
                gameEvent(GameEvent.CONTAINER_OPEN);
            }
        }
        this.entityData.set(DATA_PEEK_ID, Byte.valueOf((byte) amount));
    }

    public float getClientPeekAmount(final float a) {
        return Mth.lerp(a, this.currentPeekAmountO, this.currentPeekAmount);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.yBodyRot = 0.0f;
        this.yBodyRotO = 0.0f;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadXRot() {
        return 180;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadYRot() {
        return 180;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void push(final Entity entity) {
    }

    public Vec3 getRenderPosition(final float a) {
        if (this.clientOldAttachPosition == null || this.clientSideTeleportInterpolation <= 0) {
            return null;
        }
        double scale = (this.clientSideTeleportInterpolation - a) / 6.0d;
        double scale2 = scale * scale * getScale();
        BlockPos currentPos = blockPosition();
        double ox = (currentPos.getX() - this.clientOldAttachPosition.getX()) * scale2;
        double oy = (currentPos.getY() - this.clientOldAttachPosition.getY()) * scale2;
        double oz = (currentPos.getZ() - this.clientOldAttachPosition.getZ()) * scale2;
        return new Vec3(-ox, -oy, -oz);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected float sanitizeScale(final float scale) {
        return Math.min(scale, 3.0f);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Shulker$ShulkerBodyRotationControl.class */
    private static class ShulkerBodyRotationControl extends BodyRotationControl {
        public ShulkerBodyRotationControl(final Mob mob) {
            super(mob);
        }

        @Override // net.minecraft.world.entity.ai.control.BodyRotationControl
        public void clientTick() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Shulker$ShulkerPeekGoal.class */
    private class ShulkerPeekGoal extends Goal {
        private int peekTime;
        final /* synthetic */ Shulker this$0;

        private ShulkerPeekGoal(final Shulker this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.this$0.getTarget() == null && this.this$0.random.nextInt(reducedTickDelay(40)) == 0 && this.this$0.canStayAt(this.this$0.blockPosition(), this.this$0.getAttachFace());
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return this.this$0.getTarget() == null && this.peekTime > 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.peekTime = adjustedTickDelay(20 * (1 + this.this$0.random.nextInt(3)));
            this.this$0.setRawPeekAmount(30);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            if (this.this$0.getTarget() == null) {
                this.this$0.setRawPeekAmount(0);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.peekTime--;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Shulker$ShulkerAttackGoal.class */
    private class ShulkerAttackGoal extends Goal {
        private int attackTime;
        final /* synthetic */ Shulker this$0;

        public ShulkerAttackGoal(final Shulker this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity target = this.this$0.getTarget();
            if (target == null || !target.isAlive() || this.this$0.level().getDifficulty() == Difficulty.PEACEFUL) {
                return false;
            }
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.attackTime = 20;
            this.this$0.setRawPeekAmount(100);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.this$0.setRawPeekAmount(0);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.this$0.level().getDifficulty() == Difficulty.PEACEFUL) {
                return;
            }
            this.attackTime--;
            LivingEntity target = this.this$0.getTarget();
            if (target == null) {
                return;
            }
            this.this$0.getLookControl().setLookAt(target, 180.0f, 180.0f);
            double distance = this.this$0.distanceToSqr(target);
            if (distance < 400.0d) {
                if (this.attackTime <= 0) {
                    this.attackTime = 20 + ((this.this$0.random.nextInt(10) * 20) / 2);
                    this.this$0.level().addFreshEntity(new ShulkerBullet(this.this$0.level(), this.this$0, target, this.this$0.getAttachFace().getAxis()));
                    this.this$0.playSound(SoundEvents.SHULKER_SHOOT, 2.0f, ((this.this$0.random.nextFloat() - this.this$0.random.nextFloat()) * 0.2f) + 1.0f);
                }
            } else {
                this.this$0.setTarget(null);
            }
            super.tick();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Shulker$ShulkerNearestAttackGoal.class */
    private class ShulkerNearestAttackGoal extends NearestAttackableTargetGoal<Player> {
        final /* synthetic */ Shulker this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ShulkerNearestAttackGoal(final Shulker this$0, final Shulker mob) {
            super(mob, Player.class, true);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.this$0.level().getDifficulty() == Difficulty.PEACEFUL) {
                return false;
            }
            return super.canUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
        protected AABB getTargetSearchArea(final double followDistance) {
            Direction attachFace = ((Shulker) this.mob).getAttachFace();
            if (attachFace.getAxis() == Direction.Axis.X) {
                return this.mob.getBoundingBox().inflate(4.0d, followDistance, followDistance);
            }
            if (attachFace.getAxis() == Direction.Axis.Z) {
                return this.mob.getBoundingBox().inflate(followDistance, followDistance, 4.0d);
            }
            return this.mob.getBoundingBox().inflate(followDistance, 4.0d, followDistance);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Shulker$ShulkerDefenseAttackGoal.class */
    private static class ShulkerDefenseAttackGoal extends NearestAttackableTargetGoal<LivingEntity> {
        public ShulkerDefenseAttackGoal(final Shulker mob) {
            super(mob, LivingEntity.class, 10, true, false, input, level -> {
                return input instanceof Enemy;
            });
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.mob.getTeam() == null) {
                return false;
            }
            return super.canUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
        protected AABB getTargetSearchArea(final double followDistance) {
            Direction attachFace = ((Shulker) this.mob).getAttachFace();
            if (attachFace.getAxis() == Direction.Axis.X) {
                return this.mob.getBoundingBox().inflate(4.0d, followDistance, followDistance);
            }
            if (attachFace.getAxis() == Direction.Axis.Z) {
                return this.mob.getBoundingBox().inflate(followDistance, followDistance, 4.0d);
            }
            return this.mob.getBoundingBox().inflate(followDistance, 4.0d, followDistance);
        }
    }

    private void setVariant(final Optional<DyeColor> color) {
        this.entityData.set(DATA_COLOR_ID, (Byte) color.map(dyeColor -> {
            return Byte.valueOf((byte) dyeColor.getId());
        }).orElse((byte) 16));
    }

    public Optional<DyeColor> getVariant() {
        return Optional.ofNullable(getColor());
    }

    public DyeColor getColor() {
        byte color = ((Byte) this.entityData.get(DATA_COLOR_ID)).byteValue();
        if (color == 16 || color > 15) {
            return null;
        }
        return DyeColor.byId(color);
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.SHULKER_COLOR) {
            return (T) castComponentValue(type, getColor());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.SHULKER_COLOR);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.SHULKER_COLOR) {
            setVariant(Optional.of((DyeColor) castComponentValue(DataComponents.SHULKER_COLOR, value)));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }
}
