package net.minecraft.world.entity.monster.zombie;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.monster.zombie.RangedZombie;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Frostbite.class */
public class Frostbite extends RangedZombie {
    private static final int MELEE_ATTACK_TICKS = 30;
    private static final int FREEZING_TICKS_ON_MELEE = 60;
    private static final float MAX_RANGED_ATTACK_DISTANCE = 16.0f;

    public Frostbite(final EntityType<? extends Frostbite> type, final Level level) {
        super(type, level);
        setPathfindingMalus(PathType.POWDER_SNOW, 0.0f);
        setPathfindingMalus(PathType.ON_TOP_OF_POWDER_SNOW, 0.0f);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(1, new RangedZombie.RangedZombieRangedAttackGoal(this, 1.0d, this::getRangedAttackIntervalMin, this::getRangedAttackIntervalMax, 16.0f, false, false));
        this.goalSelector.addGoal(2, new RangedZombie.RangedZombieMeleeAttackGoal(this, 1.0d, false, 30, false));
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0d));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(ZombifiedPiglin.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal((Mob) this, Player.class, true, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes().add(Attributes.MAX_HEALTH, 24.0d).add(Attributes.MOVEMENT_SPEED, 0.20999999344348907d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.FROSTBITE_AMBIENT;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.FROSTBITE_HURT;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.FROSTBITE_DEATH;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected SoundEvent getStepSound() {
        return SoundEvents.FROSTBITE_STEP;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        if (random.nextFloat() > 0.75d) {
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.ICE_BALL));
        }
    }

    @Override // net.minecraft.world.entity.monster.zombie.RangedZombie
    public Item getRangedWeaponType() {
        return Items.ICE_BALL;
    }

    @Override // net.minecraft.world.entity.monster.zombie.RangedZombie
    protected float getMaxRangedAttackDistance() {
        return 16.0f;
    }

    @Override // net.minecraft.world.entity.monster.zombie.RangedZombie
    protected Projectile getProjectile(final Level level, final LivingEntity owner, final ItemStack item) {
        return new IceBall(level, owner, item);
    }

    @Override // net.minecraft.world.entity.monster.zombie.RangedZombie
    protected SoundEvent getRangedAttackSound() {
        return SoundEvents.FROSTBITE_THROW;
    }

    @Override // net.minecraft.world.entity.Mob
    public TagKey<Item> getPreferredWeaponType() {
        return ItemTags.FROSTBITE_PREFERRED_WEAPONS;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected int getConversionSound() {
        return LevelEvent.SOUND_FROSTBITE_TO_ZOMBIE;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected EntityType<? extends Zombie> convertsToWhenDrowning() {
        return EntityTypes.ZOMBIE;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        boolean result = super.doHurtTarget(level, target);
        if (result && (target instanceof LivingEntity)) {
            LivingEntity livingEntity = (LivingEntity) target;
            livingEntity.addEffect(new MobEffectInstance(MobEffects.FREEZING, 60), this);
        }
        return result;
    }

    private int getRangedAttackIntervalMin() {
        float f;
        switch (level().getDifficulty()) {
            case PEACEFUL:
            case NORMAL:
                f = 1.0f;
                break;
            case EASY:
                f = 3.0f;
                break;
            case HARD:
                f = 0.75f;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        return (int) (20.0f * f);
    }

    private int getRangedAttackIntervalMax() {
        float f;
        switch (level().getDifficulty()) {
            case PEACEFUL:
            case NORMAL:
                f = 2.0f;
                break;
            case EASY:
                f = 3.0f;
                break;
            case HARD:
                f = 1.5f;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        return (int) (20.0f * f);
    }

    @Override // net.minecraft.world.entity.Entity
    public void makeStuckInBlock(final BlockState state, final Vec3 speedMultiplier) {
        if (!state.is((BlockState) Blocks.POWDER_SNOW)) {
            super.makeStuckInBlock(state, speedMultiplier);
        }
    }

    @Override // net.minecraft.world.entity.monster.zombie.RangedZombie, net.minecraft.world.entity.monster.RangedAttackMob
    public void performRangedAttack(final LivingEntity target, final float power) {
        super.performRangedAttack(target, power);
        swingForAttack(InteractionHand.MAIN_HAND);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected boolean convertsWhenFreezing() {
        return false;
    }
}
