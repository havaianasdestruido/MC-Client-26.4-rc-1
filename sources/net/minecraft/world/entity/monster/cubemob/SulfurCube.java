package net.minecraft.world.entity.monster.cubemob;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.SulfurCubeArchetype;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.SulfurCubeContent;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/SulfurCube.class */
public class SulfurCube extends AbstractCubeMob implements Bucketable, Shearable {
    public static final int SPLIT_COUNT = 2;
    public static final int MAX_SIZE = 2;
    public static final int MIN_SIZE = 1;
    public static final int PICKUP_TIMER_DURATION = 100;
    public static final double PUSH_DISTANCE_THRESHOLD = 1.2999999523162842d;
    private int pickupTimer;
    private int pushSoundCooldown;
    private boolean floatsInLiquids;
    private static final double MAX_PLAYER_PUSH_SPEED = 0.5d;
    private static final float PLAYER_PUSH_SPEED_SCALE_MULTIPLIER = 0.3f;
    private static final float VEHICLE_PUSH_SPEED_SCALE_MULTIPLIER = 0.16f;
    private static final float VERTICAL_PUSH_MULTIPLIER = 0.3f;
    private Optional<SulfurCubeArchetype.ExplosionData> explosionData;
    private SulfurCubeArchetype.KnockbackModifiers knockbackModifier;
    private SulfurCubeArchetype.SoundSettings soundSettings;
    private int fuse;
    private final List<SulfurCubeArchetype.ContactDamage> contactDamages;
    private static final boolean DEFAULT_FROM_BUCKET = false;
    private static final float HORIZONTAL_HIT_ANGLE_SCALE = 1.6f;
    private static final float VERTICAL_HIT_ANGLE_SCALE = 0.5f;
    private static final float VERTICAL_POSITION_ANGLE_SCALE = 0.8f;
    private static final float EXTRA_KNOCKBACK_DAMPENING = 0.25f;
    private final Set<EnchantmentLocationBasedEffect> activeLocationDependentEffects;
    private static final EntityDataAccessor<Integer> MAX_FUSE = SynchedEntityData.defineId(SulfurCube.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(SulfurCube.class, EntityDataSerializers.BOOLEAN);
    private static final Predicate<ItemEntity> ALLOWED_ITEMS = e -> {
        return !e.hasPickUpDelay() && e.isAlive() && isSwallowableItem(e.getItem());
    };

    public SulfurCube(final EntityType<? extends SulfurCube> type, final Level level) {
        super(type, level);
        this.pickupTimer = 0;
        this.pushSoundCooldown = 0;
        this.floatsInLiquids = false;
        this.explosionData = Optional.empty();
        this.knockbackModifier = SulfurCubeArchetype.DEFAULT_KNOCKBACK_MODIFIERS;
        this.soundSettings = SulfurCubeArchetype.DEFAULT_SOUND_SETTINGS;
        this.fuse = -1;
        this.contactDamages = new ArrayList();
        this.activeLocationDependentEffects = new HashSet();
        this.lookControl = new SulfurCubeLookControl(this);
        this.moveControl = new SulfurCubeMobMoveControl(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(FROM_BUCKET, false);
        entityData.define(MAX_FUSE, -1);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(2, new SulfurCubeTemptGoal(this, 1.0d, itemStack -> {
            return isBaby() ? itemStack.is((TagKey) ItemTags.SULFUR_CUBE_FOOD) : isSwallowableItem(itemStack);
        }, false, 1.0d));
        this.goalSelector.addGoal(3, new SulfurCubeSearchForItemsGoal(this, this));
    }

    @Override // net.minecraft.world.entity.Bucketable
    public boolean fromBucket() {
        return ((Boolean) this.entityData.get(FROM_BUCKET)).booleanValue();
    }

    public int getFuse() {
        return this.fuse;
    }

    public boolean isPrimed() {
        return getFuse() >= 0;
    }

    private void setFuse(final int fuse) {
        this.fuse = fuse;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (MAX_FUSE.equals(accessor)) {
            setFuse(((Integer) this.entityData.get(MAX_FUSE)).intValue());
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.Bucketable
    public void setFromBucket(final boolean fromBucket) {
        this.entityData.set(FROM_BUCKET, Boolean.valueOf(fromBucket));
    }

    @Override // net.minecraft.world.entity.Bucketable
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_SULFUR_CUBE;
    }

    @Override // net.minecraft.world.entity.Bucketable
    public void saveToBucketTag(final ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        bucket.copyFrom(DataComponents.SULFUR_CUBE_CONTENT, this);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
            tag.putInt("age", getAge());
            tag.putBoolean("age_locked", isAgeLocked());
        });
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canBreatheUnderwater() {
        return hasBodyItem() || super.canBreatheUnderwater();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void travelInFluid(final Vec3 input) {
        super.travelInFluid(input);
        if (!hasBodyItem() || !this.floatsInLiquids) {
            return;
        }
        float vibeAmount = 0.2f * Mth.sin(this.tickCount * 0.4f);
        double immersion = (getFluidHeight(isInWater() ? FluidTags.WATER : FluidTags.LAVA) - getFluidJumpThreshold()) + vibeAmount;
        if (immersion > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, Math.min(1.0d, immersion) * 0.03999999910593033d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public double getFluidJumpThreshold() {
        return getBbHeight() * 0.2d;
    }

    @Override // net.minecraft.world.entity.Bucketable
    public void loadFromBucketTag(final CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        setAge(tag.getIntOr("age", 0));
        setAgeLocked(tag.getBooleanOr("age_locked", false));
    }

    @Override // net.minecraft.world.entity.Bucketable
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.SULFUR_CUBE_BUCKET);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected void addTargetingGoals() {
    }

    @Override // net.minecraft.world.entity.Entity
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected boolean canDealDamage() {
        return false;
    }

    public static boolean checkSulfurCubeSpawnRules(final EntityType<SulfurCube> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return true;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || hasBodyItem() || fromBucket();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return hasBodyItem();
    }

    /* JADX WARN: Code restructure failed: missing block: B:13:0x0039, code lost:
        if (r0.isOnFire() != false) goto L16;
     */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean hurtServer(final net.minecraft.server.level.ServerLevel r6, final net.minecraft.world.damagesource.DamageSource r7, final float r8) {
        /*
            r5 = this;
            r0 = r5
            boolean r0 = r0.hasBodyItem()
            if (r0 == 0) goto L72
            r0 = r5
            boolean r0 = r0.canExplode()
            if (r0 == 0) goto L55
            r0 = r5
            boolean r0 = r0.isPrimed()
            if (r0 != 0) goto L55
            r0 = r7
            net.minecraft.world.entity.Entity r0 = r0.getDirectEntity()
            r9 = r0
            r0 = r7
            net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType> r1 = net.minecraft.tags.DamageTypeTags.IS_FIRE
            boolean r0 = r0.is(r1)
            if (r0 != 0) goto L3c
            r0 = r9
            boolean r0 = r0 instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow
            if (r0 == 0) goto L45
            r0 = r9
            net.minecraft.world.entity.projectile.arrow.AbstractArrow r0 = (net.minecraft.world.entity.projectile.arrow.AbstractArrow) r0
            r10 = r0
            r0 = r10
            boolean r0 = r0.isOnFire()
            if (r0 == 0) goto L45
        L3c:
            r0 = r5
            r1 = 0
            boolean r0 = r0.primeTime(r1)
            goto L55
        L45:
            r0 = r7
            net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType> r1 = net.minecraft.tags.DamageTypeTags.IS_EXPLOSION
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L55
            r0 = r5
            r1 = 1
            boolean r0 = r0.primeTime(r1)
        L55:
            r0 = r7
            net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType> r1 = net.minecraft.tags.DamageTypeTags.SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L72
            r0 = r7
            net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType> r1 = net.minecraft.tags.DamageTypeTags.NO_KNOCKBACK
            boolean r0 = r0.is(r1)
            if (r0 != 0) goto L70
            r0 = r5
            r1 = r7
            r2 = r8
            r3 = 1
            r0.dealDefaultKnockback(r1, r2, r3)
        L70:
            r0 = 1
            return r0
        L72:
            r0 = r5
            r1 = r6
            r2 = r7
            r3 = r8
            boolean r0 = super.hurtServer(r1, r2, r3)
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.monster.cubemob.SulfurCube.hurtServer(net.minecraft.server.level.ServerLevel, net.minecraft.world.damagesource.DamageSource, float):boolean");
    }

    public boolean hasBodyItem() {
        return !getItemBySlot(EquipmentSlot.BODY).isEmpty();
    }

    public boolean canExplode() {
        return this.explosionData.isPresent() && isAlive() && !isPrimed();
    }

    @VisibleForTesting
    public List<SulfurCubeArchetype> matchingArchetypes(final ItemStack stack) {
        return (List) level().registryAccess().lookupOrThrow((ResourceKey) Registries.SULFUR_CUBE_ARCHETYPE).stream().filter(arch -> {
            return stack.is((HolderSet) arch.items());
        }).collect(Collectors.toCollection(ArrayList::new));
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        tickFuse();
        primeWhenOnPoweredPosition();
        super.tick();
    }

    private void tickFuse() {
        if (this.fuse > 0) {
            this.fuse--;
        }
        if (!this.explosionData.isEmpty() && this.fuse == 0) {
            dropLeash();
            this.dead = true;
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                if (((Boolean) level2.getGameRules().get(GameRules.TNT_EXPLODES)).booleanValue()) {
                    Level.ExplosionInteraction explosionInteraction = ((Boolean) level2.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE;
                    level2.explode(this, Explosion.getDefaultDamageSource(level(), this), getPortalCooldown() > 0 ? PrimedTnt.USED_PORTAL_DAMAGE_CALCULATOR : null, getX(), getY(0.0625d), getZ(), this.explosionData.get().power(), this.explosionData.get().causesFire(), explosionInteraction);
                }
                triggerOnDeathMobEffects(level2, Entity.RemovalReason.KILLED);
            }
            discard();
        }
    }

    private void primeWhenOnPoweredPosition() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (canExplode()) {
                BlockPos here = BlockPos.containing(position());
                if (level2.getBestOwnOrNeighbourSignal(here) != 0) {
                    primeTime(false);
                }
            }
        }
    }

    public boolean primeTime(final boolean imminent) {
        if (this.explosionData.isEmpty() || !isAlive()) {
            return false;
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (!((Boolean) serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)).booleanValue() || isPrimed()) {
                return false;
            }
            int fuse = this.explosionData.get().fuse();
            int fuseTime = imminent ? PrimedTnt.getRandomShortFuse(fuse, getRandom()) : fuse;
            setPermanentlyInvulnerable(true);
            setFuse(fuseTime);
            this.entityData.set(MAX_FUSE, Integer.valueOf(fuseTime));
            makeSound(SoundEvents.TNT_PRIMED);
            gameEvent(GameEvent.PRIME_FUSE);
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void onChangedBlock(final ServerLevel level, final BlockPos pos) {
        super.onChangedBlock(level, pos);
        ItemStack item = getItemBySlot(EquipmentSlot.BODY);
        List<SulfurCubeArchetype> currentArchetypes = matchingArchetypes(item);
        EnchantedItemInUse itemInUse = new EnchantedItemInUse(item, EquipmentSlot.BODY, this);
        for (SulfurCubeArchetype archetype : currentArchetypes) {
            for (ConditionalEffect<EnchantmentLocationBasedEffect> effect : archetype.locationBasedEffects()) {
                boolean active = this.activeLocationDependentEffects.contains(effect.effect());
                LootContext context = getContext(level, active);
                if (effect.matches(context)) {
                    effect.effect().onChangedBlock(level, 1, itemInUse, this, position(), !active);
                    if (!active) {
                        this.activeLocationDependentEffects.add(effect.effect());
                    }
                } else if (active) {
                    effect.effect().onDeactivated(itemInUse, this, position(), 1);
                    this.activeLocationDependentEffects.remove(effect.effect());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        super.customServerAiStep(level);
        if (this.pickupTimer > 0) {
            this.pickupTimer--;
        }
        if (this.pushSoundCooldown > 0) {
            this.pushSoundCooldown--;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public Map<EquipmentSlot, ItemStack> collectEquipmentChanges(final Map<EquipmentSlot, ItemStack> lastEquipmentItems) {
        ItemStack previous = lastEquipmentItems.get(EquipmentSlot.BODY);
        ItemStack current = getItemBySlot(EquipmentSlot.BODY);
        if (equipmentHasChanged(previous, current)) {
            if (!current.isEmpty()) {
                removeAllGoals(g -> {
                    return true;
                });
                setSpeed(0.0f);
            } else {
                registerGoals();
            }
            List<SulfurCubeArchetype> previousArchetypes = matchingArchetypes(previous);
            List<SulfurCubeArchetype> currentArchetypes = matchingArchetypes(current);
            for (SulfurCubeArchetype archetype : previousArchetypes) {
                for (SulfurCubeArchetype.AttributeEntry mod : archetype.attributeModifiers()) {
                    AttributeInstance attr = getAttribute(mod.attribute());
                    if (attr != null) {
                        attr.removeModifier(mod.modifier());
                    }
                }
            }
            this.floatsInLiquids = false;
            this.explosionData = Optional.empty();
            this.contactDamages.clear();
            this.knockbackModifier = SulfurCubeArchetype.DEFAULT_KNOCKBACK_MODIFIERS;
            this.soundSettings = SulfurCubeArchetype.DEFAULT_SOUND_SETTINGS;
            for (SulfurCubeArchetype archetype2 : currentArchetypes) {
                if (archetype2.buoyant()) {
                    this.floatsInLiquids = true;
                }
                if (archetype2.explosion().isPresent()) {
                    this.explosionData = archetype2.explosion();
                }
                if (archetype2.contactDamage().isPresent()) {
                    this.contactDamages.add(archetype2.contactDamage().get());
                }
                this.knockbackModifier = archetype2.knockbackModifiers();
                this.soundSettings = archetype2.soundSettings();
                for (SulfurCubeArchetype.AttributeEntry mod2 : archetype2.attributeModifiers()) {
                    AttributeInstance attr2 = getAttribute(mod2.attribute());
                    if (attr2 != null) {
                        attr2.addOrUpdateTransientModifier(mod2.modifier());
                    }
                }
            }
            EnchantedItemInUse previousItemInUse = new EnchantedItemInUse(previous, EquipmentSlot.BODY, this);
            for (EnchantmentLocationBasedEffect effect : this.activeLocationDependentEffects) {
                effect.onDeactivated(previousItemInUse, this, position(), 1);
            }
            this.activeLocationDependentEffects.clear();
            EnchantedItemInUse currentItemInUse = new EnchantedItemInUse(current, EquipmentSlot.BODY, this);
            ServerLevel serverLevel = (ServerLevel) level();
            List<ConditionalEffect<EnchantmentLocationBasedEffect>> newEffects = currentArchetypes.stream().filter(a -> {
                return !previousArchetypes.contains(a);
            }).flatMap(a2 -> {
                return a2.locationBasedEffects().stream();
            }).toList();
            if (!newEffects.isEmpty()) {
                LootContext context = getContext(serverLevel, false);
                for (ConditionalEffect<EnchantmentLocationBasedEffect> effect2 : newEffects) {
                    if (effect2.matches(context)) {
                        effect2.effect().onChangedBlock(serverLevel, 1, currentItemInUse, this, position(), true);
                        this.activeLocationDependentEffects.add(effect2.effect());
                    }
                }
            }
        }
        return super.collectEquipmentChanges(lastEquipmentItems);
    }

    private LootContext getContext(final ServerLevel serverLevel, final boolean active) {
        LootParams params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.THIS_ENTITY, this).withParameter(LootContextParams.ENCHANTMENT_LEVEL, 1).withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.ENCHANTMENT_ACTIVE, Boolean.valueOf(active)).create(LootContextParamSets.ENCHANTED_LOCATION);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public float maxUpStep() {
        if (hasBodyItem()) {
            return 0.0f;
        }
        return super.maxUpStep();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public boolean omnidirectionalAirMover() {
        return hasBodyItem();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean canFreeze() {
        if (hasBodyItem()) {
            return false;
        }
        return super.canFreeze();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (isBaby()) {
            if (isFood(heldItem) && canAgeUp()) {
                int age = getAge();
                usePlayerItem(player, hand, heldItem);
                ageUp(getSpeedUpSecondsWhenFeeding(-age), true);
                playEatingSound();
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);
        } else if (isPrimed()) {
            return InteractionResult.PASS;
        } else {
            if (canExplode() && (heldItem.is((ItemStack) Items.FLINT_AND_STEEL) || heldItem.is((ItemStack) Items.FIRE_CHARGE))) {
                Level level = level();
                if (level instanceof ServerLevel) {
                    ServerLevel serverLevel = (ServerLevel) level;
                    if (!((Boolean) serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)).booleanValue()) {
                        player.sendOverlayMessage(Component.translatable("block.minecraft.tnt.disabled"));
                        return InteractionResult.PASS;
                    }
                }
                primeTime(false);
                if (heldItem.is((ItemStack) Items.FLINT_AND_STEEL)) {
                    FlintAndSteelItem.playSound(level(), blockPosition(), player.getSoundSource());
                    heldItem.hurtAndBreak(1, player, hand.asEquipmentSlot());
                } else {
                    FireChargeItem.playSound(level(), blockPosition());
                    heldItem.consume(1, player);
                }
                player.awardStat(Stats.ITEM_USED.get(heldItem.getItem()));
                return InteractionResult.SUCCESS_SERVER;
            } else if (heldItem.is((ItemStack) Items.SHEARS) && readyForShearing()) {
                Level level2 = level();
                if (level2 instanceof ServerLevel) {
                    ServerLevel level3 = (ServerLevel) level2;
                    ItemStack itemStackToShear = getItemBySlot(EquipmentSlot.BODY);
                    shear(level3, SoundSource.PLAYERS, heldItem);
                    gameEvent(GameEvent.SHEAR, player);
                    heldItem.hurtAndBreak(1, player, hand.asEquipmentSlot());
                    CriteriaTriggers.PLAYER_SHEARED_EQUIPMENT.trigger((ServerPlayer) player, itemStackToShear, this);
                }
                return InteractionResult.SUCCESS;
            } else if (isSwallowableItem(heldItem)) {
                boolean itWorked = equipItem(heldItem);
                if (itWorked) {
                    heldItem.consume(1, player);
                    gameEvent(GameEvent.ENTITY_INTERACT);
                }
                return itWorked ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
            } else {
                return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
            }
        }
    }

    public boolean equipItem(final ItemStack heldItem) {
        if (isBaby() || isPrimed()) {
            return false;
        }
        if (hasBodyItem()) {
            if (heldItem.is((ItemStack) getItemBySlot(EquipmentSlot.BODY).getItem())) {
                return false;
            }
            Vec3 equipmentSpawnOffset = getAttachments().getAverage(EntityAttachment.PASSENGER);
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                spawnAtLocation(serverLevel, getItemBySlot(EquipmentSlot.BODY), equipmentSpawnOffset);
            }
        }
        if (!level().isClientSide()) {
            ItemStack swallowedItem = getItemBySlot(EquipmentSlot.BODY);
            setItemSlotAndDropWhenKilled(EquipmentSlot.BODY, heldItem.copyWithCount(1));
            if (!swallowedItem.isEmpty()) {
                Map<EquipmentSlot, ItemStack> lastEquipmentItems = Util.makeEnumMap(EquipmentSlot.class, slot -> {
                    return ItemStack.EMPTY;
                });
                lastEquipmentItems.put(EquipmentSlot.BODY, swallowedItem);
                collectEquipmentChanges(lastEquipmentItems);
            }
        }
        playSound(getAbsorbSound());
        return true;
    }

    private void applyContactDamage(final Entity entity) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            for (SulfurCubeArchetype.ContactDamage damage : this.contactDamages) {
                Entity damageSource = (damage.attributeToSource() || (entity instanceof Player)) ? this : null;
                entity.hurtServer(serverLevel, new DamageSource(damage.damageType(), damageSource), damage.amount().sample(getRandom()));
            }
        }
    }

    protected void playEatingSound() {
        makeSound(SoundEvents.SULFUR_CUBE_SMALL_EAT);
    }

    @Override // net.minecraft.world.entity.Bucketable
    public boolean canBePickedUpWithBucket(final ItemStack itemStack) {
        return itemStack.getItem() == Items.BUCKET;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EquipmentSlot getEquipmentSlotForItem(final ItemStack itemStack) {
        if (isSwallowableItem(itemStack)) {
            return EquipmentSlot.BODY;
        }
        return super.getEquipmentSlotForItem(itemStack);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isEquippableInSlot(final ItemStack itemStack, final EquipmentSlot slot) {
        if (slot == EquipmentSlot.BODY) {
            return isSwallowableItem(itemStack);
        }
        return super.isEquippableInSlot(itemStack, slot);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        if (isTiny()) {
            return SoundEvents.SULFUR_CUBE_SMALL_HURT;
        }
        return SoundEvents.SULFUR_CUBE_HURT;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        if (isTiny()) {
            return SoundEvents.SULFUR_CUBE_SMALL_DEATH;
        }
        return SoundEvents.SULFUR_CUBE_DEATH;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected SoundEvent getSquishSound() {
        if (isTiny()) {
            return SoundEvents.SULFUR_CUBE_SMALL_SQUISH;
        }
        if (hasBodyItem()) {
            return SoundEvents.SULFUR_CUBE_BOUNCE;
        }
        return SoundEvents.SULFUR_CUBE_SQUISH;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected SoundEvent getJumpSound() {
        return isTiny() ? SoundEvents.SULFUR_CUBE_SMALL_JUMP : SoundEvents.SULFUR_CUBE_JUMP;
    }

    private SoundEvent getAbsorbSound() {
        return SoundEvents.SULFUR_CUBE_ABSORB;
    }

    private SoundEvent getEjectSound() {
        return SoundEvents.SULFUR_CUBE_EJECT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        if (!hasBodyItem()) {
            super.playStepSound(pos, blockState);
        }
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected ParticleOptions getParticleType() {
        return ParticleTypes.SULFUR_CUBE_GOO;
    }

    public static AttributeSupplier.Builder createSulfurCubeAttributes() {
        return Mob.createMobAttributes().add(Attributes.TEMPT_RANGE, 8.0d);
    }

    @Override // net.minecraft.world.entity.Shearable
    public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool) {
        Vec3 equipmentSpawnOffset = getAttachments().getAverage(EntityAttachment.PASSENGER);
        ItemStack itemStackToShear = getItemBySlot(EquipmentSlot.BODY);
        setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
        if (spawnAtLocation(level, itemStackToShear, equipmentSpawnOffset) != null) {
            playSound(getEjectSound());
            this.pickupTimer = 100;
        }
    }

    @Override // net.minecraft.world.entity.Shearable
    public boolean readyForShearing() {
        return hasBodyItem() && !isPrimed();
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/SulfurCube$SulfurCubeTemptGoal.class */
    private static class SulfurCubeTemptGoal extends TemptGoal.ForNonPathfinders {
        public SulfurCubeTemptGoal(final Mob mob, final double speedModifier, final Predicate<ItemStack> items, final boolean canScare, final double stopDistance) {
            super(mob, speedModifier, items, canScare, stopDistance);
            setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.TemptGoal.ForNonPathfinders, net.minecraft.world.entity.ai.goal.TemptGoal
        protected void stopNavigation() {
            MoveControl moveControl = this.mob.getMoveControl();
            if (moveControl instanceof AbstractCubeMob.CubeMobMoveControl) {
                AbstractCubeMob.CubeMobMoveControl cubeMobMoveControl = (AbstractCubeMob.CubeMobMoveControl) moveControl;
                cubeMobMoveControl.setWantedMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.TemptGoal.ForNonPathfinders, net.minecraft.world.entity.ai.goal.TemptGoal
        protected void navigateTowards(final Player player) {
            this.mob.lookAt(player, 10.0f, 10.0f);
            MoveControl moveControl = this.mob.getMoveControl();
            if (moveControl instanceof AbstractCubeMob.CubeMobMoveControl) {
                AbstractCubeMob.CubeMobMoveControl cubeMobMoveControl = (AbstractCubeMob.CubeMobMoveControl) moveControl;
                cubeMobMoveControl.setDirection(this.mob.getYRot(), true);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/SulfurCube$SulfurCubeSearchForItemsGoal.class */
    private class SulfurCubeSearchForItemsGoal extends Goal {
        private final SulfurCube sulfurCube;
        private ItemEntity targetItem;
        final /* synthetic */ SulfurCube this$0;

        public SulfurCubeSearchForItemsGoal(final SulfurCube this$0, final SulfurCube sulfurCube) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.LOOK));
            this.sulfurCube = sulfurCube;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.sulfurCube.isBaby() || this.sulfurCube.pickupTimer > 0) {
                return false;
            }
            this.targetItem = (ItemEntity) getServerLevel(this.sulfurCube).getNearestEntity(this.sulfurCube.level().getEntitiesOfClass(ItemEntity.class, this.sulfurCube.getBoundingBox().inflate(8.0d, 8.0d, 8.0d), SulfurCube.ALLOWED_ITEMS), this.sulfurCube.getX(), this.sulfurCube.getY(), this.sulfurCube.getZ());
            return this.targetItem != null;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.this$0.lookAt(this.targetItem, 10.0f, 10.0f);
            MoveControl moveControl = this.this$0.getMoveControl();
            if (moveControl instanceof AbstractCubeMob.CubeMobMoveControl) {
                AbstractCubeMob.CubeMobMoveControl cubeMobMoveControl = (AbstractCubeMob.CubeMobMoveControl) moveControl;
                cubeMobMoveControl.setDirection(this.this$0.getYRot(), true);
            }
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canPickUpLoot() {
        return !hasBodyItem();
    }

    private static boolean isSwallowableItem(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.SULFUR_CUBE_SWALLOWABLE);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        if (slot == EquipmentSlot.BODY) {
            return isAlive() && !isBaby();
        }
        return super.canUseSlot(slot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.BODY;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean canHoldItem(final ItemStack itemStack) {
        ItemStack heldItemStack = getItemBySlot(EquipmentSlot.BODY);
        return heldItemStack.isEmpty() && isSwallowableItem(itemStack) && !isBaby();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        ItemStack itemStack = entity.getItem();
        if (canHoldItem(itemStack) && this.pickupTimer <= 0) {
            onItemPickup(entity);
            setItemSlot(EquipmentSlot.BODY, itemStack.split(1));
            playSound(getAbsorbSound());
            setGuaranteedDrop(EquipmentSlot.BODY);
            take(entity, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public int getBaseExperienceReward(final ServerLevel level) {
        if (isBaby()) {
            return 0;
        }
        return 1 + this.random.nextInt(2);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected int getSplitCount() {
        if (isPrimed()) {
            return 0;
        }
        return 2;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected void setSpawnSize(final ServerLevelAccessor level, final DifficultyInstance difficulty) {
        if (isBaby()) {
            setSize(1, true);
        } else {
            setSize(2, true);
        }
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    public void setSize(final int size, final boolean updateHealth) {
        super.setSize(size, updateHealth);
        if (updateHealth && size == 1 && !isBaby()) {
            setBaby(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    public void setUpSplitCube(final AbstractCubeMob cubeMob, final int halfSize, final float xd, final float zd) {
        super.setUpSplitCube(cubeMob, halfSize, xd, zd);
        cubeMob.setBaby(true);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.AgeableMob
    public AbstractCubeMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        SulfurCube sulfurCube = EntityTypes.SULFUR_CUBE.create(level, EntitySpawnReason.BREEDING);
        if (sulfurCube != null) {
            sulfurCube.setSize(1, true);
        }
        return sulfurCube;
    }

    private boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.SULFUR_CUBE_FOOD);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob
    public void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (!isBaby()) {
            setSize(2, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("pickup_timer", this.pickupTimer);
        output.putBoolean("from_bucket", fromBucket());
        output.putInt(PrimedTnt.TAG_FUSE, getFuse());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        this.pickupTimer = input.getIntOr("pickup_timer", 0);
        setFromBucket(input.getBooleanOr("from_bucket", false));
        setFuse(input.getIntOr(PrimedTnt.TAG_FUSE, -1));
        this.entityData.set(MAX_FUSE, Integer.valueOf(getFuse()));
        super.readAdditionalSaveData(input);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/SulfurCube$SulfurCubeLookControl.class */
    private class SulfurCubeLookControl extends StandardLookControl {
        final /* synthetic */ SulfurCube this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private SulfurCubeLookControl(final SulfurCube this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl, net.minecraft.world.entity.ai.control.LookControl
        public void tick() {
            if (!this.this$0.hasBodyItem()) {
                super.tick();
                return;
            }
            float closeAngle = Mth.wrapDegrees90(this.this$0.getYRot());
            this.this$0.setYRot(this.this$0.getYRot() - closeAngle);
            this.this$0.setYHeadRot(this.this$0.getYRot());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/SulfurCube$SulfurCubeMobMoveControl.class */
    protected static class SulfurCubeMobMoveControl<T extends SulfurCube> extends AbstractCubeMob.CubeMobMoveControl<T> {
        public SulfurCubeMobMoveControl(final T cubeMob) {
            super(cubeMob);
        }

        @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob.CubeMobMoveControl, net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (!((SulfurCube) this.mob).hasBodyItem()) {
                super.tick();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void doPush(final Entity entity) {
        super.doPush(entity);
        applyContactDamage(entity);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.Entity
    public void playerTouch(final Player player) {
        super.playerTouch(player);
        playerPush(player);
    }

    private void playerPush(final Player player) {
        if (!hasBodyItem()) {
            return;
        }
        Entity pusher = player.isPassenger() ? player.getRootVehicle() : player;
        Vec3 cubeToPusher = position().subtract(pusher.position());
        double pusherFeetPosition = pusher.getY();
        double sulfurCubeBottomPosition = getY();
        double sulfurCubeTopPosition = sulfurCubeBottomPosition + getBbHeight();
        double pusherTopPosition = pusherFeetPosition + pusher.getBbHeight();
        if (cubeToPusher.horizontalDistance() < 1.2999999523162842d && pusherFeetPosition <= sulfurCubeTopPosition && pusherTopPosition > sulfurCubeBottomPosition) {
            double knockback = Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d - getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            Vec3 pushDirection = cubeToPusher.horizontal().normalize().scale(knockback);
            float pushSpeedScale = player.isPassenger() ? VEHICLE_PUSH_SPEED_SCALE_MULTIPLIER : 0.3f;
            double playerSpeed = player.getKnownSpeed().length() * 2.0d * pushSpeedScale;
            Vec3 pushVelocity = new Vec3(pushDirection.x, onGround() ? knockback * 0.30000001192092896d : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, pushDirection.z).scale(Math.clamp(playerSpeed, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d));
            this.needsSync = true;
            this.soundSettings.pushSound().ifPresent(pushSound -> {
                float pushSoundThreshold = this.soundSettings.pushSoundImpulseThreshold();
                if (pushVelocity.lengthSqr() > pushSoundThreshold * pushSoundThreshold && this.pushSoundCooldown <= 0) {
                    this.pushSoundCooldown = (int) (this.soundSettings.pushSoundCooldown() * 20.0f);
                    playSound((SoundEvent) pushSound.value());
                }
            });
            addDeltaMovement(pushVelocity);
            applyContactDamage(player);
        }
    }

    private Vec2 applyHorizontalHitAngleScale(final float horizontalAngleScale, final Vec2 originalAngle, final Vec3 attackerPosition, final Vec3 attackerAimDirection, final Vec3 targetCenter) {
        Vec3 attackerToTarget = targetCenter.subtract(attackerPosition).normalize();
        float angleDiff = (float) Math.atan2((attackerAimDirection.x * attackerToTarget.z) - (attackerAimDirection.z * attackerToTarget.x), (attackerAimDirection.x * attackerToTarget.x) + (attackerAimDirection.z * attackerToTarget.z));
        return originalAngle.rotate(angleDiff * horizontalAngleScale);
    }

    private Vec2 applyVerticalHitAnglePowerTransfer(final float verticalHitAngleScale, final float horizontalPower, final float verticalPower, final Vec3 attackerPosition, final Vec3 attackerAimDirection, final Vec3 targetCenteredPosition, final float targetHeight) {
        float targetHalfHeight = 0.5f * targetHeight;
        Vec3 targetTopPos = targetCenteredPosition.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, targetHalfHeight, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        Vec3 tagetBottomPos = targetCenteredPosition.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -targetHalfHeight, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        Vec3 attackerToTargetTop = targetTopPos.subtract(attackerPosition).normalize();
        Vec3 attackerToTargetBottom = tagetBottomPos.subtract(attackerPosition).normalize();
        float verticalHitAngleFactor = (float) Mth.clampedMap(attackerAimDirection.y, attackerToTargetTop.y, attackerToTargetBottom.y, -1.0d, 1.0d);
        float transferredPowerRatio = Math.abs(verticalHitAngleFactor * verticalHitAngleScale);
        if (verticalHitAngleFactor < 0.0f) {
            transferredPowerRatio = -transferredPowerRatio;
        }
        float px = horizontalPower * (1.0f - transferredPowerRatio);
        float py = verticalPower * (1.0f + transferredPowerRatio);
        return new Vec2(px, py);
    }

    private Vec2 applyVerticalPositionAnglePowerRotation(final float verticalPositionAngleScale, final float horizontalPower, final float verticalPower, final float originalHorizontalPower, final float originalVerticalPower, final Vec3 attackerFeetPosition, final Vec3 targetFeetPosition) {
        Vec3 attackerFeetToTargetFeet = targetFeetPosition.subtract(attackerFeetPosition);
        float verticalPositionAngle = (float) Math.atan2(-attackerFeetToTargetFeet.y, attackerFeetToTargetFeet.horizontalDistance());
        Vec2 powerBeforeRotation = new Vec2(horizontalPower, verticalPower);
        Vec2 rotatedPower = powerBeforeRotation.rotate((-verticalPositionAngle) * verticalPositionAngleScale);
        float horizontalRatio = originalHorizontalPower > 0.0f ? Mth.abs(rotatedPower.x) / originalHorizontalPower : 0.0f;
        float verticalRatio = originalVerticalPower > 0.0f ? Mth.abs(rotatedPower.y) / originalVerticalPower : 0.0f;
        float maxRatio = Math.max(horizontalRatio, verticalRatio);
        if (maxRatio > 1.0f) {
            rotatedPower = rotatedPower.scale(1.0f / maxRatio);
        }
        return rotatedPower;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void knockback(final double power, double xd, double zd, final DamageSource source, final float damage, final boolean comesFromEffect) {
        if (source.getEntity() == null || !hasBodyItem()) {
            super.knockback(power, xd, zd, source, damage, comesFromEffect);
            return;
        }
        float horizontalPower = this.knockbackModifier.horizontalPower();
        float verticalPower = this.knockbackModifier.verticalPower();
        Vec2 originalAngle = new Vec2((float) xd, (float) zd);
        Vec2 newAngle = applyHorizontalHitAngleScale(1.6f, originalAngle, source.getEntity().getEyePosition(), source.getEntity().getLookAngle().normalize(), getBoundingBox().getCenter());
        Vec2 newPower = applyVerticalHitAnglePowerTransfer(0.5f, horizontalPower, verticalPower, source.getEntity().getEyePosition(), source.getEntity().getLookAngle().normalize(), getBoundingBox().getCenter(), getBbHeight());
        Vec2 newPower2 = applyVerticalPositionAnglePowerRotation(0.8f, newPower.x, newPower.y, horizontalPower, verticalPower, source.getEntity().position(), position());
        float horizontalPower2 = newPower2.x;
        float verticalPower2 = newPower2.y;
        double xd2 = newAngle.x;
        double zd2 = newAngle.y;
        float powerMultiplier = Mth.sqrt(damage) * (comesFromEffect ? ((float) power) * 0.25f : 1.0f);
        float horizontalPower3 = horizontalPower2 * powerMultiplier;
        float verticalPower3 = verticalPower2 * powerMultiplier;
        double knockBackResistance = getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        float horizontalPower4 = horizontalPower3 * ((float) (1.0d - knockBackResistance));
        float verticalPower4 = verticalPower3 * ((float) (1.0d - knockBackResistance));
        this.needsSync = true;
        float horizontalPower5 = Math.clamp(horizontalPower4 * 0.4f, -128.0f, 128.0f);
        float verticalPower5 = Math.clamp(verticalPower4, -128.0f, 128.0f);
        Vec3 horizontalKnockback = new Vec3(xd2, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, zd2).normalize().scale(horizontalPower5);
        addDeltaMovement(-horizontalKnockback.x, verticalPower5 * 1.2d, -horizontalKnockback.z);
        this.soundSettings.hitSound().ifPresent(this::playSound);
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.SULFUR_CUBE_CONTENT) {
            return (T) castComponentValue(type, getSulfurCubeContent(getBodyArmorItem()));
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.SULFUR_CUBE_CONTENT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.SULFUR_CUBE_CONTENT) {
            setSulfurCubeContent((SulfurCubeContent) castComponentValue(DataComponents.SULFUR_CUBE_CONTENT, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    private static SulfurCubeContent getSulfurCubeContent(final ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return null;
        }
        return SulfurCubeContent.ofNonEmpty(itemStack);
    }

    private void setSulfurCubeContent(final SulfurCubeContent sulfurCubeContent) {
        setItemSlotAndDropWhenKilled(EquipmentSlot.BODY, sulfurCubeContent.absorbedBlockItemStack().create());
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, getBbHeight() / 2.0f, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected void setCubeMobHealth(final int actualSize) {
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(4 * actualSize);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isInvulnerableToPiercingWeapon() {
        return super.isInvulnerableToPiercingWeapon() && !isPrimed();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canBePickedFromInside() {
        return !hasBodyItem();
    }
}
