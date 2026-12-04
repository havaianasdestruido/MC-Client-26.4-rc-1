package net.minecraft.world.level;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressStructure;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/NaturalSpawner.class */
public final class NaturalSpawner {
    private static final int MIN_SPAWN_DISTANCE = 24;
    public static final int SPAWN_DISTANCE_CHUNK = 8;
    public static final int SPAWN_DISTANCE_BLOCK = 128;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int INSCRIBED_SQUARE_SPAWN_DISTANCE_CHUNK = Mth.floor(8.0f / Mth.SQRT_OF_TWO);
    private static final int MAGIC_NUMBER = (int) Math.pow(17.0d, 2.0d);
    private static final MobCategory[] SPAWNING_CATEGORIES = (MobCategory[]) Stream.of((Object[]) MobCategory.values()).filter(c -> {
        return c != MobCategory.MISC;
    }).toArray(x$0 -> {
        return new MobCategory[x$0];
    });

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/NaturalSpawner$AfterSpawnCallback.class */
    public interface AfterSpawnCallback {
        void run(final Mob mob, final ChunkAccess levelChunk);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/NaturalSpawner$ChunkGetter.class */
    public interface ChunkGetter {
        void query(final long chunkKey, Consumer<LevelChunk> output);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/NaturalSpawner$SpawnPredicate.class */
    public interface SpawnPredicate {
        boolean test(final EntityType<?> type, final ServerLevel level, final BlockPos blockPos, final ChunkAccess levelChunk);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/NaturalSpawner$SpawnState.class */
    public static class SpawnState {
        private final int spawnableChunkCount;
        private final Object2IntOpenHashMap<MobCategory> mobCategoryCounts;
        private final PotentialCalculator spawnPotential;
        private final Object2IntMap<MobCategory> unmodifiableMobCategoryCounts;
        private final LocalMobCapCalculator localMobCapCalculator;
        private BlockPos lastCheckedPos;
        private EntityType<?> lastCheckedType;
        private double lastCharge;

        private SpawnState(final int spawnableChunkCount, final Object2IntOpenHashMap<MobCategory> mobCategoryCounts, final PotentialCalculator spawnPotential, final LocalMobCapCalculator localMobCapCalculator) {
            this.spawnableChunkCount = spawnableChunkCount;
            this.mobCategoryCounts = mobCategoryCounts;
            this.spawnPotential = spawnPotential;
            this.localMobCapCalculator = localMobCapCalculator;
            this.unmodifiableMobCategoryCounts = Object2IntMaps.unmodifiable(mobCategoryCounts);
        }

        private boolean canSpawn(final EntityType<?> type, final Level level, final BlockPos testPos, final ChunkAccess chunk) {
            this.lastCheckedPos = testPos;
            this.lastCheckedType = type;
            MobSpawnSettings naturalMobSpawns = (MobSpawnSettings) level.environmentAttributes().getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, testPos);
            MobSpawnSettings.MobSpawnCost mobSpawnCost = naturalMobSpawns.getMobSpawnCost(type);
            if (mobSpawnCost == null) {
                this.lastCharge = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
                return true;
            }
            double charge = mobSpawnCost.charge();
            this.lastCharge = charge;
            double energyChange = this.spawnPotential.getPotentialEnergyChange(testPos, charge);
            return energyChange <= mobSpawnCost.energyBudget();
        }

        private void afterSpawn(final Mob mob, final ChunkAccess chunk) {
            double charge;
            EntityType<?> type = mob.getType();
            BlockPos pos = mob.blockPosition();
            if (pos.equals(this.lastCheckedPos) && type == this.lastCheckedType) {
                charge = this.lastCharge;
            } else {
                MobSpawnSettings naturalMobSpawns = (MobSpawnSettings) mob.level().environmentAttributes().getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, pos);
                MobSpawnSettings.MobSpawnCost mobSpawnCost = naturalMobSpawns.getMobSpawnCost(type);
                if (mobSpawnCost != null) {
                    charge = mobSpawnCost.charge();
                } else {
                    charge = 0.0d;
                }
            }
            this.spawnPotential.addCharge(pos, charge);
            MobCategory category = type.getCategory();
            this.mobCategoryCounts.addTo(category, 1);
            this.localMobCapCalculator.addMob(ChunkPos.containing(pos), category);
        }

        public int getSpawnableChunkCount() {
            return this.spawnableChunkCount;
        }

        public Object2IntMap<MobCategory> getMobCategoryCounts() {
            return this.unmodifiableMobCategoryCounts;
        }

        private boolean canSpawnForCategoryGlobal(final MobCategory mobCategory) {
            int maxMobCount = (mobCategory.getMaxInstancesPerChunk() * this.spawnableChunkCount) / NaturalSpawner.MAGIC_NUMBER;
            return this.mobCategoryCounts.getInt(mobCategory) < maxMobCount;
        }

        private boolean canSpawnForCategoryLocal(final MobCategory mobCategory, final ChunkPos chunkPos) {
            return this.localMobCapCalculator.canSpawn(mobCategory, chunkPos) || SharedConstants.DEBUG_IGNORE_LOCAL_MOB_CAP;
        }
    }

    private NaturalSpawner() {
    }

    public static SpawnState createState(final int spawnableChunkCount, final ServerLevel level, final ChunkGetter chunkGetter, final LocalMobCapCalculator localMobCapCalculator) {
        Iterable<Entity> entities = level.getAllEntities();
        PotentialCalculator spawnPotential = new PotentialCalculator();
        Object2IntOpenHashMap<MobCategory> mobCounts = new Object2IntOpenHashMap<>();
        for (Entity entity : entities) {
            if (entity instanceof Mob) {
                Mob mob = (Mob) entity;
                if (!mob.isPersistenceRequired() && !mob.requiresCustomPersistence()) {
                }
            }
            MobCategory category = entity.getType().getCategory();
            if (category != MobCategory.MISC) {
                BlockPos pos = entity.blockPosition();
                chunkGetter.query(ChunkPos.pack(pos), chunk -> {
                    MobSpawnSettings naturalMobSpawns = (MobSpawnSettings) level.environmentAttributes().getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, pos);
                    MobSpawnSettings.MobSpawnCost mobSpawnCost = naturalMobSpawns.getMobSpawnCost(entity.getType());
                    if (mobSpawnCost != null) {
                        spawnPotential.addCharge(entity.blockPosition(), mobSpawnCost.charge());
                    }
                    if (entity instanceof Mob) {
                        localMobCapCalculator.addMob(chunk.getPos(), category);
                    }
                    mobCounts.addTo(category, 1);
                });
            }
        }
        return new SpawnState(spawnableChunkCount, mobCounts, spawnPotential, localMobCapCalculator);
    }

    public static List<MobCategory> getFilteredSpawningCategories(final SpawnState state, final boolean spawnEnemies, final boolean spawnPersistent) {
        MobCategory[] mobCategoryArr;
        List<MobCategory> spawningCategories = new ArrayList<>(SPAWNING_CATEGORIES.length);
        for (MobCategory mobCategory : SPAWNING_CATEGORIES) {
            if ((spawnEnemies || mobCategory.isFriendly()) && ((spawnPersistent || !mobCategory.isPersistent()) && state.canSpawnForCategoryGlobal(mobCategory))) {
                spawningCategories.add(mobCategory);
            }
        }
        return spawningCategories;
    }

    public static void spawnForChunk(final ServerLevel level, final LevelChunk chunk, final SpawnState state, final List<MobCategory> spawningCategories) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("spawner");
        for (MobCategory mobCategory : spawningCategories) {
            if (state.canSpawnForCategoryLocal(mobCategory, chunk.getPos())) {
                Objects.requireNonNull(state);
                SpawnPredicate spawnPredicate = (v1, v2, v3, v4) -> {
                    return r3.canSpawn(v1, v2, v3, v4);
                };
                Objects.requireNonNull(state);
                spawnCategoryForChunk(mobCategory, level, chunk, spawnPredicate, this::afterSpawn);
            }
        }
        profiler.pop();
    }

    public static void spawnCategoryForChunk(final MobCategory mobCategory, final ServerLevel level, final LevelChunk chunk, final SpawnPredicate extraTest, final AfterSpawnCallback spawnCallback) {
        BlockPos start = getRandomPosWithin(level, chunk);
        if (start.getY() < level.getMinY() + 1) {
            return;
        }
        spawnCategoryForPosition(mobCategory, level, chunk, start, extraTest, spawnCallback);
    }

    @VisibleForDebug
    public static void spawnCategoryForPosition(final MobCategory mobCategory, final ServerLevel level, final BlockPos start) {
        spawnCategoryForPosition(mobCategory, level, level.getChunk(start), start, entityType, serverLevel, blockPos, chunkAccess -> {
            return true;
        }, mob, chunkAccess2 -> {
        });
    }

    /* JADX WARN: Code restructure failed: missing block: B:48:0x01e5, code lost:
        continue;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static void spawnCategoryForPosition(final net.minecraft.world.entity.MobCategory r11, final net.minecraft.server.level.ServerLevel r12, final net.minecraft.world.level.chunk.ChunkAccess r13, final net.minecraft.core.BlockPos r14, final net.minecraft.world.level.NaturalSpawner.SpawnPredicate r15, final net.minecraft.world.level.NaturalSpawner.AfterSpawnCallback r16) {
        /*
            Method dump skipped, instructions count: 492
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.NaturalSpawner.spawnCategoryForPosition(net.minecraft.world.entity.MobCategory, net.minecraft.server.level.ServerLevel, net.minecraft.world.level.chunk.ChunkAccess, net.minecraft.core.BlockPos, net.minecraft.world.level.NaturalSpawner$SpawnPredicate, net.minecraft.world.level.NaturalSpawner$AfterSpawnCallback):void");
    }

    private static boolean isRightDistanceToPlayerAndSpawnPoint(final ServerLevel level, final ChunkAccess chunk, final BlockPos.MutableBlockPos pos, final double nearestPlayerDistanceSqr) {
        if (nearestPlayerDistanceSqr <= 576.0d) {
            return false;
        }
        LevelData.RespawnData respawnData = level.getRespawnData();
        if (respawnData.dimension() == level.dimension() && respawnData.pos().closerToCenterThan(new Vec3(pos.getX() + 0.5d, pos.getY(), pos.getZ() + 0.5d), 24.0d)) {
            return false;
        }
        ChunkPos chunkPos = ChunkPos.containing(pos);
        return Objects.equals(chunkPos, chunk.getPos()) || level.canSpawnEntitiesInChunk(chunkPos);
    }

    private static boolean isValidSpawnPostitionForType(final ServerLevel level, final MobCategory mobCategory, final StructureManager structureManager, final ChunkGenerator generator, final MobSpawnSettings.SpawnerData currentSpawnData, final BlockPos.MutableBlockPos pos, final double nearestPlayerDistanceSqr) {
        EntityType<?> type = currentSpawnData.type();
        if (type.getCategory() == MobCategory.MISC) {
            return false;
        }
        if ((!type.canSpawnFarFromPlayer() && nearestPlayerDistanceSqr > type.getCategory().getDespawnDistance() * type.getCategory().getDespawnDistance()) || !type.canSummon() || !canSpawnMobAt(level, structureManager, generator, mobCategory, currentSpawnData, pos) || !SpawnPlacements.isSpawnPositionOk(type, level, pos) || !SpawnPlacements.checkSpawnRules(type, level, EntitySpawnReason.NATURAL, pos, level.random) || !level.noCollision(type.getSpawnAABB(pos.getX() + 0.5d, pos.getY(), pos.getZ() + 0.5d))) {
            return false;
        }
        return true;
    }

    private static Mob getMobForSpawn(final ServerLevel level, final EntityType<?> type) {
        try {
            Object create = type.create(level, EntitySpawnReason.NATURAL);
            if (create instanceof Mob) {
                Mob mob = (Mob) create;
                return mob;
            }
            LOGGER.warn("Can't spawn entity of type: {}", BuiltInRegistries.ENTITY_TYPE.getKey(type));
            return null;
        } catch (Exception e) {
            LOGGER.warn("Failed to create mob", e);
            return null;
        }
    }

    private static boolean isValidPositionForMob(final ServerLevel level, final Mob mob, final double nearestPlayerDistanceSqr) {
        return (nearestPlayerDistanceSqr <= ((double) (mob.getType().getCategory().getDespawnDistance() * mob.getType().getCategory().getDespawnDistance())) || !mob.removeWhenFarAway(nearestPlayerDistanceSqr)) && mob.checkSpawnRules(level, EntitySpawnReason.NATURAL) && mob.checkSpawnObstruction(level);
    }

    private static Optional<MobSpawnSettings.SpawnerData> getRandomSpawnMobAt(final ServerLevel level, final StructureManager structureManager, final ChunkGenerator generator, final MobCategory mobCategory, final RandomSource random, final BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        if (mobCategory == MobCategory.WATER_AMBIENT && biome.is(BiomeTags.REDUCED_WATER_AMBIENT_SPAWNS) && random.nextFloat() < 0.98f) {
            return Optional.empty();
        }
        return mobsAt(level, structureManager, generator, mobCategory, pos).getRandom(random);
    }

    private static boolean canSpawnMobAt(final ServerLevel level, final StructureManager structureManager, final ChunkGenerator generator, final MobCategory mobCategory, final MobSpawnSettings.SpawnerData spawnerData, final BlockPos pos) {
        return mobsAt(level, structureManager, generator, mobCategory, pos).contains(spawnerData);
    }

    private static WeightedList<MobSpawnSettings.SpawnerData> mobsAt(final ServerLevel level, final StructureManager structureManager, final ChunkGenerator generator, final MobCategory mobCategory, final BlockPos pos) {
        if (isInNetherFortressBounds(pos, level, mobCategory, structureManager)) {
            return NetherFortressStructure.FORTRESS_ENEMIES;
        }
        return generator.getMobsAt(level, structureManager, mobCategory, pos);
    }

    public static boolean isInNetherFortressBounds(final BlockPos pos, final ServerLevel level, final MobCategory category, final StructureManager structureManager) {
        Structure fortress;
        return category == MobCategory.MONSTER && level.getBlockState(pos.below()).is((BlockState) Blocks.NETHER_BRICKS) && (fortress = (Structure) structureManager.registryAccess().lookupOrThrow((ResourceKey) Registries.STRUCTURE).getValue(BuiltinStructures.FORTRESS)) != null && structureManager.getStructureAt(pos, fortress) != null;
    }

    private static BlockPos getRandomPosWithin(final Level level, final LevelChunk chunk) {
        ChunkPos pos = chunk.getPos();
        int x = pos.getMinBlockX() + level.random.nextInt(16);
        int z = pos.getMinBlockZ() + level.random.nextInt(16);
        int topEmptyY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) + 1;
        int y = Mth.randomBetweenInclusive(level.random, level.getMinY(), topEmptyY);
        return new BlockPos(x, y, z);
    }

    public static boolean isValidEmptySpawnBlock(final BlockGetter level, final BlockPos pos, final BlockState blockState, final FluidState fluidState, final EntityType<?> type) {
        if (blockState.isCollisionShapeFullBlock(level, pos) || blockState.isSignalSource() || !fluidState.isEmpty() || blockState.is((TagKey) BlockTags.PREVENT_MOB_SPAWNING_INSIDE) || type.isBlockDangerous(blockState)) {
            return false;
        }
        return true;
    }

    /* JADX WARN: Type inference failed for: r0v89, types: [net.minecraft.world.entity.Entity] */
    public static void spawnMobsForChunkGeneration(final ServerLevelAccessor level, final BlockPos sourcePos, final ChunkPos chunkPos, final RandomSource random) {
        if (!((Boolean) level.getLevel().getGameRules().get(GameRules.SPAWN_MOBS)).booleanValue()) {
            return;
        }
        EnvironmentAttributeReader attributes = level.environmentAttributes();
        MobSpawnSettings mobSettings = (MobSpawnSettings) attributes.getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, sourcePos);
        WeightedList<MobSpawnSettings.SpawnerData> mobs = mobSettings.getMobsToSpawn(MobCategory.CREATURE);
        if (mobs.isEmpty()) {
            return;
        }
        float creatureProbability = ((Float) attributes.getValue(EnvironmentAttributes.CREATURE_WORLD_GEN_SPAWN_PROBABILITY, sourcePos)).floatValue();
        int xo = chunkPos.getMinBlockX();
        int zo = chunkPos.getMinBlockZ();
        while (random.nextFloat() < creatureProbability) {
            Optional<MobSpawnSettings.SpawnerData> nextSpawnerData = mobs.getRandom(random);
            if (!nextSpawnerData.isEmpty()) {
                MobSpawnSettings.SpawnerData spawnerData = nextSpawnerData.get();
                int count = spawnerData.count().sample(random);
                SpawnGroupData groupSpawnData = null;
                int x = xo + random.nextInt(16);
                int z = zo + random.nextInt(16);
                for (int i = 0; i < count; i++) {
                    boolean success = false;
                    for (int attempts = 0; !success && attempts < 4; attempts++) {
                        BlockPos pos = getTopNonCollidingPos(level, spawnerData.type(), x, z);
                        if (spawnerData.type().canSummon() && SpawnPlacements.isSpawnPositionOk(spawnerData.type(), level, pos)) {
                            float width = spawnerData.type().getWidth();
                            double fx = Math.clamp(x, xo + width, (xo + 16.0d) - width);
                            double fz = Math.clamp(z, zo + width, (zo + 16.0d) - width);
                            if (level.noCollision(spawnerData.type().getSpawnAABB(fx, pos.getY(), fz)) && SpawnPlacements.checkSpawnRules(spawnerData.type(), level, EntitySpawnReason.CHUNK_GENERATION, BlockPos.containing(fx, pos.getY(), fz), level.getRandom())) {
                                try {
                                    ?? create = spawnerData.type().create(level.getLevel(), EntitySpawnReason.NATURAL);
                                    if (create != 0) {
                                        create.snapTo(fx, pos.getY(), fz, random.nextFloat() * 360.0f, 0.0f);
                                        if (create instanceof Mob) {
                                            Mob mob = (Mob) create;
                                            if (mob.checkSpawnRules(level, EntitySpawnReason.CHUNK_GENERATION) && mob.checkSpawnObstruction(level)) {
                                                groupSpawnData = mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.CHUNK_GENERATION, groupSpawnData);
                                                level.addFreshEntityWithPassengers(mob);
                                                success = true;
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    LOGGER.warn("Failed to create mob", e);
                                }
                            }
                        }
                        x += random.nextInt(5) - random.nextInt(5);
                        int nextInt = z + (random.nextInt(5) - random.nextInt(5));
                        while (true) {
                            z = nextInt;
                            if (x < xo || x >= xo + 16 || z < zo || z >= zo + 16) {
                                x = (x + random.nextInt(5)) - random.nextInt(5);
                                nextInt = (z + random.nextInt(5)) - random.nextInt(5);
                            }
                        }
                    }
                }
            }
        }
    }

    private static BlockPos getTopNonCollidingPos(final LevelReader level, final EntityType<?> type, final int x, final int z) {
        int levelHeight = level.getHeight(SpawnPlacements.getHeightmapType(type), x, z);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, levelHeight, z);
        if (level.dimensionType().hasCeiling()) {
            do {
                pos.move(Direction.DOWN);
            } while (!level.getBlockState(pos).isAir());
            do {
                pos.move(Direction.DOWN);
                if (!level.getBlockState(pos).isAir()) {
                    break;
                }
            } while (pos.getY() > level.getMinY());
        }
        return SpawnPlacements.getPlacementType(type).adjustSpawnPosition(level, pos.immutable());
    }
}
