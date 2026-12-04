package net.minecraft.world.entity.animal.armadillo;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/armadillo/Armadillo.class */
public class Armadillo extends Animal {
    public static final float BABY_SCALE = 0.6f;
    public static final float MAX_HEAD_ROTATION_EXTENT = 32.5f;
    public static final int SCARE_CHECK_INTERVAL = 80;
    private static final double SCARE_DISTANCE_HORIZONTAL = 7.0d;
    private static final double SCARE_DISTANCE_VERTICAL = 2.0d;
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.ARMADILLO.getDimensions().scale(0.6f).withEyeHeight(0.21875f);
    private static final Brain.Provider<Armadillo> BRAIN_PROVIDER = Brain.provider(List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.FOOD_TEMPTATIONS, SensorType.NEAREST_ADULT, SensorType.ARMADILLO_SCARE_DETECTED), armadillo -> {
        return ArmadilloAi.getActivities();
    });
    private static final EntityDataAccessor<ArmadilloState> ARMADILLO_STATE = SynchedEntityData.defineId(Armadillo.class, EntityDataSerializers.ARMADILLO_STATE);
    private long inStateTicks;
    public final AnimationState rollOutAnimationState;
    public final AnimationState rollUpAnimationState;
    public final AnimationState peekAnimationState;
    private int scuteTime;
    private boolean peekReceivedClient;

    public Armadillo(final EntityType<? extends Animal> type, final Level level) {
        super(type, level);
        this.inStateTicks = 0L;
        this.rollOutAnimationState = new AnimationState();
        this.rollUpAnimationState = new AnimationState();
        this.peekAnimationState = new AnimationState();
        this.peekReceivedClient = false;
        getNavigation().setCanFloat(true);
        this.scuteTime = pickNextScuteDropTime();
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.ARMADILLO.create(level, EntitySpawnReason.BREEDING);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 12.0d).add(Attributes.MOVEMENT_SPEED, 0.14d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(ARMADILLO_STATE, ArmadilloState.IDLE);
    }

    public boolean isScared() {
        return this.entityData.get(ARMADILLO_STATE) != ArmadilloState.IDLE;
    }

    public boolean shouldHideInShell() {
        return getState().shouldHideInShell(this.inStateTicks);
    }

    public boolean shouldSwitchToScaredState() {
        return getState() == ArmadilloState.ROLLING && this.inStateTicks > ((long) ArmadilloState.ROLLING.animationDuration());
    }

    public ArmadilloState getState() {
        return (ArmadilloState) this.entityData.get(ARMADILLO_STATE);
    }

    public void switchToState(final ArmadilloState state) {
        this.entityData.set(ARMADILLO_STATE, state);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (ARMADILLO_STATE.equals(accessor)) {
            this.inStateTicks = 0L;
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Armadillo> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Armadillo> getBrain() {
        return super.getBrain();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("armadilloBrain");
        getBrain().tick(level, this);
        profiler.pop();
        profiler.push("armadilloActivityUpdate");
        ArmadilloAi.updateActivity(this);
        profiler.pop();
        if (isAlive()) {
            int i = this.scuteTime - 1;
            this.scuteTime = i;
            if (i <= 0 && shouldDropLoot(level)) {
                if (dropFromGiftLootTable(level, BuiltInLootTables.ARMADILLO_SHED, this::spawnAtLocation)) {
                    playSound(SoundEvents.ARMADILLO_SCUTE_DROP, 1.0f, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f);
                    gameEvent(GameEvent.ENTITY_PLACE);
                }
                this.scuteTime = pickNextScuteDropTime();
            }
        }
        super.customServerAiStep(level);
    }

    private int pickNextScuteDropTime() {
        return this.random.nextInt(20 * TimeUtil.SECONDS_PER_MINUTE * 5) + (20 * TimeUtil.SECONDS_PER_MINUTE * 5);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            setupAnimationStates();
        }
        if (isScared()) {
            clampHeadRotationToBody();
        }
        this.inStateTicks++;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getAgeScale() {
        return isBaby() ? 0.6f : 1.0f;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    private void setupAnimationStates() {
        switch (getState().ordinal()) {
            case 0:
                this.rollOutAnimationState.stop();
                this.rollUpAnimationState.stop();
                this.peekAnimationState.stop();
                return;
            case 1:
                this.rollOutAnimationState.stop();
                this.rollUpAnimationState.startIfStopped(this.tickCount);
                this.peekAnimationState.stop();
                return;
            case 2:
                this.rollOutAnimationState.stop();
                this.rollUpAnimationState.stop();
                if (this.peekReceivedClient) {
                    this.peekAnimationState.stop();
                    this.peekReceivedClient = false;
                }
                if (this.inStateTicks == 0) {
                    this.peekAnimationState.start(this.tickCount);
                    this.peekAnimationState.fastForward(ArmadilloState.SCARED.animationDuration(), 1.0f);
                    return;
                }
                this.peekAnimationState.startIfStopped(this.tickCount);
                return;
            case 3:
                this.rollOutAnimationState.startIfStopped(this.tickCount);
                this.rollUpAnimationState.stop();
                this.peekAnimationState.stop();
                return;
            default:
                return;
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 64 && level().isClientSide()) {
            this.peekReceivedClient = true;
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.ARMADILLO_PEEK, getSoundSource(), 1.0f, 1.0f, false);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.ARMADILLO_FOOD);
    }

    public static boolean checkArmadilloSpawnRules(final EntityType<Armadillo> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.ARMADILLO_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    public boolean isScaredBy(final LivingEntity livingEntity) {
        if (!getBoundingBox().inflate(7.0d, SCARE_DISTANCE_VERTICAL, 7.0d).intersects(livingEntity.getBoundingBox())) {
            return false;
        }
        if (livingEntity.is((TagKey) EntityTypeTags.UNDEAD) || getLastHurtByMob() == livingEntity) {
            return true;
        }
        if (livingEntity instanceof Player) {
            Player player = (Player) livingEntity;
            if (player.isSpectator()) {
                return false;
            }
            return player.isSprinting() || player.isPassenger();
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store(StructureTemplate.BLOCK_TAG_STATE, ArmadilloState.CODEC, getState());
        output.putInt("scute_time", this.scuteTime);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        switchToState((ArmadilloState) input.read(StructureTemplate.BLOCK_TAG_STATE, ArmadilloState.CODEC).orElse(ArmadilloState.IDLE));
        input.getInt("scute_time").ifPresent(time -> {
            this.scuteTime = time.intValue();
        });
    }

    public void rollUp() {
        if (isScared()) {
            return;
        }
        stopInPlace();
        resetLove();
        gameEvent(GameEvent.ENTITY_ACTION);
        makeSound(SoundEvents.ARMADILLO_ROLL);
        switchToState(ArmadilloState.ROLLING);
    }

    public void rollOut() {
        if (!isScared()) {
            return;
        }
        gameEvent(GameEvent.ENTITY_ACTION);
        makeSound(SoundEvents.ARMADILLO_UNROLL_FINISH);
        switchToState(ArmadilloState.IDLE);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, float damage) {
        if (isScared()) {
            damage = (damage - 1.0f) / 2.0f;
        }
        return super.hurtServer(level, source, damage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.LivingEntity
    public void actuallyHurt(final ServerLevel level, final DamageSource source, final float dmg) {
        super.actuallyHurt(level, source, dmg);
        if (isNoAi() || isDeadOrDying()) {
            return;
        }
        if (source.getEntity() instanceof LivingEntity) {
            getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true, 80L);
            if (canStayRolledUp()) {
                rollUp();
            }
        } else if (source.is(DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES)) {
            rollOut();
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.is((ItemStack) Items.BRUSH) && brushOffScute(player, itemStack)) {
            itemStack.hurtAndBreak(16, player, hand.asEquipmentSlot());
            return InteractionResult.SUCCESS;
        } else if (isScared()) {
            return InteractionResult.FAIL;
        } else {
            return super.mobInteract(player, hand);
        }
    }

    public boolean brushOffScute(final Entity interactingEntity, final ItemStack tool) {
        if (isBaby()) {
            return false;
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            dropFromEntityInteractLootTable(level2, BuiltInLootTables.ARMADILLO_BRUSH, interactingEntity, tool, this::spawnAtLocation);
            playSound(SoundEvents.ARMADILLO_BRUSH);
            gameEvent(GameEvent.ENTITY_INTERACT);
            return true;
        }
        return true;
    }

    public boolean canStayRolledUp() {
        return (isPanicking() || isInLiquid() || isLeashed() || isPassenger() || isVehicle()) ? false : true;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canFallInLove() {
        return super.canFallInLove() && !isScared();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isScared()) {
            return null;
        }
        return SoundEvents.ARMADILLO_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal
    public void playEatingSound() {
        makeSound(SoundEvents.ARMADILLO_EAT);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.ARMADILLO_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        if (isScared()) {
            return SoundEvents.ARMADILLO_HURT_REDUCED;
        }
        return SoundEvents.ARMADILLO_HURT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.ARMADILLO_STEP, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadYRot() {
        if (isScared()) {
            return 0;
        }
        return 32;
    }

    @Override // net.minecraft.world.entity.Mob
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this, this) { // from class: net.minecraft.world.entity.animal.armadillo.Armadillo.1
            final /* synthetic */ Armadillo this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.entity.ai.control.BodyRotationControl
            public void clientTick() {
                if (!this.this$0.isScared()) {
                    super.clientTick();
                }
            }
        };
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/armadillo/Armadillo$ArmadilloState.class */
    public enum ArmadilloState implements StringRepresentable {
        IDLE("idle", false, 0, 0) { // from class: net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.1
            @Override // net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState
            public boolean shouldHideInShell(final long ticksInState) {
                return false;
            }
        },
        ROLLING("rolling", true, 10, 1) { // from class: net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.2
            @Override // net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState
            public boolean shouldHideInShell(final long ticksInState) {
                return ticksInState > 5;
            }
        },
        SCARED("scared", true, 50, 2) { // from class: net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.3
            @Override // net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState
            public boolean shouldHideInShell(final long ticksInState) {
                return true;
            }
        },
        UNROLLING("unrolling", true, 30, 3) { // from class: net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState.4
            @Override // net.minecraft.world.entity.animal.armadillo.Armadillo.ArmadilloState
            public boolean shouldHideInShell(final long ticksInState) {
                return ticksInState < 26;
            }
        };
        
        private static final Codec<ArmadilloState> CODEC = StringRepresentable.fromEnum(ArmadilloState::values);
        public static final StreamCodec<ByteBuf, ArmadilloState> STREAM_CODEC = ByteBufCodecs.enumCodec(ArmadilloState.class, (v0) -> {
            return v0.id();
        });
        private final String name;
        private final boolean isThreatened;
        private final int animationDuration;
        private final int id;

        public abstract boolean shouldHideInShell(final long ticksInState);

        ArmadilloState(final String name, final boolean isThreatened, final int animationDuration, final int id) {
            this.name = name;
            this.isThreatened = isThreatened;
            this.animationDuration = animationDuration;
            this.id = id;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        private int id() {
            return this.id;
        }

        public boolean isThreatened() {
            return this.isThreatened;
        }

        public int animationDuration() {
            return this.animationDuration;
        }
    }
}
