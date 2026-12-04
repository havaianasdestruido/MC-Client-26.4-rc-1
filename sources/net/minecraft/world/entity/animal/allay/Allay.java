package net.minecraft.world.entity.animal.allay;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/allay/Allay.class */
public class Allay extends PathfinderMob implements InventoryCarrier, VibrationSystem {
    private static final int LIFTING_ITEM_ANIMATION_DURATION = 5;
    private static final float DANCING_LOOP_DURATION = 55.0f;
    private static final float SPINNING_ANIMATION_DURATION = 15.0f;
    private static final int DEFAULT_DUPLICATION_COOLDOWN = 0;
    private static final int DUPLICATION_COOLDOWN_TICKS = 6000;
    private static final int NUM_OF_DUPLICATION_HEARTS = 3;
    public static final int MAX_NOTEBLOCK_DISTANCE = 1024;
    private final DynamicGameEventListener<VibrationSystem.Listener> dynamicVibrationListener;
    private VibrationSystem.Data vibrationData;
    private final VibrationSystem.User vibrationUser;
    private final DynamicGameEventListener<JukeboxListener> dynamicJukeboxListener;
    private final SimpleContainer inventory;
    private BlockPos jukeboxPos;
    private long duplicationCooldown;
    private float holdingItemAnimationTicks;
    private float holdingItemAnimationTicks0;
    private float dancingAnimationTicks;
    private float spinningAnimationTicks;
    private float spinningAnimationTicks0;
    private static final Vec3i ITEM_PICKUP_REACH = new Vec3i(1, 1, 1);
    private static final EntityDataAccessor<Boolean> DATA_DANCING = SynchedEntityData.defineId(Allay.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_CAN_DUPLICATE = SynchedEntityData.defineId(Allay.class, EntityDataSerializers.BOOLEAN);
    private static final Brain.Provider<Allay> BRAIN_PROVIDER = Brain.provider(List.of(MemoryModuleType.LIKED_PLAYER, MemoryModuleType.LIKED_NOTEBLOCK_POSITION, MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS), List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.HURT_BY, SensorType.NEAREST_ITEMS), allay -> {
        return AllayAi.getActivities();
    });
    public static final ImmutableList<Float> THROW_SOUND_PITCHES = ImmutableList.of(Float.valueOf(0.5625f), Float.valueOf(0.625f), Float.valueOf(0.75f), Float.valueOf(0.9375f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.125f), Float.valueOf(1.25f), Float.valueOf(1.5f), Float.valueOf(1.875f), Float.valueOf(2.0f), Float.valueOf(2.25f), new Float[]{Float.valueOf(2.5f), Float.valueOf(3.0f), Float.valueOf(3.75f), Float.valueOf(4.0f)});

    public Allay(final EntityType<? extends Allay> type, final Level level) {
        super(type, level);
        this.inventory = new SimpleContainer(1);
        this.duplicationCooldown = 0L;
        this.moveControl = new FlyingMoveControl(this, 20, true);
        setCanPickUpLoot(canPickUpLoot());
        this.vibrationUser = new VibrationUser(this);
        this.vibrationData = new VibrationSystem.Data();
        this.dynamicVibrationListener = new DynamicGameEventListener<>(new VibrationSystem.Listener(this));
        this.dynamicJukeboxListener = new DynamicGameEventListener<>(new JukeboxListener(this, this.vibrationUser.getPositionSource(), GameEvent.JUKEBOX_PLAY.value().notificationRadius()));
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Allay> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Allay> getBrain() {
        return super.getBrain();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0d).add(Attributes.FLYING_SPEED, 0.10000000149011612d).add(Attributes.MOVEMENT_SPEED, 0.10000000149011612d).add(Attributes.ATTACK_DAMAGE, 2.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, level);
        flyingPathNavigation.setCanOpenDoors(false);
        flyingPathNavigation.setCanFloat(true);
        flyingPathNavigation.setRequiredPathLength(48.0f);
        return flyingPathNavigation;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_DANCING, false);
        entityData.define(DATA_CAN_DUPLICATE, true);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void travel(final Vec3 input) {
        travelFlying(input, getSpeed());
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isLikedPlayer(source.getEntity())) {
            return false;
        }
        return super.hurtServer(level, source, damage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public boolean considersEntityAsAlly(final Entity other) {
        return isLikedPlayer(other) || super.considersEntityAsAlly(other);
    }

    private boolean isLikedPlayer(final Entity other) {
        if (other instanceof Player) {
            Player player = (Player) other;
            Optional<U> memory = getBrain().getMemory(MemoryModuleType.LIKED_PLAYER);
            return memory.isPresent() && player.getUUID().equals(memory.get());
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return hasItemInSlot(EquipmentSlot.MAINHAND) ? SoundEvents.ALLAY_AMBIENT_WITH_ITEM : SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.ALLAY_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.ALLAY_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return 0.4f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("allayBrain");
        getBrain().tick(level, this);
        profiler.pop();
        profiler.push("allayActivityUpdate");
        AllayAi.updateActivity(this);
        profiler.pop();
        super.customServerAiStep(level);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide() && isAlive() && this.tickCount % 10 == 0) {
            healNaturally(1.0f);
        }
        if (isDancing() && shouldStopDancing() && this.tickCount % 20 == 0) {
            setDancing(false);
            this.jukeboxPos = null;
        }
        updateDuplicationCooldown();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            this.holdingItemAnimationTicks0 = this.holdingItemAnimationTicks;
            if (hasItemInHand()) {
                this.holdingItemAnimationTicks = Math.clamp(this.holdingItemAnimationTicks + 1.0f, 0.0f, 5.0f);
            } else {
                this.holdingItemAnimationTicks = Math.clamp(this.holdingItemAnimationTicks - 1.0f, 0.0f, 5.0f);
            }
            if (isDancing()) {
                this.dancingAnimationTicks += 1.0f;
                this.spinningAnimationTicks0 = this.spinningAnimationTicks;
                if (isSpinning()) {
                    this.spinningAnimationTicks += 1.0f;
                } else {
                    this.spinningAnimationTicks -= 1.0f;
                }
                this.spinningAnimationTicks = Math.clamp(this.spinningAnimationTicks, 0.0f, 15.0f);
                return;
            }
            this.dancingAnimationTicks = 0.0f;
            this.spinningAnimationTicks = 0.0f;
            this.spinningAnimationTicks0 = 0.0f;
            return;
        }
        VibrationSystem.Ticker.tick(level(), this.vibrationData, this.vibrationUser);
        if (isPanicking()) {
            setDancing(false);
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canPickUpLoot() {
        return !isOnPickupCooldown() && hasItemInHand();
    }

    public boolean hasItemInHand() {
        return !getItemInHand(InteractionHand.MAIN_HAND).isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return false;
    }

    private boolean isOnPickupCooldown() {
        return getBrain().checkMemory(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, MemoryStatus.VALUE_PRESENT);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack interactionItem = player.getItemInHand(hand);
        ItemStack itemInHand = getItemInHand(InteractionHand.MAIN_HAND);
        if (isDancing() && interactionItem.is((TagKey) ItemTags.DUPLICATES_ALLAYS) && canDuplicate()) {
            duplicateAllay();
            level().broadcastEntityEvent(this, (byte) 18);
            level().playSound(player, this, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 2.0f, 1.0f);
            removeInteractionItem(player, interactionItem);
            return InteractionResult.SUCCESS;
        } else if (itemInHand.isEmpty() && !interactionItem.isEmpty()) {
            ItemStack itemToGive = interactionItem.copyWithCount(1);
            setItemInHand(InteractionHand.MAIN_HAND, itemToGive);
            removeInteractionItem(player, interactionItem);
            level().playSound(player, this, SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.NEUTRAL, 2.0f, 1.0f);
            getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LIKED_PLAYER, (MemoryModuleType) player.getUUID());
            return InteractionResult.SUCCESS;
        } else if (!itemInHand.isEmpty() && hand == InteractionHand.MAIN_HAND && interactionItem.isEmpty()) {
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            level().playSound(player, this, SoundEvents.ALLAY_ITEM_TAKEN, SoundSource.NEUTRAL, 2.0f, 1.0f);
            swing(InteractionHand.MAIN_HAND, itemInHand.getInteractAnimation());
            for (ItemStack itemStack : getInventory().removeAllItems()) {
                BehaviorUtils.throwItem(this, itemStack, position());
            }
            getBrain().eraseMemory(MemoryModuleType.LIKED_PLAYER);
            player.addItem(itemInHand);
            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }

    public void setJukeboxPlaying(final BlockPos jukebox, final boolean isPlaying) {
        if (isPlaying) {
            if (!isDancing()) {
                this.jukeboxPos = jukebox;
                setDancing(true);
            }
        } else if (jukebox.equals(this.jukeboxPos) || this.jukeboxPos == null) {
            this.jukeboxPos = null;
            setDancing(false);
        }
    }

    @Override // net.minecraft.world.entity.npc.InventoryCarrier
    public SimpleContainer getInventory() {
        return this.inventory;
    }

    @Override // net.minecraft.world.entity.Mob
    protected Vec3i getPickupReach() {
        return ITEM_PICKUP_REACH;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack itemStack) {
        ItemStack itemInHand = getItemInHand(InteractionHand.MAIN_HAND);
        return !itemInHand.isEmpty() && ((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() && this.inventory.canAddItem(itemStack) && allayConsidersItemEqual(itemInHand, itemStack);
    }

    private boolean allayConsidersItemEqual(final ItemStack item1, final ItemStack item2) {
        return ItemStack.isSameItem(item1, item2) && !hasNonMatchingPotion(item1, item2);
    }

    private boolean hasNonMatchingPotion(final ItemStack itemInHand, final ItemStack pickupItem) {
        PotionContents potionInHand = (PotionContents) itemInHand.get(DataComponents.POTION_CONTENTS);
        PotionContents potionInPickupItem = (PotionContents) pickupItem.get(DataComponents.POTION_CONTENTS);
        return !Objects.equals(potionInHand, potionInPickupItem);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        InventoryCarrier.pickUpItem(level, this, this, entity);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isFlapping() {
        return !onGround();
    }

    @Override // net.minecraft.world.entity.Entity
    public void updateDynamicGameEventListener(final BiConsumer<DynamicGameEventListener<?>, ServerLevel> action) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            action.accept(this.dynamicVibrationListener, serverLevel);
            action.accept(this.dynamicJukeboxListener, serverLevel);
        }
    }

    public boolean isDancing() {
        return ((Boolean) this.entityData.get(DATA_DANCING)).booleanValue();
    }

    public void setDancing(final boolean isDancing) {
        if (level().isClientSide() || !isEffectiveAi()) {
            return;
        }
        if (isDancing && isPanicking()) {
            return;
        }
        this.entityData.set(DATA_DANCING, Boolean.valueOf(isDancing));
    }

    private boolean shouldStopDancing() {
        return (this.jukeboxPos != null && this.jukeboxPos.closerToCenterThan(position(), (double) GameEvent.JUKEBOX_PLAY.value().notificationRadius()) && level().getBlockState(this.jukeboxPos).is((BlockState) Blocks.JUKEBOX)) ? false : true;
    }

    public float getHoldingItemAnimationProgress(final float a) {
        return Mth.lerp(a, this.holdingItemAnimationTicks0, this.holdingItemAnimationTicks) / 5.0f;
    }

    public boolean isSpinning() {
        float spinningProgress = this.dancingAnimationTicks % DANCING_LOOP_DURATION;
        return spinningProgress < 15.0f;
    }

    public float getSpinningProgress(final float a) {
        return Mth.lerp(a, this.spinningAnimationTicks0, this.spinningAnimationTicks) / 15.0f;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean equipmentHasChanged(final ItemStack previous, final ItemStack current) {
        return !allayConsidersItemEqual(previous, current);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        this.inventory.removeAllItems().forEach(stack -> {
            spawnAtLocation(level, stack);
        });
        ItemStack itemStack = getItemBySlot(EquipmentSlot.MAINHAND);
        if (!itemStack.isEmpty() && !EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
            spawnAtLocation(level, itemStack);
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        writeInventoryToTag(output);
        output.store(VibrationSystem.Data.NBT_TAG_KEY, VibrationSystem.Data.CODEC, this.vibrationData);
        output.putLong("DuplicationCooldown", this.duplicationCooldown);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        readInventoryFromTag(input);
        this.vibrationData = (VibrationSystem.Data) input.read(VibrationSystem.Data.NBT_TAG_KEY, VibrationSystem.Data.CODEC).orElseGet(VibrationSystem.Data::new);
        setDuplicationCooldown(input.getIntOr("DuplicationCooldown", 0));
    }

    @Override // net.minecraft.world.entity.PathfinderMob
    protected boolean shouldStayCloseToLeashHolder() {
        return false;
    }

    private void updateDuplicationCooldown() {
        if (!level().isClientSide() && this.duplicationCooldown > 0) {
            setDuplicationCooldown(this.duplicationCooldown - 1);
        }
    }

    private void setDuplicationCooldown(final long duplicationCooldown) {
        this.duplicationCooldown = duplicationCooldown;
        this.entityData.set(DATA_CAN_DUPLICATE, Boolean.valueOf(duplicationCooldown == 0));
    }

    private void duplicateAllay() {
        Allay allay = EntityTypes.ALLAY.create(level(), EntitySpawnReason.BREEDING);
        if (allay != null) {
            allay.snapTo(position());
            allay.setPersistenceRequired();
            allay.resetDuplicationCooldown();
            resetDuplicationCooldown();
            level().addFreshEntity(allay);
        }
    }

    private void resetDuplicationCooldown() {
        setDuplicationCooldown(6000L);
    }

    private boolean canDuplicate() {
        return ((Boolean) this.entityData.get(DATA_CAN_DUPLICATE)).booleanValue();
    }

    private void removeInteractionItem(final Player player, final ItemStack interactionItem) {
        interactionItem.consume(1, player);
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, getEyeHeight() * 0.6d, getBbWidth() * 0.1d);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 18) {
            for (int i = 0; i < 3; i++) {
                spawnHeartParticle();
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    private void spawnHeartParticle() {
        double xd = this.random.nextGaussian() * 0.02d;
        double yd = this.random.nextGaussian() * 0.02d;
        double zd = this.random.nextGaussian() * 0.02d;
        level().addParticle(ParticleTypes.HEART, getRandomX(1.0d), getRandomY() + 0.5d, getRandomZ(1.0d), xd, yd, zd);
    }

    @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem
    public VibrationSystem.Data getVibrationData() {
        return this.vibrationData;
    }

    @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem
    public VibrationSystem.User getVibrationUser() {
        return this.vibrationUser;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/allay/Allay$JukeboxListener.class */
    private class JukeboxListener implements GameEventListener {
        private final PositionSource listenerSource;
        private final int listenerRadius;
        final /* synthetic */ Allay this$0;

        public JukeboxListener(final Allay this$0, final PositionSource listenerSource, final int listenerRadius) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.listenerSource = listenerSource;
            this.listenerRadius = listenerRadius;
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListener
        public PositionSource getListenerSource() {
            return this.listenerSource;
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListener
        public int getListenerRadius() {
            return this.listenerRadius;
        }

        @Override // net.minecraft.world.level.gameevent.GameEventListener
        public boolean handleGameEvent(final ServerLevel level, final Holder<GameEvent> event, final GameEvent.Context context, final Vec3 sourcePosition) {
            if (event.is(GameEvent.JUKEBOX_PLAY)) {
                this.this$0.setJukeboxPlaying(BlockPos.containing(sourcePosition), true);
                return true;
            } else if (event.is(GameEvent.JUKEBOX_STOP_PLAY)) {
                this.this$0.setJukeboxPlaying(BlockPos.containing(sourcePosition), false);
                return true;
            } else {
                return false;
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/allay/Allay$VibrationUser.class */
    private class VibrationUser implements VibrationSystem.User {
        private static final int VIBRATION_EVENT_LISTENER_RANGE = 16;
        private final PositionSource positionSource;
        final /* synthetic */ Allay this$0;

        private VibrationUser(final Allay this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.positionSource = new EntityPositionSource(this.this$0, this.this$0.getEyeHeight());
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public int getListenerRadius() {
            return 16;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public PositionSource getPositionSource() {
            return this.positionSource;
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> event, final GameEvent.Context context) {
            if (this.this$0.isNoAi()) {
                return false;
            }
            Optional<U> memory = this.this$0.getBrain().getMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
            if (memory.isEmpty()) {
                return true;
            }
            GlobalPos globalPos = (GlobalPos) memory.get();
            return globalPos.isCloseEnough(level.dimension(), this.this$0.blockPosition(), 1024) && globalPos.pos().equals(pos);
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public void onReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> event, final Entity sourceEntity, final Entity projectileOwner, final float receivingDistance) {
            if (event.is(GameEvent.NOTE_BLOCK_PLAY)) {
                AllayAi.hearNoteblock(this.this$0, pos.immutable());
            }
        }

        @Override // net.minecraft.world.level.gameevent.vibrations.VibrationSystem.User
        public TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.ALLAY_CAN_LISTEN;
        }
    }
}
