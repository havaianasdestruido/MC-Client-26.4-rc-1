package net.minecraft.world.entity.animal.nautilus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/nautilus/AbstractNautilus.class */
public abstract class AbstractNautilus extends TamableAnimal implements PlayerRideableJumping, HasCustomInventoryScreen, Saddleable {
    public static final int INVENTORY_SLOT_OFFSET = 500;
    public static final int INVENTORY_ROWS = 3;
    public static final int SMALL_RESTRICTION_RADIUS = 16;
    public static final int LARGE_RESTRICTION_RADIUS = 32;
    public static final int RESTRICTION_RADIUS_BUFFER = 8;
    private static final int EFFECT_DURATION = 60;
    private static final int EFFECT_REFRESH_RATE = 40;
    private static final double NAUTILUS_WATER_RESISTANCE = 0.9d;
    private static final float IN_WATER_SPEED_MODIFIER = 0.011f;
    private static final float RIDDEN_SPEED_MODIFIER_IN_WATER = 0.0325f;
    private static final float RIDDEN_SPEED_MODIFIER_ON_LAND = 0.02f;
    private static final EntityDataAccessor<Boolean> DASH = SynchedEntityData.defineId(AbstractNautilus.class, EntityDataSerializers.BOOLEAN);
    private static final int DASH_COOLDOWN_TICKS = 40;
    private static final int DASH_MINIMUM_DURATION_TICKS = 5;
    private static final float DASH_MOMENTUM_IN_WATER = 1.2f;
    private static final float DASH_MOMENTUM_ON_LAND = 0.5f;
    private int dashCooldown;
    protected float playerJumpPendingScale;
    protected SimpleContainer inventory;
    private static final double BUBBLE_SPREAD_FACTOR = 0.8d;
    private static final double BUBBLE_DIRECTION_SCALE = 1.1d;
    private static final double BUBBLE_Y_OFFSET = 0.25d;
    private static final double BUBBLE_PROBABILITY_MULTIPLIER = 2.0d;
    private static final float BUBBLE_PROBABILITY_MIN = 0.15f;
    private static final float BUBBLE_PROBABILITY_MAX = 1.0f;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractNautilus(final EntityType<? extends AbstractNautilus> type, final Level level) {
        super(type, level);
        this.dashCooldown = 0;
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, IN_WATER_SPEED_MODIFIER, 0.0f, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        setPathfindingMalus(PathType.WATER, 0.0f);
        createInventory();
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return (isTame() || isBaby()) ? itemStack.is((TagKey) ItemTags.NAUTILUS_FOOD) : itemStack.is((TagKey) ItemTags.NAUTILUS_TAMING_ITEMS);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void usePlayerItem(final Player player, final InteractionHand hand, final ItemStack itemStack) {
        if (itemStack.is((TagKey) ItemTags.NAUTILUS_BUCKET_FOOD)) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(itemStack, player, new ItemStack(Items.WATER_BUCKET)));
        } else {
            super.usePlayerItem(player, hand, itemStack);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 15.0d).add(Attributes.MOVEMENT_SPEED, 1.0d).add(Attributes.ATTACK_DAMAGE, 3.0d).add(Attributes.KNOCKBACK_RESISTANCE, 0.30000001192092896d);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushedByFluid() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }

    public static boolean checkNautilusSpawnRules(final EntityType<? extends AbstractNautilus> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        int seaLevel = level.getSeaLevel();
        int minSpawnLevel = seaLevel - 25;
        return pos.getY() >= minSpawnLevel && pos.getY() <= seaLevel - 5 && level.getFluidState(pos.below()).is((TagKey) FluidTags.WATER) && level.getBlockState(pos.above()).is((BlockState) Blocks.WATER);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        if (slot == EquipmentSlot.SADDLE || slot == EquipmentSlot.BODY) {
            return isAlive() && !isBaby() && isTame();
        }
        return super.canUseSlot(slot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.BODY || slot == EquipmentSlot.SADDLE || super.canDispenserEquipIntoSlot(slot);
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean canAddPassenger(final Entity passenger) {
        return !isVehicle();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public LivingEntity getControllingPassenger() {
        Entity firstPassenger = getFirstPassenger();
        if (isSaddled() && (firstPassenger instanceof Player)) {
            Player player = (Player) firstPassenger;
            return player;
        }
        return super.getControllingPassenger();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Vec3 getRiddenInput(final Player controller, final Vec3 selfInput) {
        float strafe = controller.xxa;
        float forward = 0.0f;
        float up = 0.0f;
        if (controller.zza != 0.0f) {
            float forwardLook = Mth.cos(controller.getXRot() * 0.017453292f);
            float upLook = -Mth.sin(controller.getXRot() * 0.017453292f);
            if (controller.zza < 0.0f) {
                forwardLook *= -0.5f;
                upLook *= -0.5f;
            }
            up = upLook;
            forward = forwardLook;
        }
        return new Vec3(strafe, up, forward);
    }

    protected Vec2 getRiddenRotation(final LivingEntity controller) {
        return new Vec2(controller.getXRot() * 0.5f, controller.getYRot());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void tickRidden(final Player controller, final Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        Vec2 rotation = getRiddenRotation(controller);
        float yRot = getYRot();
        float diff = Mth.wrapDegrees(rotation.y - yRot);
        float yRot2 = yRot + (diff * 0.5f);
        setRot(yRot2, rotation.x);
        this.yHeadRot = yRot2;
        this.yBodyRot = yRot2;
        this.yRotO = yRot2;
        if (isLocalInstanceAuthoritative()) {
            if (this.playerJumpPendingScale > 0.0f && !isJumping()) {
                executeRidersJump(this.playerJumpPendingScale, controller);
            }
            this.playerJumpPendingScale = 0.0f;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void travelInWater(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        float speed = getSpeed();
        moveRelative(speed, input);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(NAUTILUS_WATER_RESISTANCE));
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected float getRiddenSpeed(final Player controller) {
        return isInWater() ? RIDDEN_SPEED_MODIFIER_IN_WATER * ((float) getAttributeValue(Attributes.MOVEMENT_SPEED)) : 0.02f * ((float) getAttributeValue(Attributes.MOVEMENT_SPEED));
    }

    protected void doPlayerRide(final Player player) {
        if (!level().isClientSide()) {
            player.startRiding(this);
            if (!isVehicle()) {
                clearHome();
            }
        }
    }

    private int getNautilusRestrictionRadius() {
        if (!isBaby() && getItemBySlot(EquipmentSlot.SADDLE).isEmpty()) {
            return 32;
        }
        return 16;
    }

    protected void checkRestriction() {
        if (isLeashed() || isVehicle() || !isTame()) {
            return;
        }
        int radius = getNautilusRestrictionRadius();
        if (hasHome() && getHomePosition().closerThan(blockPosition(), radius + 8) && radius == getHomeRadius()) {
            return;
        }
        setHomeTo(blockPosition(), radius);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        checkRestriction();
        super.customServerAiStep(level);
    }

    private void applyEffects(final Level level) {
        Entity passenger = getFirstPassenger();
        if (passenger instanceof Player) {
            Player player = (Player) passenger;
            boolean hasEffect = player.hasEffect(MobEffects.BREATH_OF_THE_NAUTILUS);
            boolean shouldRefresh = level.getGameTime() % 40 == 0;
            if (!hasEffect || shouldRefresh) {
                player.addEffect(new MobEffectInstance(MobEffects.BREATH_OF_THE_NAUTILUS, 60, 0, true, true, true));
            }
        }
    }

    private void spawnBubbles() {
        double speed = getDeltaMovement().length();
        double bubbleProbability = Math.clamp(speed * BUBBLE_PROBABILITY_MULTIPLIER, 0.15000000596046448d, 1.0d);
        if (this.random.nextFloat() < bubbleProbability) {
            float yRot = getYRot();
            float xRot = Math.clamp(getXRot(), -10.0f, 10.0f);
            Vec3 mouthDirectionVector = calculateViewVector(xRot, yRot);
            double spread = this.random.nextDouble() * 0.8d * (1.0d + speed);
            double dx = (this.random.nextFloat() - 0.5d) * spread;
            double dy = (this.random.nextFloat() - 0.5d) * spread;
            double dz = (this.random.nextFloat() - 0.5d) * spread;
            level().addParticle(ParticleTypes.BUBBLE, getX() - (mouthDirectionVector.x * BUBBLE_DIRECTION_SCALE), (getY() - mouthDirectionVector.y) + 0.25d, getZ() - (mouthDirectionVector.z * BUBBLE_DIRECTION_SCALE), dx, dy, dz);
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            applyEffects(level());
        }
        if (isDashing() && this.dashCooldown < 35) {
            setDashing(false);
        }
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
            if (this.dashCooldown == 0) {
                makeSound(getDashReadySound());
            }
        }
        if (isInWater()) {
            spawnBubbles();
        }
    }

    @Override // net.minecraft.world.entity.PlayerRideableJumping
    public boolean canJump() {
        return isSaddled();
    }

    @Override // net.minecraft.world.entity.PlayerRideableJumping
    public void onPlayerJump(final int jumpAmount) {
        if (!isSaddled() || this.dashCooldown > 0) {
            return;
        }
        this.playerJumpPendingScale = getPlayerJumpPendingScale(jumpAmount);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DASH, false);
    }

    public boolean isDashing() {
        return ((Boolean) this.entityData.get(DASH)).booleanValue();
    }

    public void setDashing(final boolean isDashing) {
        this.entityData.set(DASH, Boolean.valueOf(isDashing));
    }

    protected void executeRidersJump(final float amount, final Player controller) {
        addDeltaMovement(controller.getLookAngle().scale((isInWater() ? 1.2f : 0.5f) * amount * getAttributeValue(Attributes.MOVEMENT_SPEED) * getBlockSpeedFactor()));
        this.dashCooldown = 40;
        setDashing(true);
        this.needsSync = true;
    }

    @Override // net.minecraft.world.entity.PlayerRideableJumping
    public void handleStartJump(final int jumpScale) {
        makeSound(getDashSound());
        gameEvent(GameEvent.ENTITY_ACTION);
        setDashing(true);
    }

    @Override // net.minecraft.world.entity.PlayerRideableJumping
    public int getJumpCooldown() {
        return this.dashCooldown;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (!this.firstTick && DASH.equals(accessor)) {
            this.dashCooldown = this.dashCooldown == 0 ? 40 : this.dashCooldown;
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.PlayerRideableJumping
    public void handleStopJump() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
    }

    protected SoundEvent getDashSound() {
        return null;
    }

    protected SoundEvent getDashReadySound() {
        return null;
    }

    public SoundEvent getRidingSound() {
        return SoundEvents.NAUTILUS_RIDING;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        setPersistenceRequired();
        return super.interact(player, hand, location);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (isBaby()) {
            return super.mobInteract(player, hand);
        }
        if (isTame() && player.isSecondaryUseActive()) {
            openCustomInventoryScreen(player);
            return InteractionResult.SUCCESS;
        }
        if (!itemStack.isEmpty()) {
            if (!level().isClientSide() && !isTame() && isFood(itemStack)) {
                usePlayerItem(player, hand, itemStack);
                tryToTame(player);
                return InteractionResult.SUCCESS_SERVER;
            } else if (isFood(itemStack) && canHealNaturally()) {
                feed(player, hand, itemStack, 2.0f, 1.0f);
                return InteractionResult.SUCCESS;
            } else {
                InteractionResult interactionResult = itemStack.interactLivingEntity(player, this, hand);
                if (interactionResult.consumesAction()) {
                    return interactionResult;
                }
            }
        }
        if (isTame() && !player.isSecondaryUseActive() && !isFood(itemStack)) {
            doPlayerRide(player);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void tryToTame(final Player player) {
        if (this.random.nextInt(3) == 0) {
            tame(player);
            this.navigation.stop();
            level().broadcastEntityEvent(this, (byte) 7);
        } else {
            level().broadcastEntityEvent(this, (byte) 6);
        }
        playEatingSound();
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return true;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        boolean wasHurt = super.hurtServer(level, source, damage);
        if (wasHurt) {
            Entity entity = source.getEntity();
            if (entity instanceof LivingEntity) {
                LivingEntity sourceEntity = (LivingEntity) entity;
                NautilusAi.setAngerTarget(level, this, sourceEntity);
            }
        }
        return wasHurt;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        RandomSource random = level.getRandom();
        NautilusAi.initMemories(this, random);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.Saddleable
    public Holder<SoundEvent> getSaddleEquipSound() {
        if (isUnderWater()) {
            return SoundEvents.NAUTILUS_SADDLE_UNDERWATER_EQUIP;
        }
        return SoundEvents.NAUTILUS_SADDLE_EQUIP;
    }

    public final int getInventorySize() {
        return AbstractMountInventoryMenu.getInventorySize(getInventoryColumns());
    }

    protected void createInventory() {
        SimpleContainer old = this.inventory;
        this.inventory = new SimpleContainer(getInventorySize());
        if (old != null) {
            int max = Math.min(old.getContainerSize(), this.inventory.getContainerSize());
            for (int slot = 0; slot < max; slot++) {
                ItemStack itemStack = old.getItem(slot);
                if (!itemStack.isEmpty()) {
                    this.inventory.setItem(slot, itemStack.copy());
                }
            }
        }
    }

    @Override // net.minecraft.world.entity.HasCustomInventoryScreen
    public void openCustomInventoryScreen(final Player player) {
        if (level().isClientSide()) {
            return;
        }
        if ((!isVehicle() || hasPassenger(player)) && isTame()) {
            player.openNautilusInventory(this, this.inventory);
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        int inventorySlot = slot - 500;
        if (inventorySlot >= 0 && inventorySlot < this.inventory.getContainerSize()) {
            return this.inventory.getSlot(inventorySlot);
        }
        return super.getSlot(slot);
    }

    public boolean hasInventoryChanged(final Container oldInventory) {
        return this.inventory != oldInventory;
    }

    public int getInventoryColumns() {
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isMobControlled() {
        return getFirstPassenger() instanceof Mob;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isAggravated() {
        return getBrain().hasMemoryValue(MemoryModuleType.ANGRY_AT) || getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || isTame();
    }
}
