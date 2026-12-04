package net.minecraft.world.entity.monster.zombie;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.SpearUseGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/ZombifiedPiglin.class */
public class ZombifiedPiglin extends Zombie implements NeutralMob {
    private int playFirstAngerSoundIn;
    private long persistentAngerEndTime;
    private EntityReference<LivingEntity> persistentAngerTarget;
    private static final int ALERT_RANGE_Y = 10;
    private int ticksUntilNextAlert;
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.49f, 0.98f).withEyeHeight(0.78f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, 0.0f, 0.1875f, 0.0f));
    private static final Identifier SPEED_MODIFIER_ATTACKING_ID = Identifier.withDefaultNamespace("attacking");
    private static final AttributeModifier SPEED_MODIFIER_ATTACKING = new AttributeModifier(SPEED_MODIFIER_ATTACKING_ID, 0.05d, AttributeModifier.Operation.ADD_VALUE);
    private static final UniformInt FIRST_ANGER_SOUND_DELAY = TimeUtil.rangeOfSeconds(0, 1);
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    private static final UniformInt ALERT_INTERVAL = TimeUtil.rangeOfSeconds(4, 6);

    public ZombifiedPiglin(final EntityType<? extends ZombifiedPiglin> type, final Level level) {
        super(type, level);
        setPathfindingMalus(PathType.LAVA, 8.0f);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(1, new SpearUseGoal(this, 1.0d, 1.0d, 10.0f, 2.0f));
        this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0d, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0d));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal(this, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes().add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE).add(Attributes.MOVEMENT_SPEED, 0.23000000417232513d).add(Attributes.ATTACK_DAMAGE, 5.0d);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected boolean convertsInWater() {
        return false;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected boolean convertsWhenFreezing() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (isAngry()) {
            if (!isBaby() && !speed.hasModifier(SPEED_MODIFIER_ATTACKING_ID)) {
                speed.addTransientModifier(SPEED_MODIFIER_ATTACKING);
            }
            maybePlayFirstAngerSound();
        } else if (speed.hasModifier(SPEED_MODIFIER_ATTACKING_ID)) {
            speed.removeModifier(SPEED_MODIFIER_ATTACKING_ID);
        }
        updatePersistentAnger(level, true);
        if (getTarget() != null) {
            maybeAlertOthers();
        }
        super.customServerAiStep(level);
    }

    private void maybePlayFirstAngerSound() {
        if (this.playFirstAngerSoundIn > 0) {
            this.playFirstAngerSoundIn--;
            if (this.playFirstAngerSoundIn == 0) {
                playAngerSound();
            }
        }
    }

    private void maybeAlertOthers() {
        if (this.ticksUntilNextAlert > 0) {
            this.ticksUntilNextAlert--;
            return;
        }
        if (getSensing().hasLineOfSight(getTarget())) {
            alertOthers();
        }
        this.ticksUntilNextAlert = ALERT_INTERVAL.sample(this.random);
    }

    private void alertOthers() {
        double within = getAttributeValue(Attributes.FOLLOW_RANGE);
        AABB searchAabb = AABB.unitCubeFromLowerCorner(position()).inflate(within, 10.0d, within);
        level().getEntitiesOfClass(ZombifiedPiglin.class, searchAabb, EntitySelector.NO_SPECTATORS).stream().filter(other -> {
            return other != this;
        }).filter(other2 -> {
            return other2.getTarget() == null;
        }).filter(other3 -> {
            return !other3.isAlliedTo(getTarget());
        }).forEach(other4 -> {
            other4.setTarget(getTarget());
        });
    }

    private void playAngerSound() {
        playSound(SoundEvents.ZOMBIFIED_PIGLIN_ANGRY, getSoundVolume() * 2.0f, getVoicePitch() * 1.8f);
    }

    @Override // net.minecraft.world.entity.Mob
    public void setTarget(final LivingEntity target) {
        if (getTarget() == null && target != null) {
            this.playFirstAngerSoundIn = FIRST_ANGER_SOUND_DELAY.sample(this.random);
            this.ticksUntilNextAlert = ALERT_INTERVAL.sample(this.random);
        }
        super.setTarget(target);
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void startPersistentAngerTimer() {
        setTimeToRemainAngry(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    public static boolean checkZombifiedPiglinSpawnRules(final EntityType<ZombifiedPiglin> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return (level.getDifficulty() == Difficulty.PEACEFUL || level.getBlockState(pos.below()).is((BlockState) Blocks.NETHER_WART_BLOCK)) ? false : true;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this) && !level.containsAnyLiquid(getBoundingBox());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        addPersistentAngerSaveData(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        readPersistentAngerSaveData(level(), input);
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void setPersistentAngerEndTime(final long endTime) {
        this.persistentAngerEndTime = endTime;
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public long getPersistentAngerEndTime() {
        return this.persistentAngerEndTime;
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void setPersistentAngerTarget(final EntityReference<LivingEntity> persistentAngerTarget) {
        this.persistentAngerTarget = persistentAngerTarget;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return isAngry() ? SoundEvents.ZOMBIFIED_PIGLIN_ANGRY : SoundEvents.ZOMBIFIED_PIGLIN_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.ZOMBIFIED_PIGLIN_HURT;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIFIED_PIGLIN_DEATH;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(random.nextInt(20) == 0 ? Items.GOLDEN_SPEAR : Items.GOLDEN_SWORD));
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected void randomizeReinforcementsChance() {
        getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).setBaseValue(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override // net.minecraft.world.entity.monster.Monster
    public boolean isPreventingPlayerRest(final ServerLevel level, final Player player) {
        return isAngryAt(player, level);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack itemStack) {
        return canHoldItem(itemStack);
    }
}
