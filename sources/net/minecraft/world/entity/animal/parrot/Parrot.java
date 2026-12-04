package net.minecraft.world.entity.animal.parrot;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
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
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowMobGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LandOnOwnersShoulderGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OfferFlowerGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/parrot/Parrot.class */
public class Parrot extends ShoulderRidingEntity {
    private static final EntityDataAccessor<Integer> DATA_VARIANT_ID = SynchedEntityData.defineId(Parrot.class, EntityDataSerializers.INT);
    private static final Predicate<Mob> PARROT_CAN_IMITATE_SOUND = new Predicate<Mob>() { // from class: net.minecraft.world.entity.animal.parrot.Parrot.1
        @Override // java.util.function.Predicate
        public boolean test(final Mob input) {
            return !input.isSilent() && Parrot.MOB_SOUND_MAP.containsKey(input.getType());
        }
    };
    private static final Map<EntityType<?>, SoundEvent> MOB_SOUND_MAP = ImmutableMap.builder().put(EntityTypes.BLAZE, SoundEvents.PARROT_IMITATE_BLAZE).put(EntityTypes.BOGGED, SoundEvents.PARROT_IMITATE_BOGGED).put(EntityTypes.BREEZE, SoundEvents.PARROT_IMITATE_BREEZE).put(EntityTypes.CAMEL_HUSK, SoundEvents.PARROT_IMITATE_CAMEL_HUSK).put(EntityTypes.CAVE_SPIDER, SoundEvents.PARROT_IMITATE_SPIDER).put(EntityTypes.CREAKING, SoundEvents.PARROT_IMITATE_CREAKING).put(EntityTypes.CREEPER, SoundEvents.PARROT_IMITATE_CREEPER).put(EntityTypes.DROWNED, SoundEvents.PARROT_IMITATE_DROWNED).put(EntityTypes.ELDER_GUARDIAN, SoundEvents.PARROT_IMITATE_ELDER_GUARDIAN).put(EntityTypes.ENDER_DRAGON, SoundEvents.PARROT_IMITATE_ENDER_DRAGON).put(EntityTypes.ENDERMITE, SoundEvents.PARROT_IMITATE_ENDERMITE).put(EntityTypes.EVOKER, SoundEvents.PARROT_IMITATE_EVOKER).put(EntityTypes.FROSTBITE, SoundEvents.PARROT_IMITATE_FROSTBITE).put(EntityTypes.GHAST, SoundEvents.PARROT_IMITATE_GHAST).put(EntityTypes.GUARDIAN, SoundEvents.PARROT_IMITATE_GUARDIAN).put(EntityTypes.HOGLIN, SoundEvents.PARROT_IMITATE_HOGLIN).put(EntityTypes.HUSK, SoundEvents.PARROT_IMITATE_HUSK).put(EntityTypes.ILLUSIONER, SoundEvents.PARROT_IMITATE_ILLUSIONER).put(EntityTypes.MAGMA_CUBE, SoundEvents.PARROT_IMITATE_MAGMA_CUBE).put(EntityTypes.PARCHED, SoundEvents.PARROT_IMITATE_PARCHED).put(EntityTypes.PHANTOM, SoundEvents.PARROT_IMITATE_PHANTOM).put(EntityTypes.PIGLIN, SoundEvents.PARROT_IMITATE_PIGLIN).put(EntityTypes.PIGLIN_BRUTE, SoundEvents.PARROT_IMITATE_PIGLIN_BRUTE).put(EntityTypes.PILLAGER, SoundEvents.PARROT_IMITATE_PILLAGER).put(EntityTypes.RAVAGER, SoundEvents.PARROT_IMITATE_RAVAGER).put(EntityTypes.SHULKER, SoundEvents.PARROT_IMITATE_SHULKER).put(EntityTypes.SILVERFISH, SoundEvents.PARROT_IMITATE_SILVERFISH).put(EntityTypes.SKELETON, SoundEvents.PARROT_IMITATE_SKELETON).put(EntityTypes.SLIME, SoundEvents.PARROT_IMITATE_SLIME).put(EntityTypes.SPIDER, SoundEvents.PARROT_IMITATE_SPIDER).put(EntityTypes.STRAY, SoundEvents.PARROT_IMITATE_STRAY).put(EntityTypes.VEX, SoundEvents.PARROT_IMITATE_VEX).put(EntityTypes.VINDICATOR, SoundEvents.PARROT_IMITATE_VINDICATOR).put(EntityTypes.WARDEN, SoundEvents.PARROT_IMITATE_WARDEN).put(EntityTypes.WITCH, SoundEvents.PARROT_IMITATE_WITCH).put(EntityTypes.WITHER, SoundEvents.PARROT_IMITATE_WITHER).put(EntityTypes.WITHER_SKELETON, SoundEvents.PARROT_IMITATE_WITHER_SKELETON).put(EntityTypes.ZOGLIN, SoundEvents.PARROT_IMITATE_ZOGLIN).put(EntityTypes.ZOMBIE, SoundEvents.PARROT_IMITATE_ZOMBIE).put(EntityTypes.ZOMBIE_HORSE, SoundEvents.PARROT_IMITATE_ZOMBIE_HORSE).put(EntityTypes.ZOMBIE_NAUTILUS, SoundEvents.PARROT_IMITATE_ZOMBIE_NAUTILUS).put(EntityTypes.ZOMBIE_VILLAGER, SoundEvents.PARROT_IMITATE_ZOMBIE_VILLAGER).build();
    public float flap;
    public float flapSpeed;
    public float oFlapSpeed;
    public float oFlap;
    private float flapping;
    private float nextFlap;
    private boolean partyParrot;
    private BlockPos jukebox;

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/parrot/Parrot$Variant.class */
    public enum Variant implements StringRepresentable {
        RED_BLUE(0, "red_blue"),
        BLUE(1, "blue"),
        GREEN(2, "green"),
        YELLOW_BLUE(3, "yellow_blue"),
        GRAY(4, "gray");
        
        private final int id;
        private final String name;
        public static final Variant DEFAULT = RED_BLUE;
        public static final EnumStreamCodec<Variant> STREAM_CODEC = ByteBufCodecs.enumCodec(Variant.class, (v0) -> {
            return v0.getId();
        }, ByIdMap.OutOfBoundsStrategy.CLAMP);
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        @Deprecated
        public static final Codec<Variant> LEGACY_CODEC = Codec.INT.xmap((v0) -> {
            return byId(v0);
        }, (v0) -> {
            return v0.getId();
        });

        Variant(final int id, final String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return this.id;
        }

        public static Variant byId(final int id) {
            return STREAM_CODEC.byId(id);
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }

    public Parrot(final EntityType<? extends Parrot> type, final Level level) {
        super(type, level);
        this.flapping = 1.0f;
        this.nextFlap = 1.0f;
        this.moveControl = new FlyingMoveControl(this, 10, false);
        setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0f);
        setPathfindingMalus(PathType.FIRE, -1.0f);
        setPathfindingMalus(PathType.AVOID_IN_AIR, -1.0f);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        setVariant((Variant) Util.getRandom(Variant.values(), level.getRandom()));
        if (groupData == null) {
            groupData = new AgeableMob.AgeableMobGroupData(false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public boolean canBeABaby() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new TamableAnimal.TamableAnimalPanicGoal(this, 1.25d));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.0d, 5.0f, 1.0f));
        this.goalSelector.addGoal(2, new ParrotWanderGoal(this, 1.0d));
        this.goalSelector.addGoal(3, new LandOnOwnersShoulderGoal(this));
        this.goalSelector.addGoal(3, new FollowMobGoal(this, 1.0d, 3.0f, 7.0f));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 6.0d).add(Attributes.FLYING_SPEED, 0.4000000059604645d).add(Attributes.MOVEMENT_SPEED, 0.20000000298023224d).add(Attributes.ATTACK_DAMAGE, 3.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, level);
        flyingPathNavigation.setCanOpenDoors(false);
        flyingPathNavigation.setCanFloat(true);
        return flyingPathNavigation;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (this.jukebox == null || !this.jukebox.closerToCenterThan(position(), 3.46d) || !level().getBlockState(this.jukebox).is((BlockState) Blocks.JUKEBOX)) {
            this.partyParrot = false;
            this.jukebox = null;
        }
        if (level().getRandom().nextInt(OfferFlowerGoal.OFFER_TICKS) == 0) {
            imitateNearbyMobs(level(), this);
        }
        super.aiStep();
        calculateFlapping();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void setRecordPlayingNearby(final BlockPos jukebox, final boolean isPlaying) {
        this.jukebox = jukebox;
        this.partyParrot = isPlaying;
    }

    public boolean isPartyParrot() {
        return this.partyParrot;
    }

    private void calculateFlapping() {
        this.oFlap = this.flap;
        this.oFlapSpeed = this.flapSpeed;
        this.flapSpeed += ((onGround() || isPassenger()) ? -1 : 4) * 0.3f;
        this.flapSpeed = Math.clamp(this.flapSpeed, 0.0f, 1.0f);
        if (!onGround() && this.flapping < 1.0f) {
            this.flapping = 1.0f;
        }
        this.flapping *= 0.9f;
        Vec3 movement = getDeltaMovement();
        if (!onGround() && movement.y < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            setDeltaMovement(movement.multiply(1.0d, 0.6d, 1.0d));
        }
        this.flap += this.flapping * 2.0f;
    }

    public static boolean imitateNearbyMobs(final Level level, final Entity entity) {
        RandomSource random = level.getRandom();
        if (!entity.isAlive() || entity.isSilent() || random.nextInt(2) != 0) {
            return false;
        }
        List<Mob> mobsToImitate = level.getEntitiesOfClass(Mob.class, entity.getBoundingBox().inflate(20.0d), PARROT_CAN_IMITATE_SOUND);
        if (!mobsToImitate.isEmpty()) {
            Mob mob = (Mob) Util.getRandom(mobsToImitate, random);
            SoundEvent soundEvent = MOB_SOUND_MAP.get(mob.getType());
            level.playSound((Entity) null, entity.getX(), entity.getY(), entity.getZ(), soundEvent, entity.getSoundSource(), 0.7f, getPitch(random));
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (!isTame() && itemStack.is((TagKey) ItemTags.PARROT_FOOD)) {
            usePlayerItem(player, hand, itemStack);
            if (!isSilent()) {
                level().playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.PARROT_EAT, getSoundSource(), 1.0f, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f));
            }
            if (!level().isClientSide()) {
                if (this.random.nextInt(10) == 0) {
                    tame(player);
                    level().broadcastEntityEvent(this, (byte) 7);
                } else {
                    level().broadcastEntityEvent(this, (byte) 6);
                }
            }
            return InteractionResult.SUCCESS;
        } else if (itemStack.is((TagKey) ItemTags.PARROT_POISONOUS_FOOD)) {
            usePlayerItem(player, hand, itemStack);
            addEffect(new MobEffectInstance(MobEffects.POISON, 900));
            if (player.isCreative() || !isInvulnerable()) {
                hurt(damageSources().playerAttack(player), Float.MAX_VALUE);
            }
            return InteractionResult.SUCCESS;
        } else if (!isFlying() && isTame() && isOwnedBy(player)) {
            if (!level().isClientSide()) {
                setOrderedToSit(!isOrderedToSit());
            }
            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return false;
    }

    public static boolean checkParrotSpawnRules(final EntityType<Parrot> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.PARROTS_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        return false;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }

    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return getAmbient(level(), level().getRandom());
    }

    public static SoundEvent getAmbient(final Level level, final RandomSource random) {
        if (level.getDifficulty() != Difficulty.PEACEFUL && random.nextInt(1000) == 0) {
            List<SoundEvent> values = List.copyOf(MOB_SOUND_MAP.values());
            return (SoundEvent) Util.getRandom(values, random);
        }
        return SoundEvents.PARROT_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.PARROT_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.PARROT_STEP, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean isFlapping() {
        return this.flyDist > this.nextFlap;
    }

    @Override // net.minecraft.world.entity.Entity
    protected void onFlap() {
        playSound(SoundEvents.PARROT_FLY, 0.15f, 1.0f);
        this.nextFlap = this.flyDist + (this.flapSpeed / 2.0f);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getVoicePitch() {
        return getPitch(this.random);
    }

    public static float getPitch(final RandomSource random) {
        return ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f;
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isPushable() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void doPush(final Entity entity) {
        if (entity instanceof Player) {
            return;
        }
        super.doPush(entity);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableTo(level, source)) {
            return false;
        }
        setOrderedToSit(false);
        return super.hurtServer(level, source, damage);
    }

    public Variant getVariant() {
        return Variant.byId(((Integer) this.entityData.get(DATA_VARIANT_ID)).intValue());
    }

    private void setVariant(final Variant variant) {
        this.entityData.set(DATA_VARIANT_ID, Integer.valueOf(variant.id));
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.PARROT_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.PARROT_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.PARROT_VARIANT) {
            setVariant((Variant) castComponentValue(DataComponents.PARROT_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_VARIANT_ID, Integer.valueOf(Variant.DEFAULT.id));
    }

    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store(Axolotl.VARIANT_TAG, Variant.LEGACY_CODEC, getVariant());
    }

    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant((Variant) input.read(Axolotl.VARIANT_TAG, Variant.LEGACY_CODEC).orElse(Variant.DEFAULT));
    }

    public boolean isFlying() {
        return !onGround();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public boolean omnidirectionalAirMover() {
        return true;
    }

    @Override // net.minecraft.world.entity.TamableAnimal
    protected boolean canFlyToOwner() {
        return true;
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5f * getEyeHeight(), getBbWidth() * 0.4f);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/parrot/Parrot$ParrotWanderGoal.class */
    private static class ParrotWanderGoal extends WaterAvoidingRandomFlyingGoal {
        public ParrotWanderGoal(final PathfinderMob mob, final double speedModifier) {
            super(mob, speedModifier);
        }

        @Override // net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal, net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal, net.minecraft.world.entity.ai.goal.RandomStrollGoal
        protected Vec3 getPosition() {
            Vec3 pos = null;
            if (this.mob.isInWater()) {
                pos = LandRandomPos.getPos(this.mob, 15, 15);
            }
            if (this.mob.getRandom().nextFloat() >= this.probability) {
                pos = getTreePos();
            }
            return pos == null ? super.getPosition() : pos;
        }

        private Vec3 getTreePos() {
            BlockPos mobPos = this.mob.blockPosition();
            BlockPos.MutableBlockPos abovePos = new BlockPos.MutableBlockPos();
            BlockPos.MutableBlockPos belowPos = new BlockPos.MutableBlockPos();
            Iterable<BlockPos> between = BlockPos.betweenClosed(Mth.floor(this.mob.getX() - 3.0d), Mth.floor(this.mob.getY() - 6.0d), Mth.floor(this.mob.getZ() - 3.0d), Mth.floor(this.mob.getX() + 3.0d), Mth.floor(this.mob.getY() + 6.0d), Mth.floor(this.mob.getZ() + 3.0d));
            for (BlockPos pos : between) {
                if (!mobPos.equals(pos)) {
                    BlockState state = this.mob.level().getBlockState(belowPos.setWithOffset(pos, Direction.DOWN));
                    boolean canSitOn = (state.getBlock() instanceof LeavesBlock) || state.is((TagKey) BlockTags.LOGS);
                    if (canSitOn && this.mob.level().isEmptyBlock(pos) && this.mob.level().isEmptyBlock(abovePos.setWithOffset(pos, Direction.UP))) {
                        return Vec3.atBottomCenterOf(pos);
                    }
                }
            }
            return null;
        }
    }
}
