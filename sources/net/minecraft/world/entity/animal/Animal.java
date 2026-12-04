package net.minecraft.world.entity.animal;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Optional;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/Animal.class */
public abstract class Animal extends AgeableMob {
    protected static final int PARENT_AGE_AFTER_BREEDING = 6000;
    private static final int DEFAULT_IN_LOVE_TIME = 0;
    private int inLove;
    private EntityReference<ServerPlayer> loveCause;

    public abstract boolean isFood(final ItemStack itemStack);

    /* JADX INFO: Access modifiers changed from: protected */
    public Animal(final EntityType<? extends Animal> type, final Level level) {
        super(type, level);
        this.inLove = 0;
        setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 16.0f);
        setPathfindingMalus(PathType.FIRE, -1.0f);
    }

    public static AttributeSupplier.Builder createAnimalAttributes() {
        return Mob.createMobAttributes().add(Attributes.TEMPT_RANGE, 10.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        if (getAge() != 0) {
            this.inLove = 0;
        }
        super.customServerAiStep(level);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (getAge() != 0) {
            this.inLove = 0;
        }
        if (this.inLove > 0) {
            this.inLove--;
            if (this.inLove % 10 == 0) {
                double xa = this.random.nextGaussian() * 0.02d;
                double ya = this.random.nextGaussian() * 0.02d;
                double za = this.random.nextGaussian() * 0.02d;
                level().addParticle(ParticleTypes.HEART, getRandomX(1.0d), getRandomY() + 0.5d, getRandomZ(1.0d), xa, ya, za);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void actuallyHurt(final ServerLevel level, final DamageSource source, final float dmg) {
        resetLove();
        super.actuallyHurt(level, source, dmg);
    }

    @Override // net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (level.getBlockState(pos.below()).is((BlockState) Blocks.GRASS_BLOCK)) {
            return 10.0f;
        }
        return level.getPathfindingCostFromLightLevels(pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("InLove", this.inLove);
        EntityReference.store(this.loveCause, output, "LoveCause");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.inLove = input.getIntOr("InLove", 0);
        this.loveCause = EntityReference.read(input, "LoveCause");
    }

    public static boolean checkAnimalSpawnRules(final EntityType<? extends Animal> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        boolean brightEnoughToSpawn = EntitySpawnReason.ignoresLightRequirements(spawnReason) || isBrightEnoughToSpawn(level, pos);
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.ANIMALS_SPAWNABLE_ON) && brightEnoughToSpawn;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isBrightEnoughToSpawn(final BlockAndLightGetter level, final BlockPos pos) {
        return level.getRawBrightness(pos, 0) > 8;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public int getBaseExperienceReward(final ServerLevel level) {
        return 1 + this.random.nextInt(3);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (isFood(itemStack)) {
            int age = getAge();
            if (player instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer) player;
                if (age == 0 && canFallInLove()) {
                    usePlayerItem(player, hand, itemStack);
                    setInLove(serverPlayer);
                    playEatingSound();
                    return InteractionResult.SUCCESS_SERVER;
                }
            }
            if (canAgeUp()) {
                usePlayerItem(player, hand, itemStack);
                ageUp(getSpeedUpSecondsWhenFeeding(-age), true);
                playEatingSound();
                return InteractionResult.SUCCESS;
            } else if (level().isClientSide()) {
                return InteractionResult.CONSUME;
            }
        }
        return super.mobInteract(player, hand);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void playEatingSound() {
    }

    public boolean canFallInLove() {
        return this.inLove <= 0;
    }

    public void setInLove(final Player player) {
        this.inLove = 600;
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            this.loveCause = EntityReference.of(serverPlayer);
        }
        level().broadcastEntityEvent(this, (byte) 18);
    }

    public void setInLoveTime(final int time) {
        this.inLove = time;
    }

    public int getInLoveTime() {
        return this.inLove;
    }

    public ServerPlayer getLoveCause() {
        return (ServerPlayer) EntityReference.get(this.loveCause, level(), ServerPlayer.class);
    }

    public boolean isInLove() {
        return this.inLove > 0;
    }

    public void resetLove() {
        this.inLove = 0;
    }

    public boolean canMate(final Animal partner) {
        return partner != this && partner.getClass() == getClass() && isInLove() && partner.isInLove();
    }

    public void spawnChildFromBreeding(final ServerLevel level, final Animal partner) {
        AgeableMob offspring = getBreedOffspring(level, partner);
        if (offspring == null) {
            return;
        }
        offspring.setBaby(true);
        offspring.snapTo(getX(), getY(), getZ(), 0.0f, 0.0f);
        finalizeSpawnChildFromBreeding(level, partner, offspring);
        level.addFreshEntityWithPassengers(offspring);
    }

    public void finalizeSpawnChildFromBreeding(final ServerLevel level, final Animal partner, final AgeableMob offspring) {
        Optional.ofNullable(getLoveCause()).or(() -> {
            return Optional.ofNullable(partner.getLoveCause());
        }).ifPresent(cause -> {
            cause.awardStat(Stats.ANIMALS_BRED);
            CriteriaTriggers.BRED_ANIMALS.trigger(cause, this, partner, offspring);
        });
        setAge(PARENT_AGE_AFTER_BREEDING);
        partner.setAge(PARENT_AGE_AFTER_BREEDING);
        resetLove();
        partner.resetLove();
        level.broadcastEntityEvent(this, (byte) 18);
        if (((Boolean) level.getGameRules().get(GameRules.MOB_DROPS)).booleanValue()) {
            level.addFreshEntity(new ExperienceOrb(level, getX(), getY(), getZ(), getRandom().nextInt(7) + 1));
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 18) {
            for (int i = 0; i < 7; i++) {
                double xa = this.random.nextGaussian() * 0.02d;
                double ya = this.random.nextGaussian() * 0.02d;
                double za = this.random.nextGaussian() * 0.02d;
                level().addParticle(ParticleTypes.HEART, getRandomX(1.0d), getRandomY() + 0.5d, getRandomZ(1.0d), xa, ya, za);
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        Direction forward = getMotionDirection();
        if (forward.getAxis() == Direction.Axis.Y) {
            return super.getDismountLocationForPassenger(passenger);
        }
        int[][] offsets = DismountHelper.offsetsForDirection(forward);
        BlockPos vehicleBlockPos = blockPosition();
        BlockPos.MutableBlockPos targetBlockPos = new BlockPos.MutableBlockPos();
        UnmodifiableIterator it = passenger.getDismountPoses().iterator();
        while (it.hasNext()) {
            Pose dismountPose = (Pose) it.next();
            AABB poseCollisionBox = passenger.getLocalBoundsForPose(dismountPose);
            for (int[] offsetXZ : offsets) {
                targetBlockPos.set(vehicleBlockPos.getX() + offsetXZ[0], vehicleBlockPos.getY(), vehicleBlockPos.getZ() + offsetXZ[1]);
                double blockFloorHeight = level().getBlockFloorHeight(targetBlockPos);
                if (DismountHelper.isBlockFloorValid(blockFloorHeight)) {
                    Vec3 location = Vec3.upFromBottomCenterOf(targetBlockPos, blockFloorHeight);
                    if (DismountHelper.canDismountTo(level(), passenger, poseCollisionBox.move(location))) {
                        passenger.setPose(dismountPose);
                        return location;
                    }
                }
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }
}
