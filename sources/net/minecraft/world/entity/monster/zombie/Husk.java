package net.minecraft.world.entity.monster.zombie;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.camel.CamelHusk;
import net.minecraft.world.entity.monster.skeleton.Parched;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.LevelEvent;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Husk.class */
public class Husk extends Zombie {
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.49f, 0.98f).withEyeHeight(0.825f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, 0.0f, 0.1875f, 0.0f));

    public Husk(final EntityType<? extends Husk> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected boolean isSunSensitive() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.HUSK_HURT;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected SoundEvent getStepSound() {
        return SoundEvents.HUSK_STEP;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        boolean result = super.doHurtTarget(level, target);
        if (result && getMainHandItem().isEmpty() && (target instanceof LivingEntity)) {
            LivingEntity livingEntity = (LivingEntity) target;
            float difficulty = level.getCurrentDifficultyAt(blockPosition()).getEffectiveDifficulty();
            livingEntity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 140 * ((int) difficulty)), this);
        }
        return result;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected boolean convertsInWater() {
        return true;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected int getConversionSound() {
        return LevelEvent.SOUND_HUSK_TO_ZOMBIE;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected int getFreezingConversionSound() {
        return LevelEvent.SOUND_HUSK_TO_ZOMBIE;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected EntityType<? extends Zombie> convertsToWhenDrowning() {
        return EntityTypes.ZOMBIE;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected EntityType<? extends Zombie> convertsToWhenFreezing() {
        return EntityTypes.ZOMBIE;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        RandomSource random = level.getRandom();
        SpawnGroupData groupData2 = super.finalizeSpawn(level, difficulty, spawnReason, groupData);
        float difficultyModifier = difficulty.getSpecialMultiplier();
        if (spawnReason != EntitySpawnReason.CONVERSION) {
            setCanPickUpLoot(random.nextFloat() < 0.55f * difficultyModifier);
        }
        SpawnGroupData groupData3 = groupData2;
        if (groupData2 != null) {
            SpawnGroupData groupData4 = new HuskGroupData((Zombie.ZombieGroupData) groupData2);
            ((HuskGroupData) groupData4).triedToSpawnCamelHusk = spawnReason != EntitySpawnReason.NATURAL;
            groupData3 = groupData4;
        }
        if (groupData3 instanceof HuskGroupData) {
            HuskGroupData huskGroupData = (HuskGroupData) groupData3;
            if (!huskGroupData.triedToSpawnCamelHusk) {
                BlockPos pos = blockPosition();
                if (level.noCollision(EntityTypes.CAMEL_HUSK.getSpawnAABB(pos.getX() + 0.5d, pos.getY(), pos.getZ() + 0.5d))) {
                    huskGroupData.triedToSpawnCamelHusk = true;
                    if (random.nextFloat() < 0.1f) {
                        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SPEAR));
                        CamelHusk camelHusk = EntityTypes.CAMEL_HUSK.create(level(), EntitySpawnReason.NATURAL);
                        if (camelHusk != null) {
                            camelHusk.setPos(getX(), getY(), getZ());
                            camelHusk.finalizeSpawn(level, difficulty, spawnReason, null);
                            startRiding(camelHusk, true, true);
                            level.addFreshEntity(camelHusk);
                            Parched parched = EntityTypes.PARCHED.create(level(), EntitySpawnReason.NATURAL);
                            if (parched != null) {
                                parched.snapTo(getX(), getY(), getZ(), getYRot(), 0.0f);
                                parched.finalizeSpawn(level, difficulty, spawnReason, null);
                                parched.startRiding(camelHusk, false, false);
                                level.addFreshEntityWithPassengers(parched);
                            }
                        }
                    }
                }
            }
        }
        return groupData3;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Husk$HuskGroupData.class */
    public static class HuskGroupData extends Zombie.ZombieGroupData {
        public boolean triedToSpawnCamelHusk;

        public HuskGroupData(final Zombie.ZombieGroupData groupData) {
            super(groupData.isBaby, groupData.canSpawnJockey);
            this.triedToSpawnCamelHusk = false;
        }
    }
}
