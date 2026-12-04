package net.minecraft.world.entity.animal.goat;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/goat/Goat.class */
public class Goat extends Animal {
    public static final float LONG_JUMPING_DIMENSION_SCALE_FACTOR = 0.7f;
    public static final float BABY_DEFAULT_X_HEAD_ROT = 22.5f;
    public static final float MAX_ADDED_RAMMING_X_HEAD_ROT = 30.0f;
    private static final float BABY_SCALE = 0.55f;
    private static final int ADULT_ATTACK_DAMAGE = 2;
    private static final int BABY_ATTACK_DAMAGE = 1;
    public static final int GOAT_FALL_DAMAGE_REDUCTION = 10;
    public static final double GOAT_SCREAMING_CHANCE = 0.02d;
    public static final double UNIHORN_CHANCE = 0.10000000149011612d;
    private static final boolean DEFAULT_IS_SCREAMING = false;
    private static final boolean DEFAULT_HAS_LEFT_HORN = true;
    private static final boolean DEFAULT_HAS_RIGHT_HORN = true;
    private boolean isLoweringHead;
    private int lowerHeadTick;
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.45f, 0.65f).withEyeHeight(0.59375f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.53125f, 0.0f));
    private static final Brain.Provider<Goat> BRAIN_PROVIDER = Brain.provider(List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.NEAREST_ITEMS, SensorType.NEAREST_ADULT, SensorType.HURT_BY, SensorType.FOOD_TEMPTATIONS), goat -> {
        return GoatAi.getActivities();
    });
    private static final EntityDataAccessor<Boolean> DATA_IS_SCREAMING_GOAT = SynchedEntityData.defineId(Goat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_LEFT_HORN = SynchedEntityData.defineId(Goat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_RIGHT_HORN = SynchedEntityData.defineId(Goat.class, EntityDataSerializers.BOOLEAN);

    public Goat(final EntityType<? extends Goat> type, final Level level) {
        super(type, level);
        getNavigation().setCanFloat(true);
        setPathfindingMalus(PathType.POWDER_SNOW, -1.0f);
        setPathfindingMalus(PathType.ON_TOP_OF_POWDER_SNOW, -1.0f);
    }

    public ItemStack createHorn() {
        RandomSource random = RandomSource.createThreadLocalInstance(getUUID().hashCode());
        TagKey<Instrument> key = isScreamingGoat() ? InstrumentTags.SCREAMING_GOAT_HORNS : InstrumentTags.REGULAR_GOAT_HORNS;
        return (ItemStack) level().registryAccess().lookupOrThrow((ResourceKey) Registries.INSTRUMENT).getRandomElementOf(key, random).map(instrument -> {
            return InstrumentItem.create(Items.GOAT_HORN, instrument);
        }).orElseGet(() -> {
            return new ItemStack(Items.GOAT_HORN);
        });
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Goat> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0d).add(Attributes.MOVEMENT_SPEED, 0.20000000298023224d).add(Attributes.ATTACK_DAMAGE, 2.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob
    public void ageBoundaryReached() {
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(isBaby() ? 1.0d : 2.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public int calculateFallDamage(final double fallDistance, final float damageModifier) {
        return super.calculateFallDamage(fallDistance, damageModifier) - 10;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isScreamingGoat()) {
            return SoundEvents.GOAT_SCREAMING_AMBIENT;
        }
        return SoundEvents.GOAT_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        if (isScreamingGoat()) {
            return SoundEvents.GOAT_SCREAMING_HURT;
        }
        return SoundEvents.GOAT_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        if (isScreamingGoat()) {
            return SoundEvents.GOAT_SCREAMING_DEATH;
        }
        return SoundEvents.GOAT_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.GOAT_STEP, 0.15f, 1.0f);
    }

    protected SoundEvent getMilkingSound() {
        if (isScreamingGoat()) {
            return SoundEvents.GOAT_SCREAMING_MILK;
        }
        return SoundEvents.GOAT_MILK;
    }

    /* JADX WARN: Code restructure failed: missing block: B:11:0x0041, code lost:
        if (r0.isScreamingGoat() == false) goto L12;
     */
    @Override // net.minecraft.world.entity.AgeableMob
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public net.minecraft.world.entity.animal.goat.Goat getBreedOffspring(final net.minecraft.server.level.ServerLevel r6, final net.minecraft.world.entity.AgeableMob r7) {
        /*
            r5 = this;
            net.minecraft.world.entity.EntityType<net.minecraft.world.entity.animal.goat.Goat> r0 = net.minecraft.world.entity.EntityTypes.GOAT
            r1 = r6
            net.minecraft.world.entity.EntitySpawnReason r2 = net.minecraft.world.entity.EntitySpawnReason.BREEDING
            net.minecraft.world.entity.Entity r0 = r0.create(r1, r2)
            net.minecraft.world.entity.animal.goat.Goat r0 = (net.minecraft.world.entity.animal.goat.Goat) r0
            r8 = r0
            r0 = r8
            if (r0 == 0) goto L61
            r0 = r8
            r1 = r6
            net.minecraft.util.RandomSource r1 = r1.getRandom()
            net.minecraft.world.entity.animal.goat.GoatAi.initMemories(r0, r1)
            r0 = r6
            net.minecraft.util.RandomSource r0 = r0.getRandom()
            boolean r0 = r0.nextBoolean()
            if (r0 == 0) goto L2a
            r0 = r5
            goto L2b
        L2a:
            r0 = r7
        L2b:
            r9 = r0
            r0 = r9
            boolean r0 = r0 instanceof net.minecraft.world.entity.animal.goat.Goat
            if (r0 == 0) goto L44
            r0 = r9
            net.minecraft.world.entity.animal.goat.Goat r0 = (net.minecraft.world.entity.animal.goat.Goat) r0
            r11 = r0
            r0 = r11
            boolean r0 = r0.isScreamingGoat()
            if (r0 != 0) goto L54
        L44:
            r0 = r6
            net.minecraft.util.RandomSource r0 = r0.getRandom()
            double r0 = r0.nextDouble()
            r1 = 4581421828931458171(0x3f947ae147ae147b, double:0.02)
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r0 >= 0) goto L58
        L54:
            r0 = 1
            goto L59
        L58:
            r0 = 0
        L59:
            r10 = r0
            r0 = r8
            r1 = r10
            r0.setScreamingGoat(r1)
        L61:
            r0 = r8
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.animal.goat.Goat.getBreedOffspring(net.minecraft.server.level.ServerLevel, net.minecraft.world.entity.AgeableMob):net.minecraft.world.entity.animal.goat.Goat");
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getAgeScale() {
        return isBaby() ? 0.55f : 1.0f;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Goat> getBrain() {
        return super.getBrain();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("goatBrain");
        getBrain().tick(level, this);
        profiler.pop();
        profiler.push("goatActivityUpdate");
        GoatAi.updateActivity(this);
        profiler.pop();
        super.customServerAiStep(level);
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadYRot() {
        return 15;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void setYHeadRot(final float yHeadRot) {
        int maxHeadYRot = getMaxHeadYRot();
        float deltaFromBody = Mth.degreesDifference(this.yBodyRot, yHeadRot);
        float deltaFromBodyClamped = Math.clamp(deltaFromBody, -maxHeadYRot, maxHeadYRot);
        super.setYHeadRot(this.yBodyRot + deltaFromBodyClamped);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal
    public void playEatingSound() {
        level().playSound((Entity) null, this, isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_EAT : SoundEvents.GOAT_EAT, SoundSource.NEUTRAL, 1.0f, Mth.randomBetween(level().getRandom(), 0.8f, 1.2f));
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.GOAT_FOOD);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (heldItem.is((ItemStack) Items.BUCKET) && !isBaby()) {
            player.playSound(getMilkingSound());
            ItemStack bucketOrMilkBucket = ItemUtils.createFilledResult(heldItem, player, Items.MILK_BUCKET.getDefaultInstance());
            player.setItemInHand(hand, bucketOrMilkBucket);
            return InteractionResult.SUCCESS;
        }
        InteractionResult interactionResult = super.mobInteract(player, hand);
        if (interactionResult.consumesAction() && isFood(heldItem)) {
            playEatingSound();
        }
        return interactionResult;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        RandomSource random = level.getRandom();
        GoatAi.initMemories(this, random);
        setScreamingGoat(random.nextDouble() < 0.02d);
        ageBoundaryReached();
        if (!isBaby() && random.nextFloat() < 0.10000000149011612d) {
            EntityDataAccessor<Boolean> hornToRemove = random.nextBoolean() ? DATA_HAS_LEFT_HORN : DATA_HAS_RIGHT_HORN;
            this.entityData.set(hornToRemove, false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        EntityDimensions entityDimensions = isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
        return pose == Pose.LONG_JUMPING ? entityDimensions.scale(0.7f) : entityDimensions;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("IsScreamingGoat", isScreamingGoat());
        output.putBoolean("HasLeftHorn", hasLeftHorn());
        output.putBoolean("HasRightHorn", hasRightHorn());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setScreamingGoat(input.getBooleanOr("IsScreamingGoat", false));
        this.entityData.set(DATA_HAS_LEFT_HORN, Boolean.valueOf(input.getBooleanOr("HasLeftHorn", true)));
        this.entityData.set(DATA_HAS_RIGHT_HORN, Boolean.valueOf(input.getBooleanOr("HasRightHorn", true)));
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 58) {
            this.isLoweringHead = true;
        } else if (id == 59) {
            this.isLoweringHead = false;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (this.isLoweringHead) {
            this.lowerHeadTick++;
        } else {
            this.lowerHeadTick -= 2;
        }
        this.lowerHeadTick = Math.clamp(this.lowerHeadTick, 0, 20);
        super.aiStep();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_IS_SCREAMING_GOAT, false);
        entityData.define(DATA_HAS_LEFT_HORN, true);
        entityData.define(DATA_HAS_RIGHT_HORN, true);
    }

    public boolean hasLeftHorn() {
        return ((Boolean) this.entityData.get(DATA_HAS_LEFT_HORN)).booleanValue();
    }

    public boolean hasRightHorn() {
        return ((Boolean) this.entityData.get(DATA_HAS_RIGHT_HORN)).booleanValue();
    }

    public boolean dropHorn() {
        EntityDataAccessor<Boolean> hornToDrop;
        if (isBaby()) {
            return false;
        }
        boolean hasLeft = hasLeftHorn();
        boolean hasRight = hasRightHorn();
        if (!hasLeft && !hasRight) {
            return false;
        }
        if (!hasLeft) {
            hornToDrop = DATA_HAS_RIGHT_HORN;
        } else if (!hasRight) {
            hornToDrop = DATA_HAS_LEFT_HORN;
        } else {
            hornToDrop = this.random.nextBoolean() ? DATA_HAS_LEFT_HORN : DATA_HAS_RIGHT_HORN;
        }
        this.entityData.set(hornToDrop, false);
        Vec3 bodyPosition = position();
        ItemStack item = createHorn();
        double deltaX = Mth.randomBetween(this.random, -0.2f, 0.2f);
        double deltaY = Mth.randomBetween(this.random, 0.3f, 0.7f);
        double deltaZ = Mth.randomBetween(this.random, -0.2f, 0.2f);
        ItemEntity itemEntity = new ItemEntity(level(), bodyPosition.x(), bodyPosition.y(), bodyPosition.z(), item, deltaX, deltaY, deltaZ);
        level().addFreshEntity(itemEntity);
        return true;
    }

    public boolean isScreamingGoat() {
        return ((Boolean) this.entityData.get(DATA_IS_SCREAMING_GOAT)).booleanValue();
    }

    public void setScreamingGoat(final boolean isScreamingGoat) {
        this.entityData.set(DATA_IS_SCREAMING_GOAT, Boolean.valueOf(isScreamingGoat));
    }

    public float getRammingXHeadRot() {
        float maxRammingXHeadRot = isBaby() ? 52.5f : 30.0f;
        return (this.lowerHeadTick / 20.0f) * maxRammingXHeadRot * 0.017453292f;
    }

    public static boolean checkGoatSpawnRules(final EntityType<? extends Animal> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.GOATS_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }
}
