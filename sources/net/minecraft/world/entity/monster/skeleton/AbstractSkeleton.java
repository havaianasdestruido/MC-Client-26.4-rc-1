package net.minecraft.world.entity.monster.skeleton;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SpecialDates;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/skeleton/AbstractSkeleton.class */
public abstract class AbstractSkeleton extends Monster implements RangedAttackMob {
    private static final int HARD_ATTACK_INTERVAL = 20;
    private static final int NORMAL_ATTACK_INTERVAL = 40;
    protected static final int INCREASED_HARD_ATTACK_INTERVAL = 50;
    protected static final int INCREASED_NORMAL_ATTACK_INTERVAL = 70;
    private final RangedBowAttackGoal<AbstractSkeleton> bowGoal;
    private final MeleeAttackGoal meleeGoal;

    protected abstract SoundEvent getStepSound();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractSkeleton(final EntityType<? extends AbstractSkeleton> type, final Level level) {
        super(type, level);
        this.bowGoal = new RangedBowAttackGoal<>(this, 1.0d, 20, 15.0f);
        this.meleeGoal = new MeleeAttackGoal(this, this, 1.2d, false) { // from class: net.minecraft.world.entity.monster.skeleton.AbstractSkeleton.1
            final /* synthetic */ AbstractSkeleton this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
            public void stop() {
                super.stop();
                this.this$0.setAggressive(false);
            }

            @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
            public void start() {
                super.start();
                this.this$0.setAggressive(true);
            }
        };
        reassessWeaponGoal();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(2, new RestrictSunGoal(this));
        this.goalSelector.addGoal(3, new FleeSunGoal(this, 1.0d));
        this.goalSelector.addGoal(3, new AvoidEntityGoal(this, Wolf.class, 6.0f, 1.0d, 1.2d));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0d));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.25d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(getStepSound(), 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void rideTick() {
        super.rideTick();
        Entity controlledVehicle = getControlledVehicle();
        if (controlledVehicle instanceof PathfinderMob) {
            PathfinderMob entity = (PathfinderMob) controlledVehicle;
            this.yBodyRot = entity.yBodyRot;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        SpawnGroupData groupData2 = super.finalizeSpawn(level, difficulty, spawnReason, groupData);
        RandomSource random = level.getRandom();
        populateDefaultEquipmentSlots(random, difficulty);
        populateDefaultEquipmentEnchantments(level, random, difficulty);
        reassessWeaponGoal();
        setCanPickUpLoot(random.nextFloat() < 0.55f * difficulty.getSpecialMultiplier());
        if (getItemBySlot(EquipmentSlot.HEAD).isEmpty() && SpecialDates.isHalloween() && random.nextFloat() < 0.25f) {
            setItemSlot(EquipmentSlot.HEAD, new ItemStack(random.nextFloat() < 0.1f ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
            setDropChance(EquipmentSlot.HEAD, 0.0f);
        }
        return groupData2;
    }

    public void reassessWeaponGoal() {
        if (level() == null || level().isClientSide()) {
            return;
        }
        this.goalSelector.removeGoal(this.meleeGoal);
        this.goalSelector.removeGoal(this.bowGoal);
        ItemStack usedWeapon = getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, Items.BOW));
        if (usedWeapon.is((ItemStack) Items.BOW)) {
            int minAttackInterval = getHardAttackInterval();
            if (level().getDifficulty() != Difficulty.HARD) {
                minAttackInterval = getAttackInterval();
            }
            this.bowGoal.setMinAttackInterval(minAttackInterval);
            this.goalSelector.addGoal(4, this.bowGoal);
            return;
        }
        this.goalSelector.addGoal(4, this.meleeGoal);
    }

    protected int getHardAttackInterval() {
        return 20;
    }

    protected int getAttackInterval() {
        return 40;
    }

    @Override // net.minecraft.world.entity.monster.RangedAttackMob
    public void performRangedAttack(final LivingEntity target, final float power) {
        ItemStack bowItem = getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, Items.BOW));
        ItemStack projectile = getProjectile(bowItem);
        AbstractArrow arrow = getArrow(projectile, power, bowItem);
        double xd = target.getX() - getX();
        double yd = target.getY(0.3333333333333333d) - arrow.getY();
        double zd = target.getZ() - getZ();
        double distanceToTarget = Math.sqrt((xd * xd) + (zd * zd));
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Projectile.spawnProjectileUsingShoot(arrow, serverLevel, projectile, xd, yd + (distanceToTarget * arrow.getTrajectoryCorrectionFactor()), zd, 1.6f, rangedAttackUncertainty(serverLevel));
        }
        playSound(SoundEvents.SKELETON_SHOOT, 1.0f, 1.0f / ((getRandom().nextFloat() * 0.4f) + 0.8f));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractArrow getArrow(final ItemStack projectile, final float power, final ItemStack firingWeapon) {
        return ProjectileUtil.getMobArrow(this, projectile, power, firingWeapon);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean canUseNonMeleeWeapon(final ItemStack item) {
        return item.getItem() == Items.BOW;
    }

    @Override // net.minecraft.world.entity.Mob
    public TagKey<Item> getPreferredWeaponType() {
        return ItemTags.SKELETON_PREFERRED_WEAPONS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        reassessWeaponGoal();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void onEquipItem(final EquipmentSlot slot, final ItemStack oldStack, final ItemStack stack) {
        super.onEquipItem(slot, oldStack, stack);
        if (!level().isClientSide()) {
            reassessWeaponGoal();
        }
    }

    public boolean isShaking() {
        return isFullyFrozen();
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack itemStack) {
        if (itemStack.is((TagKey) ItemTags.SPEARS)) {
            return false;
        }
        return super.wantsToPickUp(level, itemStack);
    }
}
