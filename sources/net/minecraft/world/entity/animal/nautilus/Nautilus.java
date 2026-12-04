package net.minecraft.world.entity.animal.nautilus;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/nautilus/Nautilus.class */
public class Nautilus extends AbstractNautilus {
    private static final int NAUTILUS_TOTAL_AIR_SUPPLY = 300;
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.NAUTILUS.getDimensions().scale(0.5f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.5f, 0.0f));
    private static final Brain.Provider<Nautilus> BRAIN_PROVIDER = Brain.provider(List.of(MemoryModuleType.ANGRY_AT, MemoryModuleType.ATTACK_TARGET_COOLDOWN), List.of(SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_ADULT, SensorType.NEAREST_PLAYERS, SensorType.HURT_BY, SensorType.NAUTILUS_TEMPTATIONS), nautilus -> {
        return NautilusAi.getActivities();
    });

    public Nautilus(final EntityType<? extends Nautilus> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Brain<Nautilus> makeBrain(final Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public Brain<Nautilus> getBrain() {
        return super.getBrain();
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Nautilus getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Nautilus baby = EntityTypes.NAUTILUS.create(level, EntitySpawnReason.BREEDING);
        if (baby != null && isTame()) {
            baby.setOwnerReference(getOwnerReference());
            baby.setTame(true, true);
        }
        return baby;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.nautilus.AbstractNautilus, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("nautilusBrain");
        getBrain().tick(level, this);
        profiler.pop();
        profiler.push("nautilusActivityUpdate");
        NautilusAi.updateActivity(this);
        profiler.pop();
        super.customServerAiStep(level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return isBaby() ? isUnderWater() ? SoundEvents.BABY_NAUTILUS_AMBIENT : SoundEvents.BABY_NAUTILUS_AMBIENT_ON_LAND : isUnderWater() ? SoundEvents.NAUTILUS_AMBIENT : SoundEvents.NAUTILUS_AMBIENT_ON_LAND;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return isBaby() ? isUnderWater() ? SoundEvents.BABY_NAUTILUS_HURT : SoundEvents.BABY_NAUTILUS_HURT_ON_LAND : isUnderWater() ? SoundEvents.NAUTILUS_HURT : SoundEvents.NAUTILUS_HURT_ON_LAND;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return isBaby() ? isUnderWater() ? SoundEvents.BABY_NAUTILUS_DEATH : SoundEvents.BABY_NAUTILUS_DEATH_ON_LAND : isUnderWater() ? SoundEvents.NAUTILUS_DEATH : SoundEvents.NAUTILUS_DEATH_ON_LAND;
    }

    @Override // net.minecraft.world.entity.animal.nautilus.AbstractNautilus
    protected SoundEvent getDashSound() {
        return isUnderWater() ? SoundEvents.NAUTILUS_DASH : SoundEvents.NAUTILUS_DASH_ON_LAND;
    }

    @Override // net.minecraft.world.entity.animal.nautilus.AbstractNautilus
    protected SoundEvent getDashReadySound() {
        return isUnderWater() ? SoundEvents.NAUTILUS_DASH_READY : SoundEvents.NAUTILUS_DASH_READY_ON_LAND;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal
    public void playEatingSound() {
        SoundEvent nautilusEatSound = isBaby() ? SoundEvents.BABY_NAUTILUS_EAT : SoundEvents.NAUTILUS_EAT;
        makeSound(nautilusEatSound);
    }

    @Override // net.minecraft.world.entity.Entity
    protected SoundEvent getSwimSound() {
        return isBaby() ? SoundEvents.BABY_NAUTILUS_SWIM : SoundEvents.NAUTILUS_SWIM;
    }

    @Override // net.minecraft.world.entity.Entity
    public int getMaxAirSupply() {
        return 300;
    }

    protected void handleAirSupply(final ServerLevel level, final int preTickAirSupply) {
        if (isAlive() && !isInWater()) {
            setAirSupply(preTickAirSupply - 1);
            if (getAirSupply() <= -20) {
                setAirSupply(0);
                hurtServer(level, damageSources().dryOut(), 2.0f);
                return;
            }
            return;
        }
        setAirSupply(300);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void baseTick() {
        int airSupply = getAirSupply();
        super.baseTick();
        if (isNoAi()) {
            return;
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            handleAirSupply(serverLevel, airSupply);
        }
    }

    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return !isAggravated();
    }
}
