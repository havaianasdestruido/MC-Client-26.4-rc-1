package net.minecraft.world.entity.animal.sniffer;

import com.mojang.blaze3d.systems.RenderSystem;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/sniffer/Sniffer.class */
public class Sniffer extends Animal {
    private static final int DIGGING_PARTICLES_DELAY_TICKS = 1700;
    private static final int DIGGING_PARTICLES_DURATION_TICKS = 6000;
    private static final int DIGGING_PARTICLES_AMOUNT = 30;
    private static final int DIGGING_DROP_SEED_OFFSET_TICKS = 120;
    private static final int SNIFFER_BABY_START_AGE = -48000;
    private static final float DIGGING_BB_HEIGHT_OFFSET = 0.4f;
    public final AnimationState feelingHappyAnimationState;
    public final AnimationState scentingAnimationState;
    public final AnimationState sniffingAnimationState;
    public final AnimationState diggingAnimationState;
    public final AnimationState risingAnimationState;
    private static final Brain.Provider<Sniffer> BRAIN_PROVIDER = Brain.provider(List.of(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS), List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY, SensorType.NEAREST_PLAYERS, SensorType.FOOD_TEMPTATIONS), sniffer -> {
        return SnifferAi.getActivities();
    });
    private static final EntityDimensions DIGGING_DIMENSIONS = EntityDimensions.scalable(EntityTypes.SNIFFER.getWidth(), EntityTypes.SNIFFER.getHeight() - 0.4f).withEyeHeight(0.81f);
    private static final EntityDataAccessor<State> DATA_STATE = SynchedEntityData.defineId(Sniffer.class, EntityDataSerializers.SNIFFER_STATE);
    private static final EntityDataAccessor<Integer> DATA_DROP_SEED_AT_TICK = SynchedEntityData.defineId(Sniffer.class, EntityDataSerializers.INT);

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/sniffer/Sniffer$State.class */
    public enum State {
        IDLING(0),
        FEELING_HAPPY(1),
        SCENTING(2),
        SNIFFING(3),
        SEARCHING(4),
        DIGGING(5),
        RISING(6);
        
        public static final StreamCodec<ByteBuf, State> STREAM_CODEC = ByteBufCodecs.enumCodec(State.class, (v0) -> {
            return v0.id();
        });
        private final int id;

        State(final int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.10000000149011612d).add(Attributes.MAX_HEALTH, 14.0d);
    }

    public Sniffer(final EntityType<? extends Animal> type, final Level level) {
        super(type, level);
        this.feelingHappyAnimationState = new AnimationState();
        this.scentingAnimationState = new AnimationState();
        this.sniffingAnimationState = new AnimationState();
        this.diggingAnimationState = new AnimationState();
        this.risingAnimationState = new AnimationState();
        getNavigation().setCanFloat(true);
        setPathfindingMalus(PathType.WATER, -1.0f);
        setPathfindingMalus(PathType.ON_TOP_OF_POWDER_SNOW, -1.0f);
        setPathfindingMalus(PathType.DAMAGE_CAUTIOUS, -1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_STATE, State.IDLING);
        entityData.define(DATA_DROP_SEED_AT_TICK, 0);
    }

    @Override // net.minecraft.world.entity.Mob
    public void onPathfindingStart() {
        super.onPathfindingStart();
        if (isOnFire() || isInWater()) {
            setPathfindingMalus(PathType.WATER, 0.0f);
        }
    }

    @Override // net.minecraft.world.entity.Mob
    public void onPathfindingDone() {
        setPathfindingMalus(PathType.WATER, -1.0f);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public int getBabyStartAge() {
        return SNIFFER_BABY_START_AGE;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        if (getState() == State.DIGGING) {
            return DIGGING_DIMENSIONS.scale(getAgeScale());
        }
        return super.getDefaultDimensions(pose);
    }

    public boolean isSearching() {
        return getState() == State.SEARCHING;
    }

    public boolean isTempted() {
        return this.brain.getMemory(MemoryModuleType.TEMPTING_PLAYER).isPresent();
    }

    public boolean canSniff() {
        return (isTempted() || isPanicking() || isInWater() || isInLove() || !onGround() || isPassenger() || isLeashed()) ? false : true;
    }

    public boolean canPlayDiggingSound() {
        return getState() == State.DIGGING || getState() == State.SEARCHING;
    }

    private BlockPos getHeadBlock() {
        Vec3 position = getHeadPosition();
        return BlockPos.containing(position.x(), getY() + 0.20000000298023224d, position.z());
    }

    private Vec3 getHeadPosition() {
        return position().add(getForward().scale(2.25d));
    }

    @Override // net.minecraft.world.entity.Leashable
    public boolean supportQuadLeash() {
        return true;
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, -0.01d, 0.63d, 0.38d, 1.15d);
    }

    private State getState() {
        return (State) this.entityData.get(DATA_STATE);
    }

    private Sniffer setState(final State state) {
        this.entityData.set(DATA_STATE, state);
        return this;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_STATE.equals(accessor)) {
            State state = getState();
            resetAnimations();
            switch (state.ordinal()) {
                case 1:
                    this.feelingHappyAnimationState.startIfStopped(this.tickCount);
                    break;
                case 2:
                    this.scentingAnimationState.startIfStopped(this.tickCount);
                    break;
                case 3:
                    this.sniffingAnimationState.startIfStopped(this.tickCount);
                    break;
                case 5:
                    this.diggingAnimationState.startIfStopped(this.tickCount);
                    break;
                case 6:
                    this.risingAnimationState.startIfStopped(this.tickCount);
                    break;
            }
            refreshDimensions();
        }
        super.onSyncedDataUpdated(accessor);
    }

    private void resetAnimations() {
        this.diggingAnimationState.stop();
        this.sniffingAnimationState.stop();
        this.risingAnimationState.stop();
        this.feelingHappyAnimationState.stop();
        this.scentingAnimationState.stop();
    }

    public Sniffer transitionTo(final State state) {
        switch (state.ordinal()) {
            case 0:
                setState(State.IDLING);
                break;
            case 1:
                playSound(SoundEvents.SNIFFER_HAPPY);
                setState(State.FEELING_HAPPY);
                break;
            case 2:
                setState(State.SCENTING).onScentingStart();
                break;
            case 3:
                playSound(SoundEvents.SNIFFER_SNIFFING);
                setState(State.SNIFFING);
                break;
            case 4:
                setState(State.SEARCHING);
                break;
            case 5:
                setState(State.DIGGING).onDiggingStart();
                break;
            case 6:
                playSound(SoundEvents.SNIFFER_DIGGING_STOP);
                setState(State.RISING);
                break;
        }
        return this;
    }

    private Sniffer onScentingStart() {
        playSound(SoundEvents.SNIFFER_SCENTING, 1.0f, isBaby() ? 1.3f : 1.0f);
        return this;
    }

    private Sniffer onDiggingStart() {
        this.entityData.set(DATA_DROP_SEED_AT_TICK, Integer.valueOf(this.tickCount + 120));
        level().broadcastEntityEvent(this, (byte) 63);
        return this;
    }

    public Sniffer onDiggingComplete(final boolean success) {
        if (success) {
            storeExploredPosition(getOnPos());
        }
        return this;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Optional<BlockPos> calculateDigPosition() {
        return IntStream.range(0, 5).mapToObj(idx -> {
            return LandRandomPos.getPos(this, 10 + (2 * idx), 3);
        }).filter((v0) -> {
            return Objects.nonNull(v0);
        }).map((v0) -> {
            return BlockPos.containing(v0);
        }).filter(position -> {
            return level().getWorldBorder().isWithinBounds(position);
        }).map((v0) -> {
            return v0.below();
        }).filter(this::canDig).findFirst();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean canDig() {
        return (isPanicking() || isTempted() || isBaby() || isInWater() || !onGround() || isPassenger() || !canDig(getHeadBlock().below())) ? false : true;
    }

    private boolean canDig(final BlockPos position) {
        return level().getBlockState(position).is((TagKey) BlockTags.SNIFFER_DIGGABLE_BLOCK) && getExploredPositions().noneMatch(explored -> {
            return GlobalPos.of(level().dimension(), position).equals(explored);
        }) && ((Boolean) Optional.ofNullable(getNavigation().createPath(position, 1)).map((v0) -> {
            return v0.canReach();
        }).orElse(false)).booleanValue();
    }

    private void dropSeed() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (((Integer) this.entityData.get(DATA_DROP_SEED_AT_TICK)).intValue() != this.tickCount) {
                return;
            }
            BlockPos head = getHeadBlock();
            dropFromGiftLootTable(level2, BuiltInLootTables.SNIFFER_DIGGING, l, itemStack -> {
                ItemEntity entity = new ItemEntity(level(), head.getX(), head.getY(), head.getZ(), itemStack);
                entity.setDefaultPickUpDelay();
                l.addFreshEntity(entity);
            });
            playSound(SoundEvents.SNIFFER_DROP_SEED);
        }
    }

    private Sniffer emitDiggingParticles(final AnimationState state) {
        boolean emit = state.getTimeInMillis((float) this.tickCount) > 1700 && state.getTimeInMillis((float) this.tickCount) < 6000;
        if (emit) {
            BlockPos head = getHeadBlock();
            BlockState stateBelow = level().getBlockState(head.below());
            if (stateBelow.getRenderShape() != RenderShape.INVISIBLE) {
                for (int i = 0; i < 30; i++) {
                    Vec3 centered = Vec3.atCenterOf(head).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.6499999761581421d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                    level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, stateBelow), centered.x, centered.y, centered.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                if (this.tickCount % 10 == 0) {
                    BlockSoundSet blockSoundSet = stateBelow.getSounds(level());
                    blockSoundSet.hitSound().ifPresent(hitSound -> {
                        level().playLocalSound(this, hitSound, getSoundSource(), 0.5f, 0.5f);
                    });
                }
            }
        }
        if (this.tickCount % 10 == 0) {
            level().gameEvent(GameEvent.ENTITY_ACTION, getHeadBlock(), GameEvent.Context.of(this));
        }
        return this;
    }

    private Sniffer storeExploredPosition(final BlockPos position) {
        List<GlobalPos> updated = (List) getExploredPositions().limit(20L).collect(Collectors.toList());
        updated.add(0, GlobalPos.of(level().dimension(), position));
        getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.SNIFFER_EXPLORED_POSITIONS, (MemoryModuleType) updated);
        return this;
    }

    private Stream<GlobalPos> getExploredPositions() {
        return getBrain().getMemory(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS).stream().flatMap((v0) -> {
            return v0.stream();
        });
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void jumpFromGround() {
        super.jumpFromGround();
        double speedModifier = this.moveControl.getSpeedModifier();
        if (speedModifier > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            double current = getDeltaMovement().horizontalDistanceSqr();
            if (current < 0.01d) {
                moveRelative(0.1f, new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d));
            }
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public void spawnChildFromBreeding(final ServerLevel level, final Animal partner) {
        ItemStack itemStack = new ItemStack(Items.SNIFFER_EGG);
        ItemEntity entity = new ItemEntity(level, position().x(), position().y(), position().z(), itemStack);
        entity.setDefaultPickUpDelay();
        finalizeSpawnChildFromBreeding(level, partner, null);
        playSound(SoundEvents.SNIFFER_EGG_PLOP, 1.0f, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 0.5f);
        level.addFreshEntity(entity);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void die(final DamageSource source) {
        transitionTo(State.IDLING);
        super.die(source);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        switch (getState().ordinal()) {
            case 4:
                playSearchingSound();
                break;
            case 5:
                emitDiggingParticles(this.diggingAnimationState).dropSeed();
                break;
        }
        super.tick();
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        boolean isFood = isFood(heldItem);
        InteractionResult interactionResult = super.mobInteract(player, hand);
        if (interactionResult.consumesAction() && isFood) {
            playEatingSound();
        }
        return interactionResult;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal
    public void playEatingSound() {
        level().playSound((Entity) null, this, SoundEvents.SNIFFER_EAT, SoundSource.NEUTRAL, 1.0f, Mth.randomBetween(level().getRandom(), 0.8f, 1.2f));
    }

    private void playSearchingSound() {
        if (level().isClientSide() && this.tickCount % 20 == 0) {
            level().playLocalSound(this, SoundEvents.SNIFFER_SEARCHING, getSoundSource(), 1.0f, 1.0f);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.SNIFFER_STEP, 0.15f, 1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (Set.of(State.DIGGING, State.SEARCHING).contains(getState())) {
            return null;
        }
        return SoundEvents.SNIFFER_IDLE;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.SNIFFER_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.SNIFFER_DEATH;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadYRot() {
        return 50;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.SNIFFER.create(level, EntitySpawnReason.BREEDING);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        if (partner instanceof Sniffer) {
            Sniffer snifferPartner = (Sniffer) partner;
            Set<State> states = Set.of(State.IDLING, State.SCENTING, State.FEELING_HAPPY);
            return states.contains(getState()) && states.contains(snifferPartner.getState()) && super.canMate(partner);
        }
        return false;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.SNIFFER_FOOD);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Sniffer> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Sniffer> getBrain() {
        return super.getBrain();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("snifferBrain");
        getBrain().tick(level, this);
        profiler.popPush("snifferActivityUpdate");
        SnifferAi.updateActivity(this);
        profiler.pop();
        super.customServerAiStep(level);
    }
}
