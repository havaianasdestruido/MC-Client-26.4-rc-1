package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportType;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.SleepStatus;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.Continuation;
import net.minecraft.util.CsvOutput;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.LevelDebugSynchronizers;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ReputationEventHandler;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.EntityStorage;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.entity.EntityPersistentStorage;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventDispatcher;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathTypeCache;
import net.minecraft.world.level.portal.PortalForcer;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.saveddata.WeatherData;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapIndex;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/level/ServerLevel.class */
public class ServerLevel extends Level implements WorldGenLevel, ServerEntityGetter {
    private static final int EMPTY_TIME_NO_TICK = 300;
    private static final int MAX_SCHEDULED_TICKS_PER_TICK = 65536;
    private final List<ServerPlayer> players;
    private final ServerChunkCache chunkSource;
    private final MinecraftServer server;
    private final ServerLevelData serverLevelData;
    private final EntityTickList entityTickList;
    private final ServerWaypointManager waypointManager;
    private EnvironmentAttributeSystem environmentAttributes;
    private final PersistentEntitySectionManager<Entity> entityManager;
    private final GameEventDispatcher gameEventDispatcher;
    public boolean noSave;
    private final SleepStatus sleepStatus;
    private int emptyTime;
    private final PortalForcer portalForcer;
    private final LevelTicks<Block> blockTicks;
    private final LevelTicks<Fluid> fluidTicks;
    private final PathTypeCache pathTypesByPosCache;
    private final Set<Mob> navigatingMobs;
    private volatile boolean isUpdatingNavigations;
    protected final Raids raids;
    private final ObjectLinkedOpenHashSet<BlockEventData> blockEvents;
    private final List<BlockEventData> blockEventsToReschedule;
    private boolean handlingTick;
    private final List<CustomSpawner> customSpawners;
    private EnderDragonFight dragonFight;
    private final Int2ObjectMap<EnderDragonPart> dragonParts;
    private final BiomeManager uncachedBiomeResolver;
    private final StructureManager structureManager;
    private final StructureCheck structureCheck;
    private final boolean tickTime;
    private final LevelDebugSynchronizers debugSynchronizers;
    public static final BlockPos END_SPAWN_POINT = new BlockPos(100, 50, 0);
    public static final IntProvider RAIN_DELAY = UniformInt.of(12000, 180000);
    public static final IntProvider RAIN_DURATION = UniformInt.of(12000, 24000);
    private static final IntProvider THUNDER_DELAY = UniformInt.of(12000, 180000);
    public static final IntProvider THUNDER_DURATION = UniformInt.of(3600, 15600);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicInteger ENTITY_COUNTER = new AtomicInteger();

    public ServerLevel(final MinecraftServer server, final Executor executor, final LevelStorageSource.LevelStorageAccess levelStorage, final ServerLevelData levelData, final ResourceKey<Level> dimension, final LevelStem levelStem, final List<CustomSpawner> customSpawners, final boolean tickTime) {
        super(levelData, dimension, server.registryAccess(), levelStem.type(), false, server.getMaxChainedNeighborUpdates());
        this.players = new ArrayList();
        this.entityTickList = new EntityTickList();
        this.blockTicks = new LevelTicks<>(this::isPositionTickingWithEntitiesLoaded);
        this.fluidTicks = new LevelTicks<>(this::isPositionTickingWithEntitiesLoaded);
        this.pathTypesByPosCache = new PathTypeCache();
        this.navigatingMobs = new ObjectOpenHashSet();
        this.blockEvents = new ObjectLinkedOpenHashSet<>();
        this.blockEventsToReschedule = new ArrayList(64);
        this.dragonParts = new Int2ObjectOpenHashMap();
        this.debugSynchronizers = new LevelDebugSynchronizers(this);
        this.tickTime = tickTime;
        this.server = server;
        this.customSpawners = customSpawners;
        this.serverLevelData = levelData;
        ChunkGenerator generator = levelStem.generator();
        boolean syncWrites = server.forceSynchronousWrites();
        DataFixer fixerUpper = server.getFixerUpper();
        EntityPersistentStorage<Entity> entityStorage = new EntityStorage(new SimpleRegionStorage(new RegionStorageInfo(levelStorage.getLevelId(), dimension, StructureTemplate.ENTITIES_TAG), levelStorage.getDimensionPath(dimension).resolve(StructureTemplate.ENTITIES_TAG), fixerUpper, syncWrites, DataFixTypes.ENTITY_CHUNK), this, server);
        this.entityManager = new PersistentEntitySectionManager<>(Entity.class, new EntityCallbacks(this), entityStorage);
        StructureTemplateManager structureTemplateManager = server.getStructureTemplateManager();
        int viewDistance = server.getPlayerList().getViewDistance();
        int simulationDistance = server.getPlayerList().getSimulationDistance();
        PersistentEntitySectionManager<Entity> persistentEntitySectionManager = this.entityManager;
        Objects.requireNonNull(persistentEntitySectionManager);
        this.chunkSource = new ServerChunkCache(this, levelStorage, fixerUpper, structureTemplateManager, executor, generator, viewDistance, simulationDistance, syncWrites, this::updateChunkStatus);
        this.chunkSource.getGeneratorState().ensureStructuresGenerated();
        this.portalForcer = new PortalForcer(this);
        if (canHaveWeather()) {
            prepareWeather(server.getWeatherData());
        }
        this.raids = (Raids) getDataStorage().computeIfAbsent(Raids.TYPE);
        if (!server.isSingleplayer()) {
            levelData.setGameType(server.getDefaultGameType());
        }
        WorldGenSettings worldGenSettings = server.getWorldGenSettings();
        WorldOptions options = worldGenSettings.options();
        long seed = options.seed();
        this.structureCheck = new StructureCheck(this.chunkSource.chunkScanner(), registryAccess(), server.getStructureTemplateManager(), dimension, generator, this.chunkSource.randomState(), this, generator.getBiomeSource(), seed, fixerUpper);
        this.structureManager = new StructureManager(this, options, this.structureCheck);
        if (dimensionType().hasEnderDragonFight()) {
            this.dragonFight = (EnderDragonFight) getDataStorage().computeIfAbsent(EnderDragonFight.TYPE);
            this.dragonFight.init(this, seed, BlockPos.ZERO);
        }
        this.sleepStatus = new SleepStatus();
        this.gameEventDispatcher = new GameEventDispatcher(this);
        this.waypointManager = new ServerWaypointManager();
        this.environmentAttributes = EnvironmentAttributeSystem.builder().addDefaultLayers(this).build();
        this.uncachedBiomeResolver = new BiomeManager(getChunkSource().getGenerator().getBiomeSource().createUncachedResolver(getChunkSource().randomState()), BiomeManager.obfuscateSeed(seed));
        updateSkyBrightness();
    }

    @Override // net.minecraft.world.level.Level
    public int getNextEntityId() {
        int i = 0;
        while (true) {
            int id = i;
            if (id == 0 || this.chunkSource.hasEntityWithId(id)) {
                i = ENTITY_COUNTER.incrementAndGet();
            } else {
                return id;
            }
        }
    }

    @VisibleForTesting
    @Deprecated
    public void setDragonFight(final EnderDragonFight fight) {
        this.dragonFight = fight;
    }

    @Override // net.minecraft.world.level.LevelReader
    public Holder<Biome> getUncachedBiome(final int x, final int y, final int z) {
        return this.uncachedBiomeResolver.getBiome(x, y, z);
    }

    public StructureManager structureManager() {
        return this.structureManager;
    }

    @Override // net.minecraft.world.level.Level
    public ServerClockManager clockManager() {
        return this.server.clockManager();
    }

    @Override // net.minecraft.world.level.Level, net.minecraft.world.level.LevelReader
    public EnvironmentAttributeSystem environmentAttributes() {
        return this.environmentAttributes;
    }

    @VisibleForTesting
    @Deprecated
    public EnvironmentAttributeSystem setEnvironmentAttributes(final EnvironmentAttributeSystem environmentAttributes) {
        EnvironmentAttributeSystem previous = this.environmentAttributes;
        this.environmentAttributes = environmentAttributes;
        return previous;
    }

    public void tick(final BooleanSupplier haveTime) {
        ProfilerFiller profiler = Profiler.get();
        this.handlingTick = true;
        environmentAttributes().invalidateTickCache();
        TickRateManager tickRateManager = tickRateManager();
        boolean runs = tickRateManager.runsNormally();
        if (runs) {
            profiler.push("world border");
            getWorldBorder().tick();
            profiler.popPush("weather");
            advanceWeatherCycle();
            profiler.pop();
        }
        int percentage = ((Integer) getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE)).intValue();
        if (this.sleepStatus.areEnoughSleeping(percentage) && this.sleepStatus.areEnoughDeepSleeping(percentage, this.players)) {
            Optional<Holder<WorldClock>> defaultClock = dimensionType().defaultClock();
            if (((Boolean) getGameRules().get(GameRules.ADVANCE_TIME)).booleanValue() && defaultClock.isPresent()) {
                this.server.clockManager().moveToTimeMarker(defaultClock.get(), ClockTimeMarkers.WAKE_UP_FROM_SLEEP);
            }
            wakeUpAllPlayers();
            if (((Boolean) getGameRules().get(GameRules.ADVANCE_WEATHER)).booleanValue() && isRaining()) {
                resetWeatherCycle();
            }
        }
        updateSkyBrightness();
        if (runs) {
            tickTime();
        }
        profiler.push("tickPending");
        if (runs) {
            long gameTime = getGameTime();
            profiler.push("blockTicks");
            this.blockTicks.tick(gameTime, 65536, this::tickBlock);
            profiler.popPush("fluidTicks");
            this.fluidTicks.tick(gameTime, 65536, this::tickFluid);
            profiler.pop();
        }
        profiler.popPush("raid");
        if (runs) {
            this.raids.tick(this);
        }
        profiler.popPush("chunkSource");
        getChunkSource().tick(haveTime, true);
        profiler.popPush("blockEvents");
        if (runs) {
            runBlockEvents();
        }
        this.handlingTick = false;
        profiler.pop();
        boolean isActive = this.chunkSource.hasActiveTickets();
        if (isActive) {
            resetEmptyTime();
        }
        if (runs) {
            this.emptyTime++;
        }
        if (this.emptyTime < 300) {
            profiler.push(StructureTemplate.ENTITIES_TAG);
            if (this.dragonFight != null && runs) {
                profiler.push("dragonFight");
                this.dragonFight.tick();
                profiler.pop();
            }
            this.entityTickList.forEach(entity -> {
                if (entity.isRemoved() || tickRateManager.isEntityFrozen(entity)) {
                    return;
                }
                profiler.push("checkDespawn");
                entity.checkDespawn();
                profiler.pop();
                if (!(entity instanceof ServerPlayer) && !this.chunkSource.chunkMap.getDistanceManager().inEntityTickingRange(entity.chunkPosition().pack())) {
                    return;
                }
                Entity vehicle = entity.getVehicle();
                if (vehicle != null) {
                    if (vehicle.isRemoved() || !vehicle.hasPassenger(entity)) {
                        entity.stopRiding();
                    } else {
                        return;
                    }
                }
                profiler.push("tick");
                guardEntityTick(this::tickNonPassenger, entity);
                profiler.pop();
            });
            profiler.popPush("blockEntities");
            tickBlockEntities();
            profiler.pop();
        }
        profiler.push("entityManagement");
        this.entityManager.tick();
        profiler.popPush("entityTracking");
        getChunkSource().chunkMap.sendEntityChanges();
        profiler.pop();
        profiler.push("debugSynchronizers");
        if (this.debugSynchronizers.hasAnySubscriberFor(DebugSubscriptions.NEIGHBOR_UPDATES)) {
            this.neighborUpdater.setDebugListener(blockPos -> {
                this.debugSynchronizers.broadcastEventToTracking(blockPos, DebugSubscriptions.NEIGHBOR_UPDATES, blockPos);
            });
        } else {
            this.neighborUpdater.setDebugListener(null);
        }
        this.debugSynchronizers.tick(this.server.debugSubscribers());
        profiler.pop();
        this.chunkSource.randomState().garbageCollect();
    }

    @Override // net.minecraft.world.level.Level
    public boolean shouldTickBlocksAt(final long chunkPos) {
        return this.chunkSource.chunkMap.getDistanceManager().inBlockTickingRange(chunkPos);
    }

    protected void tickTime() {
        if (!this.tickTime) {
            return;
        }
        long time = this.levelData.getGameTime() + 1;
        this.serverLevelData.setGameTime(time);
        Profiler.get().push("scheduledFunctions");
        this.server.getScheduledEvents().tick(this.server, time);
        Profiler.get().pop();
    }

    public void tickCustomSpawners(final boolean spawnEnemies) {
        for (CustomSpawner spawner : this.customSpawners) {
            spawner.tick(this, spawnEnemies);
        }
    }

    private void wakeUpAllPlayers() {
        this.sleepStatus.removeAllSleepers();
        ((List) this.players.stream().filter((v0) -> {
            return v0.isSleeping();
        }).collect(Collectors.toList())).forEach(player -> {
            player.stopSleepInBed(false, false);
        });
    }

    public void tickChunk(final LevelChunk chunk, final int tickSpeed) {
        ChunkPos chunkPos = chunk.getPos();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("iceandsnow");
        for (int i = 0; i < tickSpeed; i++) {
            if (this.random.nextInt(48) == 0) {
                tickPrecipitation(getBlockRandomPos(minX, 0, minZ, 15));
            }
        }
        profiler.popPush("tickBlocks");
        if (tickSpeed > 0) {
            LevelChunkSection[] sections = chunk.getSections();
            for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                LevelChunkSection section = sections[sectionIndex];
                if (section.isRandomlyTicking()) {
                    int sectionY = chunk.getSectionYFromSectionIndex(sectionIndex);
                    int minYInSection = SectionPos.sectionToBlockCoord(sectionY);
                    for (int i2 = 0; i2 < tickSpeed; i2++) {
                        BlockPos pos = getBlockRandomPos(minX, minYInSection, minZ, 15);
                        profiler.push("randomTick");
                        BlockState blockState = section.getBlockState(pos.getX() - minX, pos.getY() - minYInSection, pos.getZ() - minZ);
                        if (blockState.isRandomlyTicking()) {
                            blockState.randomTick(this, pos, this.random);
                        }
                        FluidState fluidState = blockState.getFluidState();
                        if (fluidState.isRandomlyTicking()) {
                            fluidState.randomTick(this, pos, this.random);
                        }
                        profiler.pop();
                    }
                }
            }
        }
        profiler.pop();
    }

    public void tickThunder(final LevelChunk chunk) {
        SkeletonHorse horse;
        ChunkPos chunkPos = chunk.getPos();
        boolean raining = isRaining();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        ProfilerFiller profiler = Profiler.get();
        profiler.push("thunder");
        if (raining && isThundering() && this.random.nextInt(100000) == 0) {
            BlockPos pos = findLightningTargetAround(getBlockRandomPos(minX, 0, minZ, 15));
            if (isRainingAt(pos)) {
                DifficultyInstance difficulty = getCurrentDifficultyAt(pos);
                boolean isTrap = ((Boolean) getGameRules().get(GameRules.SPAWN_MOBS)).booleanValue() && this.random.nextDouble() < ((double) difficulty.getEffectiveDifficulty()) * 0.01d && !getBlockState(pos.below()).is((TagKey) BlockTags.LIGHTNING_RODS);
                if (isTrap && (horse = EntityTypes.SKELETON_HORSE.create(this, EntitySpawnReason.EVENT)) != null) {
                    horse.setTrap(true);
                    horse.setAge(0);
                    horse.setPos(pos.getX(), pos.getY(), pos.getZ());
                    addFreshEntity(horse);
                }
                LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(this, EntitySpawnReason.EVENT);
                if (bolt != null) {
                    bolt.snapTo(Vec3.atBottomCenterOf(pos));
                    bolt.setVisualOnly(isTrap);
                    addFreshEntity(bolt);
                }
            }
        }
        profiler.pop();
    }

    @VisibleForTesting
    public void tickPrecipitation(final BlockPos pos) {
        BlockPos topPos = getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
        BlockPos belowPos = topPos.below();
        Biome biome = getBiome(topPos).value();
        if (biome.shouldFreeze(this, belowPos)) {
            setBlockAndUpdate(belowPos, Blocks.ICE.defaultBlockState());
        }
        if (isRaining()) {
            int maxHeight = ((Integer) getGameRules().get(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT)).intValue();
            if (maxHeight > 0 && biome.shouldSnow(this, topPos)) {
                BlockState state = getBlockState(topPos);
                if (state.is((BlockState) Blocks.SNOW)) {
                    int currentLayers = ((Integer) state.getValue(SnowLayerBlock.LAYERS)).intValue();
                    if (currentLayers < Math.min(maxHeight, 8)) {
                        BlockState newState = state.setValue(SnowLayerBlock.LAYERS, Integer.valueOf(currentLayers + 1));
                        Block.pushEntitiesUp(state, newState, this, topPos);
                        setBlockAndUpdate(topPos, newState);
                    }
                } else {
                    setBlockAndUpdate(topPos, Blocks.SNOW.defaultBlockState());
                }
            }
            Biome.Precipitation precipitation = biome.getPrecipitationAt(belowPos, getSeaLevel());
            if (precipitation != Biome.Precipitation.NONE) {
                BlockState belowState = getBlockState(belowPos);
                belowState.getBlock().handlePrecipitation(belowState, this, belowPos, precipitation);
            }
        }
    }

    private Optional<BlockPos> findLightningRod(final BlockPos center) {
        Optional<BlockPos> nearbyLightningRod = getPoiManager().findClosest(p -> {
            return p.is(PoiTypeIds.LIGHTNING_ROD);
        }, lightningRodPos -> {
            return lightningRodPos.getY() == getHeight(Heightmap.Types.WORLD_SURFACE, lightningRodPos.getX(), lightningRodPos.getZ()) - 1;
        }, center, 128, PoiManager.Occupancy.ANY);
        return nearbyLightningRod.map(blockPos -> {
            return blockPos.above(1);
        });
    }

    protected BlockPos findLightningTargetAround(final BlockPos pos) {
        BlockPos center = getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
        Optional<BlockPos> lightningRodTarget = findLightningRod(center);
        if (lightningRodTarget.isPresent()) {
            return lightningRodTarget.get();
        }
        AABB search = AABB.encapsulatingFullBlocks(center, center.atY(getMaxY() + 1)).inflate(3.0d);
        List<LivingEntity> entities = getEntitiesOfClass(LivingEntity.class, search, input -> {
            return input.isAlive() && canSeeSky(input.blockPosition());
        });
        if (!entities.isEmpty()) {
            return entities.get(this.random.nextInt(entities.size())).blockPosition();
        }
        if (center.getY() == getMinY() - 1) {
            center = center.above(2);
        }
        return center;
    }

    public boolean isHandlingTick() {
        return this.handlingTick;
    }

    public boolean canSleepThroughNights() {
        return ((Integer) getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE)).intValue() <= 100;
    }

    private void announceSleepStatus() {
        Component message;
        if (!canSleepThroughNights()) {
            return;
        }
        if (getServer().isSingleplayer() && !getServer().isPublished()) {
            return;
        }
        int percentage = ((Integer) getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE)).intValue();
        if (this.sleepStatus.areEnoughSleeping(percentage)) {
            message = Component.translatable("sleep.skipping_night");
        } else {
            message = Component.translatable("sleep.players_sleeping", Integer.valueOf(this.sleepStatus.amountSleeping()), Integer.valueOf(this.sleepStatus.sleepersNeeded(percentage)));
        }
        for (ServerPlayer player : this.players) {
            player.sendOverlayMessage(message);
        }
    }

    public void updateSleepingPlayerList() {
        if (!this.players.isEmpty() && this.sleepStatus.update(this.players)) {
            announceSleepStatus();
        }
    }

    @Override // net.minecraft.world.level.Level
    public ServerScoreboard getScoreboard() {
        return this.server.getScoreboard();
    }

    public ServerWaypointManager getWaypointManager() {
        return this.waypointManager;
    }

    @Override // net.minecraft.world.level.ServerLevelAccessor
    public DifficultyInstance getCurrentDifficultyAt(final BlockPos pos) {
        long localTime = 0;
        float moonBrightness = 0.0f;
        ChunkAccess chunk = getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.FULL, false);
        if (chunk != null) {
            localTime = chunk.getInhabitedTime();
            moonBrightness = getMoonBrightness(pos);
        }
        return new DifficultyInstance(getDifficulty(), getOverworldClockTime(), localTime, moonBrightness);
    }

    public float getMoonBrightness(final BlockPos pos) {
        MoonPhase moonPhase = (MoonPhase) this.environmentAttributes.getValue(EnvironmentAttributes.MOON_PHASE, pos);
        return DimensionType.MOON_BRIGHTNESS_PER_PHASE[moonPhase.index()];
    }

    private void prepareWeather(final WeatherData weatherData) {
        if (weatherData.isRaining()) {
            this.rainLevel = 1.0f;
            if (weatherData.isThundering()) {
                this.thunderLevel = 1.0f;
            }
        }
    }

    private void advanceWeatherCycle() {
        int thunderTime;
        int rainTime;
        boolean wasRaining = isRaining();
        if (canHaveWeather()) {
            WeatherData weatherData = getWeatherData();
            if (((Boolean) getGameRules().get(GameRules.ADVANCE_WEATHER)).booleanValue()) {
                int clearWeatherTime = weatherData.getClearWeatherTime();
                int thunderTime2 = weatherData.getThunderTime();
                int rainTime2 = weatherData.getRainTime();
                boolean thundering = weatherData.isThundering();
                boolean raining = weatherData.isRaining();
                if (clearWeatherTime > 0) {
                    clearWeatherTime--;
                    thunderTime = thundering ? 0 : 1;
                    rainTime = raining ? 0 : 1;
                    thundering = false;
                    raining = false;
                } else {
                    if (thunderTime2 > 0) {
                        thunderTime = thunderTime2 - 1;
                        if (thunderTime == 0) {
                            thundering = !thundering;
                        }
                    } else {
                        thunderTime = thundering ? THUNDER_DURATION.sample(this.random) : THUNDER_DELAY.sample(this.random);
                    }
                    if (rainTime2 > 0) {
                        rainTime = rainTime2 - 1;
                        if (rainTime == 0) {
                            raining = !raining;
                        }
                    } else {
                        rainTime = raining ? RAIN_DURATION.sample(this.random) : RAIN_DELAY.sample(this.random);
                    }
                }
                weatherData.setThunderTime(thunderTime);
                weatherData.setRainTime(rainTime);
                weatherData.setClearWeatherTime(clearWeatherTime);
                weatherData.setThundering(thundering);
                weatherData.setRaining(raining);
            }
            this.oThunderLevel = this.thunderLevel;
            if (weatherData.isThundering()) {
                this.thunderLevel += 0.01f;
            } else {
                this.thunderLevel -= 0.01f;
            }
            this.thunderLevel = Math.clamp(this.thunderLevel, 0.0f, 1.0f);
            this.oRainLevel = this.rainLevel;
            if (weatherData.isRaining()) {
                this.rainLevel += 0.01f;
            } else {
                this.rainLevel -= 0.01f;
            }
            this.rainLevel = Math.clamp(this.rainLevel, 0.0f, 1.0f);
        }
        if (this.oRainLevel != this.rainLevel) {
            this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.rainLevel), dimension());
        }
        if (this.oThunderLevel != this.thunderLevel) {
            this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, this.thunderLevel), dimension());
        }
        if (wasRaining != isRaining()) {
            if (wasRaining) {
                this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0.0f));
            } else {
                this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0f));
            }
            this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.rainLevel));
            this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, this.thunderLevel));
        }
    }

    @VisibleForTesting
    public void resetWeatherCycle() {
        WeatherData weatherData = getWeatherData();
        weatherData.setRainTime(0);
        weatherData.setRaining(false);
        weatherData.setThunderTime(0);
        weatherData.setThundering(false);
    }

    public void resetEmptyTime() {
        this.emptyTime = 0;
    }

    private void tickFluid(final BlockPos pos, final Fluid type) {
        BlockState blockState = getBlockState(pos);
        FluidState fluidState = blockState.getFluidState();
        if (fluidState.is((FluidState) type)) {
            fluidState.tick(this, pos, blockState);
        }
    }

    private void tickBlock(final BlockPos pos, final Block type) {
        BlockState state = getBlockState(pos);
        if (state.is((BlockState) type)) {
            state.tick(this, pos, this.random);
        }
    }

    public void tickNonPassenger(final Entity entity) {
        ProfilerFiller profiler = Profiler.get();
        Holder<EntityType<?>> typeHolder = entity.typeHolder();
        Objects.requireNonNull(typeHolder);
        profiler.push(this::getRegisteredName);
        profiler.incrementCounter("tickNonPassenger");
        entity.commonTick();
        entity.tick();
        profiler.pop();
        for (Entity passenger : entity.getPassengers()) {
            tickPassenger(entity, passenger);
        }
    }

    private void tickPassenger(final Entity vehicle, final Entity entity) {
        if (entity.isRemoved() || entity.getVehicle() != vehicle) {
            entity.stopRiding();
        } else if ((entity instanceof Player) || this.entityTickList.contains(entity)) {
            ProfilerFiller profiler = Profiler.get();
            Holder<EntityType<?>> typeHolder = entity.typeHolder();
            Objects.requireNonNull(typeHolder);
            profiler.push(this::getRegisteredName);
            profiler.incrementCounter("tickPassenger");
            entity.commonTick();
            entity.rideTick();
            profiler.pop();
            for (Entity passenger : entity.getPassengers()) {
                tickPassenger(entity, passenger);
            }
        }
    }

    public void updateNeighboursOnBlockSet(final BlockPos pos, final BlockState oldState) {
        BlockState blockState = getBlockState(pos);
        Block newBlock = blockState.getBlock();
        boolean blockChanged = !oldState.is((BlockState) newBlock);
        if (blockChanged) {
            oldState.affectNeighborsAfterRemoval(this, pos, false);
        }
        updateNeighborsAt(pos, blockState.getBlock());
        if (blockState.hasAnalogOutputSignal()) {
            updateNeighbourForOutputSignal(pos, newBlock);
        }
    }

    @Override // net.minecraft.world.level.Level
    public boolean mayInteract(final Entity entity, final BlockPos pos) {
        if (entity instanceof Player) {
            Player player = (Player) entity;
            if (this.server.isUnderSpawnProtection(this, pos, player) || !getWorldBorder().isWithinBounds(pos)) {
                return false;
            }
        }
        return true;
    }

    public void save(final ProgressListener progressListener, final boolean flush, final boolean noSave) {
        ServerChunkCache chunkSource = getChunkSource();
        if (noSave) {
            return;
        }
        if (progressListener != null) {
            progressListener.progressStartNoAbort(Component.translatable("menu.savingLevel"));
        }
        saveLevelData(flush);
        if (progressListener != null) {
            progressListener.progressStage(Component.translatable("menu.savingChunks"));
        }
        chunkSource.save(flush);
        if (flush) {
            this.entityManager.saveAll();
        } else {
            this.entityManager.autoSave();
        }
    }

    private void saveLevelData(final boolean sync) {
        SavedDataStorage savedDataStorage = getChunkSource().getDataStorage();
        if (sync) {
            savedDataStorage.saveAndJoin();
        } else {
            savedDataStorage.scheduleSave();
        }
    }

    public <T extends Entity> List<? extends T> getEntities(final EntityTypeTest<Entity, T> type, final Predicate<? super T> selector) {
        ArrayList arrayList = new ArrayList();
        getEntities(type, selector, arrayList);
        return arrayList;
    }

    public <T extends Entity> void getEntities(final EntityTypeTest<Entity, T> type, final Predicate<? super T> selector, final List<? super T> result) {
        getEntities(type, selector, result, Integer.MAX_VALUE);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T extends Entity> void getEntities(final EntityTypeTest<Entity, T> type, final Predicate<? super T> selector, final List<? super T> result, final int maxResults) {
        getEntities().get((EntityTypeTest<Entity, U>) type, (AbortableIterationConsumer) entity -> {
            if (selector.test(entity)) {
                result.add(entity);
                if (result.size() >= maxResults) {
                    return Continuation.ABORT;
                }
            }
            return Continuation.CONTINUE;
        });
    }

    public List<? extends EnderDragon> getDragons() {
        return getEntities(EntityTypes.ENDER_DRAGON, (v0) -> {
            return v0.isAlive();
        });
    }

    public List<ServerPlayer> getPlayers(final Predicate<? super ServerPlayer> selector) {
        return getPlayers(selector, Integer.MAX_VALUE);
    }

    public List<ServerPlayer> getPlayers(final Predicate<? super ServerPlayer> selector, final int maxResults) {
        List<ServerPlayer> result = new ArrayList<>();
        for (ServerPlayer player : this.players) {
            if (selector.test(player)) {
                result.add(player);
                if (result.size() >= maxResults) {
                    return result;
                }
            }
        }
        return result;
    }

    public ServerPlayer getRandomPlayer() {
        List<ServerPlayer> players = getPlayers((v0) -> {
            return v0.isAlive();
        });
        if (players.isEmpty()) {
            return null;
        }
        return players.get(this.random.nextInt(players.size()));
    }

    @Override // net.minecraft.world.level.LevelWriter
    public boolean addFreshEntity(final Entity entity) {
        return addEntity(entity);
    }

    public boolean addWithUUID(final Entity entity) {
        return addEntity(entity);
    }

    public void addDuringTeleport(final Entity entity) {
        if (entity instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) entity;
            addPlayer(player);
            return;
        }
        addEntity(entity);
    }

    public void addNewPlayer(final ServerPlayer player) {
        addPlayer(player);
    }

    public void addRespawnedPlayer(final ServerPlayer player) {
        addPlayer(player);
    }

    private void addPlayer(final ServerPlayer player) {
        Entity existing = getEntity(player.getUUID());
        if (existing != null) {
            LOGGER.warn("Force-added player with duplicate UUID {}", player.getUUID());
            existing.unRide();
            removePlayerImmediately((ServerPlayer) existing, Entity.RemovalReason.DISCARDED);
        }
        this.entityManager.addNewEntity(player);
    }

    private boolean addEntity(final Entity entity) {
        if (entity.isRemoved()) {
            LOGGER.warn("Tried to add entity {} but it was marked as removed already", entity.typeHolder().getRegisteredName());
            return false;
        }
        return this.entityManager.addNewEntity(entity);
    }

    public boolean tryAddFreshEntityWithPassengers(final Entity entity) {
        Stream<R> map = entity.getSelfAndPassengers().map((v0) -> {
            return v0.getUUID();
        });
        PersistentEntitySectionManager<Entity> persistentEntitySectionManager = this.entityManager;
        Objects.requireNonNull(persistentEntitySectionManager);
        if (map.anyMatch(this::isLoaded)) {
            return false;
        }
        addFreshEntityWithPassengers(entity);
        return true;
    }

    public void unload(final LevelChunk levelChunk) {
        levelChunk.clearAllBlockEntities();
        levelChunk.unregisterTickContainerFromLevel(this);
        this.debugSynchronizers.dropChunk(levelChunk.getPos());
    }

    public void removePlayerImmediately(final ServerPlayer player, final Entity.RemovalReason reason) {
        player.remove(reason);
    }

    @Override // net.minecraft.world.level.Level
    public void destroyBlockProgress(final int id, final BlockPos blockPos, final int progress) {
        for (ServerPlayer player : this.server.getPlayerList().getPlayers()) {
            if (player.level() == this && player.getId() != id) {
                double xd = blockPos.getX() - player.getX();
                double yd = blockPos.getY() - player.getY();
                double zd = blockPos.getZ() - player.getZ();
                if ((xd * xd) + (yd * yd) + (zd * zd) < 1024.0d) {
                    player.connection.send(new ClientboundBlockDestructionPacket(id, blockPos, progress));
                }
            }
        }
    }

    @Override // net.minecraft.world.level.Level
    public void playSeededSound(final Entity except, final double x, final double y, final double z, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch, final long seed) {
        Player player;
        PlayerList playerList = this.server.getPlayerList();
        if (except instanceof Player) {
            Player player2 = (Player) except;
            player = player2;
        } else {
            player = null;
        }
        playerList.broadcast(player, x, y, z, sound.value().getRange(volume), dimension(), new ClientboundSoundPacket(sound, source, x, y, z, volume, pitch, seed));
    }

    @Override // net.minecraft.world.level.Level
    public void playSeededSound(final Entity except, final Entity sourceEntity, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch, final long seed) {
        Player player;
        PlayerList playerList = this.server.getPlayerList();
        if (except instanceof Player) {
            Player player2 = (Player) except;
            player = player2;
        } else {
            player = null;
        }
        playerList.broadcast(player, sourceEntity.getX(), sourceEntity.getY(), sourceEntity.getZ(), sound.value().getRange(volume), dimension(), new ClientboundSoundEntityPacket(sound, source, sourceEntity, volume, pitch, seed));
    }

    @Override // net.minecraft.world.level.Level
    public void globalLevelEvent(final int type, final BlockPos pos, final int data) {
        if (((Boolean) getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS)).booleanValue()) {
            this.server.getPlayerList().getPlayers().forEach(player -> {
                Vec3 soundPos;
                if (player.level() == this) {
                    Vec3 centerOfBlock = Vec3.atCenterOf(pos);
                    if (player.distanceToSqr(centerOfBlock) < Mth.square(32)) {
                        soundPos = centerOfBlock;
                    } else {
                        Vec3 directionToEvent = centerOfBlock.subtract(player.position()).normalize();
                        soundPos = player.position().add(directionToEvent.scale(32.0d));
                    }
                } else {
                    soundPos = player.position();
                }
                player.connection.send(new ClientboundLevelEventPacket(type, BlockPos.containing(soundPos), data, true));
            });
        } else {
            levelEvent(null, type, pos, data);
        }
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void levelEvent(final Entity source, final int type, final BlockPos pos, final int data) {
        Player player;
        PlayerList playerList = this.server.getPlayerList();
        if (source instanceof Player) {
            Player player2 = (Player) source;
            player = player2;
        } else {
            player = null;
        }
        playerList.broadcast(player, pos.getX(), pos.getY(), pos.getZ(), 64.0d, dimension(), new ClientboundLevelEventPacket(type, pos, data, false));
    }

    public int getLogicalHeight() {
        return dimensionType().logicalHeight();
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void gameEvent(final Holder<GameEvent> gameEvent, final Vec3 position, final GameEvent.Context context) {
        this.gameEventDispatcher.post(gameEvent, position, context);
    }

    @Override // net.minecraft.world.level.Level
    public void sendBlockUpdated(final BlockPos pos, final BlockState old, final BlockState current, final int updateFlags) {
        if (this.isUpdatingNavigations) {
            DevUtil.logAndPauseIfInIde("recursive call to sendBlockUpdated", new IllegalStateException("recursive call to sendBlockUpdated"));
        }
        getChunkSource().blockChanged(pos);
        this.pathTypesByPosCache.invalidate(pos);
        VoxelShape oldShape = old.getCollisionShape(this, pos);
        VoxelShape newShape = current.getCollisionShape(this, pos);
        if (!Shapes.joinIsNotEmpty(oldShape, newShape, BooleanOp.NOT_SAME)) {
            return;
        }
        ObjectArrayList<PathNavigation> objectArrayList = new ObjectArrayList();
        for (Mob navigatingMob : this.navigatingMobs) {
            PathNavigation pathNavigation = navigatingMob.getNavigation();
            if (pathNavigation.shouldRecomputePath(pos)) {
                objectArrayList.add(pathNavigation);
            }
        }
        try {
            this.isUpdatingNavigations = true;
            for (PathNavigation navigation : objectArrayList) {
                navigation.recomputePath();
            }
        } finally {
            this.isUpdatingNavigations = false;
        }
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void updateNeighborsAt(final BlockPos pos, final Block sourceBlock) {
        updateNeighborsAt(pos, sourceBlock, ExperimentalRedstoneUtils.initialOrientation(this, null, null));
    }

    @Override // net.minecraft.world.level.Level
    public void updateNeighborsAt(final BlockPos pos, final Block sourceBlock, final Orientation orientation) {
        this.neighborUpdater.updateNeighborsAtExceptFromFacing(pos, sourceBlock, null, orientation);
    }

    @Override // net.minecraft.world.level.Level
    public void updateNeighborsAtExceptFromFacing(final BlockPos pos, final Block blockObject, final Direction skipDirection, final Orientation orientation) {
        this.neighborUpdater.updateNeighborsAtExceptFromFacing(pos, blockObject, skipDirection, orientation);
    }

    @Override // net.minecraft.world.level.Level
    public void neighborChanged(final BlockPos pos, final Block changedBlock, final Orientation orientation) {
        this.neighborUpdater.neighborChanged(pos, changedBlock, orientation);
    }

    @Override // net.minecraft.world.level.Level
    public void neighborChanged(final BlockState state, final BlockPos pos, final Block changedBlock, final Orientation orientation, final boolean movedByPiston) {
        this.neighborUpdater.neighborChanged(state, pos, changedBlock, orientation, movedByPiston);
    }

    @Override // net.minecraft.world.level.Level
    public void broadcastEntityEvent(final Entity entity, final byte event) {
        getChunkSource().sendToTrackingPlayersAndSelf(entity, new ClientboundEntityEventPacket(entity, event));
    }

    @Override // net.minecraft.world.level.Level
    public void broadcastDamageEvent(final Entity entity, final DamageSource source) {
        getChunkSource().sendToTrackingPlayersAndSelf(entity, new ClientboundDamageEventPacket(entity, source));
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public ServerChunkCache getChunkSource() {
        return this.chunkSource;
    }

    @Override // net.minecraft.world.level.Level
    public void explode(final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final double x, final double y, final double z, final float r, final boolean fire, final Level.ExplosionInteraction interactionType, final ParticleOptions smallExplosionParticles, final ParticleOptions largeExplosionParticles, final WeightedList<ExplosionParticleInfo> blockParticles, final Holder<SoundEvent> explosionSound) {
        Explosion.BlockInteraction blockInteraction;
        switch (interactionType) {
            case NONE:
                blockInteraction = Explosion.BlockInteraction.KEEP;
                break;
            case BLOCK:
                blockInteraction = getDestroyType(GameRules.BLOCK_EXPLOSION_DROP_DECAY);
                break;
            case MOB:
                if (((Boolean) getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                    blockInteraction = getDestroyType(GameRules.MOB_EXPLOSION_DROP_DECAY);
                    break;
                } else {
                    blockInteraction = Explosion.BlockInteraction.KEEP;
                    break;
                }
            case TNT:
                blockInteraction = getDestroyType(GameRules.TNT_EXPLOSION_DROP_DECAY);
                break;
            case TRIGGER:
                blockInteraction = Explosion.BlockInteraction.TRIGGER_BLOCK;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        Explosion.BlockInteraction blockInteraction2 = blockInteraction;
        Vec3 center = new Vec3(x, y, z);
        ServerExplosion explosion = new ServerExplosion(this, source, damageSource, damageCalculator, center, r, fire, blockInteraction2);
        int blockCount = explosion.explode();
        Optional<ParticleOptions> explosionParticle = Optional.ofNullable(explosion.isSmall() ? smallExplosionParticles : largeExplosionParticles);
        Optional<Holder<SoundEvent>> effectiveExplosionSound = (source == null || !source.isSilent()) ? Optional.ofNullable(explosionSound) : Optional.empty();
        for (ServerPlayer player : this.players) {
            if (player.distanceToSqr(center) < 4096.0d) {
                player.connection.send(new ClientboundExplodePacket(center, r, blockCount, explosionParticle, effectiveExplosionSound, blockParticles));
            }
        }
    }

    private Explosion.BlockInteraction getDestroyType(final GameRule<Boolean> gameRule) {
        return ((Boolean) getGameRules().get(gameRule)).booleanValue() ? Explosion.BlockInteraction.DESTROY_WITH_DECAY : Explosion.BlockInteraction.DESTROY;
    }

    @Override // net.minecraft.world.level.Level
    public void blockEvent(final BlockPos pos, final Block block, final int b0, final int b1) {
        this.blockEvents.add(new BlockEventData(pos, block, b0, b1));
    }

    private void runBlockEvents() {
        this.blockEventsToReschedule.clear();
        while (!this.blockEvents.isEmpty()) {
            BlockEventData eventData = (BlockEventData) this.blockEvents.removeFirst();
            if (shouldTickBlocksAt(eventData.pos())) {
                if (doBlockEvent(eventData)) {
                    this.server.getPlayerList().broadcast(null, eventData.pos().getX(), eventData.pos().getY(), eventData.pos().getZ(), 64.0d, dimension(), new ClientboundBlockEventPacket(eventData.pos(), eventData.block(), eventData.paramA(), eventData.paramB()));
                }
            } else {
                this.blockEventsToReschedule.add(eventData);
            }
        }
        this.blockEvents.addAll(this.blockEventsToReschedule);
    }

    private boolean doBlockEvent(final BlockEventData eventData) {
        BlockState state = getBlockState(eventData.pos());
        if (state.is((BlockState) eventData.block())) {
            return state.triggerEvent(this, eventData.pos(), eventData.paramA(), eventData.paramB());
        }
        return false;
    }

    @Override // net.minecraft.world.level.ScheduledTickAccess
    public LevelTicks<Block> getBlockTicks() {
        return this.blockTicks;
    }

    @Override // net.minecraft.world.level.ScheduledTickAccess
    public LevelTicks<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    @Override // net.minecraft.world.level.Level, net.minecraft.world.level.LevelAccessor
    public MinecraftServer getServer() {
        return this.server;
    }

    public PortalForcer getPortalForcer() {
        return this.portalForcer;
    }

    public StructureTemplateManager getStructureTemplateManager() {
        return this.server.getStructureTemplateManager();
    }

    public <T extends ParticleOptions> int sendParticles(final T particle, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double speed) {
        return sendParticles((ServerLevel) particle, false, false, x, y, z, count, xDist, yDist, zDist, speed, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
    }

    public <T extends ParticleOptions> int sendParticles(final T particle, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double speed, final ClientboundLevelParticlesPacket.RandomizationType randomizationType) {
        return sendParticles((ServerLevel) particle, false, false, x, y, z, count, xDist, yDist, zDist, speed, randomizationType);
    }

    public <T extends ParticleOptions> int sendParticles(final T particle, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double xSpeed, final double ySpeed, final double zSpeed) {
        return sendParticles(particle, false, false, x, y, z, count, xDist, yDist, zDist, xSpeed, ySpeed, zSpeed, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
    }

    public <T extends ParticleOptions> int sendParticles(final T particle, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double xSpeed, final double ySpeed, final double zSpeed, final ClientboundLevelParticlesPacket.RandomizationType randomizationType) {
        return sendParticles(particle, false, false, x, y, z, count, xDist, yDist, zDist, xSpeed, ySpeed, zSpeed, randomizationType);
    }

    public <T extends ParticleOptions> int sendParticles(final T particle, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double speed) {
        return sendParticles(particle, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, speed, speed, speed, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
    }

    public <T extends ParticleOptions> int sendParticles(final T particle, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double speed, final ClientboundLevelParticlesPacket.RandomizationType randomizationType) {
        return sendParticles(particle, overrideLimiter, alwaysShow, x, y, z, count, xDist, yDist, zDist, speed, speed, speed, randomizationType);
    }

    public <T extends ParticleOptions> int sendParticles(final T particle, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double xSpeed, final double ySpeed, final double zSpeed, final ClientboundLevelParticlesPacket.RandomizationType randomizationType) {
        ClientboundLevelParticlesPacket packet = new ClientboundLevelParticlesPacket(particle, overrideLimiter, alwaysShow, x, y, z, (float) xDist, (float) yDist, (float) zDist, (float) xSpeed, (float) ySpeed, (float) zSpeed, count, randomizationType);
        int result = 0;
        for (int i = 0; i < this.players.size(); i++) {
            ServerPlayer player = this.players.get(i);
            if (sendParticles(player, overrideLimiter, x, y, z, packet)) {
                result++;
            }
        }
        return result;
    }

    public <T extends ParticleOptions> boolean sendParticles(final ServerPlayer player, final T particle, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final int count, final double xDist, final double yDist, final double zDist, final double speed) {
        Packet<?> packet = new ClientboundLevelParticlesPacket(particle, overrideLimiter, alwaysShow, x, y, z, (float) xDist, (float) yDist, (float) zDist, (float) speed, count);
        return sendParticles(player, overrideLimiter, x, y, z, packet);
    }

    private boolean sendParticles(final ServerPlayer player, final boolean overrideLimiter, final double x, final double y, final double z, final Packet<?> packet) {
        if (player.level() != this) {
            return false;
        }
        BlockPos pos = player.blockPosition();
        if (pos.closerToCenterThan(new Vec3(x, y, z), overrideLimiter ? 512.0d : 32.0d)) {
            player.connection.send(packet);
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.level.Level
    public Entity getEntity(final int id) {
        return getEntities().get(id);
    }

    @Override // net.minecraft.world.level.Level
    public Entity getEntityInAnyDimension(final UUID uuid) {
        Entity otherEntity;
        Entity entity = getEntity(uuid);
        if (entity != null) {
            return entity;
        }
        for (ServerLevel otherLevel : getServer().getAllLevels()) {
            if (otherLevel != this && (otherEntity = otherLevel.getEntity(uuid)) != null) {
                return otherEntity;
            }
        }
        return null;
    }

    @Override // net.minecraft.world.level.Level
    public Player getPlayerInAnyDimension(final UUID uuid) {
        return getServer().getPlayerList().getPlayer(uuid);
    }

    @Deprecated
    public Entity getEntityOrPart(final int id) {
        Entity entity = getEntities().get(id);
        if (entity != null) {
            return entity;
        }
        return (Entity) this.dragonParts.get(id);
    }

    @Override // net.minecraft.world.level.Level
    public Collection<EnderDragonPart> dragonParts() {
        return this.dragonParts.values();
    }

    public BlockPos findNearestMapStructure(final TagKey<Structure> structureTag, final BlockPos origin, final int maxSearchRadius, final boolean createReference) {
        Optional<HolderSet.Named<T>> optional = registryAccess().lookupOrThrow((ResourceKey) Registries.STRUCTURE).get(structureTag);
        if (optional.isEmpty()) {
            return null;
        }
        return findNearestMapStructure((HolderSet) optional.get(), origin, maxSearchRadius, createReference);
    }

    public BlockPos findNearestMapStructure(final HolderSet<Structure> structureTag, final BlockPos origin, final int maxSearchRadius, final boolean createReference) {
        Pair<BlockPos, Holder<Structure>> result = getChunkSource().getGenerator().findNearestMapStructure(this, structureTag, origin, maxSearchRadius, createReference);
        if (result != null) {
            return (BlockPos) result.getFirst();
        }
        return null;
    }

    public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(final Predicate<Holder<Biome>> biomeTest, final BlockPos origin, final int maxSearchRadius, final int sampleResolutionHorizontal, final int sampleResolutionVertical) {
        return getChunkSource().getGenerator().getBiomeSource().findClosestBiome3d(origin, maxSearchRadius, sampleResolutionHorizontal, sampleResolutionVertical, biomeTest, getChunkSource().randomState(), this);
    }

    @Override // net.minecraft.world.level.CollisionGetter
    public WorldBorder getWorldBorder() {
        WorldBorder worldBorder = (WorldBorder) getDataStorage().computeIfAbsent(WorldBorder.TYPE);
        worldBorder.applyInitialSettings(this.levelData.getGameTime());
        return worldBorder;
    }

    @Override // net.minecraft.world.level.Level
    public RecipeManager recipeAccess() {
        return this.server.getRecipeManager();
    }

    @Override // net.minecraft.world.level.Level
    public TickRateManager tickRateManager() {
        return this.server.tickRateManager();
    }

    @Override // net.minecraft.world.level.Level
    public boolean noSave() {
        return this.noSave;
    }

    public SavedDataStorage getDataStorage() {
        return getChunkSource().getDataStorage();
    }

    @Override // net.minecraft.world.level.Level
    public MapItemSavedData getMapData(final MapId id) {
        return (MapItemSavedData) getServer().getDataStorage().get(MapItemSavedData.type(id));
    }

    public void setMapData(final MapId id, final MapItemSavedData data) {
        getServer().getDataStorage().set(MapItemSavedData.type(id), data);
    }

    public MapId getFreeMapId() {
        return ((MapIndex) getServer().getDataStorage().computeIfAbsent(MapIndex.TYPE)).getNextMapId();
    }

    @Override // net.minecraft.world.level.Level
    public void setRespawnData(final LevelData.RespawnData respawnData) {
        getServer().setRespawnData(respawnData);
    }

    @Override // net.minecraft.world.level.Level
    public LevelData.RespawnData getRespawnData() {
        return getServer().getRespawnData();
    }

    public LongSet getForceLoadedChunks() {
        return this.chunkSource.getForceLoadedChunks();
    }

    public boolean setChunkForced(final int chunkX, final int chunkZ, final boolean forced) {
        boolean updated = this.chunkSource.updateChunkForced(new ChunkPos(chunkX, chunkZ), forced);
        if (forced && updated) {
            getChunk(chunkX, chunkZ);
        }
        return updated;
    }

    @Override // net.minecraft.world.level.EntityGetter
    public List<ServerPlayer> players() {
        return this.players;
    }

    @Override // net.minecraft.world.level.Level
    public void updatePOIOnBlockStateChange(final BlockPos pos, final BlockState oldState, final BlockState newState) {
        Optional<Holder<PoiType>> oldType = PoiTypes.forState(oldState);
        Optional<Holder<PoiType>> newType = PoiTypes.forState(newState);
        if (Objects.equals(oldType, newType)) {
            return;
        }
        BlockPos immutable = pos.immutable();
        oldType.ifPresent(holder -> {
            getServer().execute(() -> {
                getPoiManager().remove(immutable);
                this.debugSynchronizers.dropPoi(immutable);
            });
        });
        newType.ifPresent(poiType -> {
            getServer().execute(() -> {
                PoiRecord record = getPoiManager().add(immutable, poiType);
                if (record != null) {
                    this.debugSynchronizers.registerPoi(record);
                }
            });
        });
    }

    public PoiManager getPoiManager() {
        return getChunkSource().getPoiManager();
    }

    public boolean isVillage(final BlockPos pos) {
        return isCloseToVillage(pos, 1);
    }

    public boolean isVillage(final SectionPos sectionPos) {
        return isVillage(sectionPos.center());
    }

    public boolean isCloseToVillage(final BlockPos pos, final int sectionDistance) {
        return sectionDistance <= 6 && sectionsToVillage(SectionPos.of(pos)) <= sectionDistance;
    }

    public int sectionsToVillage(final SectionPos pos) {
        return getPoiManager().sectionsToVillage(pos);
    }

    public Raids getRaids() {
        return this.raids;
    }

    public Raid getRaidAt(final BlockPos pos) {
        return this.raids.getNearbyRaid(pos, Raid.VALID_RAID_RADIUS_SQR);
    }

    public boolean isRaided(final BlockPos pos) {
        return getRaidAt(pos) != null;
    }

    public void onReputationEvent(final ReputationEventType type, final Entity source, final ReputationEventHandler target) {
        target.onReputationEventFrom(type, source);
    }

    public void saveDebugReport(final Path rootDir) throws IOException {
        ChunkMap chunkMap = getChunkSource().chunkMap;
        Writer output = Files.newBufferedWriter(rootDir.resolve("stats.txt"), new OpenOption[0]);
        try {
            output.write(String.format(Locale.ROOT, "spawning_chunks: %d\n", Integer.valueOf(chunkMap.getDistanceManager().getNaturalSpawnChunkCount())));
            NaturalSpawner.SpawnState lastSpawnState = getChunkSource().getLastSpawnState();
            if (lastSpawnState != null) {
                ObjectIterator it = lastSpawnState.getMobCategoryCounts().object2IntEntrySet().iterator();
                while (it.hasNext()) {
                    Object2IntMap.Entry<MobCategory> entry = (Object2IntMap.Entry) it.next();
                    output.write(String.format(Locale.ROOT, "spawn_count.%s: %d\n", ((MobCategory) entry.getKey()).getName(), Integer.valueOf(entry.getIntValue())));
                }
            }
            output.write(String.format(Locale.ROOT, "entities: %s\n", this.entityManager.gatherStats()));
            output.write(String.format(Locale.ROOT, "block_entity_tickers: %d\n", Integer.valueOf(this.blockEntityTickers.size())));
            output.write(String.format(Locale.ROOT, "block_ticks: %d\n", Integer.valueOf(getBlockTicks().count())));
            output.write(String.format(Locale.ROOT, "fluid_ticks: %d\n", Integer.valueOf(getFluidTicks().count())));
            output.write("distance_manager: " + chunkMap.getDistanceManager().getDebugStatus() + "\n");
            output.write(String.format(Locale.ROOT, "pending_tasks: %d\n", Integer.valueOf(getChunkSource().getPendingTasksCount())));
            if (output != null) {
                output.close();
            }
            CrashReport test = new CrashReport("Level dump", new Exception("dummy"));
            fillReportDetails(test);
            Writer output2 = Files.newBufferedWriter(rootDir.resolve("example_crash.txt"), new OpenOption[0]);
            try {
                output2.write(test.getFriendlyReport(ReportType.TEST));
                if (output2 != null) {
                    output2.close();
                }
                Path chunks = rootDir.resolve("chunks.csv");
                Writer output3 = Files.newBufferedWriter(chunks, new OpenOption[0]);
                try {
                    chunkMap.dumpChunks(output3);
                    if (output3 != null) {
                        output3.close();
                    }
                    Path entityChunks = rootDir.resolve("entity_chunks.csv");
                    Writer output4 = Files.newBufferedWriter(entityChunks, new OpenOption[0]);
                    try {
                        this.entityManager.dumpSections(output4);
                        if (output4 != null) {
                            output4.close();
                        }
                        Path entities = rootDir.resolve("entities.csv");
                        Writer output5 = Files.newBufferedWriter(entities, new OpenOption[0]);
                        try {
                            dumpEntities(output5, getEntities().getAll());
                            if (output5 != null) {
                                output5.close();
                            }
                            Path blockEntities = rootDir.resolve("block_entities.csv");
                            output4 = Files.newBufferedWriter(blockEntities, new OpenOption[0]);
                            try {
                                dumpBlockEntityTickers(output4);
                                if (output4 != null) {
                                    output4.close();
                                }
                            } finally {
                            }
                        } finally {
                        }
                    } finally {
                        if (output4 != null) {
                            try {
                                output4.close();
                            } catch (Throwable th) {
                                th.addSuppressed(th);
                            }
                        }
                    }
                } finally {
                    if (output3 != null) {
                        try {
                            output3.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                }
            } finally {
                if (output2 != null) {
                    try {
                        output2.close();
                    } catch (Throwable th3) {
                        th.addSuppressed(th3);
                    }
                }
            }
        } finally {
            if (output != null) {
                try {
                    output.close();
                } catch (Throwable th4) {
                    th.addSuppressed(th4);
                }
            }
        }
    }

    private static void dumpEntities(final Writer output, final Iterable<Entity> entities) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("y").addColumn("z").addColumn("uuid").addColumn(ChunkRegionIoEvent.Fields.TYPE).addColumn("alive").addColumn("display_name").addColumn("custom_name").build(output);
        for (Entity entity : entities) {
            Component customName = entity.getCustomName();
            Component displayName = entity.getDisplayName();
            Object[] objArr = new Object[8];
            objArr[0] = Double.valueOf(entity.getX());
            objArr[1] = Double.valueOf(entity.getY());
            objArr[2] = Double.valueOf(entity.getZ());
            objArr[3] = entity.getUUID();
            objArr[4] = entity.typeHolder().getRegisteredName();
            objArr[5] = Boolean.valueOf(entity.isAlive());
            objArr[6] = displayName.getString();
            objArr[7] = customName != null ? customName.getString() : null;
            csvOutput.writeRow(objArr);
        }
    }

    private void dumpBlockEntityTickers(final Writer output) throws IOException {
        CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("y").addColumn("z").addColumn(ChunkRegionIoEvent.Fields.TYPE).build(output);
        for (TickingBlockEntity ticker : this.blockEntityTickers) {
            BlockPos blockPos = ticker.getPos();
            csvOutput.writeRow(Integer.valueOf(blockPos.getX()), Integer.valueOf(blockPos.getY()), Integer.valueOf(blockPos.getZ()), ticker.getType());
        }
    }

    @VisibleForTesting
    public void clearBlockEvents(final BoundingBox bb) {
        this.blockEvents.removeIf(e -> {
            return bb.isInside(e.pos());
        });
    }

    public Iterable<Entity> getAllEntities() {
        return getEntities().getAll();
    }

    public String toString() {
        return "ServerLevel[" + this.serverLevelData.getLevelName() + "]";
    }

    public boolean isFlat() {
        return this.server.getWorldData().isFlatWorld();
    }

    @Override // net.minecraft.world.level.WorldGenLevel
    public long getSeed() {
        return this.server.getWorldGenSettings().options().seed();
    }

    public EnderDragonFight getDragonFight() {
        return this.dragonFight;
    }

    public WeatherData getWeatherData() {
        return this.server.getWeatherData();
    }

    @Override // net.minecraft.world.level.ServerLevelAccessor, net.minecraft.server.level.ServerEntityGetter
    public ServerLevel getLevel() {
        return this;
    }

    @VisibleForTesting
    public String getWatchdogStats() {
        return String.format(Locale.ROOT, "players: %s, entities: %s [%s], block_entities: %d [%s], block_ticks: %d, fluid_ticks: %d, chunk_source: %s", Integer.valueOf(this.players.size()), this.entityManager.gatherStats(), getTypeCount(this.entityManager.getEntityGetter().getAll(), e -> {
            return e.typeHolder().getRegisteredName();
        }), Integer.valueOf(this.blockEntityTickers.size()), getTypeCount(this.blockEntityTickers, (v0) -> {
            return v0.getType();
        }), Integer.valueOf(getBlockTicks().count()), Integer.valueOf(getFluidTicks().count()), gatherChunkSourceStats());
    }

    private static <T> String getTypeCount(final Iterable<T> values, final Function<T, String> typeGetter) {
        try {
            Object2IntOpenHashMap<String> countByType = new Object2IntOpenHashMap<>();
            for (T e : values) {
                String type = typeGetter.apply(e);
                countByType.addTo(type, 1);
            }
            Comparator<Object2IntMap.Entry<String>> compareByCount = Comparator.comparingInt((v0) -> {
                return v0.getIntValue();
            });
            return (String) countByType.object2IntEntrySet().stream().sorted(compareByCount.reversed()).limit(5L).map(e2 -> {
                return ((String) e2.getKey()) + ":" + e2.getIntValue();
            }).collect(Collectors.joining(","));
        } catch (Exception e3) {
            return LocalTime.ROOT_LOCALE;
        }
    }

    @Override // net.minecraft.world.level.Level
    protected LevelEntityGetter<Entity> getEntities() {
        return this.entityManager.getEntityGetter();
    }

    public void addLegacyChunkEntities(final Stream<Entity> loaded) {
        this.entityManager.addLegacyChunkEntities(loaded);
    }

    public void addWorldGenChunkEntities(final Stream<Entity> loaded) {
        this.entityManager.addWorldGenChunkEntities(loaded);
    }

    public void startTickingChunk(final LevelChunk levelChunk) {
        levelChunk.unpackTicks(getGameTime());
    }

    public void onStructureStartsAvailable(final ChunkAccess chunk) {
        this.server.execute(() -> {
            this.structureCheck.onStructureLoad(chunk.getPos(), chunk.getAllStarts());
        });
    }

    public PathTypeCache getPathTypeCache() {
        return this.pathTypesByPosCache;
    }

    public void waitForEntities(final ChunkPos centerChunk, final int radius) {
        List<ChunkPos> chunks = ChunkPos.rangeClosed(centerChunk, radius).toList();
        this.server.managedBlock(() -> {
            this.entityManager.processPendingLoads();
            Iterator i$ = chunks.iterator();
            while (i$.hasNext()) {
                ChunkPos chunk = (ChunkPos) i$.next();
                if (!areEntitiesLoaded(chunk.pack())) {
                    return false;
                }
            }
            return true;
        });
    }

    public boolean isSpawningMonsters() {
        return ((Boolean) getGameRules().get(GameRules.SPAWN_MOBS)).booleanValue() && ((Boolean) getGameRules().get(GameRules.SPAWN_MONSTERS)).booleanValue();
    }

    /* loaded from: client (1).jar:net/minecraft/server/level/ServerLevel$EntityCallbacks.class */
    private final class EntityCallbacks implements LevelCallback<Entity> {
        final /* synthetic */ ServerLevel this$0;

        private EntityCallbacks(final ServerLevel this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onCreated(final Entity entity) {
            if (entity instanceof WaypointTransmitter) {
                WaypointTransmitter waypoint = (WaypointTransmitter) entity;
                if (waypoint.isTransmittingWaypoint()) {
                    this.this$0.getWaypointManager().trackWaypoint(waypoint);
                }
            }
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onDestroyed(final Entity entity) {
            if (entity instanceof WaypointTransmitter) {
                WaypointTransmitter waypoint = (WaypointTransmitter) entity;
                this.this$0.getWaypointManager().untrackWaypoint(waypoint);
            }
            this.this$0.getScoreboard().entityRemoved(entity);
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onTickingStart(final Entity entity) {
            this.this$0.entityTickList.add(entity);
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onTickingEnd(final Entity entity) {
            this.this$0.entityTickList.remove(entity);
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onTrackingStart(final Entity entity) {
            EnderDragonPart[] subEntities;
            this.this$0.getChunkSource().addEntity(entity);
            if (entity instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) entity;
                this.this$0.players.add(player);
                if (player.isReceivingWaypoints()) {
                    this.this$0.getWaypointManager().addPlayer(player);
                }
                this.this$0.updateSleepingPlayerList();
            }
            if (entity instanceof WaypointTransmitter) {
                WaypointTransmitter waypoint = (WaypointTransmitter) entity;
                if (waypoint.isTransmittingWaypoint()) {
                    this.this$0.getWaypointManager().trackWaypoint(waypoint);
                }
            }
            if (entity instanceof Mob) {
                Mob mob = (Mob) entity;
                if (this.this$0.isUpdatingNavigations) {
                    DevUtil.logAndPauseIfInIde("onTrackingStart called during navigation iteration", new IllegalStateException("onTrackingStart called during navigation iteration"));
                }
                this.this$0.navigatingMobs.add(mob);
            }
            if (entity instanceof EnderDragon) {
                EnderDragon dragon = (EnderDragon) entity;
                for (EnderDragonPart subEntity : dragon.getSubEntities()) {
                    this.this$0.dragonParts.put(subEntity.getId(), subEntity);
                }
            }
            entity.updateDynamicGameEventListener((v0, v1) -> {
                v0.add(v1);
            });
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onTrackingEnd(final Entity entity) {
            EnderDragonPart[] subEntities;
            this.this$0.getChunkSource().removeEntity(entity);
            if (entity instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer) entity;
                this.this$0.players.remove(player);
                this.this$0.getWaypointManager().removePlayer(player);
                this.this$0.updateSleepingPlayerList();
            }
            if (entity instanceof Mob) {
                Mob mob = (Mob) entity;
                if (this.this$0.isUpdatingNavigations) {
                    DevUtil.logAndPauseIfInIde("onTrackingStart called during navigation iteration", new IllegalStateException("onTrackingStart called during navigation iteration"));
                }
                this.this$0.navigatingMobs.remove(mob);
            }
            if (entity instanceof EnderDragon) {
                EnderDragon dragon = (EnderDragon) entity;
                for (EnderDragonPart subEntity : dragon.getSubEntities()) {
                    this.this$0.dragonParts.remove(subEntity.getId());
                }
            }
            entity.updateDynamicGameEventListener((v0, v1) -> {
                v0.remove(v1);
            });
            this.this$0.debugSynchronizers.dropEntity(entity);
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onSectionChange(final Entity entity) {
            entity.updateDynamicGameEventListener((v0, v1) -> {
                v0.move(v1);
            });
        }
    }

    @Override // net.minecraft.world.level.Level, java.lang.AutoCloseable
    public void close() throws IOException {
        super.close();
        this.entityManager.close();
    }

    public String gatherChunkSourceStats() {
        return "Chunks[S] W: " + this.chunkSource.gatherStats() + " E: " + this.entityManager.gatherStats();
    }

    @VisibleForTesting
    public PersistentEntitySectionManager<Entity> getEntityManager() {
        return this.entityManager;
    }

    public boolean areEntitiesLoaded(final long chunkKey) {
        return this.entityManager.areEntitiesLoaded(chunkKey);
    }

    public boolean isPositionTickingWithEntitiesLoaded(final long key) {
        return areEntitiesLoaded(key) && this.chunkSource.isPositionTicking(key);
    }

    public boolean isPositionEntityTicking(final BlockPos pos) {
        return this.entityManager.canPositionTick(pos) && this.chunkSource.chunkMap.getDistanceManager().inEntityTickingRange(ChunkPos.pack(pos));
    }

    public boolean areEntitiesActuallyLoadedAndTicking(final ChunkPos pos) {
        return this.entityManager.isTicking(pos) && this.entityManager.areEntitiesLoaded(pos.pack());
    }

    public boolean anyPlayerCloseEnoughForSpawning(final BlockPos pos) {
        return anyPlayerCloseEnoughForSpawning(ChunkPos.containing(pos));
    }

    public boolean anyPlayerCloseEnoughForSpawning(final ChunkPos pos) {
        return this.chunkSource.chunkMap.anyPlayerCloseEnoughForSpawning(pos);
    }

    public boolean canSpreadFireAround(final BlockPos pos) {
        int spreadRadius = ((Integer) getGameRules().get(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER)).intValue();
        return spreadRadius == -1 || this.chunkSource.chunkMap.anyPlayerCloseEnoughTo(pos, spreadRadius);
    }

    public boolean canSpawnEntitiesInChunk(final ChunkPos pos) {
        return this.entityManager.canPositionTick(pos) && getWorldBorder().isWithinBounds(pos);
    }

    @Override // net.minecraft.world.level.LevelReader
    public FeatureFlagSet enabledFeatures() {
        return this.server.getWorldData().enabledFeatures();
    }

    public GameRules getGameRules() {
        return this.server.getGameRules();
    }

    @Override // net.minecraft.world.level.Level
    public CrashReportCategory fillReportDetails(final CrashReport report) {
        CrashReportCategory category = super.fillReportDetails(report);
        WeatherData weatherData = getWeatherData();
        category.setDetail("Loaded entity count", () -> {
            return String.valueOf(this.entityManager.count());
        });
        category.setDetail("Server weather", () -> {
            return String.format(Locale.ROOT, "Rain time: %d (now: %b), thunder time: %d (now: %b)", Integer.valueOf(weatherData.getRainTime()), Boolean.valueOf(isRaining()), Integer.valueOf(weatherData.getThunderTime()), Boolean.valueOf(isThundering()));
        });
        return category;
    }

    @Override // net.minecraft.world.level.LevelReader
    public int getSeaLevel() {
        return this.chunkSource.getGenerator().getSeaLevel();
    }

    @Override // net.minecraft.world.level.Level
    public void onBlockEntityAdded(final BlockEntity blockEntity) {
        super.onBlockEntityAdded(blockEntity);
        this.debugSynchronizers.registerBlockEntity(blockEntity);
    }

    public LevelDebugSynchronizers debugSynchronizers() {
        return this.debugSynchronizers;
    }

    public boolean isAllowedToEnterPortal(final Level toLevel) {
        if (toLevel.dimension() == Level.NETHER) {
            return ((Boolean) getGameRules().get(GameRules.ALLOW_ENTERING_NETHER_USING_PORTALS)).booleanValue();
        }
        return true;
    }

    public boolean isPvpAllowed() {
        return ((Boolean) getGameRules().get(GameRules.PVP)).booleanValue();
    }

    public boolean isCommandBlockEnabled() {
        return ((Boolean) getGameRules().get(GameRules.COMMAND_BLOCKS_WORK)).booleanValue();
    }

    public boolean isSpawnerBlockEnabled() {
        return ((Boolean) getGameRules().get(GameRules.SPAWNER_BLOCKS_WORK)).booleanValue();
    }
}
