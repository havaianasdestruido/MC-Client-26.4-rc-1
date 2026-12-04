package net.minecraft.world.entity.monster.cubemob;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.WorldgenRandom;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/cubemob/Slime.class */
public class Slime extends AbstractCubeMob implements Enemy {
    public Slime(final EntityType<? extends Slime> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(2, new AbstractCubeMob.CubeMobAttackGoal(this));
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected void addTargetingGoals() {
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, target, level -> {
            return Math.abs(target.getY() - getY()) <= 4.0d;
        }));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        if (isTiny()) {
            return SoundEvents.SLIME_HURT_SMALL;
        }
        return SoundEvents.SLIME_HURT;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        if (isTiny()) {
            return SoundEvents.SLIME_DEATH_SMALL;
        }
        return SoundEvents.SLIME_DEATH;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected ParticleOptions getParticleType() {
        return ParticleTypes.ITEM_SLIME;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected SoundEvent getSquishSound() {
        if (isTiny()) {
            return SoundEvents.SLIME_SQUISH_SMALL;
        }
        return SoundEvents.SLIME_SQUISH;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    protected SoundEvent getJumpSound() {
        return isTiny() ? SoundEvents.SLIME_JUMP_SMALL : SoundEvents.SLIME_JUMP;
    }

    public static boolean checkSlimeSpawnRules(final EntityType<Slime> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        if (level.getDifficulty() != Difficulty.PEACEFUL) {
            if (EntitySpawnReason.isSpawner(spawnReason)) {
                return checkMobSpawnRules(type, level, spawnReason, pos, random);
            }
            if (level.getBiome(pos).is(BiomeTags.ALLOWS_SURFACE_SLIME_SPAWNS) && pos.getY() > 50 && pos.getY() < 70) {
                float surfaceSlimeSpawnChance = ((Float) level.environmentAttributes().getValue(EnvironmentAttributes.SURFACE_SLIME_SPAWN_CHANCE, pos)).floatValue();
                if (random.nextFloat() < surfaceSlimeSpawnChance && level.getMaxLocalRawBrightness(pos) <= random.nextInt(8)) {
                    return checkMobSpawnRules(type, level, spawnReason, pos, random);
                }
            }
            if (!(level instanceof WorldGenLevel)) {
                return false;
            }
            WorldGenLevel worldGenLevel = (WorldGenLevel) level;
            ChunkPos chunkPos = ChunkPos.containing(pos);
            boolean slimeChunk = WorldgenRandom.seedSlimeChunk(chunkPos.x(), chunkPos.z(), worldGenLevel.getSeed(), 987234911L).nextInt(10) == 0;
            if (random.nextInt(10) == 0 && slimeChunk && pos.getY() < 40) {
                return checkMobSpawnRules(type, level, spawnReason, pos, random);
            }
            return false;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public boolean canBeABaby() {
        return false;
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        if (groupData == null) {
            groupData = new AgeableMob.AgeableMobGroupData(false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.monster.cubemob.AbstractCubeMob
    public void setSize(final int size, final boolean updateHealth) {
        super.setSize(size, updateHealth);
        int actualSize = ((Integer) this.entityData.get(ID_SIZE)).intValue();
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(actualSize);
        this.xpReward = actualSize;
    }
}
