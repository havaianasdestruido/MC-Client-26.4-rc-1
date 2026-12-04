package net.minecraft.world.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/LightningBolt.class */
public class LightningBolt extends Entity {
    private static final int START_LIFE = 2;
    private static final double DAMAGE_RADIUS = 3.0d;
    private static final double DETECTION_RADIUS = 15.0d;
    private int life;
    public long seed;
    private int flashes;
    private boolean visualOnly;
    private ServerPlayer cause;
    private final Set<Entity> hitEntities;
    private int blocksSetOnFire;

    public LightningBolt(final EntityType<? extends LightningBolt> type, final Level level) {
        super(type, level);
        this.hitEntities = new HashSet();
        this.life = 2;
        this.seed = this.random.nextLong();
        this.flashes = this.random.nextInt(3) + 1;
    }

    public void setVisualOnly(final boolean visualOnly) {
        this.visualOnly = visualOnly;
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.WEATHER;
    }

    public ServerPlayer getCause() {
        return this.cause;
    }

    public void setCause(final ServerPlayer cause) {
        this.cause = cause;
    }

    private void powerLightningRod() {
        BlockPos strikePosition = getStrikePosition();
        BlockState stateBelow = level().getBlockState(strikePosition);
        Block block = stateBelow.getBlock();
        if (block instanceof LightningRodBlock) {
            LightningRodBlock lightningRodBlock = (LightningRodBlock) block;
            lightningRodBlock.onLightningStrike(stateBelow, level(), strikePosition);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (this.life == 2) {
            if (level().isClientSide()) {
                if (!isSilent()) {
                    level().playLocalSound(getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 10000.0f, 0.8f + (this.random.nextFloat() * 0.2f), false);
                    level().playLocalSound(getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2.0f, 0.5f + (this.random.nextFloat() * 0.2f), false);
                }
            } else {
                Difficulty difficulty = level().getDifficulty();
                if (difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD) {
                    spawnFire(4);
                }
                powerLightningRod();
                clearCopperOnLightningStrike(level(), getStrikePosition());
                gameEvent(GameEvent.LIGHTNING_STRIKE);
            }
        }
        this.life--;
        if (this.life < 0) {
            if (this.flashes == 0) {
                if (level() instanceof ServerLevel) {
                    List<Entity> viewers = level().getEntities(this, new AABB(getX() - DETECTION_RADIUS, getY() - DETECTION_RADIUS, getZ() - DETECTION_RADIUS, getX() + DETECTION_RADIUS, getY() + 6.0d + DETECTION_RADIUS, getZ() + DETECTION_RADIUS), entity -> {
                        return entity.isAlive() && !this.hitEntities.contains(entity);
                    });
                    for (ServerPlayer player : ((ServerLevel) level()).getPlayers(player2 -> {
                        return player2.distanceTo(this) < 256.0f;
                    })) {
                        CriteriaTriggers.LIGHTNING_STRIKE.trigger(player, this, viewers);
                    }
                }
                discard();
            } else if (this.life < (-this.random.nextInt(10))) {
                this.flashes--;
                this.life = 1;
                this.seed = this.random.nextLong();
                spawnFire(0);
            }
        }
        if (this.life >= 0) {
            if (!(level() instanceof ServerLevel)) {
                level().setSkyFlashTime(2);
            } else if (!this.visualOnly) {
                List<Entity> entities = level().getEntities(this, new AABB(getX() - 3.0d, getY() - 3.0d, getZ() - 3.0d, getX() + 3.0d, getY() + 6.0d + 3.0d, getZ() + 3.0d), (v0) -> {
                    return v0.isAlive();
                });
                for (Entity entity2 : entities) {
                    entity2.thunderHit((ServerLevel) level(), this);
                }
                this.hitEntities.addAll(entities);
                if (this.cause != null) {
                    CriteriaTriggers.CHANNELED_LIGHTNING.trigger(this.cause, entities);
                }
            }
        }
    }

    private BlockPos getStrikePosition() {
        Vec3 position = position();
        return BlockPos.containing(position.x, position.y - 1.0E-6d, position.z);
    }

    private void spawnFire(final int additionalSources) {
        if (this.visualOnly) {
            return;
        }
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel) level;
        BlockPos pos = blockPosition();
        if (!level2.canSpreadFireAround(pos)) {
            return;
        }
        BlockState fire = BaseFireBlock.getState(level2, pos);
        if (level2.getBlockState(pos).isAir() && fire.canSurvive(level2, pos)) {
            level2.setBlockAndUpdate(pos, fire);
            this.blocksSetOnFire++;
        }
        for (int i = 0; i < additionalSources; i++) {
            BlockPos nearbyPos = pos.offset(this.random.nextInt(3) - 1, this.random.nextInt(3) - 1, this.random.nextInt(3) - 1);
            BlockState fire2 = BaseFireBlock.getState(level2, nearbyPos);
            if (level2.getBlockState(nearbyPos).isAir() && fire2.canSurvive(level2, nearbyPos)) {
                level2.setBlockAndUpdate(nearbyPos, fire2);
                this.blocksSetOnFire++;
            }
        }
    }

    private static void clearCopperOnLightningStrike(final Level level, final BlockPos struckPos) {
        BlockState struckState = level.getBlockState(struckPos);
        boolean isWaxed = HoneycombItem.WAX_OFF_BY_BLOCK.get().get(struckState.getBlock()) != null;
        boolean isWeatheringCopper = struckState.getBlock() instanceof WeatheringCopper;
        if (!isWeatheringCopper && !isWaxed) {
            return;
        }
        if (isWeatheringCopper) {
            level.setBlockAndUpdate(struckPos, WeatheringCopper.getFirst(level.getBlockState(struckPos)));
        }
        BlockPos.MutableBlockPos workPos = struckPos.mutable();
        RandomSource random = level.getRandom();
        int strikesCount = random.nextInt(3) + 3;
        for (int strike = 0; strike < strikesCount; strike++) {
            int stepCount = random.nextInt(8) + 1;
            randomWalkCleaningCopper(level, struckPos, workPos, stepCount);
        }
    }

    private static void randomWalkCleaningCopper(final Level level, final BlockPos originalStrikePos, final BlockPos.MutableBlockPos workPos, final int stepCount) {
        workPos.set(originalStrikePos);
        for (int step = 0; step < stepCount; step++) {
            Optional<BlockPos> stepPos = randomStepCleaningCopper(level, workPos);
            if (!stepPos.isEmpty()) {
                workPos.set(stepPos.get());
            } else {
                return;
            }
        }
    }

    private static Optional<BlockPos> randomStepCleaningCopper(final Level level, final BlockPos pos) {
        for (BlockPos candidate : BlockPos.randomInCube(level.getRandom(), 10, pos, 1)) {
            BlockState state = level.getBlockState(candidate);
            if (state.getBlock() instanceof WeatheringCopper) {
                WeatheringCopper.getPrevious(state).ifPresent(s -> {
                    level.setBlockAndUpdate(candidate, s);
                });
                level.levelEvent(LevelEvent.PARTICLES_ELECTRIC_SPARK, candidate, -1);
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double size = 64.0d * getViewScale();
        return distance < size * size;
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
    }

    @Override // net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
    }

    public int getBlocksSetOnFire() {
        return this.blocksSetOnFire;
    }

    public Stream<Entity> getHitEntities() {
        return this.hitEntities.stream().filter((v0) -> {
            return v0.isAlive();
        });
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        return false;
    }
}
