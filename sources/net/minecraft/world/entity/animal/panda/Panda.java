package net.minecraft.world.entity.animal.panda;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OfferFlowerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda.class */
public class Panda extends Animal {
    private static final EntityDataAccessor<Integer> UNHAPPY_COUNTER = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SNEEZE_COUNTER = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EAT_COUNTER = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> MAIN_GENE_ID = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> HIDDEN_GENE_ID = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_ID_FLAGS = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.BYTE);
    private static final TargetingConditions BREED_TARGETING = TargetingConditions.forNonCombat().range(8.0d);
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.PANDA.getDimensions().scale(0.5f).withEyeHeight(0.28125f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.5625f, 0.0f));
    private static final int FLAG_SNEEZE = 2;
    private static final int FLAG_ROLL = 4;
    private static final int FLAG_SIT = 8;
    private static final int FLAG_ON_BACK = 16;
    private static final int EAT_TICK_INTERVAL = 5;
    public static final int TOTAL_ROLL_STEPS = 32;
    private static final int TOTAL_UNHAPPY_TIME = 32;
    private boolean gotBamboo;
    private boolean didBite;
    public int rollCounter;
    private Vec3 rollDelta;
    private float sitAmount;
    private float sitAmountO;
    private float onBackAmount;
    private float onBackAmountO;
    private float rollAmount;
    private float rollAmountO;
    private PandaLookAtPlayerGoal lookAtPlayerGoal;

    public Panda(final EntityType<? extends Panda> type, final Level level) {
        super(type, level);
        this.moveControl = new PandaMoveControl(this);
        if (!isBaby()) {
            setCanPickUpLoot(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND && canPickUpLoot();
    }

    public int getUnhappyCounter() {
        return ((Integer) this.entityData.get(UNHAPPY_COUNTER)).intValue();
    }

    public void setUnhappyCounter(final int value) {
        this.entityData.set(UNHAPPY_COUNTER, Integer.valueOf(value));
    }

    public boolean isSneezing() {
        return getFlag(2);
    }

    public boolean isSitting() {
        return getFlag(8);
    }

    public void sit(final boolean value) {
        setFlag(8, value);
    }

    public boolean isOnBack() {
        return getFlag(16);
    }

    public void setOnBack(final boolean value) {
        setFlag(16, value);
    }

    public boolean isEating() {
        return ((Integer) this.entityData.get(EAT_COUNTER)).intValue() > 0;
    }

    public void eat(final boolean value) {
        this.entityData.set(EAT_COUNTER, Integer.valueOf(value ? 1 : 0));
    }

    private int getEatCounter() {
        return ((Integer) this.entityData.get(EAT_COUNTER)).intValue();
    }

    private void setEatCounter(final int value) {
        this.entityData.set(EAT_COUNTER, Integer.valueOf(value));
    }

    public void sneeze(final boolean value) {
        setFlag(2, value);
        if (!value) {
            setSneezeCounter(0);
        }
    }

    public int getSneezeCounter() {
        return ((Integer) this.entityData.get(SNEEZE_COUNTER)).intValue();
    }

    public void setSneezeCounter(final int value) {
        this.entityData.set(SNEEZE_COUNTER, Integer.valueOf(value));
    }

    public Gene getMainGene() {
        return Gene.byId(((Byte) this.entityData.get(MAIN_GENE_ID)).byteValue());
    }

    public void setMainGene(Gene gene) {
        if (gene.getId() > 6) {
            gene = Gene.getRandom(this.random);
        }
        this.entityData.set(MAIN_GENE_ID, Byte.valueOf((byte) gene.getId()));
    }

    public Gene getHiddenGene() {
        return Gene.byId(((Byte) this.entityData.get(HIDDEN_GENE_ID)).byteValue());
    }

    public void setHiddenGene(Gene gene) {
        if (gene.getId() > 6) {
            gene = Gene.getRandom(this.random);
        }
        this.entityData.set(HIDDEN_GENE_ID, Byte.valueOf((byte) gene.getId()));
    }

    public boolean isRolling() {
        return getFlag(4);
    }

    public void roll(final boolean value) {
        setFlag(4, value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(UNHAPPY_COUNTER, 0);
        entityData.define(SNEEZE_COUNTER, 0);
        entityData.define(MAIN_GENE_ID, (byte) 0);
        entityData.define(HIDDEN_GENE_ID, (byte) 0);
        entityData.define(DATA_ID_FLAGS, (byte) 0);
        entityData.define(EAT_COUNTER, 0);
    }

    private boolean getFlag(final int flag) {
        return (((Byte) this.entityData.get(DATA_ID_FLAGS)).byteValue() & flag) != 0;
    }

    private void setFlag(final int flag, final boolean value) {
        byte current = ((Byte) this.entityData.get(DATA_ID_FLAGS)).byteValue();
        if (value) {
            this.entityData.set(DATA_ID_FLAGS, Byte.valueOf((byte) (current | flag)));
        } else {
            this.entityData.set(DATA_ID_FLAGS, Byte.valueOf((byte) (current & (flag ^ (-1)))));
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("MainGene", Gene.CODEC, getMainGene());
        output.store("HiddenGene", Gene.CODEC, getHiddenGene());
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setMainGene((Gene) input.read("MainGene", Gene.CODEC).orElse(Gene.NORMAL));
        setHiddenGene((Gene) input.read("HiddenGene", Gene.CODEC).orElse(Gene.NORMAL));
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Panda baby = EntityTypes.PANDA.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            if (partner instanceof Panda) {
                Panda partnerPanda = (Panda) partner;
                baby.setGeneFromParents(this, partnerPanda);
            }
            baby.setAttributes();
        }
        return baby;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new PandaPanicGoal(this, 2.0d));
        this.goalSelector.addGoal(2, new PandaBreedGoal(this, 1.0d));
        this.goalSelector.addGoal(3, new PandaAttackGoal(this, 1.2000000476837158d, true));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.0d, i -> {
            return i.is((TagKey) ItemTags.PANDA_FOOD);
        }, false));
        this.goalSelector.addGoal(6, new PandaAvoidGoal(this, Player.class, 8.0f, 2.0d, 2.0d));
        this.goalSelector.addGoal(6, new PandaAvoidGoal(this, Monster.class, 4.0f, 2.0d, 2.0d));
        this.goalSelector.addGoal(7, new PandaSitGoal(this));
        this.goalSelector.addGoal(8, new PandaLieOnBackGoal(this));
        this.goalSelector.addGoal(8, new PandaSneezeGoal(this));
        this.lookAtPlayerGoal = new PandaLookAtPlayerGoal(this, Player.class, 6.0f);
        this.goalSelector.addGoal(9, this.lookAtPlayerGoal);
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(12, new PandaRollGoal(this));
        this.goalSelector.addGoal(13, new FollowParentGoal(this, 1.25d));
        this.goalSelector.addGoal(14, new WaterAvoidingRandomStrollGoal(this, 1.0d));
        this.targetSelector.addGoal(1, new PandaHurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.15000000596046448d).add(Attributes.ATTACK_DAMAGE, 6.0d);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$Gene.class */
    public enum Gene implements StringRepresentable {
        NORMAL(0, "normal", false),
        LAZY(1, "lazy", false),
        WORRIED(2, "worried", false),
        PLAYFUL(3, "playful", false),
        BROWN(4, "brown", true),
        WEAK(5, "weak", true),
        AGGRESSIVE(6, "aggressive", false);
        
        public static final Codec<Gene> CODEC = StringRepresentable.fromEnum(Gene::values);
        private static final IntFunction<Gene> BY_ID = ByIdMap.continuous((v0) -> {
            return v0.getId();
        }, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        private static final int MAX_GENE = 6;
        private final int id;
        private final String name;
        private final boolean isRecessive;

        Gene(final int id, final String name, final boolean isRecessive) {
            this.id = id;
            this.name = name;
            this.isRecessive = isRecessive;
        }

        public int getId() {
            return this.id;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public boolean isRecessive() {
            return this.isRecessive;
        }

        private static Gene getVariantFromGenes(final Gene mainGene, final Gene hiddenGene) {
            if (mainGene.isRecessive()) {
                if (mainGene == hiddenGene) {
                    return mainGene;
                }
                return NORMAL;
            }
            return mainGene;
        }

        public static Gene byId(final int id) {
            return BY_ID.apply(id);
        }

        public static Gene getRandom(final RandomSource random) {
            int nextInt = random.nextInt(16);
            if (nextInt == 0) {
                return LAZY;
            }
            if (nextInt == 1) {
                return WORRIED;
            }
            if (nextInt == 2) {
                return PLAYFUL;
            }
            if (nextInt == 4) {
                return AGGRESSIVE;
            }
            if (nextInt < 9) {
                return WEAK;
            }
            if (nextInt < 11) {
                return BROWN;
            }
            return NORMAL;
        }
    }

    public Gene getVariant() {
        return Gene.getVariantFromGenes(getMainGene(), getHiddenGene());
    }

    public boolean isLazy() {
        return getVariant() == Gene.LAZY;
    }

    public boolean isWorried() {
        return getVariant() == Gene.WORRIED;
    }

    public boolean isPlayful() {
        return getVariant() == Gene.PLAYFUL;
    }

    public boolean isBrown() {
        return getVariant() == Gene.BROWN;
    }

    public boolean isWeak() {
        return getVariant() == Gene.WEAK;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean isAggressive() {
        return getVariant() == Gene.AGGRESSIVE;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return false;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        if (!isAggressive()) {
            this.didBite = true;
        }
        return super.doHurtTarget(level, target);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void playAttackSound() {
        playSound(SoundEvents.PANDA_BITE);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (isWorried()) {
            if (level().isThundering() && !isInWater()) {
                sit(true);
                eat(false);
            } else if (!isEating()) {
                sit(false);
            }
        }
        LivingEntity target = getTarget();
        if (target == null) {
            this.gotBamboo = false;
            this.didBite = false;
        }
        if (getUnhappyCounter() > 0) {
            if (target != null) {
                lookAt(target, 90.0f, 90.0f);
            }
            if (getUnhappyCounter() == 29 || getUnhappyCounter() == 14) {
                playSound(SoundEvents.PANDA_CANT_BREED);
            }
            setUnhappyCounter(getUnhappyCounter() - 1);
        }
        if (isSneezing()) {
            setSneezeCounter(getSneezeCounter() + 1);
            if (getSneezeCounter() > 20) {
                sneeze(false);
                afterSneeze();
            } else if (getSneezeCounter() == 1) {
                playSound(SoundEvents.PANDA_PRE_SNEEZE);
            }
        }
        if (isRolling()) {
            handleRoll();
        } else {
            this.rollCounter = 0;
        }
        if (isSitting()) {
            setXRot(0.0f);
        }
        updateSitAmount();
        handleEating();
        updateOnBackAnimation();
        updateRollAmount();
    }

    public boolean isScared() {
        return isWorried() && level().isThundering();
    }

    private void handleEating() {
        if (!isEating() && isSitting() && !isScared() && !getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() && this.random.nextInt(80) == 1) {
            eat(true);
        } else if (getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() || !isSitting()) {
            eat(false);
        }
        if (isEating()) {
            addEatingParticles();
            if (!level().isClientSide() && getEatCounter() > 80 && this.random.nextInt(20) == 1) {
                if (getEatCounter() > 100 && getItemBySlot(EquipmentSlot.MAINHAND).is((TagKey) ItemTags.PANDA_EATS_FROM_GROUND)) {
                    if (!level().isClientSide()) {
                        setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                        gameEvent(GameEvent.EAT);
                    }
                    sit(false);
                }
                eat(false);
                return;
            }
            setEatCounter(getEatCounter() + 1);
        }
    }

    private void addEatingParticles() {
        if (getEatCounter() % 5 == 0) {
            playSound(SoundEvents.PANDA_EAT, 0.5f + (0.5f * this.random.nextInt(2)), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f);
            ItemStack heldItem = getItemBySlot(EquipmentSlot.MAINHAND);
            if (!heldItem.isEmpty()) {
                ItemParticleOption breakParticle = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(heldItem));
                for (int i = 0; i < 6; i++) {
                    Vec3 velocity = new Vec3((this.random.nextFloat() - 0.5d) * 0.1d, (this.random.nextFloat() * 0.1d) + 0.1d, (this.random.nextFloat() - 0.5d) * 0.1d).xRot((-getXRot()) * 0.017453292f).yRot((-getYRot()) * 0.017453292f);
                    Vec3 position = new Vec3((this.random.nextFloat() - 0.5d) * 0.8d, ((-this.random.nextFloat()) * 0.6d) - 0.3d, 1.0d + ((this.random.nextFloat() - 0.5d) * 0.4d)).yRot((-this.yBodyRot) * 0.017453292f).add(getX(), getEyeY() + 1.0d, getZ());
                    level().addParticle(breakParticle, position.x, position.y, position.z, velocity.x, velocity.y + 0.05d, velocity.z);
                }
            }
        }
    }

    private void updateSitAmount() {
        this.sitAmountO = this.sitAmount;
        if (isSitting()) {
            this.sitAmount = Math.min(1.0f, this.sitAmount + 0.15f);
        } else {
            this.sitAmount = Math.max(0.0f, this.sitAmount - 0.19f);
        }
    }

    private void updateOnBackAnimation() {
        this.onBackAmountO = this.onBackAmount;
        if (isOnBack()) {
            this.onBackAmount = Math.min(1.0f, this.onBackAmount + 0.15f);
        } else {
            this.onBackAmount = Math.max(0.0f, this.onBackAmount - 0.19f);
        }
    }

    private void updateRollAmount() {
        this.rollAmountO = this.rollAmount;
        if (isRolling()) {
            this.rollAmount = Math.min(1.0f, this.rollAmount + 0.15f);
        } else {
            this.rollAmount = Math.max(0.0f, this.rollAmount - 0.19f);
        }
    }

    public float getSitAmount(final float a) {
        return Mth.lerp(a, this.sitAmountO, this.sitAmount);
    }

    public float getLieOnBackAmount(final float a) {
        return Mth.lerp(a, this.onBackAmountO, this.onBackAmount);
    }

    public float getRollAmount(final float a) {
        return Mth.lerp(a, this.rollAmountO, this.rollAmount);
    }

    private void handleRoll() {
        this.rollCounter++;
        if (this.rollCounter > 32) {
            roll(false);
        } else if (!level().isClientSide()) {
            Vec3 movement = getDeltaMovement();
            if (this.rollCounter == 1) {
                float angle = getYRot() * 0.017453292f;
                float multiplier = isBaby() ? 0.1f : 0.2f;
                this.rollDelta = new Vec3(movement.x + ((-Mth.sin(angle)) * multiplier), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, movement.z + (Mth.cos(angle) * multiplier));
                setDeltaMovement(this.rollDelta.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.27d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            } else if (this.rollCounter == 7.0f || this.rollCounter == 15.0f || this.rollCounter == 23.0f) {
                setDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, onGround() ? 0.27d : movement.y, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            } else {
                setDeltaMovement(this.rollDelta.x, movement.y, this.rollDelta.z);
            }
        }
    }

    private void afterSneeze() {
        Vec3 movement = getDeltaMovement();
        Level level = level();
        level.addParticle(ParticleTypes.SNEEZE, getX() - (((getBbWidth() + 1.0f) * 0.5d) * Mth.sin(this.yBodyRot * 0.017453292f)), getEyeY() - 0.10000000149011612d, getZ() + ((getBbWidth() + 1.0f) * 0.5d * Mth.cos(this.yBodyRot * 0.017453292f)), movement.x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, movement.z);
        playSound(SoundEvents.PANDA_SNEEZE);
        List<Panda> pandas = level.getEntitiesOfClass(Panda.class, getBoundingBox().inflate(10.0d));
        for (Panda panda : pandas) {
            if (!panda.isBaby() && panda.onGround() && !panda.isInWater() && panda.canPerformAction()) {
                panda.jumpFromGround();
            }
        }
        Level level2 = level();
        if (level2 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level2;
            if (((Boolean) serverLevel.getGameRules().get(GameRules.MOB_DROPS)).booleanValue()) {
                dropFromGiftLootTable(serverLevel, BuiltInLootTables.PANDA_SNEEZE, this::spawnAtLocation);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        if (getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() && canPickUpAndEat(entity)) {
            onItemPickup(entity);
            ItemStack itemStack = entity.getItem();
            setItemSlot(EquipmentSlot.MAINHAND, itemStack);
            setGuaranteedDrop(EquipmentSlot.MAINHAND);
            take(entity, itemStack.getCount());
            entity.discard();
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        sit(false);
        return super.hurtServer(level, source, damage);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        RandomSource random = level.getRandom();
        setMainGene(Gene.getRandom(random));
        setHiddenGene(Gene.getRandom(random));
        setAttributes();
        if (groupData == null) {
            groupData = new AgeableMob.AgeableMobGroupData(0.2f);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    public void setGeneFromParents(final Panda parent1, final Panda parent2) {
        if (parent2 == null) {
            if (this.random.nextBoolean()) {
                setMainGene(parent1.getOneOfGenesRandomly());
                setHiddenGene(Gene.getRandom(this.random));
            } else {
                setMainGene(Gene.getRandom(this.random));
                setHiddenGene(parent1.getOneOfGenesRandomly());
            }
        } else if (this.random.nextBoolean()) {
            setMainGene(parent1.getOneOfGenesRandomly());
            setHiddenGene(parent2.getOneOfGenesRandomly());
        } else {
            setMainGene(parent2.getOneOfGenesRandomly());
            setHiddenGene(parent1.getOneOfGenesRandomly());
        }
        if (this.random.nextInt(32) == 0) {
            setMainGene(Gene.getRandom(this.random));
        }
        if (this.random.nextInt(32) == 0) {
            setHiddenGene(Gene.getRandom(this.random));
        }
    }

    private Gene getOneOfGenesRandomly() {
        if (this.random.nextBoolean()) {
            return getMainGene();
        }
        return getHiddenGene();
    }

    public void setAttributes() {
        if (isWeak()) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(10.0d);
        }
        if (isLazy()) {
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.07000000029802322d);
        }
    }

    private void tryToSit() {
        if (!isInWater()) {
            setZza(0.0f);
            getNavigation().stop();
            sit(true);
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack interactionItemStack = player.getItemInHand(hand);
        if (isScared()) {
            return InteractionResult.PASS;
        }
        if (isOnBack()) {
            setOnBack(false);
            return InteractionResult.SUCCESS;
        } else if (isFood(interactionItemStack)) {
            if (getTarget() != null) {
                this.gotBamboo = true;
            }
            if (canAgeUp()) {
                usePlayerItem(player, hand, interactionItemStack);
                ageUp((int) (((-getAge()) / 20) * 0.1f), true);
            } else if (isBaby()) {
                return InteractionResult.PASS;
            } else {
                if (!level().isClientSide() && getAge() == 0 && canFallInLove()) {
                    usePlayerItem(player, hand, interactionItemStack);
                    setInLove(player);
                } else {
                    Level level = level();
                    if (level instanceof ServerLevel) {
                        ServerLevel level2 = (ServerLevel) level;
                        if (!isSitting() && !isInWater()) {
                            tryToSit();
                            eat(true);
                            ItemStack pandasCurrentItem = getItemBySlot(EquipmentSlot.MAINHAND);
                            if (!pandasCurrentItem.isEmpty() && !player.hasInfiniteMaterials()) {
                                spawnAtLocation(level2, pandasCurrentItem);
                            }
                            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(interactionItemStack.getItem(), 1));
                            usePlayerItem(player, hand, interactionItemStack);
                        }
                    }
                    return InteractionResult.PASS;
                }
            }
            return InteractionResult.SUCCESS_SERVER;
        } else if (isBaby() && player.isHolding(Items.GOLDEN_DANDELION)) {
            return super.mobInteract(player, hand);
        } else {
            return InteractionResult.PASS;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isAggressive()) {
            return SoundEvents.PANDA_AGGRESSIVE_AMBIENT;
        }
        if (isWorried()) {
            return SoundEvents.PANDA_WORRIED_AMBIENT;
        }
        return SoundEvents.PANDA_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.PANDA_STEP, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.PANDA_FOOD);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.PANDA_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.PANDA_HURT;
    }

    public boolean canPerformAction() {
        return (isOnBack() || isScared() || isEating() || isRolling() || isSitting()) ? false : true;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaMoveControl.class */
    private static class PandaMoveControl<T extends Panda> extends MoveControl<T> {
        public PandaMoveControl(final T mob) {
            super(mob);
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (!((Panda) this.mob).canPerformAction()) {
                return;
            }
            super.tick();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaAttackGoal.class */
    private static class PandaAttackGoal extends MeleeAttackGoal {
        private final Panda panda;

        public PandaAttackGoal(final Panda mob, final double speedModifier, final boolean trackTarget) {
            super(mob, speedModifier, trackTarget);
            this.panda = mob;
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.panda.canPerformAction() && super.canUse();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaLookAtPlayerGoal.class */
    private static class PandaLookAtPlayerGoal extends LookAtPlayerGoal {
        private final Panda panda;

        public PandaLookAtPlayerGoal(final Panda mob, final Class<? extends LivingEntity> lookAtType, final float lookDistance) {
            super(mob, lookAtType, lookDistance);
            this.panda = mob;
        }

        public void setTarget(final LivingEntity entity) {
            this.lookAt = entity;
        }

        @Override // net.minecraft.world.entity.ai.goal.LookAtPlayerGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return this.lookAt != null && super.canContinueToUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.LookAtPlayerGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.mob.getRandom().nextFloat() >= this.probability) {
                return false;
            }
            if (this.lookAt == null) {
                ServerLevel level = getServerLevel(this.mob);
                if (this.lookAtType == Player.class) {
                    this.lookAt = level.getNearestPlayer(this.lookAtContext, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
                } else {
                    this.lookAt = level.getNearestEntity(this.mob.level().getEntitiesOfClass(this.lookAtType, this.mob.getBoundingBox().inflate(this.lookDistance, 3.0d, this.lookDistance), entity -> {
                        return true;
                    }), this.lookAtContext, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
                }
            }
            return this.panda.canPerformAction() && this.lookAt != null;
        }

        @Override // net.minecraft.world.entity.ai.goal.LookAtPlayerGoal, net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.lookAt != null) {
                super.tick();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaRollGoal.class */
    private static class PandaRollGoal extends Goal {
        private final Panda panda;

        public PandaRollGoal(final Panda panda) {
            this.panda = panda;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if ((!this.panda.isBaby() && !this.panda.isPlayful()) || !this.panda.onGround() || !this.panda.canPerformAction()) {
                return false;
            }
            float angle = this.panda.getYRot() * 0.017453292f;
            float xDir = -Mth.sin(angle);
            float zDir = Mth.cos(angle);
            int xStep = ((double) Math.abs(xDir)) > 0.5d ? Mth.sign(xDir) : 0;
            int zStep = ((double) Math.abs(zDir)) > 0.5d ? Mth.sign(zDir) : 0;
            if (this.panda.level().getBlockState(this.panda.blockPosition().offset(xStep, -1, zStep)).isAir()) {
                return true;
            }
            return (this.panda.isPlayful() && this.panda.random.nextInt(reducedTickDelay(60)) == 1) || this.panda.random.nextInt(reducedTickDelay(500)) == 1;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.panda.roll(true);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean isInterruptable() {
            return false;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaSneezeGoal.class */
    private static class PandaSneezeGoal extends Goal {
        private final Panda panda;

        public PandaSneezeGoal(final Panda panda) {
            this.panda = panda;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.panda.isBaby() && this.panda.canPerformAction()) {
                return (this.panda.isWeak() && this.panda.random.nextInt(reducedTickDelay(500)) == 1) || this.panda.random.nextInt(reducedTickDelay(6000)) == 1;
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.panda.sneeze(true);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaBreedGoal.class */
    private static class PandaBreedGoal extends BreedGoal {
        private final Panda panda;
        private int unhappyCooldown;

        public PandaBreedGoal(final Panda panda, final double speedModifier) {
            super(panda, speedModifier);
            this.panda = panda;
        }

        @Override // net.minecraft.world.entity.ai.goal.BreedGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (super.canUse() && this.panda.getUnhappyCounter() == 0) {
                if (!canFindBamboo()) {
                    if (this.unhappyCooldown <= this.panda.tickCount) {
                        this.panda.setUnhappyCounter(32);
                        this.unhappyCooldown = this.panda.tickCount + 600;
                        if (this.panda.isEffectiveAi()) {
                            Player player = this.level.getNearestPlayer(Panda.BREED_TARGETING, this.panda);
                            this.panda.lookAtPlayerGoal.setTarget(player);
                            return false;
                        }
                        return false;
                    }
                    return false;
                }
                return true;
            }
            return false;
        }

        /* JADX WARN: Code restructure failed: missing block: B:30:0x007d, code lost:
            if (r11 <= 0) goto L36;
         */
        /* JADX WARN: Code restructure failed: missing block: B:31:0x0080, code lost:
            r0 = -r11;
         */
        /* JADX WARN: Code restructure failed: missing block: B:32:0x0086, code lost:
            r0 = 1 - r11;
         */
        /* JADX WARN: Code restructure failed: missing block: B:34:0x008f, code lost:
            r10 = r10 + 1;
         */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        private boolean canFindBamboo() {
            /*
                r6 = this;
                r0 = r6
                net.minecraft.world.entity.animal.panda.Panda r0 = r0.panda
                net.minecraft.core.BlockPos r0 = r0.blockPosition()
                r7 = r0
                net.minecraft.core.BlockPos$MutableBlockPos r0 = new net.minecraft.core.BlockPos$MutableBlockPos
                r1 = r0
                r1.<init>()
                r8 = r0
                r0 = 0
                r9 = r0
            L12:
                r0 = r9
                r1 = 3
                if (r0 >= r1) goto L9b
                r0 = 0
                r10 = r0
            L1a:
                r0 = r10
                r1 = 8
                if (r0 >= r1) goto L95
                r0 = 0
                r11 = r0
            L24:
                r0 = r11
                r1 = r10
                if (r0 > r1) goto L8f
                r0 = r11
                r1 = r10
                if (r0 >= r1) goto L3f
                r0 = r11
                r1 = r10
                int r1 = -r1
                if (r0 <= r1) goto L3f
                r0 = r10
                goto L40
            L3f:
                r0 = 0
            L40:
                r12 = r0
            L42:
                r0 = r12
                r1 = r10
                if (r0 > r1) goto L7b
                r0 = r8
                r1 = r7
                r2 = r11
                r3 = r9
                r4 = r12
                net.minecraft.core.BlockPos$MutableBlockPos r0 = r0.setWithOffset(r1, r2, r3, r4)
                r0 = r6
                net.minecraft.server.level.ServerLevel r0 = r0.level
                r1 = r8
                net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
                net.minecraft.world.level.block.Block r1 = net.minecraft.world.level.block.Blocks.BAMBOO
                boolean r0 = r0.is(r1)
                if (r0 == 0) goto L67
                r0 = 1
                return r0
            L67:
                r0 = r12
                if (r0 <= 0) goto L72
                r0 = r12
                int r0 = -r0
                goto L76
            L72:
                r0 = 1
                r1 = r12
                int r0 = r0 - r1
            L76:
                r12 = r0
                goto L42
            L7b:
                r0 = r11
                if (r0 <= 0) goto L86
                r0 = r11
                int r0 = -r0
                goto L8a
            L86:
                r0 = 1
                r1 = r11
                int r0 = r0 - r1
            L8a:
                r11 = r0
                goto L24
            L8f:
                int r10 = r10 + 1
                goto L1a
            L95:
                int r9 = r9 + 1
                goto L12
            L9b:
                r0 = 0
                return r0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.animal.panda.Panda.PandaBreedGoal.canFindBamboo():boolean");
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaAvoidGoal.class */
    private static class PandaAvoidGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
        private final Panda panda;

        public PandaAvoidGoal(final Panda panda, final Class<T> avoidClass, final float maxDist, final double walkSpeedModifier, final double sprintSpeedModifier) {
            super(panda, avoidClass, maxDist, walkSpeedModifier, sprintSpeedModifier, EntitySelector.NO_SPECTATORS);
            this.panda = panda;
        }

        @Override // net.minecraft.world.entity.ai.goal.AvoidEntityGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.panda.isWorried() && this.panda.canPerformAction() && super.canUse();
        }
    }

    private static boolean canPickUpAndEat(final ItemEntity entity) {
        return entity.getItem().is((TagKey) ItemTags.PANDA_EATS_FROM_GROUND) && entity.isAlive() && !entity.hasPickUpDelay();
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaSitGoal.class */
    private class PandaSitGoal extends Goal {
        private int cooldown;
        final /* synthetic */ Panda this$0;

        public PandaSitGoal(final Panda this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.cooldown > this.this$0.tickCount || this.this$0.isBaby() || this.this$0.isInWater() || !this.this$0.canPerformAction() || this.this$0.getUnhappyCounter() > 0) {
                return false;
            }
            return (this.this$0.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() && this.this$0.level().getEntitiesOfClass(ItemEntity.class, this.this$0.getBoundingBox().inflate(6.0d, 6.0d, 6.0d), Panda::canPickUpAndEat).isEmpty()) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            if (!this.this$0.isInWater()) {
                if ((!this.this$0.isLazy() && this.this$0.random.nextInt(reducedTickDelay(600)) == 1) || this.this$0.random.nextInt(reducedTickDelay(LevelEvent.PARTICLES_SHOOT_SMOKE)) == 1) {
                    return false;
                }
                return true;
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (!this.this$0.isSitting() && !this.this$0.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
                this.this$0.tryToSit();
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            if (this.this$0.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
                List<ItemEntity> items = this.this$0.level().getEntitiesOfClass(ItemEntity.class, this.this$0.getBoundingBox().inflate(8.0d, 8.0d, 8.0d), Panda::canPickUpAndEat);
                if (!items.isEmpty()) {
                    this.this$0.getNavigation().moveTo((Entity) items.getFirst(), 1.2000000476837158d);
                }
            } else {
                this.this$0.tryToSit();
            }
            this.cooldown = 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            ItemStack itemStack = this.this$0.getItemBySlot(EquipmentSlot.MAINHAND);
            if (!itemStack.isEmpty()) {
                this.this$0.spawnAtLocation(getServerLevel(this.this$0.level()), itemStack);
                this.this$0.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                int waitSeconds = this.this$0.isLazy() ? this.this$0.random.nextInt(50) + 10 : this.this$0.random.nextInt(150) + 10;
                this.cooldown = this.this$0.tickCount + (waitSeconds * 20);
            }
            this.this$0.sit(false);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaLieOnBackGoal.class */
    private static class PandaLieOnBackGoal extends Goal {
        private final Panda panda;
        private int cooldown;

        public PandaLieOnBackGoal(final Panda panda) {
            this.panda = panda;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.cooldown < this.panda.tickCount && this.panda.isLazy() && this.panda.canPerformAction() && this.panda.random.nextInt(reducedTickDelay(OfferFlowerGoal.OFFER_TICKS)) == 1;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            if (!this.panda.isInWater()) {
                if ((!this.panda.isLazy() && this.panda.random.nextInt(reducedTickDelay(600)) == 1) || this.panda.random.nextInt(reducedTickDelay(LevelEvent.PARTICLES_SHOOT_SMOKE)) == 1) {
                    return false;
                }
                return true;
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.panda.setOnBack(true);
            this.cooldown = 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.panda.setOnBack(false);
            this.cooldown = this.panda.tickCount + 200;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaHurtByTargetGoal.class */
    private static class PandaHurtByTargetGoal extends HurtByTargetGoal {
        private final Panda panda;

        public PandaHurtByTargetGoal(final Panda mob, final Class<?>... ignoreDamageFromTheseTypes) {
            super(mob, ignoreDamageFromTheseTypes);
            this.panda = mob;
        }

        @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            if (this.panda.gotBamboo || this.panda.didBite) {
                this.panda.setTarget(null);
                return false;
            }
            return super.canContinueToUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
        protected void alertOther(final Mob other, final LivingEntity hurtByMob) {
            if ((other instanceof Panda) && other.isAggressive()) {
                other.setTarget(hurtByMob);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/panda/Panda$PandaPanicGoal.class */
    private static class PandaPanicGoal extends PanicGoal {
        private final Panda panda;

        public PandaPanicGoal(final Panda mob, final double speedModifier) {
            super(mob, speedModifier, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES);
            this.panda = mob;
        }

        @Override // net.minecraft.world.entity.ai.goal.PanicGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            if (this.panda.isSitting()) {
                this.panda.getNavigation().stop();
                return false;
            }
            return super.canContinueToUse();
        }
    }
}
