package net.minecraft.world.entity.animal.fish;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/WaterAnimal.class */
public abstract class WaterAnimal extends PathfinderMob {
    public static final int AMBIENT_SOUND_INTERVAL = 120;

    /* JADX INFO: Access modifiers changed from: protected */
    public WaterAnimal(final EntityType<? extends WaterAnimal> type, final Level level) {
        super(type, level);
        setPathfindingMalus(PathType.WATER, 0.0f);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override // net.minecraft.world.entity.Mob
    public int getAmbientSoundInterval() {
        return 120;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public int getBaseExperienceReward(final ServerLevel level) {
        return 1 + this.random.nextInt(3);
    }

    protected void handleAirSupply(final ServerLevel level, final int preTickAirSupply) {
        if (isAlive() && !isInWater()) {
            setAirSupply(preTickAirSupply - 1);
            if (shouldTakeDrowningDamage()) {
                setAirSupply(0);
                hurtServer(level, damageSources().drown(), 2.0f);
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
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            handleAirSupply(serverLevel, airSupply);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushedByFluid() {
        return false;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return false;
    }

    public static boolean checkSurfaceWaterAnimalSpawnRules(final EntityType<? extends WaterAnimal> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        int seaLevel = level.getSeaLevel();
        int minSpawnLevel = seaLevel - 13;
        return pos.getY() >= minSpawnLevel && pos.getY() <= seaLevel && level.getFluidState(pos.below()).is((TagKey) FluidTags.WATER) && level.getBlockState(pos.above()).is((BlockState) Blocks.WATER);
    }
}
