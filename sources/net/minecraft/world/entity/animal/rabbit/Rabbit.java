package net.minecraft.world.entity.animal.rabbit;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarrotBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/rabbit/Rabbit.class */
public class Rabbit extends Animal {
    public static final double STROLL_SPEED_MOD = 0.6d;
    public static final double BREED_SPEED_MOD = 0.8d;
    public static final double FOLLOW_SPEED_MOD = 1.0d;
    public static final double FLEE_SPEED_MOD = 2.2d;
    public static final double ATTACK_SPEED_MOD = 1.4d;
    private static final double BABY_JUMP_HEIGHT = 0.5d;
    private static final double ADULT_JUMP_HEIGHT = 1.5d;
    private static final int JUMP_DELAY_TICKS = 10;
    private static final int PANIC_JUMP_DELAY_TICKS = 3;
    private static final int JUMP_DURATION_IN_TICKS = 15;
    private static final int DEFAULT_MORE_CARROT_TICKS = 0;
    public final AnimationState hopAnimationState;
    public final AnimationState idleHeadTiltAnimationState;
    private static final int IDLE_MINIMAL_DURATION_TICKS = 180;
    private int idleAnimationTimeout;
    private static final int DEFAULT_ATTACK_POWER = 3;
    private static final int EVIL_ATTACK_POWER_INCREMENT = 5;
    private static final int EVIL_ARMOR_VALUE = 8;
    private static final int MORE_CARROTS_DELAY = 40;
    private int jumpTicks;
    private int jumpDuration;
    private boolean wasOnGround;
    private int jumpDelayTicks;
    private int moreCarrotTicks;
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.24f, 0.4f).withEyeHeight(0.39f);
    private static final EntityDataAccessor<Integer> DATA_TYPE_ID = SynchedEntityData.defineId(Rabbit.class, EntityDataSerializers.INT);
    private static final Identifier KILLER_BUNNY = Identifier.withDefaultNamespace("killer_bunny");
    private static final Identifier EVIL_ATTACK_POWER_MODIFIER = Identifier.withDefaultNamespace("evil");

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/rabbit/Rabbit$Variant.class */
    public enum Variant implements StringRepresentable {
        BROWN(0, "brown"),
        WHITE(1, "white"),
        BLACK(2, "black"),
        WHITE_SPLOTCHED(3, "white_splotched"),
        GOLD(4, "gold"),
        SALT(5, "salt"),
        EVIL(99, "evil");
        
        private final int id;
        private final String name;
        public static final Variant DEFAULT = BROWN;
        public static final EnumStreamCodec<Variant> STREAM_CODEC = ByteBufCodecs.sparseEnumCodec(Variant.class, (v0) -> {
            return v0.id();
        }, DEFAULT);
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        @Deprecated
        public static final Codec<Variant> LEGACY_CODEC = Codec.INT.xmap((v0) -> {
            return byId(v0);
        }, (v0) -> {
            return v0.id();
        });

        Variant(final int id, final String name) {
            this.id = id;
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public int id() {
            return this.id;
        }

        public static Variant byId(final int id) {
            return STREAM_CODEC.byId(id);
        }
    }

    public Rabbit(final EntityType<? extends Rabbit> type, final Level level) {
        super(type, level);
        this.hopAnimationState = new AnimationState();
        this.idleHeadTiltAnimationState = new AnimationState();
        this.idleAnimationTimeout = this.random.nextInt(40) + IDLE_MINIMAL_DURATION_TICKS;
        this.moreCarrotTicks = 0;
        this.jumpControl = new RabbitJumpControl(this);
        this.moveControl = new RabbitMoveControl(this);
        setSpeedModifier(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ClimbOnTopOfPowderSnowGoal(this, level()));
        this.goalSelector.addGoal(1, new RabbitPanicGoal(this, 2.2d));
        this.goalSelector.addGoal(2, new BreedGoal(this, 0.8d));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0d, i -> {
            return i.is((TagKey) ItemTags.RABBIT_FOOD);
        }, false));
        this.goalSelector.addGoal(4, new RabbitAvoidEntityGoal(this, Player.class, 8.0f, 2.2d, 2.2d));
        this.goalSelector.addGoal(4, new RabbitAvoidEntityGoal(this, Wolf.class, 10.0f, 2.2d, 2.2d));
        this.goalSelector.addGoal(4, new RabbitAvoidEntityGoal(this, Monster.class, 4.0f, 2.2d, 2.2d));
        this.goalSelector.addGoal(5, new RaidGardenGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6d));
        this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 10.0f));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getJumpPower() {
        float baseJumpPower = 0.3f;
        if (this.moveControl.getSpeedModifier() <= 0.6d) {
            baseJumpPower = 0.2f;
        }
        Path path = this.navigation.getPath();
        if (path != null && !path.isDone()) {
            Vec3 currentPos = path.getNextEntityPos(this);
            if (currentPos.y > getY() + 0.5d) {
                baseJumpPower = 0.5f;
            }
        }
        if (this.horizontalCollision || (this.jumping && this.moveControl.getWantedY() > getY() + 0.5d)) {
            baseJumpPower = 0.5f;
        }
        return super.getJumpPower(baseJumpPower / 0.42f);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void jumpFromGround() {
        super.jumpFromGround();
        double speedModifier = this.moveControl.getSpeedModifier();
        if (speedModifier > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            double current = getDeltaMovement().horizontalDistanceSqr();
            if (current < 0.01d) {
                moveRelative(0.1f, new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, isBaby() ? 0.5d : ADULT_JUMP_HEIGHT, 1.0d));
            }
        }
        if (!level().isClientSide()) {
            level().broadcastEntityEvent(this, (byte) 1);
        }
    }

    public float getJumpCompletion(final float a) {
        if (this.jumpDuration == 0) {
            return 0.0f;
        }
        return (this.jumpTicks + a) / this.jumpDuration;
    }

    public void setSpeedModifier(final double speed) {
        getNavigation().setSpeedModifier(speed);
        this.moveControl.setWantedPosition(this.moveControl.getWantedX(), this.moveControl.getWantedY(), this.moveControl.getWantedZ(), speed);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void setJumping(final boolean jump) {
        super.setJumping(jump);
        if (jump) {
            playSound(getJumpSound(), getSoundVolume(), (((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f) * 0.8f);
        }
    }

    public void startJumping() {
        setJumping(true);
        this.jumpDuration = 15;
        this.jumpTicks = 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_TYPE_ID, Integer.valueOf(Variant.DEFAULT.id));
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        LivingEntity target;
        if (this.jumpDelayTicks > 0) {
            this.jumpDelayTicks--;
        }
        if (this.moreCarrotTicks > 0) {
            this.moreCarrotTicks -= this.random.nextInt(3);
            if (this.moreCarrotTicks < 0) {
                this.moreCarrotTicks = 0;
            }
        }
        if (onGround()) {
            if (!this.wasOnGround) {
                setJumping(false);
                checkLandingDelay();
            }
            if (getVariant() == Variant.EVIL && this.jumpDelayTicks == 0 && (target = getTarget()) != null && distanceToSqr(target) < 16.0d) {
                facePoint(target.getX(), target.getZ());
                this.moveControl.setWantedPosition(target.getX(), target.getY(), target.getZ(), this.moveControl.getSpeedModifier());
                startJumping();
                this.wasOnGround = true;
            }
            RabbitJumpControl jumpControl = (RabbitJumpControl) this.jumpControl;
            if (!jumpControl.wantJump()) {
                if (this.moveControl.hasWanted() && this.jumpDelayTicks == 0) {
                    Path path = this.navigation.getPath();
                    Vec3 pos = new Vec3(this.moveControl.getWantedX(), this.moveControl.getWantedY(), this.moveControl.getWantedZ());
                    if (path != null && !path.isDone()) {
                        pos = path.getNextEntityPos(this);
                    }
                    facePoint(pos.x, pos.z);
                    startJumping();
                }
            } else if (!jumpControl.canJump()) {
                enableJumpControl();
            }
        }
        this.wasOnGround = onGround();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canSpawnSprintParticle() {
        return false;
    }

    private void facePoint(final double faceX, final double faceZ) {
        setYRot(((float) (Mth.atan2(faceZ - getZ(), faceX - getX()) * 57.2957763671875d)) - 90.0f);
    }

    private void enableJumpControl() {
        ((RabbitJumpControl) this.jumpControl).setCanJump(true);
    }

    private void disableJumpControl() {
        ((RabbitJumpControl) this.jumpControl).setCanJump(false);
    }

    private void setLandingDelay() {
        this.jumpDelayTicks = this.moveControl.getSpeedModifier() < 2.2d ? 10 : 3;
    }

    private void checkLandingDelay() {
        setLandingDelay();
        disableJumpControl();
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (this.jumpTicks != this.jumpDuration) {
            this.jumpTicks++;
        } else if (this.jumpDuration != 0) {
            this.jumpTicks = 0;
            this.jumpDuration = 0;
            setJumping(false);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 3.0d).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896d).add(Attributes.ATTACK_DAMAGE, 3.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("RabbitType", Variant.LEGACY_CODEC, getVariant());
        output.putInt("MoreCarrotTicks", this.moreCarrotTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant((Variant) input.read("RabbitType", Variant.LEGACY_CODEC).orElse(Variant.DEFAULT));
        this.moreCarrotTicks = input.getIntOr("MoreCarrotTicks", 0);
    }

    protected SoundEvent getJumpSound() {
        return SoundEvents.RABBIT_JUMP;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.RABBIT_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.RABBIT_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void playAttackSound() {
        if (getVariant() == Variant.EVIL) {
            playSound(SoundEvents.RABBIT_ATTACK, 1.0f, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return getVariant() == Variant.EVIL ? SoundSource.HOSTILE : SoundSource.NEUTRAL;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Rabbit getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Rabbit offspring = EntityTypes.RABBIT.create(level, EntitySpawnReason.BREEDING);
        if (offspring != null) {
            Variant variant = getRandomRabbitVariant(level, blockPosition());
            if (this.random.nextInt(20) != 0) {
                if (partner instanceof Rabbit) {
                    Rabbit rabbitPartner = (Rabbit) partner;
                    if (this.random.nextBoolean()) {
                        variant = rabbitPartner.getVariant();
                    }
                }
                variant = getVariant();
            }
            offspring.setVariant(variant);
        }
        return offspring;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.RABBIT_FOOD);
    }

    public Variant getVariant() {
        return Variant.byId(((Integer) this.entityData.get(DATA_TYPE_ID)).intValue());
    }

    private void setVariant(final Variant variant) {
        if (variant == Variant.EVIL) {
            getAttribute(Attributes.ARMOR).setBaseValue(8.0d);
            this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.4d, true));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Wolf.class, true));
            getAttribute(Attributes.ATTACK_DAMAGE).addOrUpdateTransientModifier(new AttributeModifier(EVIL_ATTACK_POWER_MODIFIER, 5.0d, AttributeModifier.Operation.ADD_VALUE));
            if (!hasCustomName()) {
                setCustomName(Component.translatable(Util.makeDescriptionId(SpawnData.ENTITY_TAG, KILLER_BUNNY)));
            }
        } else {
            getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(EVIL_ATTACK_POWER_MODIFIER);
        }
        this.entityData.set(DATA_TYPE_ID, Integer.valueOf(variant.id));
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.RABBIT_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.RABBIT_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.RABBIT_VARIANT) {
            setVariant((Variant) castComponentValue(DataComponents.RABBIT_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        Variant variant = getRandomRabbitVariant(level, blockPosition());
        if (groupData instanceof RabbitGroupData) {
            variant = ((RabbitGroupData) groupData).variant;
        } else {
            groupData = new RabbitGroupData(variant);
        }
        setVariant(variant);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    private static Variant getRandomRabbitVariant(final LevelAccessor level, final BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        int randomVal = level.getRandom().nextInt(100);
        if (biome.is(BiomeTags.SPAWNS_WHITE_RABBITS)) {
            return randomVal < 80 ? Variant.WHITE : Variant.WHITE_SPLOTCHED;
        } else if (biome.is(BiomeTags.SPAWNS_GOLD_RABBITS)) {
            return Variant.GOLD;
        } else {
            return randomVal < 50 ? Variant.BROWN : randomVal < 90 ? Variant.SALT : Variant.BLACK;
        }
    }

    public static boolean checkRabbitSpawnRules(final EntityType<Rabbit> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.RABBITS_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/rabbit/Rabbit$RabbitGroupData.class */
    public static class RabbitGroupData extends AgeableMob.AgeableMobGroupData {
        public final Variant variant;

        public RabbitGroupData(final Variant variant) {
            super(1.0f);
            this.variant = variant;
        }
    }

    private boolean wantsMoreFood() {
        return this.moreCarrotTicks <= 0;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 1) {
            spawnSprintParticle();
            this.jumpDuration = 15;
            this.jumpTicks = 0;
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.6f * getEyeHeight(), getBbWidth() * 0.4f);
    }

    private void setupAnimationStates() {
        if (shouldPlayIdleAnimation()) {
            this.idleAnimationTimeout = this.random.nextInt(40) + IDLE_MINIMAL_DURATION_TICKS;
            this.idleHeadTiltAnimationState.start(this.tickCount);
        } else if (this.jumpTicks > 0) {
            this.hopAnimationState.startIfStopped(this.tickCount);
            this.idleHeadTiltAnimationState.stop();
        } else {
            this.idleAnimationTimeout--;
            this.hopAnimationState.stop();
        }
    }

    private boolean shouldPlayIdleAnimation() {
        return this.idleAnimationTimeout <= 0 && (getLeashData() == null || getLeashData().leashHolder == null) && !isNoAi();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public void setLeashData(final Leashable.LeashData leashData) {
        super.setLeashData(leashData);
        this.idleHeadTiltAnimationState.stop();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void baseTick() {
        super.baseTick();
        if (level().isClientSide()) {
            setupAnimationStates();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/rabbit/Rabbit$RabbitJumpControl.class */
    public static class RabbitJumpControl extends JumpControl {
        private final Rabbit rabbit;
        private boolean canJump;

        public RabbitJumpControl(final Rabbit rabbit) {
            super(rabbit);
            this.rabbit = rabbit;
        }

        public boolean wantJump() {
            return this.jump;
        }

        public boolean canJump() {
            return this.canJump;
        }

        public void setCanJump(final boolean canJump) {
            this.canJump = canJump;
        }

        @Override // net.minecraft.world.entity.ai.control.JumpControl
        public void tick() {
            if (this.jump) {
                this.rabbit.startJumping();
                this.jump = false;
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/rabbit/Rabbit$RabbitMoveControl.class */
    private static class RabbitMoveControl<T extends Rabbit> extends MoveControl<T> {
        private double nextJumpSpeed;

        public RabbitMoveControl(final T rabbit) {
            super(rabbit);
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (((Rabbit) this.mob).onGround() && !((Rabbit) this.mob).jumping && !((RabbitJumpControl) ((Rabbit) this.mob).jumpControl).wantJump()) {
                ((Rabbit) this.mob).setSpeedModifier(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            } else if (hasWanted() || this.operation == MoveControl.Operation.JUMPING) {
                ((Rabbit) this.mob).setSpeedModifier(this.nextJumpSpeed);
            }
            super.tick();
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void setWantedPosition(final double x, final double y, final double z, double speedModifier) {
            if (((Rabbit) this.mob).isInWater()) {
                speedModifier = 1.5d;
            }
            super.setWantedPosition(x, y, z, speedModifier);
            if (speedModifier > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                this.nextJumpSpeed = speedModifier;
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/rabbit/Rabbit$RabbitAvoidEntityGoal.class */
    private static class RabbitAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
        private final Rabbit rabbit;

        public RabbitAvoidEntityGoal(final Rabbit rabbit, final Class<T> avoidClass, final float maxDist, final double walkSpeedModifier, final double sprintSpeedModifier) {
            super(rabbit, avoidClass, maxDist, walkSpeedModifier, sprintSpeedModifier);
            this.rabbit = rabbit;
        }

        @Override // net.minecraft.world.entity.ai.goal.AvoidEntityGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.rabbit.getVariant() != Variant.EVIL && super.canUse();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/rabbit/Rabbit$RaidGardenGoal.class */
    private static class RaidGardenGoal extends MoveToBlockGoal {
        private final Rabbit rabbit;
        private boolean wantsToRaid;
        private boolean canRaid;

        public RaidGardenGoal(final Rabbit rabbit) {
            super(rabbit, 0.699999988079071d, 16);
            this.rabbit = rabbit;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.nextStartTick <= 0) {
                if (!((Boolean) getServerLevel(this.rabbit).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                    return false;
                }
                this.canRaid = false;
                this.wantsToRaid = this.rabbit.wantsMoreFood();
            }
            return super.canUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return this.canRaid && super.canContinueToUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            super.tick();
            this.rabbit.getLookControl().setLookAt(this.blockPos.getX() + 0.5d, this.blockPos.getY() + 1, this.blockPos.getZ() + 0.5d, 10.0f, this.rabbit.getMaxHeadXRot());
            if (isReachedTarget()) {
                Level level = this.rabbit.level();
                BlockPos cropsPos = this.blockPos.above();
                BlockState blockState = level.getBlockState(cropsPos);
                Block block = blockState.getBlock();
                if (this.canRaid && (block instanceof CarrotBlock)) {
                    int carrotAge = ((Integer) blockState.getValue(CarrotBlock.AGE)).intValue();
                    if (carrotAge == 0) {
                        level.setBlock(cropsPos, Blocks.AIR.defaultBlockState(), 2);
                        level.destroyBlock(cropsPos, true, this.rabbit);
                    } else {
                        level.setBlock(cropsPos, blockState.setValue(CarrotBlock.AGE, Integer.valueOf(carrotAge - 1)), 2);
                        level.gameEvent(GameEvent.BLOCK_CHANGE, cropsPos, GameEvent.Context.of(this.rabbit));
                        LevelEvent.playParticlesAndSoundDestroyBlock(this.rabbit, level, cropsPos, blockState);
                    }
                    this.rabbit.moreCarrotTicks = 40;
                }
                this.canRaid = false;
                this.nextStartTick = 10;
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            if (level.getBlockState(pos).is((TagKey) BlockTags.SUPPORTS_CROPS) && this.wantsToRaid && !this.canRaid) {
                BlockState state = level.getBlockState(pos.above());
                Block block = state.getBlock();
                if (block instanceof CarrotBlock) {
                    CarrotBlock carrotBlock = (CarrotBlock) block;
                    if (carrotBlock.isMaxAge(state)) {
                        this.canRaid = true;
                        return true;
                    }
                    return false;
                }
                return false;
            }
            return false;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/rabbit/Rabbit$RabbitPanicGoal.class */
    private static class RabbitPanicGoal extends PanicGoal {
        private final Rabbit rabbit;

        public RabbitPanicGoal(final Rabbit rabbit, final double speedModifier) {
            super(rabbit, speedModifier);
            this.rabbit = rabbit;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            super.tick();
            this.rabbit.setSpeedModifier(this.speedModifier);
        }
    }
}
