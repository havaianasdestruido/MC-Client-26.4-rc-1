package net.minecraft.world.entity.animal.golem;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/golem/CopperGolem.class */
public class CopperGolem extends AbstractGolem implements ContainerUser, Shearable {
    private static final long IGNORE_WEATHERING_TICK = -2;
    private static final long UNSET_WEATHERING_TICK = -1;
    private static final int WEATHERING_TICK_FROM = 504000;
    private static final int WEATHERING_TICK_TO = 552000;
    private static final int SPIN_ANIMATION_MIN_COOLDOWN = 200;
    private static final int SPIN_ANIMATION_MAX_COOLDOWN = 240;
    private static final float SPIN_SOUND_TIME_INTERVAL_OFFSET = 10.0f;
    private static final float TURN_TO_STATUE_CHANCE = 0.0058f;
    private static final int SPAWN_COOLDOWN_MIN = 60;
    private static final int SPAWN_COOLDOWN_MAX = 100;
    private BlockPos openedChestPos;
    private UUID lastLightningBoltUUID;
    private long nextWeatheringTick;
    private int idleAnimationStartTick;
    private final AnimationState idleAnimationState;
    private final AnimationState interactionGetItemAnimationState;
    private final AnimationState interactionGetNoItemAnimationState;
    private final AnimationState interactionDropItemAnimationState;
    private final AnimationState interactionDropNoItemAnimationState;
    private static final Brain.Provider<CopperGolem> BRAIN_PROVIDER = Brain.provider(List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY), copperGolem -> {
        return CopperGolemAi.getActivities();
    });
    private static final EntityDataAccessor<WeatheringCopper.WeatherState> DATA_WEATHER_STATE = SynchedEntityData.defineId(CopperGolem.class, EntityDataSerializers.WEATHERING_COPPER_STATE);
    private static final EntityDataAccessor<CopperGolemState> COPPER_GOLEM_STATE = SynchedEntityData.defineId(CopperGolem.class, EntityDataSerializers.COPPER_GOLEM_STATE);
    public static final EquipmentSlot EQUIPMENT_SLOT_ANTENNA = EquipmentSlot.SADDLE;

    public CopperGolem(final EntityType<? extends AbstractGolem> type, final Level level) {
        super(type, level);
        this.nextWeatheringTick = -1L;
        this.idleAnimationStartTick = 0;
        this.idleAnimationState = new AnimationState();
        this.interactionGetItemAnimationState = new AnimationState();
        this.interactionGetNoItemAnimationState = new AnimationState();
        this.interactionDropItemAnimationState = new AnimationState();
        this.interactionDropNoItemAnimationState = new AnimationState();
        getNavigation().setRequiredPathLength(48.0f);
        getNavigation().setCanOpenDoors(true);
        setPersistenceRequired();
        setState(CopperGolemState.IDLE);
        setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 16.0f);
        setPathfindingMalus(PathType.DAMAGING_IN_NEIGHBOR, 16.0f);
        setPathfindingMalus(PathType.FIRE, -1.0f);
        getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, (MemoryModuleType) Integer.valueOf(getRandom().nextInt(60, 100)));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.20000000298023224d).add(Attributes.STEP_HEIGHT, 1.0d).add(Attributes.MAX_HEALTH, 12.0d);
    }

    public CopperGolemState getState() {
        return (CopperGolemState) this.entityData.get(COPPER_GOLEM_STATE);
    }

    public void setState(final CopperGolemState state) {
        this.entityData.set(COPPER_GOLEM_STATE, state);
    }

    public WeatheringCopper.WeatherState getWeatherState() {
        return (WeatheringCopper.WeatherState) this.entityData.get(DATA_WEATHER_STATE);
    }

    public void setWeatherState(final WeatheringCopper.WeatherState state) {
        this.entityData.set(DATA_WEATHER_STATE, state);
    }

    public boolean isWaxed() {
        return this.nextWeatheringTick == IGNORE_WEATHERING_TICK;
    }

    public void setWaxed(final boolean waxed) {
        if (waxed != isWaxed()) {
            this.nextWeatheringTick = waxed ? IGNORE_WEATHERING_TICK : -1L;
        }
    }

    public void setOpenedChestPos(final BlockPos openedChestPos) {
        this.openedChestPos = openedChestPos;
    }

    public void clearOpenedChestPos() {
        this.openedChestPos = null;
    }

    public AnimationState getIdleAnimationState() {
        return this.idleAnimationState;
    }

    public AnimationState getInteractionGetItemAnimationState() {
        return this.interactionGetItemAnimationState;
    }

    public AnimationState getInteractionGetNoItemAnimationState() {
        return this.interactionGetNoItemAnimationState;
    }

    public AnimationState getInteractionDropItemAnimationState() {
        return this.interactionDropItemAnimationState;
    }

    public AnimationState getInteractionDropNoItemAnimationState() {
        return this.interactionDropNoItemAnimationState;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<CopperGolem> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<CopperGolem> getBrain() {
        return super.getBrain();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_WEATHER_STATE, WeatheringCopper.WeatherState.UNAFFECTED);
        entityData.define(COPPER_GOLEM_STATE, CopperGolemState.IDLE);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putLong("next_weather_age", this.nextWeatheringTick);
        output.store("weather_state", WeatheringCopper.WeatherState.CODEC, getWeatherState());
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.nextWeatheringTick = input.getLongOr("next_weather_age", -1L);
        setWeatherState((WeatheringCopper.WeatherState) input.read("weather_state", WeatheringCopper.WeatherState.CODEC).orElse(WeatheringCopper.WeatherState.UNAFFECTED));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("copperGolemBrain");
        getBrain().tick(level, this);
        profiler.pop();
        profiler.push("copperGolemActivityUpdate");
        CopperGolemAi.updateActivity(this);
        profiler.pop();
        super.customServerAiStep(level);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (!isNoAi()) {
                setupAnimationStates();
                return;
            }
            return;
        }
        updateWeathering((ServerLevel) level(), level().getRandom(), level().getGameTime());
    }

    @Override // net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        WeatheringCopper.WeatherState weatherState;
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.isEmpty()) {
            ItemStack equippedItem = getMainHandItem();
            if (!equippedItem.isEmpty()) {
                BehaviorUtils.throwItem(this, equippedItem, player.position());
                setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                return InteractionResult.SUCCESS;
            }
        }
        Level level = level();
        if (itemStack.is((ItemStack) Items.SHEARS) && readyForShearing()) {
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                shear(serverLevel, SoundSource.PLAYERS, itemStack);
                gameEvent(GameEvent.SHEAR, player);
                itemStack.hurtAndBreak(1, player, hand);
            }
            return InteractionResult.SUCCESS;
        } else if (level.isClientSide()) {
            return InteractionResult.PASS;
        } else {
            if (itemStack.is((ItemStack) Items.HONEYCOMB) && !isWaxed()) {
                BlockPos pos = blockPosition();
                level.levelEvent(this, LevelEvent.PARTICLES_WAX_ON, pos, 0);
                level.playSound((Entity) null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS);
                setWaxed(true);
                usePlayerItem(player, hand, itemStack);
                return InteractionResult.SUCCESS_SERVER;
            } else if (itemStack.is((TagKey) ItemTags.AXES) && isWaxed()) {
                level.playSound((Entity) null, this, SoundEvents.AXE_SCRAPE, getSoundSource());
                level.levelEvent(this, LevelEvent.PARTICLES_WAX_OFF, blockPosition(), 0);
                setWaxed(false);
                itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                return InteractionResult.SUCCESS_SERVER;
            } else if (itemStack.is((TagKey) ItemTags.AXES) && (weatherState = getWeatherState()) != WeatheringCopper.WeatherState.UNAFFECTED) {
                level.playSound((Entity) null, this, SoundEvents.AXE_SCRAPE, getSoundSource());
                level.levelEvent(this, LevelEvent.PARTICLES_SCRAPE, blockPosition(), 0);
                this.nextWeatheringTick = -1L;
                this.entityData.set(DATA_WEATHER_STATE, weatherState.previous(), true);
                itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                return InteractionResult.SUCCESS_SERVER;
            } else {
                return super.mobInteract(player, hand);
            }
        }
    }

    private void updateWeathering(final ServerLevel level, final RandomSource random, final long gameTime) {
        if (isWaxed()) {
            return;
        }
        if (this.nextWeatheringTick == -1) {
            this.nextWeatheringTick = gameTime + random.nextIntBetweenInclusive(WEATHERING_TICK_FROM, WEATHERING_TICK_TO);
            return;
        }
        WeatheringCopper.WeatherState weatherState = (WeatheringCopper.WeatherState) this.entityData.get(DATA_WEATHER_STATE);
        boolean isFullyOxidized = weatherState.equals(WeatheringCopper.WeatherState.OXIDIZED);
        if (gameTime >= this.nextWeatheringTick && !isFullyOxidized) {
            WeatheringCopper.WeatherState newState = weatherState.next();
            boolean isNewStateFullyOxidized = newState.equals(WeatheringCopper.WeatherState.OXIDIZED);
            setWeatherState(newState);
            this.nextWeatheringTick = isNewStateFullyOxidized ? 0L : this.nextWeatheringTick + random.nextIntBetweenInclusive(WEATHERING_TICK_FROM, WEATHERING_TICK_TO);
        }
        if (isFullyOxidized && canTurnToStatue(level)) {
            turnToStatue(level);
        }
    }

    private boolean canTurnToStatue(final Level level) {
        return level.getBlockState(blockPosition()).isAir() && level.getRandom().nextFloat() <= TURN_TO_STATUE_CHANCE;
    }

    private void turnToStatue(final ServerLevel level) {
        BlockPos pos = blockPosition();
        level.setBlockAndUpdate(pos, Blocks.COPPER_GOLEM_STATUE.weathering().oxidized().defaultBlockState().setValue(CopperGolemStatueBlock.POSE, CopperGolemStatueBlock.Pose.values()[this.random.nextInt(0, CopperGolemStatueBlock.Pose.values().length)]).setValue(CopperGolemStatueBlock.FACING, Direction.fromYRot(getYRot())));
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof CopperGolemStatueBlockEntity) {
            CopperGolemStatueBlockEntity copperGolemStatueBlockEntity = (CopperGolemStatueBlockEntity) blockEntity;
            copperGolemStatueBlockEntity.createStatue(this);
            dropPreservedEquipment(level);
            discard();
            playSound(SoundEvents.COPPER_GOLEM_BECOME_STATUE);
            if (isLeashed()) {
                if (((Boolean) level.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
                    dropLeash();
                } else {
                    removeLeash();
                }
            }
        }
    }

    private void setupAnimationStates() {
        switch (getState()) {
            case IDLE:
                this.interactionGetNoItemAnimationState.stop();
                this.interactionGetItemAnimationState.stop();
                this.interactionDropItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.stop();
                if (this.idleAnimationStartTick == this.tickCount) {
                    this.idleAnimationState.start(this.tickCount);
                } else if (this.idleAnimationStartTick == 0) {
                    this.idleAnimationStartTick = this.tickCount + this.random.nextInt(200, 240);
                }
                if (this.tickCount == this.idleAnimationStartTick + 10.0f) {
                    playHeadSpinSound();
                    this.idleAnimationStartTick = 0;
                    return;
                }
                return;
            case GETTING_ITEM:
                this.idleAnimationState.stop();
                this.idleAnimationStartTick = 0;
                this.interactionGetNoItemAnimationState.stop();
                this.interactionDropItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.stop();
                this.interactionGetItemAnimationState.startIfStopped(this.tickCount);
                return;
            case GETTING_NO_ITEM:
                this.idleAnimationState.stop();
                this.idleAnimationStartTick = 0;
                this.interactionGetItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.stop();
                this.interactionDropItemAnimationState.stop();
                this.interactionGetNoItemAnimationState.startIfStopped(this.tickCount);
                return;
            case DROPPING_ITEM:
                this.idleAnimationState.stop();
                this.idleAnimationStartTick = 0;
                this.interactionGetItemAnimationState.stop();
                this.interactionGetNoItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.stop();
                this.interactionDropItemAnimationState.startIfStopped(this.tickCount);
                return;
            case DROPPING_NO_ITEM:
                this.idleAnimationState.stop();
                this.idleAnimationStartTick = 0;
                this.interactionGetItemAnimationState.stop();
                this.interactionGetNoItemAnimationState.stop();
                this.interactionDropItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.startIfStopped(this.tickCount);
                return;
            default:
                return;
        }
    }

    public void spawn(final WeatheringCopper.WeatherState weatherState) {
        setWeatherState(weatherState);
        playSpawnSound();
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        playSpawnSound();
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    public void playSpawnSound() {
        playSound(SoundEvents.COPPER_GOLEM_SPAWN);
    }

    private void playHeadSpinSound() {
        if (!isSilent()) {
            level().playLocalSound(getX(), getY(), getZ(), getSpinHeadSound(), getSoundSource(), 1.0f, 1.0f, false);
        }
    }

    @Override // net.minecraft.world.entity.animal.golem.AbstractGolem, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return CopperGolemOxidationLevels.getOxidationLevel(getWeatherState()).hurtSound();
    }

    @Override // net.minecraft.world.entity.animal.golem.AbstractGolem, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return CopperGolemOxidationLevels.getOxidationLevel(getWeatherState()).deathSound();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(CopperGolemOxidationLevels.getOxidationLevel(getWeatherState()).stepSound());
    }

    private SoundEvent getSpinHeadSound() {
        return CopperGolemOxidationLevels.getOxidationLevel(getWeatherState()).spinHeadSound();
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.75f * getEyeHeight(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.entity.ContainerUser
    public boolean hasContainerOpen(final ContainerOpenersCounter container, final BlockPos blockPos) {
        if (this.openedChestPos == null) {
            return false;
        }
        BlockState blockState = level().getBlockState(this.openedChestPos);
        return this.openedChestPos.equals(blockPos) || ((blockState.getBlock() instanceof ChestBlock) && blockState.getValue(ChestBlock.TYPE) != ChestType.SINGLE && ChestBlock.getConnectedBlockPos(this.openedChestPos, blockState).equals(blockPos));
    }

    @Override // net.minecraft.world.entity.ContainerUser
    public double getContainerInteractionRange() {
        return 3.0d;
    }

    @Override // net.minecraft.world.entity.Shearable
    public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool) {
        level.playSound((Entity) null, this, SoundEvents.COPPER_GOLEM_SHEAR, soundSource);
        ItemStack itemStack = getItemBySlot(EQUIPMENT_SLOT_ANTENNA);
        setItemSlot(EQUIPMENT_SLOT_ANTENNA, ItemStack.EMPTY);
        spawnAtLocation(level, itemStack, 1.5f);
    }

    @Override // net.minecraft.world.entity.Shearable
    public boolean readyForShearing() {
        return getItemBySlot(EQUIPMENT_SLOT_ANTENNA).is((TagKey) ItemTags.SHEARABLE_FROM_COPPER_GOLEM);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        dropPreservedEquipment(level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void actuallyHurt(final ServerLevel level, final DamageSource source, final float dmg) {
        super.actuallyHurt(level, source, dmg);
        setState(CopperGolemState.IDLE);
    }

    @Override // net.minecraft.world.entity.Entity
    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
        super.thunderHit(level, lightningBolt);
        UUID lightningBoltUUID = lightningBolt.getUUID();
        if (!lightningBoltUUID.equals(this.lastLightningBoltUUID)) {
            this.lastLightningBoltUUID = lightningBoltUUID;
            WeatheringCopper.WeatherState weatherState = getWeatherState();
            if (weatherState != WeatheringCopper.WeatherState.UNAFFECTED && !isWaxed()) {
                this.nextWeatheringTick = -1L;
                this.entityData.set(DATA_WEATHER_STATE, weatherState.previous(), true);
            }
        }
    }
}
