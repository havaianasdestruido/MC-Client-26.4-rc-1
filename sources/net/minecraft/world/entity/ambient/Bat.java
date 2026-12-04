package net.minecraft.world.entity.ambient;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ambient/Bat.class */
public class Bat extends AmbientCreature {
    public static final float FLAP_LENGTH_SECONDS = 0.5f;
    public static final float TICKS_PER_FLAP = 10.0f;
    private static final int FLAG_RESTING = 1;
    private static final byte DEFAULT_FLAGS = 0;
    public final AnimationState flyAnimationState;
    public final AnimationState restAnimationState;
    private BlockPos targetPosition;
    private static final EntityDataAccessor<Byte> DATA_ID_FLAGS = SynchedEntityData.defineId(Bat.class, EntityDataSerializers.BYTE);
    private static final TargetingConditions BAT_RESTING_TARGETING = TargetingConditions.forNonCombat().range(4.0d);

    public Bat(final EntityType<? extends Bat> type, final Level level) {
        super(type, level);
        this.flyAnimationState = new AnimationState();
        this.restAnimationState = new AnimationState();
        if (!level.isClientSide()) {
            setResting(true);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isFlapping() {
        return !isResting() && ((float) this.tickCount) % 10.0f == 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ID_FLAGS, (byte) 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return 0.1f;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.95f;
    }

    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isResting() && this.random.nextInt(4) != 0) {
            return null;
        }
        return SoundEvents.BAT_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.BAT_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isPushable() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void doPush(final Entity entity) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void pushEntities() {
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 6.0d);
    }

    public boolean isResting() {
        return (((Byte) this.entityData.get(DATA_ID_FLAGS)).byteValue() & 1) != 0;
    }

    public void setResting(final boolean value) {
        byte current = ((Byte) this.entityData.get(DATA_ID_FLAGS)).byteValue();
        if (value) {
            this.entityData.set(DATA_ID_FLAGS, Byte.valueOf((byte) (current | 1)));
        } else {
            this.entityData.set(DATA_ID_FLAGS, Byte.valueOf((byte) (current & (-2))));
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (isResting()) {
            setDeltaMovement(Vec3.ZERO);
            setPosRaw(getX(), (Mth.floor(getY()) + 1.0d) - getBbHeight(), getZ());
        } else {
            setDeltaMovement(getDeltaMovement().multiply(1.0d, 0.6d, 1.0d));
        }
        setupAnimationStates();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        super.customServerAiStep(level);
        BlockPos pos = blockPosition();
        BlockPos above = pos.above();
        if (isResting()) {
            boolean isSilent = isSilent();
            if (level.getBlockState(above).isRedstoneConductor(level, pos)) {
                if (this.random.nextInt(200) == 0) {
                    this.yHeadRot = this.random.nextInt(360);
                }
                if (level.getNearestPlayer(BAT_RESTING_TARGETING, this) != null) {
                    setResting(false);
                    if (!isSilent) {
                        level.levelEvent(null, LevelEvent.SOUND_BAT_LIFTOFF, pos, 0);
                        return;
                    }
                    return;
                }
                return;
            }
            setResting(false);
            if (!isSilent) {
                level.levelEvent(null, LevelEvent.SOUND_BAT_LIFTOFF, pos, 0);
                return;
            }
            return;
        }
        if (this.targetPosition != null && (!level.isEmptyBlock(this.targetPosition) || this.targetPosition.getY() <= level.getMinY())) {
            this.targetPosition = null;
        }
        if (this.targetPosition == null || this.random.nextInt(30) == 0 || this.targetPosition.closerToCenterThan(position(), 2.0d)) {
            this.targetPosition = BlockPos.containing((getX() + this.random.nextInt(7)) - this.random.nextInt(7), (getY() + this.random.nextInt(6)) - 2.0d, (getZ() + this.random.nextInt(7)) - this.random.nextInt(7));
        }
        double dx = (this.targetPosition.getX() + 0.5d) - getX();
        double dy = (this.targetPosition.getY() + 0.1d) - getY();
        double dz = (this.targetPosition.getZ() + 0.5d) - getZ();
        Vec3 movement = getDeltaMovement();
        Vec3 newMovement = movement.add(((Math.signum(dx) * 0.5d) - movement.x) * 0.10000000149011612d, ((Math.signum(dy) * 0.699999988079071d) - movement.y) * 0.10000000149011612d, ((Math.signum(dz) * 0.5d) - movement.z) * 0.10000000149011612d);
        setDeltaMovement(newMovement);
        float yRotD = ((float) (Mth.atan2(newMovement.z, newMovement.x) * 57.2957763671875d)) - 90.0f;
        float rotDiff = Mth.wrapDegrees(yRotD - getYRot());
        this.zza = 0.5f;
        setYRot(getYRot() + rotDiff);
        if (this.random.nextInt(100) == 0 && level.getBlockState(above).isRedstoneConductor(level, above)) {
            setResting(true);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableTo(level, source)) {
            return false;
        }
        if (isResting()) {
            setResting(false);
        }
        return super.hurtServer(level, source, damage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_ID_FLAGS, Byte.valueOf(input.getByteOr("BatFlags", (byte) 0)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte("BatFlags", ((Byte) this.entityData.get(DATA_ID_FLAGS)).byteValue());
    }

    public static boolean checkBatSpawnRules(final EntityType<Bat> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        if (pos.getY() >= level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, pos).getY() || random.nextBoolean() || level.getMaxLocalRawBrightness(pos) > random.nextInt(4) || !level.getBlockState(pos.below()).is((TagKey) BlockTags.BATS_SPAWNABLE_ON)) {
            return false;
        }
        return checkMobSpawnRules(type, level, spawnReason, pos, random);
    }

    private void setupAnimationStates() {
        if (isResting()) {
            this.flyAnimationState.stop();
            this.restAnimationState.startIfStopped(this.tickCount);
            return;
        }
        this.restAnimationState.stop();
        this.flyAnimationState.startIfStopped(this.tickCount);
    }
}
