package net.minecraft.world.entity;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.debug.DebugBrainDump;
import net.minecraft.util.debug.DebugGoalInfo;
import net.minecraft.util.debug.DebugPathInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensing;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.ContainerSingleItem;

/* loaded from: client (1).jar:net/minecraft/world/entity/Mob.class */
public abstract class Mob extends LivingEntity implements Targeting, EquipmentUser, Leashable {
    private static final int MOB_FLAG_NO_AI = 1;
    private static final int MOB_FLAG_LEFTHANDED = 2;
    private static final int MOB_FLAG_AGGRESSIVE = 4;
    protected static final int PICKUP_REACH = 1;
    public static final float MAX_WEARING_ARMOR_CHANCE = 0.15f;
    public static final float WEARING_ARMOR_UPGRADE_MATERIAL_CHANCE = 0.1087f;
    public static final float WEARING_ARMOR_UPGRADE_MATERIAL_ATTEMPTS = 3.0f;
    public static final float MAX_PICKUP_LOOT_CHANCE = 0.55f;
    public static final float MAX_ENCHANTED_ARMOR_CHANCE = 0.5f;
    public static final float MAX_ENCHANTED_WEAPON_CHANCE = 0.25f;
    public static final int UPDATE_GOAL_SELECTOR_EVERY_N_TICKS = 2;
    private static final boolean DEFAULT_CAN_PICK_UP_LOOT = false;
    private static final boolean DEFAULT_PERSISTENCE_REQUIRED = false;
    private static final boolean DEFAULT_LEFT_HANDED = false;
    private static final boolean DEFAULT_NO_AI = false;
    public static final String TAG_DROP_CHANCES = "drop_chances";
    public static final String TAG_LEFT_HANDED = "LeftHanded";
    public static final String TAG_CAN_PICK_UP_LOOT = "CanPickUpLoot";
    public static final String TAG_NO_AI = "NoAI";
    public static final String TAG_PERSISTENCE_REQUIRED = "PersistenceRequired";
    public int ambientSoundTime;
    protected int xpReward;
    protected boolean overrideLookControl;
    protected LookControl lookControl;
    protected MoveControl moveControl;
    protected JumpControl jumpControl;
    private final BodyRotationControl bodyRotationControl;
    protected PathNavigation navigation;
    protected final GoalSelector goalSelector;
    protected final GoalSelector targetSelector;
    private LivingEntity target;
    private final Sensing sensing;
    private DropChances dropChances;
    private boolean canPickUpLoot;
    private boolean persistenceRequired;
    private final Map<PathType, Float> pathfindingMalus;
    private Optional<ResourceKey<LootTable>> lootTable;
    private long lootTableSeed;
    private Leashable.LeashData leashData;
    private BlockPos homePosition;
    private int homeRadius;
    private static final EntityDataAccessor<Byte> DATA_MOB_FLAGS_ID = SynchedEntityData.defineId(Mob.class, EntityDataSerializers.BYTE);
    private static final Vec3i ITEM_PICKUP_REACH = new Vec3i(1, 0, 1);
    private static final List<EquipmentSlot> EQUIPMENT_POPULATION_ORDER = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    private static final double DEFAULT_ATTACK_REACH = Math.sqrt(2.0399999618530273d) - 0.6000000238418579d;
    protected static final Identifier RANDOM_SPAWN_BONUS_ID = Identifier.withDefaultNamespace("random_spawn_bonus");

    /* JADX INFO: Access modifiers changed from: protected */
    public Mob(final EntityType<? extends Mob> type, final Level level) {
        super(type, level);
        this.dropChances = DropChances.DEFAULT;
        this.canPickUpLoot = false;
        this.persistenceRequired = false;
        this.pathfindingMalus = new EnumMap(PathType.class);
        this.lootTable = Optional.empty();
        this.homePosition = BlockPos.ZERO;
        this.homeRadius = -1;
        this.goalSelector = new GoalSelector();
        this.targetSelector = new GoalSelector();
        this.lookControl = new StandardLookControl(this);
        this.moveControl = new MoveControl(this);
        this.jumpControl = new JumpControl(this);
        this.bodyRotationControl = createBodyControl();
        this.navigation = createNavigation(level);
        this.sensing = new Sensing(this);
        if (level instanceof ServerLevel) {
            registerGoals();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void registerGoals() {
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.FOLLOW_RANGE, 16.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public PathNavigation createNavigation(final Level level) {
        return new GroundPathNavigation(this, level);
    }

    protected boolean shouldPassengersInheritMalus() {
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x0034  */
    /* JADX WARN: Removed duplicated region for block: B:11:0x003b  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public float getPathfindingMalus(final net.minecraft.world.level.pathfinder.PathType r4) {
        /*
            r3 = this;
            r0 = r3
            net.minecraft.world.entity.Entity r0 = r0.getControlledVehicle()
            r7 = r0
            r0 = r7
            boolean r0 = r0 instanceof net.minecraft.world.entity.Mob
            if (r0 == 0) goto L20
            r0 = r7
            net.minecraft.world.entity.Mob r0 = (net.minecraft.world.entity.Mob) r0
            r6 = r0
            r0 = r6
            boolean r0 = r0.shouldPassengersInheritMalus()
            if (r0 == 0) goto L20
            r0 = r6
            r5 = r0
            goto L22
        L20:
            r0 = r3
            r5 = r0
        L22:
            r0 = r5
            java.util.Map<net.minecraft.world.level.pathfinder.PathType, java.lang.Float> r0 = r0.pathfindingMalus
            r1 = r4
            java.lang.Object r0 = r0.get(r1)
            java.lang.Float r0 = (java.lang.Float) r0
            r6 = r0
            r0 = r6
            if (r0 != 0) goto L3b
            r0 = r4
            float r0 = r0.getMalus()
            goto L3f
        L3b:
            r0 = r6
            float r0 = r0.floatValue()
        L3f:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Mob.getPathfindingMalus(net.minecraft.world.level.pathfinder.PathType):float");
    }

    public void setPathfindingMalus(final PathType pathType, final float cost) {
        this.pathfindingMalus.put(pathType, Float.valueOf(cost));
    }

    public void onPathfindingStart() {
    }

    public void onPathfindingDone() {
    }

    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this);
    }

    public LookControl getLookControl() {
        return this.lookControl;
    }

    public MoveControl getMoveControl() {
        Entity controlledVehicle = getControlledVehicle();
        if (controlledVehicle instanceof Mob) {
            Mob riding = (Mob) controlledVehicle;
            return riding.getMoveControl();
        }
        return this.moveControl;
    }

    public JumpControl getJumpControl() {
        return this.jumpControl;
    }

    public PathNavigation getNavigation() {
        Entity controlledVehicle = getControlledVehicle();
        if (controlledVehicle instanceof Mob) {
            Mob riding = (Mob) controlledVehicle;
            return riding.getNavigation();
        }
        return this.navigation;
    }

    public void disableLookControlThisTick() {
        this.overrideLookControl = true;
    }

    public boolean isLookControlActive() {
        return !this.overrideLookControl;
    }

    @Override // net.minecraft.world.entity.Entity
    public void forceSetRotation(final float yRot, final boolean relativeY, final float xRot, final boolean relativeX) {
        super.forceSetRotation(yRot, relativeY, xRot, relativeX);
        disableLookControlThisTick();
    }

    @Override // net.minecraft.world.entity.Entity
    public LivingEntity getControllingPassenger() {
        Entity firstPassenger = getFirstPassenger();
        if (!isNoAi() && (firstPassenger instanceof Mob)) {
            Mob passenger = (Mob) firstPassenger;
            if (firstPassenger.canControlVehicle()) {
                return passenger;
            }
        }
        return null;
    }

    public Sensing getSensing() {
        return this.sensing;
    }

    @Override // net.minecraft.world.entity.Targeting
    public LivingEntity getTarget() {
        return asValidTarget(this.target);
    }

    public LivingEntity getTargetUnchecked() {
        return this.target;
    }

    protected LivingEntity asValidTarget(final LivingEntity target) {
        if (target instanceof Player) {
            Player player = (Player) target;
            if (player.isCreative() || player.isSpectator()) {
                return null;
            }
        }
        if (target != null && !canAttack(target)) {
            return null;
        }
        return target;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final LivingEntity getTargetFromBrain() {
        return asValidTarget((LivingEntity) getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null));
    }

    public void setTarget(final LivingEntity target) {
        this.target = asValidTarget(target);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canAttack(final LivingEntity target) {
        return !target.is((LivingEntity) EntityTypes.GHAST) && super.canAttack(target);
    }

    public boolean canUseNonMeleeWeapon(final ItemStack item) {
        return false;
    }

    public void ate() {
        gameEvent(GameEvent.EAT);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_MOB_FLAGS_ID, (byte) 0);
    }

    public int getAmbientSoundInterval() {
        return 80;
    }

    public void playAmbientSound() {
        makeSound(getAmbientSound());
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void baseTick() {
        super.baseTick();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("mobBaseTick");
        if (isAlive()) {
            int nextInt = this.random.nextInt(1000);
            int i = this.ambientSoundTime;
            this.ambientSoundTime = i + 1;
            if (nextInt < i) {
                resetAmbientSoundTime();
                playAmbientSound();
            }
        }
        profiler.pop();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void playHurtSound(final DamageSource source) {
        resetAmbientSoundTime();
        super.playHurtSound(source);
    }

    private void resetAmbientSoundTime() {
        this.ambientSoundTime = -getAmbientSoundInterval();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public int getBaseExperienceReward(final ServerLevel level) {
        if (this.xpReward > 0) {
            int result = this.xpReward;
            for (EquipmentSlot slot : EquipmentSlot.VALUES) {
                if (slot.canIncreaseExperience()) {
                    ItemStack item = getItemBySlot(slot);
                    if (!item.isEmpty() && this.dropChances.byEquipment(slot) <= 1.0f) {
                        result += 1 + this.random.nextInt(3);
                    }
                }
            }
            return result;
        }
        return this.xpReward;
    }

    public void spawnAnim() {
        if (level().isClientSide()) {
            makePoofParticles();
        } else {
            level().broadcastEntityEvent(this, (byte) 20);
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 20) {
            spawnAnim();
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (!level().isClientSide() && this.tickCount % 5 == 0) {
            updateControlFlags();
        }
        this.overrideLookControl = false;
    }

    protected void updateControlFlags() {
        boolean noController = !(getControllingPassenger() instanceof Mob);
        boolean notInBoat = !(getVehicle() instanceof AbstractBoat);
        this.goalSelector.setControlFlag(Goal.Flag.MOVE, noController);
        this.goalSelector.setControlFlag(Goal.Flag.JUMP, noController && notInBoat);
        this.goalSelector.setControlFlag(Goal.Flag.LOOK, noController);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void tickHeadTurn(final float yBodyRotT) {
        this.bodyRotationControl.clientTick();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SoundEvent getAmbientSound() {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean(TAG_CAN_PICK_UP_LOOT, canPickUpLoot());
        output.putBoolean(TAG_PERSISTENCE_REQUIRED, this.persistenceRequired);
        if (!this.dropChances.equals(DropChances.DEFAULT)) {
            output.store(TAG_DROP_CHANCES, DropChances.CODEC, this.dropChances);
        }
        writeLeashData(output, this.leashData);
        if (hasHome()) {
            output.putInt("home_radius", this.homeRadius);
            output.store("home_pos", BlockPos.CODEC, this.homePosition);
        }
        output.putBoolean(TAG_LEFT_HANDED, isLeftHanded());
        this.lootTable.ifPresent(lootTable -> {
            output.store("DeathLootTable", LootTable.KEY_CODEC, lootTable);
        });
        if (this.lootTableSeed != 0) {
            output.putLong("DeathLootTableSeed", this.lootTableSeed);
        }
        if (isNoAi()) {
            output.putBoolean(TAG_NO_AI, isNoAi());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setCanPickUpLoot(input.getBooleanOr(TAG_CAN_PICK_UP_LOOT, false));
        this.persistenceRequired = input.getBooleanOr(TAG_PERSISTENCE_REQUIRED, false);
        this.dropChances = (DropChances) input.read(TAG_DROP_CHANCES, DropChances.CODEC).orElse(DropChances.DEFAULT);
        readLeashData(input);
        this.homeRadius = input.getIntOr("home_radius", -1);
        if (this.homeRadius >= 0) {
            this.homePosition = (BlockPos) input.read("home_pos", BlockPos.CODEC).orElse(BlockPos.ZERO);
        }
        setLeftHanded(input.getBooleanOr(TAG_LEFT_HANDED, false));
        this.lootTable = input.read("DeathLootTable", LootTable.KEY_CODEC);
        this.lootTableSeed = input.getLongOr("DeathLootTableSeed", 0L);
        setNoAi(input.getBooleanOr(TAG_NO_AI, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void dropFromLootTable(final ServerLevel level, final DamageSource source, final boolean playerKilled) {
        super.dropFromLootTable(level, source, playerKilled);
        this.lootTable = Optional.empty();
    }

    @Override // net.minecraft.world.entity.Entity
    public final Optional<ResourceKey<LootTable>> getLootTable() {
        if (this.lootTable.isPresent()) {
            return this.lootTable;
        }
        return super.getLootTable();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public long getLootTableSeed() {
        return this.lootTableSeed;
    }

    public void setZza(final float zza) {
        this.zza = zza;
    }

    public void setYya(final float yya) {
        this.yya = yya;
    }

    public void setXxa(final float xxa) {
        this.xxa = xxa;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void setSpeed(final float speed) {
        super.setSpeed(speed);
        setZza(speed);
    }

    public void stopInPlace() {
        getNavigation().stop();
        setXxa(0.0f);
        setYya(0.0f);
        setSpeed(0.0f);
        setDeltaMovement(Vec3.ZERO);
        resetAngularLeashMomentum();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (is((TagKey) EntityTypeTags.BURN_IN_DAYLIGHT)) {
            burnUndead();
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("looting");
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (canPickUpLoot() && isAlive() && !this.dead && ((Boolean) serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                Vec3i pickupReach = getPickupReach();
                List<ItemEntity> entities = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(pickupReach.getX(), pickupReach.getY(), pickupReach.getZ()));
                for (ItemEntity entity : entities) {
                    if (!entity.isRemoved() && !entity.getItem().isEmpty() && !entity.hasPickUpDelay() && wantsToPickUp(serverLevel, entity.getItem())) {
                        pickUpItem(serverLevel, entity);
                    }
                }
            }
        }
        profiler.pop();
    }

    protected EquipmentSlot sunProtectionSlot() {
        return EquipmentSlot.HEAD;
    }

    private void burnUndead() {
        if (!isAlive() || !isSunBurnTick()) {
            return;
        }
        EquipmentSlot slot = sunProtectionSlot();
        ItemStack sunBlocker = getItemBySlot(slot);
        if (!sunBlocker.isEmpty()) {
            if (sunBlocker.isDamageableItem()) {
                sunBlocker.hurtAndBreak(this.random.nextInt(2), this, slot);
                return;
            }
            return;
        }
        igniteForSeconds(8.0f);
    }

    private boolean isSunBurnTick() {
        if (!level().isClientSide() && ((Boolean) level().environmentAttributes().getValue(EnvironmentAttributes.MONSTERS_BURN, position())).booleanValue()) {
            float br = getLightLevelDependentMagicValue();
            BlockPos roundedPos = BlockPos.containing(getX(), getEyeY(), getZ());
            boolean isInNonBurnableBlock = isInWaterOrRain() || this.isInPowderSnow || this.wasInPowderSnow;
            if (br > 0.5f && this.random.nextFloat() * 30.0f < (br - 0.4f) * 2.0f && !isInNonBurnableBlock && level().canSeeSky(roundedPos)) {
                return true;
            }
            return false;
        }
        return false;
    }

    protected Vec3i getPickupReach() {
        return ITEM_PICKUP_REACH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        ItemStack itemStack = entity.getItem();
        ItemStack equippedWithStack = equipItemIfPossible(level, itemStack.copy());
        if (!equippedWithStack.isEmpty()) {
            onItemPickup(entity);
            take(entity, equippedWithStack.getCount());
            itemStack.shrink(equippedWithStack.getCount());
            if (itemStack.isEmpty()) {
                entity.discard();
            }
        }
    }

    public ItemStack equipItemIfPossible(final ServerLevel level, final ItemStack itemStack) {
        EquipmentSlot slot = getEquipmentSlotForItem(itemStack);
        if (!isEquippableInSlot(itemStack, slot)) {
            return ItemStack.EMPTY;
        }
        ItemStack current = getItemBySlot(slot);
        boolean canReplace = canReplaceCurrentItem(itemStack, current, slot);
        if (slot.isArmor() && !canReplace) {
            slot = EquipmentSlot.MAINHAND;
            current = getItemBySlot(slot);
            canReplace = current.isEmpty();
        }
        if (canReplace && canHoldItem(itemStack)) {
            double dropChance = this.dropChances.byEquipment(slot);
            if (!current.isEmpty() && Math.max(this.random.nextFloat() - 0.1f, 0.0f) < dropChance) {
                spawnAtLocation(level, current);
            }
            ItemStack toEquip = slot.limit(itemStack);
            setItemSlotAndDropWhenKilled(slot, toEquip);
            this.persistenceRequired = true;
            return toEquip;
        }
        return ItemStack.EMPTY;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setItemSlotAndDropWhenKilled(final EquipmentSlot slot, final ItemStack itemStack) {
        setItemSlot(slot, itemStack);
        setGuaranteedDrop(slot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canShearEquipment(final Player player) {
        return !isVehicle();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean attemptToShearEquipment(final Player player, final InteractionHand hand, final ItemStack heldItem) {
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack itemStack = getItemBySlot(slot);
            Equippable equippable = (Equippable) itemStack.get(DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.canBeSheared() && equippable.slot() == slot && (!EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) || player.isCreative())) {
                shearItem(player, hand, heldItem, slot, itemStack);
                equippable.shearingSound().ifPresent(this::playSound);
                return true;
            }
        }
        return false;
    }

    protected void shearItem(final Player player, final InteractionHand hand, final ItemStack heldItem, final EquipmentSlot slot, final ItemStack itemStackToShear) {
        heldItem.hurtAndBreak(1, player, hand.asEquipmentSlot());
        Vec3 equipmentSpawnOffset = getAttachments().getAverage(EntityAttachment.PASSENGER);
        setItemSlot(slot, ItemStack.EMPTY);
        gameEvent(GameEvent.SHEAR, player);
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (spawnAtLocation(serverLevel, itemStackToShear, equipmentSpawnOffset) != null) {
                CriteriaTriggers.PLAYER_SHEARED_EQUIPMENT.trigger((ServerPlayer) player, itemStackToShear, this);
            }
        }
    }

    public void setGuaranteedDrop(final EquipmentSlot slot) {
        this.dropChances = this.dropChances.withGuaranteedDrop(slot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canReplaceCurrentItem(final ItemStack newItemStack, final ItemStack currentItemStack, final EquipmentSlot slot) {
        if (currentItemStack.isEmpty()) {
            return true;
        }
        if (slot.isArmor()) {
            return compareArmor(newItemStack, currentItemStack, slot);
        }
        if (slot == EquipmentSlot.MAINHAND) {
            return compareWeapons(newItemStack, currentItemStack, slot);
        }
        return false;
    }

    private boolean compareArmor(final ItemStack newItemStack, final ItemStack currentItemStack, final EquipmentSlot slot) {
        if (EnchantmentHelper.has(currentItemStack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
            return false;
        }
        double newDefense = getApproximateAttributeWith(newItemStack, Attributes.ARMOR, slot);
        double oldDefense = getApproximateAttributeWith(currentItemStack, Attributes.ARMOR, slot);
        double newToughness = getApproximateAttributeWith(newItemStack, Attributes.ARMOR_TOUGHNESS, slot);
        double oldToughness = getApproximateAttributeWith(currentItemStack, Attributes.ARMOR_TOUGHNESS, slot);
        if (newDefense != oldDefense) {
            return newDefense > oldDefense;
        } else if (newToughness != oldToughness) {
            return newToughness > oldToughness;
        } else {
            return canReplaceEqualItem(newItemStack, currentItemStack);
        }
    }

    private boolean compareWeapons(final ItemStack newItemStack, final ItemStack currentItemStack, final EquipmentSlot slot) {
        TagKey<Item> preferredWeaponType = getPreferredWeaponType();
        if (preferredWeaponType != null) {
            if (currentItemStack.is((TagKey) preferredWeaponType) && !newItemStack.is((TagKey) preferredWeaponType)) {
                return false;
            }
            if (!currentItemStack.is((TagKey) preferredWeaponType) && newItemStack.is((TagKey) preferredWeaponType)) {
                return true;
            }
        }
        double newAttackDamage = getApproximateAttributeWith(newItemStack, Attributes.ATTACK_DAMAGE, slot);
        double oldAttackDamage = getApproximateAttributeWith(currentItemStack, Attributes.ATTACK_DAMAGE, slot);
        if (newAttackDamage != oldAttackDamage) {
            return newAttackDamage > oldAttackDamage;
        }
        return canReplaceEqualItem(newItemStack, currentItemStack);
    }

    private double getApproximateAttributeWith(final ItemStack itemStack, final Holder<Attribute> attribute, final EquipmentSlot slot) {
        double baseValue = getAttributes().hasAttribute(attribute) ? getAttributeBaseValue(attribute) : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        ItemAttributeModifiers attributeModifiers = (ItemAttributeModifiers) itemStack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return attributeModifiers.compute(attribute, baseValue, slot);
    }

    public boolean canReplaceEqualItem(final ItemStack newItemStack, final ItemStack currentItemStack) {
        Set<Object2IntMap.Entry<Holder<Enchantment>>> currentEnchantments = ((ItemEnchantments) currentItemStack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)).entrySet();
        Set<Object2IntMap.Entry<Holder<Enchantment>>> newEnchantments = ((ItemEnchantments) newItemStack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)).entrySet();
        if (newEnchantments.size() != currentEnchantments.size()) {
            return newEnchantments.size() > currentEnchantments.size();
        }
        int newDamageValue = newItemStack.getDamageValue();
        int currentDamageValue = currentItemStack.getDamageValue();
        return newDamageValue != currentDamageValue ? newDamageValue < currentDamageValue : newItemStack.has(DataComponents.CUSTOM_NAME) && !currentItemStack.has(DataComponents.CUSTOM_NAME);
    }

    public boolean canHoldItem(final ItemStack itemStack) {
        return true;
    }

    public boolean wantsToPickUp(final ServerLevel level, final ItemStack itemStack) {
        return canHoldItem(itemStack);
    }

    public TagKey<Item> getPreferredWeaponType() {
        return null;
    }

    public boolean removeWhenFarAway(final double distSqr) {
        return true;
    }

    public boolean requiresCustomPersistence() {
        return isPassenger() || isLeashed();
    }

    @Override // net.minecraft.world.entity.Entity
    public void checkDespawn() {
        if (level().getDifficulty() == Difficulty.PEACEFUL && !getType().isAllowedInPeaceful()) {
            discard();
            return;
        }
        boolean isPersistent = isPersistenceRequired() || requiresCustomPersistence();
        Entity player = level().getNearestPlayer(this, -1.0d);
        if (player != null) {
            double distSqr = player.distanceToSqr(this);
            int instantDespawnDistance = getType().getCategory().getDespawnDistance();
            int despawnDistanceSqr = instantDespawnDistance * instantDespawnDistance;
            if (!isPersistent && distSqr > despawnDistanceSqr && removeWhenFarAway(distSqr)) {
                discard();
            }
            int noDespawnDistance = getType().getCategory().getNoDespawnDistance();
            int noDespawnDistanceSqr = noDespawnDistance * noDespawnDistance;
            if (!isPersistent && this.noActionTime > 600 && this.random.nextInt(800) == 0 && distSqr > noDespawnDistanceSqr && removeWhenFarAway(distSqr)) {
                discard();
            } else if (distSqr < noDespawnDistanceSqr) {
                this.noActionTime = 0;
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected final void serverAiStep() {
        this.noActionTime++;
        ProfilerFiller profiler = Profiler.get();
        profiler.push("sensing");
        this.sensing.tick();
        profiler.pop();
        int idBasedTickCount = this.tickCount + getId();
        if (idBasedTickCount % 2 == 0 || this.tickCount <= 1) {
            profiler.push("targetSelector");
            this.targetSelector.tick();
            profiler.pop();
            profiler.push("goalSelector");
            this.goalSelector.tick();
            profiler.pop();
        } else {
            profiler.push("targetSelector");
            this.targetSelector.tickRunningGoals(false);
            profiler.pop();
            profiler.push("goalSelector");
            this.goalSelector.tickRunningGoals(false);
            profiler.pop();
        }
        profiler.push("navigation");
        this.navigation.tick();
        profiler.pop();
        profiler.push("mob tick");
        customServerAiStep((ServerLevel) level());
        profiler.pop();
        profiler.push("controls");
        profiler.push("move");
        this.moveControl.tick();
        if (isLookControlActive()) {
            profiler.popPush("look");
            this.lookControl.tick();
        }
        profiler.popPush("jump");
        this.jumpControl.tick();
        profiler.pop();
        profiler.pop();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void customServerAiStep(final ServerLevel level) {
    }

    public int getMaxHeadXRot() {
        return 40;
    }

    public int getMaxHeadYRot() {
        return 75;
    }

    public void clampHeadRotationToBody() {
        float limit = getMaxHeadYRot();
        float headYRot = getYHeadRot();
        float delta = Mth.wrapDegrees(this.yBodyRot - headYRot);
        float targetDelta = Math.clamp(Mth.wrapDegrees(this.yBodyRot - headYRot), -limit, limit);
        float newHeadYRot = (headYRot + delta) - targetDelta;
        setYHeadRot(newHeadYRot);
    }

    public int getHeadRotSpeed() {
        return 10;
    }

    public void lookAt(final Entity entity, final float yMax, final float xMax) {
        double yd;
        double xd = entity.getX() - getX();
        double zd = entity.getZ() - getZ();
        if (entity instanceof LivingEntity) {
            LivingEntity mob = (LivingEntity) entity;
            yd = mob.getEyeY() - getEyeY();
        } else {
            yd = ((entity.getBoundingBox().minY + entity.getBoundingBox().maxY) / 2.0d) - getEyeY();
        }
        double sd = Math.sqrt((xd * xd) + (zd * zd));
        float yRotD = ((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f;
        float xRotD = (float) (-(Mth.atan2(yd, sd) * 57.2957763671875d));
        setXRot(rotlerp(getXRot(), xRotD, xMax));
        setYRot(rotlerp(getYRot(), yRotD, yMax));
    }

    private float rotlerp(final float a, final float b, final float max) {
        float diff = Mth.wrapDegrees(b - a);
        if (diff > max) {
            diff = max;
        }
        if (diff < (-max)) {
            diff = -max;
        }
        return a + diff;
    }

    public static boolean checkMobSpawnRules(final EntityType<? extends Mob> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        BlockPos below = pos.below();
        return EntitySpawnReason.isSpawner(spawnReason) || level.getBlockState(below).isValidSpawn(level, below, type);
    }

    public boolean checkSpawnRules(final LevelAccessor level, final EntitySpawnReason spawnReason) {
        return true;
    }

    public boolean checkSpawnObstruction(final LevelReader level) {
        return !level.containsAnyLiquid(getBoundingBox()) && level.isUnobstructed(this);
    }

    public int getMaxSpawnClusterSize() {
        return 4;
    }

    public boolean isMaxGroupSizeReached(final int groupSize) {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public int getMaxFallDistance() {
        if (getTarget() == null) {
            return getComfortableFallDistance(0.0f);
        }
        int sacrifice = ((int) (getHealth() - (getMaxHealth() * 0.33f))) - ((3 - level().getDifficulty().getId()) * 4);
        if (sacrifice < 0) {
            sacrifice = 0;
        }
        return getComfortableFallDistance(sacrifice);
    }

    public ItemStack getBodyArmorItem() {
        return getItemBySlot(EquipmentSlot.BODY);
    }

    public boolean isSaddled() {
        return hasValidEquippableItemForSlot(EquipmentSlot.SADDLE);
    }

    public boolean isWearingBodyArmor() {
        return hasValidEquippableItemForSlot(EquipmentSlot.BODY);
    }

    private boolean hasValidEquippableItemForSlot(final EquipmentSlot slot) {
        return hasItemInSlot(slot) && isEquippableInSlot(getItemBySlot(slot), slot);
    }

    public Container createEquipmentSlotContainer(final EquipmentSlot slot) {
        return new ContainerSingleItem(this) { // from class: net.minecraft.world.entity.Mob.1
            final /* synthetic */ Mob this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.ticks.ContainerSingleItem
            public ItemStack getTheItem() {
                return this.this$0.getItemBySlot(slot);
            }

            @Override // net.minecraft.world.ticks.ContainerSingleItem
            public void setTheItem(final ItemStack itemStack) {
                this.this$0.setItemSlot(slot, itemStack);
                if (!itemStack.isEmpty()) {
                    this.this$0.setGuaranteedDrop(slot);
                    this.this$0.setPersistenceRequired();
                }
            }

            @Override // net.minecraft.world.Container
            public void setChanged() {
            }

            @Override // net.minecraft.world.Container
            public boolean stillValid(final Player player) {
                return player.getVehicle() == this.this$0 || player.isWithinEntityInteractionRange(this.this$0, 4.0d);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void dropCustomDeathLoot(final ServerLevel level, final DamageSource source, final boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack itemStack = getItemBySlot(slot);
            float dropChance = this.dropChances.byEquipment(slot);
            if (dropChance != 0.0f) {
                boolean preserve = this.dropChances.isPreserved(slot);
                Entity entity = source.getEntity();
                if (entity instanceof LivingEntity) {
                    LivingEntity livingSource = (LivingEntity) entity;
                    Level level2 = level();
                    if (level2 instanceof ServerLevel) {
                        ServerLevel serverLevel = (ServerLevel) level2;
                        dropChance = EnchantmentHelper.processEquipmentDropChance(serverLevel, livingSource, source, dropChance);
                    }
                }
                if (!itemStack.isEmpty() && !EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP) && (killedByPlayer || preserve)) {
                    if (this.random.nextFloat() < dropChance) {
                        if (!preserve && itemStack.isDamageableItem()) {
                            itemStack.setDamageValue(itemStack.getMaxDamage() - this.random.nextInt(1 + this.random.nextInt(Math.max(itemStack.getMaxDamage() - 3, 1))));
                        }
                        spawnAtLocation(level, itemStack);
                        setItemSlot(slot, ItemStack.EMPTY);
                    }
                }
            }
        }
    }

    public DropChances getDropChances() {
        return this.dropChances;
    }

    public void dropPreservedEquipment(final ServerLevel level) {
        dropPreservedEquipment(level, stack -> {
            return true;
        });
    }

    public Set<EquipmentSlot> dropPreservedEquipment(final ServerLevel level, final Predicate<ItemStack> shouldDrop) {
        Set<EquipmentSlot> slotsPreventedFromDropping = new HashSet<>();
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack itemStack = getItemBySlot(slot);
            if (!itemStack.isEmpty()) {
                if (!shouldDrop.test(itemStack)) {
                    slotsPreventedFromDropping.add(slot);
                } else if (this.dropChances.isPreserved(slot)) {
                    setItemSlot(slot, ItemStack.EMPTY);
                    spawnAtLocation(level, itemStack);
                }
            }
        }
        return slotsPreventedFromDropping;
    }

    private LootParams createEquipmentParams(final ServerLevel serverLevel) {
        return new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.THIS_ENTITY, this).create(LootContextParamSets.EQUIPMENT);
    }

    public void equip(final EquipmentTable equipment) {
        equip(equipment.lootTable(), equipment.slotDropChances());
    }

    public void equip(final ResourceKey<LootTable> lootTable, final Map<EquipmentSlot, Float> dropChances) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            equip(lootTable, createEquipmentParams(serverLevel), dropChances);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        Item equip;
        if (random.nextFloat() < 0.15f * difficulty.getSpecialMultiplier()) {
            int armorType = random.nextInt(3);
            for (int i = 1; i <= 3.0f; i++) {
                if (random.nextFloat() < 0.1087f) {
                    armorType++;
                }
            }
            float partialChance = level().getDifficulty() == Difficulty.HARD ? 0.1f : 0.25f;
            boolean first = true;
            for (EquipmentSlot slot : EQUIPMENT_POPULATION_ORDER) {
                ItemStack itemStack = getItemBySlot(slot);
                if (first || random.nextFloat() >= partialChance) {
                    first = false;
                    if (itemStack.isEmpty() && (equip = getEquipmentForSlot(slot, armorType)) != null) {
                        setItemSlot(slot, new ItemStack(equip));
                    }
                } else {
                    return;
                }
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:30:0x0061  */
    /* JADX WARN: Removed duplicated region for block: B:32:0x0065  */
    /* JADX WARN: Removed duplicated region for block: B:54:0x0096  */
    /* JADX WARN: Removed duplicated region for block: B:56:0x009a  */
    /* JADX WARN: Removed duplicated region for block: B:78:0x00cb  */
    /* JADX WARN: Removed duplicated region for block: B:80:0x00cf  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static net.minecraft.world.item.Item getEquipmentForSlot(final net.minecraft.world.entity.EquipmentSlot r3, final int r4) {
        /*
            Method dump skipped, instructions count: 254
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Mob.getEquipmentForSlot(net.minecraft.world.entity.EquipmentSlot, int):net.minecraft.world.item.Item");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void populateDefaultEquipmentEnchantments(final ServerLevelAccessor level, final RandomSource random, final DifficultyInstance localDifficulty) {
        enchantSpawnedWeapon(level, random, localDifficulty);
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                enchantSpawnedArmor(level, random, slot, localDifficulty);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void enchantSpawnedWeapon(final ServerLevelAccessor level, final RandomSource random, final DifficultyInstance difficulty) {
        enchantSpawnedEquipment(level, EquipmentSlot.MAINHAND, random, 0.25f, difficulty);
    }

    protected void enchantSpawnedArmor(final ServerLevelAccessor level, final RandomSource random, final EquipmentSlot slot, final DifficultyInstance difficulty) {
        enchantSpawnedEquipment(level, slot, random, 0.5f, difficulty);
    }

    private void enchantSpawnedEquipment(final ServerLevelAccessor level, final EquipmentSlot slot, final RandomSource random, final float chance, final DifficultyInstance difficulty) {
        ItemStack itemStack = getItemBySlot(slot);
        if (!itemStack.isEmpty() && random.nextFloat() < chance * difficulty.getSpecialMultiplier()) {
            EnchantmentHelper.enchantItemFromProvider(itemStack, level.registryAccess(), VanillaEnchantmentProviders.MOB_SPAWN_EQUIPMENT, difficulty, random);
            setItemSlot(slot, itemStack);
        }
    }

    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        RandomSource random = level.getRandom();
        AttributeInstance followRange = (AttributeInstance) Objects.requireNonNull(getAttribute(Attributes.FOLLOW_RANGE));
        if (!followRange.hasModifier(RANDOM_SPAWN_BONUS_ID)) {
            followRange.addPermanentModifier(new AttributeModifier(RANDOM_SPAWN_BONUS_ID, random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.11485000000000001d), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        setLeftHanded(random.nextFloat() < 0.05f);
        return groupData;
    }

    public void setPersistenceRequired() {
        this.persistenceRequired = true;
    }

    @Override // net.minecraft.world.entity.EquipmentUser
    public void setDropChance(final EquipmentSlot slot, final float percent) {
        this.dropChances = this.dropChances.withEquipmentChance(slot, percent);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canPickUpLoot() {
        return this.canPickUpLoot;
    }

    public void setCanPickUpLoot(final boolean canPickUpLoot) {
        this.canPickUpLoot = canPickUpLoot;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return canPickUpLoot();
    }

    public boolean isPersistenceRequired() {
        return this.persistenceRequired;
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        if (!isAlive()) {
            return InteractionResult.PASS;
        }
        InteractionResult interactionResult = checkAndHandleImportantInteractions(player, hand);
        if (interactionResult.consumesAction()) {
            gameEvent(GameEvent.ENTITY_INTERACT, player);
            return interactionResult;
        }
        InteractionResult superReaction = super.interact(player, hand, location);
        if (superReaction != InteractionResult.PASS) {
            return superReaction;
        }
        InteractionResult interactionResult2 = mobInteract(player, hand);
        if (interactionResult2.consumesAction()) {
            gameEvent(GameEvent.ENTITY_INTERACT, player);
            return interactionResult2;
        }
        return InteractionResult.PASS;
    }

    private InteractionResult checkAndHandleImportantInteractions(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.is((ItemStack) Items.NAME_TAG)) {
            InteractionResult nameTagInteractionResult = itemStack.interactLivingEntity(player, this, hand);
            if (nameTagInteractionResult.consumesAction()) {
                return nameTagInteractionResult;
            }
        }
        if (itemStack.getItem() instanceof SpawnEggItem) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                Optional<Mob> offspring = SpawnEggItem.spawnOffspringFromSpawnEgg(player, this, getType(), serverLevel, position(), itemStack);
                offspring.ifPresent(mob -> {
                    onOffspringSpawnedFromEgg(player, mob);
                });
                if (offspring.isEmpty()) {
                    return InteractionResult.PASS;
                }
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }

    protected void onOffspringSpawnedFromEgg(final Player spawner, final Mob offspring) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        return InteractionResult.PASS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void usePlayerItem(final Player player, final InteractionHand hand, final ItemStack itemStack) {
        int beforeUseCount = itemStack.getCount();
        UseRemainder useRemainder = (UseRemainder) itemStack.get(DataComponents.USE_REMAINDER);
        itemStack.consume(1, player);
        if (useRemainder != null) {
            boolean hasInfiniteMaterials = player.hasInfiniteMaterials();
            Objects.requireNonNull(player);
            ItemStack newHandStack = useRemainder.convertIntoRemainder(itemStack, beforeUseCount, hasInfiniteMaterials, this::handleExtraItemsCreatedOnUse);
            player.setItemInHand(hand, newHandStack);
        }
    }

    public boolean isWithinHome() {
        return isWithinHome(blockPosition());
    }

    public boolean isWithinHome(final BlockPos pos) {
        return this.homeRadius == -1 || this.homePosition.distSqr(pos) < ((double) (this.homeRadius * this.homeRadius));
    }

    public boolean isWithinHome(final Vec3 pos) {
        return this.homeRadius == -1 || this.homePosition.distToCenterSqr(pos) < ((double) (this.homeRadius * this.homeRadius));
    }

    public void setHomeTo(final BlockPos newCenter, final int radius) {
        this.homePosition = newCenter;
        this.homeRadius = radius;
    }

    public BlockPos getHomePosition() {
        return this.homePosition;
    }

    public int getHomeRadius() {
        return this.homeRadius;
    }

    public void clearHome() {
        this.homeRadius = -1;
    }

    public boolean hasHome() {
        return this.homeRadius != -1;
    }

    public <T extends Mob> T convertTo(final EntityType<T> entityType, final ConversionParams params, final EntitySpawnReason spawnReason, final ConversionParams.AfterConversion<T> afterConversion) {
        T newMob;
        if (isRemoved() || (newMob = entityType.create(level(), spawnReason)) == null) {
            return null;
        }
        params.type().convert(this, newMob, params);
        afterConversion.finalizeConversion(newMob);
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            serverLevel.addFreshEntity(newMob);
        }
        if (params.type().shouldDiscardAfterConversion()) {
            discard();
        }
        return newMob;
    }

    public <T extends Mob> T convertTo(final EntityType<T> entityType, final ConversionParams params, final ConversionParams.AfterConversion<T> afterConversion) {
        return (T) convertTo(entityType, params, EntitySpawnReason.CONVERSION, afterConversion);
    }

    @Override // net.minecraft.world.entity.Leashable
    public Leashable.LeashData getLeashData() {
        return this.leashData;
    }

    private void resetAngularLeashMomentum() {
        if (this.leashData != null) {
            this.leashData.angularMomentum = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
    }

    @Override // net.minecraft.world.entity.Leashable
    public void setLeashData(final Leashable.LeashData leashData) {
        this.leashData = leashData;
    }

    @Override // net.minecraft.world.entity.Leashable
    public void onLeashRemoved() {
        if (getLeashData() == null) {
            clearHome();
        }
    }

    @Override // net.minecraft.world.entity.Leashable
    public void leashTooFarBehaviour() {
        super.leashTooFarBehaviour();
        this.goalSelector.disableControlFlag(Goal.Flag.MOVE);
    }

    @Override // net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return !(this instanceof Enemy);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean startRiding(final Entity entity, final boolean force, final boolean sendEventAndTriggers) {
        boolean result = super.startRiding(entity, force, sendEventAndTriggers);
        if (result && isLeashed()) {
            dropLeash();
        }
        return result;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && !isNoAi();
    }

    public void setNoAi(final boolean flag) {
        byte val = ((Byte) this.entityData.get(DATA_MOB_FLAGS_ID)).byteValue();
        this.entityData.set(DATA_MOB_FLAGS_ID, Byte.valueOf(flag ? (byte) (val | 1) : (byte) (val & (-2))));
    }

    public void setLeftHanded(final boolean flag) {
        byte val = ((Byte) this.entityData.get(DATA_MOB_FLAGS_ID)).byteValue();
        this.entityData.set(DATA_MOB_FLAGS_ID, Byte.valueOf(flag ? (byte) (val | 2) : (byte) (val & (-3))));
    }

    public void setAggressive(final boolean flag) {
        byte val = ((Byte) this.entityData.get(DATA_MOB_FLAGS_ID)).byteValue();
        this.entityData.set(DATA_MOB_FLAGS_ID, Byte.valueOf(flag ? (byte) (val | 4) : (byte) (val & (-5))));
    }

    public boolean isNoAi() {
        return (((Byte) this.entityData.get(DATA_MOB_FLAGS_ID)).byteValue() & 1) != 0;
    }

    public boolean isLeftHanded() {
        return (((Byte) this.entityData.get(DATA_MOB_FLAGS_ID)).byteValue() & 2) != 0;
    }

    public boolean isAggressive() {
        return (((Byte) this.entityData.get(DATA_MOB_FLAGS_ID)).byteValue() & 4) != 0;
    }

    public void setBaby(final boolean baby) {
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public HumanoidArm getMainArm() {
        return isLeftHanded() ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }

    public boolean isWithinMeleeAttackRange(final LivingEntity target) {
        double maxRange;
        double minRange;
        AttackRange attackRange = (AttackRange) getActiveItem().get(DataComponents.ATTACK_RANGE);
        if (attackRange == null) {
            maxRange = DEFAULT_ATTACK_REACH;
            minRange = 0.0d;
        } else {
            maxRange = attackRange.effectiveMaxRange(this);
            minRange = attackRange.effectiveMinRange(this);
        }
        AABB hitbox = target.getHitbox();
        return getAttackBoundingBox(maxRange).intersects(hitbox) && (minRange <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || !getAttackBoundingBox(minRange).intersects(hitbox));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AABB getAttackBoundingBox(final double horizontalExpansion) {
        AABB aabb;
        Entity vehicle = getVehicle();
        if (vehicle != null) {
            AABB mountAabb = vehicle.getBoundingBox();
            AABB ownAabb = getBoundingBox();
            aabb = new AABB(Math.min(ownAabb.minX, mountAabb.minX), ownAabb.minY, Math.min(ownAabb.minZ, mountAabb.minZ), Math.max(ownAabb.maxX, mountAabb.maxX), ownAabb.maxY, Math.max(ownAabb.maxZ, mountAabb.maxZ));
        } else {
            aabb = getBoundingBox();
        }
        return aabb.inflate(horizontalExpansion, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, horizontalExpansion);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        float dmg = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
        ItemStack weaponItem = getWeaponItem();
        DamageSource damageSource = weaponItem.getDamageSource(this);
        float dmg2 = EnchantmentHelper.modifyDamage(level, weaponItem, target, damageSource, dmg);
        float dmg3 = dmg2 + weaponItem.getItem().getAttackDamageBonus(target, dmg2, damageSource);
        Vec3 oldMovement = target.getDeltaMovement();
        boolean wasHurt = target.hurtServer(level, damageSource, dmg3);
        if (wasHurt) {
            causeExtraKnockback(target, getKnockback(target, damageSource), oldMovement, damageSource, dmg3, true);
            if (target instanceof LivingEntity) {
                LivingEntity livingTarget = (LivingEntity) target;
                weaponItem.hurtEnemy(livingTarget, this);
            }
            EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
            setLastHurtMob(target);
            playAttackSound();
        }
        postPiercingAttack();
        return wasHurt;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void jumpInLiquid(final List<Holder<Fluid>> fluidTypes) {
        if (getNavigation().canFloat()) {
            super.jumpInLiquid(fluidTypes);
        } else {
            addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.3d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    @VisibleForTesting
    public void removeFreeWill() {
        removeAllGoals(goal -> {
            return true;
        });
        getBrain().removeAllBehaviors();
    }

    @VisibleForTesting
    @VisibleForDebug
    public GoalSelector getGoalSelector() {
        return this.goalSelector;
    }

    public void removeAllGoals(final Predicate<Goal> predicate) {
        this.goalSelector.removeAllGoals(predicate);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void removeAfterChangingDimensions() {
        super.removeAfterChangingDimensions();
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack itemStack = getItemBySlot(slot);
            if (!itemStack.isEmpty()) {
                itemStack.setCount(0);
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return (ItemStack) SpawnEggItem.byId(getType()).map(ItemStack::new).orElse(null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void onAttributeUpdated(final Holder<Attribute> attribute) {
        super.onAttributeUpdated(attribute);
        if (attribute.is(Attributes.FOLLOW_RANGE) || attribute.is(Attributes.TEMPT_RANGE)) {
            getNavigation().updatePathfinderMaxVisitedNodes();
        }
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.util.debug.DebugValueSource
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registration) {
        registration.register(DebugSubscriptions.ENTITY_PATHS, () -> {
            Path path = getNavigation().getPath();
            if (path != null && path.debugData() != null) {
                return new DebugPathInfo(path.copy(), getNavigation().getMaxDistanceToWaypoint(), getNavigation().getStuckCountdown());
            }
            return null;
        });
        registration.register(DebugSubscriptions.GOAL_SELECTORS, () -> {
            Set<WrappedGoal> availableGoals = this.goalSelector.getAvailableGoals();
            List<DebugGoalInfo.DebugGoal> goalInfo = new ArrayList<>(availableGoals.size());
            availableGoals.forEach(goal -> {
                goalInfo.add(new DebugGoalInfo.DebugGoal(goal.getPriority(), goal.isRunning(), goal.getGoal().getClass().getSimpleName()));
            });
            return new DebugGoalInfo(goalInfo);
        });
        if (!this.brain.isBrainDead()) {
            registration.register(DebugSubscriptions.BRAINS, () -> {
                return DebugBrainDump.takeBrainDump(level, this);
            });
        }
    }

    public float chargeSpeedModifier() {
        return 1.0f;
    }

    public void swingForAttack(final InteractionHand hand) {
        SwingAnimation swingAnimation = getItemInHand(hand).getAttackAnimation();
        swing(hand, swingAnimation, false);
    }

    public void swing(final InteractionHand hand, final SwingAnimation animation) {
        swing(hand, animation, false);
    }
}
