package net.minecraft.world.level.block.entity.trialspawner;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/TrialSpawnerState.class */
public enum TrialSpawnerState implements StringRepresentable {
    INACTIVE("inactive", 0, ParticleEmission.NONE, -1.0d, false),
    WAITING_FOR_PLAYERS("waiting_for_players", 4, ParticleEmission.SMALL_FLAMES, 200.0d, true),
    ACTIVE("active", 8, ParticleEmission.FLAMES_AND_SMOKE, 1000.0d, true),
    WAITING_FOR_REWARD_EJECTION("waiting_for_reward_ejection", 8, ParticleEmission.SMALL_FLAMES, -1.0d, false),
    EJECTING_REWARD("ejecting_reward", 8, ParticleEmission.SMALL_FLAMES, -1.0d, false),
    COOLDOWN("cooldown", 0, ParticleEmission.SMOKE_INSIDE_AND_TOP_FACE, -1.0d, false);
    
    private static final float DELAY_BEFORE_EJECT_AFTER_KILLING_LAST_MOB = 40.0f;
    private static final int TIME_BETWEEN_EACH_EJECTION = Mth.floor(30.0f);
    private final String name;
    private final int lightLevel;
    private final double spinningMobSpeed;
    private final ParticleEmission particleEmission;
    private final boolean isCapableOfSpawning;

    TrialSpawnerState(final String name, final int lightLevel, final ParticleEmission particleEmission, final double spinningMobSpeed, final boolean isCapableOfSpawning) {
        this.name = name;
        this.lightLevel = lightLevel;
        this.particleEmission = particleEmission;
        this.spinningMobSpeed = spinningMobSpeed;
        this.isCapableOfSpawning = isCapableOfSpawning;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public TrialSpawnerState tickAndGetNext(final BlockPos spawnerPos, final TrialSpawner trialSpawner, final ServerLevel serverLevel) {
        TrialSpawnerStateData data = trialSpawner.getStateData();
        TrialSpawnerConfig config = trialSpawner.activeConfig();
        RandomSource random = serverLevel.getRandom();
        switch (ordinal()) {
            case 0:
                if (data.getOrCreateDisplayEntity(trialSpawner, serverLevel, WAITING_FOR_PLAYERS) == null) {
                    return this;
                }
                return WAITING_FOR_PLAYERS;
            case 1:
                if (!trialSpawner.canSpawnInLevel(serverLevel)) {
                    data.resetStatistics();
                    return this;
                } else if (!data.hasMobToSpawn(trialSpawner, random)) {
                    return INACTIVE;
                } else {
                    data.tryDetectPlayers(serverLevel, spawnerPos, trialSpawner);
                    if (data.detectedPlayers.isEmpty()) {
                        return this;
                    }
                    return ACTIVE;
                }
            case 2:
                if (!trialSpawner.canSpawnInLevel(serverLevel)) {
                    data.resetStatistics();
                    return WAITING_FOR_PLAYERS;
                } else if (!data.hasMobToSpawn(trialSpawner, random)) {
                    return INACTIVE;
                } else {
                    int additionalPlayers = data.countAdditionalPlayers(spawnerPos);
                    data.tryDetectPlayers(serverLevel, spawnerPos, trialSpawner);
                    if (trialSpawner.isOminous()) {
                        spawnOminousOminousItemSpawner(serverLevel, spawnerPos, trialSpawner);
                    }
                    if (data.hasFinishedSpawningAllMobs(config, additionalPlayers)) {
                        if (data.haveAllCurrentMobsDied()) {
                            data.cooldownEndsAt = serverLevel.getGameTime() + trialSpawner.getTargetCooldownLength();
                            data.totalMobsSpawned = 0;
                            data.nextMobSpawnsAt = 0L;
                            return WAITING_FOR_REWARD_EJECTION;
                        }
                    } else if (data.isReadyToSpawnNextMob(serverLevel, config, additionalPlayers)) {
                        trialSpawner.spawnMob(serverLevel, spawnerPos).ifPresent(entityId -> {
                            data.currentMobs.add(entityId);
                            data.totalMobsSpawned++;
                            data.nextMobSpawnsAt = serverLevel.getGameTime() + config.ticksBetweenSpawn();
                            config.spawnPotentialsDefinition().getRandom(random).ifPresent(entry -> {
                                data.nextSpawnData = Optional.of(entry);
                                trialSpawner.markUpdated();
                            });
                        });
                    }
                    return this;
                }
            case 3:
                if (data.isReadyToOpenShutter(serverLevel, DELAY_BEFORE_EJECT_AFTER_KILLING_LAST_MOB, trialSpawner.getTargetCooldownLength())) {
                    serverLevel.playSound((Entity) null, spawnerPos, SoundEvents.TRIAL_SPAWNER_OPEN_SHUTTER, SoundSource.BLOCKS);
                    return EJECTING_REWARD;
                }
                return this;
            case 4:
                if (!data.isReadyToEjectItems(serverLevel, TIME_BETWEEN_EACH_EJECTION, trialSpawner.getTargetCooldownLength())) {
                    return this;
                }
                if (data.detectedPlayers.isEmpty()) {
                    serverLevel.playSound((Entity) null, spawnerPos, SoundEvents.TRIAL_SPAWNER_CLOSE_SHUTTER, SoundSource.BLOCKS);
                    data.ejectingLootTable = Optional.empty();
                    return COOLDOWN;
                }
                if (data.ejectingLootTable.isEmpty()) {
                    data.ejectingLootTable = config.lootTablesToEject().getRandom(random);
                }
                data.ejectingLootTable.ifPresent(lootTable -> {
                    trialSpawner.ejectReward(serverLevel, spawnerPos, lootTable);
                });
                data.detectedPlayers.remove(data.detectedPlayers.iterator().next());
                return this;
            case 5:
                data.tryDetectPlayers(serverLevel, spawnerPos, trialSpawner);
                if (!data.detectedPlayers.isEmpty()) {
                    data.totalMobsSpawned = 0;
                    data.nextMobSpawnsAt = 0L;
                    return ACTIVE;
                } else if (data.isCooldownFinished(serverLevel)) {
                    trialSpawner.removeOminous(serverLevel, spawnerPos);
                    data.reset();
                    return WAITING_FOR_PLAYERS;
                } else {
                    return this;
                }
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    private void spawnOminousOminousItemSpawner(final ServerLevel level, final BlockPos trialSpawnerPos, final TrialSpawner trialSpawner) {
        TrialSpawnerStateData data = trialSpawner.getStateData();
        TrialSpawnerConfig config = trialSpawner.activeConfig();
        ItemStack itemToDispense = data.getDispensingItems(level, config, trialSpawnerPos).getRandom(level.getRandom()).orElse(ItemStack.EMPTY);
        if (!itemToDispense.isEmpty() && timeToSpawnItemSpawner(level, data)) {
            calculatePositionToSpawnSpawner(level, trialSpawnerPos, trialSpawner, data).ifPresent(pos -> {
                OminousItemSpawner itemSpawner = OminousItemSpawner.create(level, itemToDispense);
                itemSpawner.snapTo(pos);
                level.addFreshEntity(itemSpawner);
                float pitch = ((level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2f) + 1.0f;
                level.playSound((Entity) null, BlockPos.containing(pos), SoundEvents.TRIAL_SPAWNER_SPAWN_ITEM_BEGIN, SoundSource.BLOCKS, 1.0f, pitch);
                data.cooldownEndsAt = level.getGameTime() + trialSpawner.ominousConfig().ticksBetweenItemSpawners();
            });
        }
    }

    private static Optional<Vec3> calculatePositionToSpawnSpawner(final ServerLevel level, final BlockPos trialSpawnerPos, final TrialSpawner trialSpawner, final TrialSpawnerStateData data) {
        Stream<UUID> stream = data.detectedPlayers.stream();
        Objects.requireNonNull(level);
        List<Player> nearbyPlayers = stream.map(this::getPlayerByUUID).filter((v0) -> {
            return Objects.nonNull(v0);
        }).filter(player -> {
            return !player.isCreative() && !player.isSpectator() && player.isAlive() && player.distanceToSqr(Vec3.atCenterOf(trialSpawnerPos)) <= ((double) Mth.square(trialSpawner.getRequiredPlayerRange()));
        }).toList();
        if (nearbyPlayers.isEmpty()) {
            return Optional.empty();
        }
        Entity entity = selectEntityToSpawnItemAbove(nearbyPlayers, data.currentMobs, trialSpawner, trialSpawnerPos, level);
        if (entity == null) {
            return Optional.empty();
        }
        return calculatePositionAbove(entity, level);
    }

    private static Optional<Vec3> calculatePositionAbove(final Entity entityToSpawnItemAbove, final ServerLevel level) {
        Vec3 entityPos = entityToSpawnItemAbove.position();
        Vec3 trySpawnPos = entityPos.relative(Direction.UP, entityToSpawnItemAbove.getBbHeight() + 2.0f + level.getRandom().nextInt(4));
        BlockHitResult hitResult = level.clip(new ClipContext(entityPos, trySpawnPos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        Vec3 down = Vec3.atCenterOf(hitResult.getBlockPos()).relative(Direction.DOWN, 1.0d);
        BlockPos blockPosDown = BlockPos.containing(down);
        if (!level.getBlockState(blockPosDown).getCollisionShape(level, blockPosDown).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(down);
    }

    private static Entity selectEntityToSpawnItemAbove(final List<Player> nearbyPlayers, final Set<UUID> mobIds, final TrialSpawner trialSpawner, final BlockPos spawnerPos, final ServerLevel level) {
        Stream<UUID> stream = mobIds.stream();
        Objects.requireNonNull(level);
        Stream<Entity> nearbyMobs = stream.map(this::getEntity).filter((v0) -> {
            return Objects.nonNull(v0);
        }).filter(target -> {
            return target.isAlive() && target.distanceToSqr(Vec3.atCenterOf(spawnerPos)) <= ((double) Mth.square(trialSpawner.getRequiredPlayerRange()));
        });
        RandomSource random = level.getRandom();
        List<? extends Entity> eligibleEntities = random.nextBoolean() ? nearbyMobs.toList() : nearbyPlayers;
        if (eligibleEntities.isEmpty()) {
            return null;
        }
        if (eligibleEntities.size() == 1) {
            return (Entity) eligibleEntities.getFirst();
        }
        return (Entity) Util.getRandom(eligibleEntities, random);
    }

    private boolean timeToSpawnItemSpawner(final ServerLevel serverLevel, final TrialSpawnerStateData data) {
        return serverLevel.getGameTime() >= data.cooldownEndsAt;
    }

    public int lightLevel() {
        return this.lightLevel;
    }

    public double spinningMobSpeed() {
        return this.spinningMobSpeed;
    }

    public boolean hasSpinningMob() {
        return this.spinningMobSpeed >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    public boolean isCapableOfSpawning() {
        return this.isCapableOfSpawning;
    }

    public void emitParticles(final Level level, final BlockPos blockPos, final boolean isOminous) {
        this.particleEmission.emit(level, level.getRandom(), blockPos, isOminous);
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/TrialSpawnerState$LightLevel.class */
    private static class LightLevel {
        private static final int UNLIT = 0;
        private static final int HALF_LIT = 4;
        private static final int LIT = 8;

        private LightLevel() {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/TrialSpawnerState$SpinningMob.class */
    private static class SpinningMob {
        private static final double NONE = -1.0d;
        private static final double SLOW = 200.0d;
        private static final double FAST = 1000.0d;

        private SpinningMob() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/trialspawner/TrialSpawnerState$ParticleEmission.class */
    public interface ParticleEmission {
        public static final ParticleEmission NONE = level, random, pos, isOminous -> {
        };
        public static final ParticleEmission SMALL_FLAMES = level, random, pos, isOminous -> {
            if (random.nextInt(2) == 0) {
                Vec3 vec = Vec3.atCenterOf(pos).offsetRandom(random, 0.9f);
                addParticle(isOminous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME, vec, level);
            }
        };
        public static final ParticleEmission FLAMES_AND_SMOKE = level, random, pos, isOminous -> {
            Vec3 vec = Vec3.atCenterOf(pos).offsetRandom(random, 1.0f);
            addParticle(ParticleTypes.SMOKE, vec, level);
            addParticle(isOminous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, vec, level);
        };
        public static final ParticleEmission SMOKE_INSIDE_AND_TOP_FACE = level, random, pos, isOminous -> {
            Vec3 vec = Vec3.atCenterOf(pos).offsetRandom(random, 0.9f);
            if (random.nextInt(3) == 0) {
                addParticle(ParticleTypes.SMOKE, vec, level);
            }
            if (level.getGameTime() % 20 == 0) {
                Vec3 topFaceVec = Vec3.atCenterOf(pos).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                int smokeCount = level.getRandom().nextInt(4) + 20;
                for (int i = 0; i < smokeCount; i++) {
                    addParticle(ParticleTypes.SMOKE, topFaceVec, level);
                }
            }
        };

        void emit(final Level level, final RandomSource random, final BlockPos blockPos, final boolean isOminous);

        private static void addParticle(final SimpleParticleType smoke, final Vec3 vec, final Level level) {
            level.addParticle(smoke, vec.x(), vec.y(), vec.z(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }
}
