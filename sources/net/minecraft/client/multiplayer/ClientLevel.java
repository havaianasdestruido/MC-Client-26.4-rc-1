package net.minecraft.client.multiplayer;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.BooleanSupplier;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportUtil;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.ClientClockManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintCache;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.multiplayer.CacheSlot;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.EndFlashState;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.resources.sounds.DirectionalSoundInstance;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.attribute.AmbientParticle;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.TransientEntitySectionManager;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.LevelTickAccess;
import org.joml.Vector3f;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientLevel.class */
public class ClientLevel extends Level implements BlockAndTintGetter, CacheSlot.Cleaner<ClientLevel> {
    private static final double FLUID_PARTICLE_SPAWN_OFFSET = 0.05d;
    private static final int NORMAL_LIGHT_UPDATES_PER_FRAME = 10;
    private static final int LIGHT_UPDATE_QUEUE_SIZE_THRESHOLD = 1000;
    private static final float RAIN_PARTICLES_PER_BLOCK = 0.225f;
    private static final int RAIN_RADIUS = 10;
    private final EntityTickList tickingEntities;
    private final TransientEntitySectionManager<Entity> entityStorage;
    private final ClientPacketListener connection;
    private final LevelExtractor levelExtractor;
    private final LevelEventHandler levelEventHandler;
    private final ClientLevelData clientLevelData;
    private final TickRateManager tickRateManager;
    private final EndFlashState endFlashState;
    private final Minecraft minecraft;
    private final List<AbstractClientPlayer> players;
    private final List<EnderDragonPart> dragonParts;
    private final Map<MapId, MapItemSavedData> mapData;
    private int skyFlashTime;
    private int rainSoundTime;
    private final Object2ObjectArrayMap<ColorResolver, BlockTintCache> tintCaches;
    private final ClientChunkCache chunkSource;
    private final Deque<Runnable> lightUpdateQueue;
    private int serverSimulationDistance;
    private final BlockStatePredictionHandler blockStatePredictionHandler;
    private final Set<BlockEntity> globallyRenderedBlockEntities;
    private final ClientExplosionTracker explosionTracker;
    private final WorldBorder worldBorder;
    private final EnvironmentAttributeSystem environmentAttributes;
    private final Int2ObjectMap<BlockDestructionProgress> destroyingBlocks;
    private final Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;
    private final int seaLevel;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Component DEFAULT_QUIT_MESSAGE = Component.translatable("multiplayer.status.quitting");
    private static final Set<Item> MARKER_PARTICLE_ITEMS = Set.of(Items.BARRIER, Items.LIGHT);

    public void handleBlockChangedAck(final int sequence) {
        if (SharedConstants.DEBUG_BLOCK_BREAK) {
            LOGGER.debug("ACK {}", Integer.valueOf(sequence));
        }
        this.blockStatePredictionHandler.endPredictionsUpTo(sequence, this);
    }

    @Override // net.minecraft.world.level.Level
    public void onBlockEntityAdded(final BlockEntity blockEntity) {
        BlockEntityRenderer<BlockEntity, ?> renderer = this.minecraft.getBlockEntityRenderDispatcher().getRenderer((BlockEntityRenderDispatcher) blockEntity);
        if (renderer != null && renderer.shouldRenderOffScreen()) {
            this.globallyRenderedBlockEntities.add(blockEntity);
        }
    }

    public Set<BlockEntity> getGloballyRenderedBlockEntities() {
        return this.globallyRenderedBlockEntities;
    }

    public void setServerVerifiedBlockState(final BlockPos pos, final BlockState blockState, final int updateFlag) {
        if (!this.blockStatePredictionHandler.updateKnownServerState(pos, blockState)) {
            super.setBlock(pos, blockState, updateFlag, 512);
        }
    }

    public void syncBlockState(final BlockPos pos, final BlockState state, final Vec3 playerPos) {
        BlockState oldState = getBlockState(pos);
        if (oldState != state) {
            setBlock(pos, state, 19);
            Player player = this.minecraft.player;
            if (playerPos != null && this == player.level() && player.isColliding(pos, state)) {
                player.absSnapTo(playerPos.x, playerPos.y, playerPos.z);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public BlockStatePredictionHandler getBlockStatePredictionHandler() {
        return this.blockStatePredictionHandler;
    }

    @Override // net.minecraft.world.level.Level, net.minecraft.world.level.LevelWriter
    public boolean setBlock(final BlockPos pos, final BlockState blockState, final int updateFlags, final int updateLimit) {
        if (this.blockStatePredictionHandler.isPredicting()) {
            BlockState oldState = getBlockState(pos);
            boolean success = super.setBlock(pos, blockState, updateFlags, updateLimit);
            if (success) {
                this.blockStatePredictionHandler.retainKnownServerState(pos, oldState, this.minecraft.player);
            }
            return success;
        }
        return super.setBlock(pos, blockState, updateFlags, updateLimit);
    }

    public ClientLevel(final ClientPacketListener connection, final ClientLevelData levelData, final ResourceKey<Level> dimension, final Holder<DimensionType> dimensionType, final int serverChunkRadius, final int serverSimulationDistance, final LevelExtractor levelExtractor, final int seaLevel) {
        super(levelData, dimension, connection.registryAccess(), dimensionType, true, SharedConstants.MAX_CHAINED_NEIGHBOR_UPDATES);
        this.tickingEntities = new EntityTickList();
        this.entityStorage = new TransientEntitySectionManager<>(Entity.class, new EntityCallbacks(this));
        this.minecraft = Minecraft.getInstance();
        this.players = new ArrayList();
        this.dragonParts = new ArrayList();
        this.mapData = new HashMap();
        this.tintCaches = (Object2ObjectArrayMap) Util.make(new Object2ObjectArrayMap(3), cache -> {
            cache.put(BiomeColors.GRASS_COLOR_RESOLVER, new BlockTintCache(pos -> {
                return calculateBlockTint(pos, BiomeColors.GRASS_COLOR_RESOLVER);
            }));
            cache.put(BiomeColors.FOLIAGE_COLOR_RESOLVER, new BlockTintCache(pos2 -> {
                return calculateBlockTint(pos2, BiomeColors.FOLIAGE_COLOR_RESOLVER);
            }));
            cache.put(BiomeColors.DRY_FOLIAGE_COLOR_RESOLVER, new BlockTintCache(pos3 -> {
                return calculateBlockTint(pos3, BiomeColors.DRY_FOLIAGE_COLOR_RESOLVER);
            }));
            cache.put(BiomeColors.WATER_COLOR_RESOLVER, new BlockTintCache(pos4 -> {
                return calculateBlockTint(pos4, BiomeColors.WATER_COLOR_RESOLVER);
            }));
        });
        this.lightUpdateQueue = new ArrayDeque();
        this.blockStatePredictionHandler = new BlockStatePredictionHandler();
        this.globallyRenderedBlockEntities = new ReferenceOpenHashSet();
        this.explosionTracker = new ClientExplosionTracker();
        this.worldBorder = new WorldBorder();
        this.destroyingBlocks = new Int2ObjectOpenHashMap();
        this.destructionProgress = new Long2ObjectOpenHashMap();
        this.connection = connection;
        this.chunkSource = new ClientChunkCache(this, serverChunkRadius);
        this.tickRateManager = new TickRateManager();
        this.clientLevelData = levelData;
        this.levelExtractor = levelExtractor;
        this.seaLevel = seaLevel;
        this.levelEventHandler = new LevelEventHandler(this.minecraft, this);
        this.endFlashState = dimensionType.value().hasEndFlashes() ? new EndFlashState() : null;
        setRespawnData(LevelData.RespawnData.of(dimension, new BlockPos(8, 64, 8), 0.0f, 0.0f));
        this.serverSimulationDistance = serverSimulationDistance;
        this.environmentAttributes = addEnvironmentAttributeLayers(EnvironmentAttributeSystem.builder()).build();
        updateSkyBrightness();
    }

    private EnvironmentAttributeSystem.Builder addEnvironmentAttributeLayers(final EnvironmentAttributeSystem.Builder environmentAttributes) {
        environmentAttributes.addDefaultLayers(this);
        Vector3f vector3f = new Vector3f(0.8f, 0.8f, 1.0f);
        environmentAttributes.addTimeBasedLayer(EnvironmentAttributes.SKY_COLOR, skyColor, cacheTickId -> {
            if (getSkyFlashTime() > 0) {
                return ARGB.srgbLerp(0.22f, skyColor, vector3f);
            }
            return skyColor;
        });
        environmentAttributes.addTimeBasedLayer(EnvironmentAttributes.SKY_LIGHT_FACTOR, skyFactor, cacheTickId2 -> {
            return Float.valueOf(getSkyFlashTime() > 0 ? 1.0f : skyFactor.floatValue());
        });
        return environmentAttributes;
    }

    public void queueLightUpdate(final Runnable update) {
        this.lightUpdateQueue.add(update);
    }

    public void pollLightUpdates() {
        Runnable update;
        int size = this.lightUpdateQueue.size();
        int lightUpdatesPerFrame = size < 1000 ? Math.max(10, size / 10) : size;
        for (int i = 0; i < lightUpdatesPerFrame && (update = this.lightUpdateQueue.poll()) != null; i++) {
            update.run();
        }
    }

    public EndFlashState endFlashState() {
        return this.endFlashState;
    }

    public void tick(final BooleanSupplier haveTime) {
        updateSkyBrightness();
        if (tickRateManager().runsNormally()) {
            getWorldBorder().tick();
            tickTime();
            tickWeatherEffects();
            removeBlockBreakingProgress();
        }
        if (this.skyFlashTime > 0) {
            setSkyFlashTime(this.skyFlashTime - 1);
        }
        if (this.endFlashState != null) {
            this.endFlashState.tick(getDefaultClockTime());
            if (this.endFlashState.flashStartedThisTick() && !(this.minecraft.gui.screen() instanceof WinScreen)) {
                this.minecraft.getSoundManager().playDelayed(new DirectionalSoundInstance(SoundEvents.WEATHER_END_FLASH, SoundSource.WEATHER, this.random, this.minecraft.gameRenderer.mainCamera(), this.endFlashState.getXAngle(), this.endFlashState.getYAngle()), 30);
            }
        }
        this.explosionTracker.tick(this);
        Zone ignored = Profiler.get().zone(StructureTemplate.BLOCKS_TAG);
        try {
            this.chunkSource.tick(haveTime, true);
            if (ignored != null) {
                ignored.close();
            }
            JvmProfiler.INSTANCE.onClientTick(this.minecraft.getFps());
            environmentAttributes().invalidateTickCache();
        } catch (Throwable th) {
            if (ignored != null) {
                try {
                    ignored.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public void tickWeatherEffects() {
        ParticleStatus particleStatus = this.minecraft.options.particles().get();
        int weatherRadius = this.minecraft.options.weatherRadius().get().intValue();
        float rainLevel = getRainLevel(1.0f);
        if (rainLevel <= 0.0f) {
            return;
        }
        RandomSource random = RandomSource.createThreadLocalInstance(getGameTime() * 312987231);
        BlockPos cameraPosition = BlockPos.containing(this.minecraft.gameRenderer.mainCamera().position());
        BlockPos rainParticlePosition = null;
        int weatherDiameter = (2 * weatherRadius) + 1;
        int weatherArea = weatherDiameter * weatherDiameter;
        int rainParticles = ((int) (((RAIN_PARTICLES_PER_BLOCK * weatherArea) * rainLevel) * rainLevel)) / (particleStatus == ParticleStatus.DECREASED ? 2 : 1);
        for (int ii = 0; ii < rainParticles; ii++) {
            int x = random.nextInt(weatherDiameter) - weatherRadius;
            int z = random.nextInt(weatherDiameter) - weatherRadius;
            BlockPos heightmapPosition = getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, cameraPosition.offset(x, 0, z));
            if (heightmapPosition.getY() > getMinY() && heightmapPosition.getY() <= cameraPosition.getY() + 10 && heightmapPosition.getY() >= cameraPosition.getY() - 10 && getPrecipitationAt(heightmapPosition) == Biome.Precipitation.RAIN) {
                rainParticlePosition = heightmapPosition.below();
                if (particleStatus == ParticleStatus.MINIMAL) {
                    break;
                }
                double blockX = random.nextDouble();
                double blockZ = random.nextDouble();
                BlockState block = getBlockState(rainParticlePosition);
                FluidState fluid = getFluidState(rainParticlePosition);
                VoxelShape blockShape = block.getCollisionShape(this, rainParticlePosition);
                double blockTop = blockShape.max(Direction.Axis.Y, blockX, blockZ);
                double fluidTop = fluid.getHeight(this, rainParticlePosition);
                double particleY = Math.max(blockTop, fluidTop);
                ParticleOptions particleType = (fluid.is((TagKey) FluidTags.LAVA) || block.is((BlockState) Blocks.MAGMA_BLOCK) || CampfireBlock.isLitCampfire(block)) ? ParticleTypes.SMOKE : ParticleTypes.RAIN;
                addParticle(particleType, rainParticlePosition.getX() + blockX, rainParticlePosition.getY() + particleY, rainParticlePosition.getZ() + blockZ, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
        if (rainParticlePosition != null) {
            int nextInt = random.nextInt(3);
            int i = this.rainSoundTime;
            this.rainSoundTime = i + 1;
            if (nextInt < i) {
                this.rainSoundTime = 0;
                if (rainParticlePosition.getY() > cameraPosition.getY() + 1 && getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, cameraPosition).getY() > Mth.floor(cameraPosition.getY())) {
                    playLocalSound(rainParticlePosition, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1f, 0.5f, false);
                } else {
                    playLocalSound(rainParticlePosition, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2f, 1.0f, false);
                }
            }
        }
    }

    public Biome.Precipitation getPrecipitationAt(final BlockPos pos) {
        if (!this.chunkSource.hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()))) {
            return Biome.Precipitation.NONE;
        }
        Biome biome = getBiome(pos).value();
        return biome.getPrecipitationAt(pos, getSeaLevel());
    }

    private void removeBlockBreakingProgress() {
        long gameTime = getGameTime();
        if (gameTime % 20 != 0) {
            return;
        }
        ObjectIterator it = this.destroyingBlocks.values().iterator();
        while (it.hasNext()) {
            BlockDestructionProgress block = (BlockDestructionProgress) it.next();
            long updatedRenderTick = block.getUpdatedRenderTick();
            if (gameTime - updatedRenderTick > 400) {
                it.remove();
                removeProgress(block);
            }
        }
    }

    private void removeProgress(final BlockDestructionProgress block) {
        long pos = block.getPos().asLong();
        Set<BlockDestructionProgress> progresses = (Set) this.destructionProgress.get(pos);
        progresses.remove(block);
        if (progresses.isEmpty()) {
            this.destructionProgress.remove(pos);
        }
    }

    public Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress() {
        return this.destructionProgress;
    }

    private void tickTime() {
        long gameTime = this.clientLevelData.getGameTime() + 1;
        this.clientLevelData.setGameTime(gameTime);
        clockManager().tick(gameTime);
    }

    public void setTimeFromServer(final long gameTime) {
        this.clientLevelData.setGameTime(gameTime);
    }

    public Iterable<Entity> entitiesForRendering() {
        return getEntities().getAll();
    }

    public void tickEntities() {
        this.tickingEntities.forEach(entity -> {
            if (entity.isRemoved() || entity.isPassenger() || this.tickRateManager.isEntityFrozen(entity)) {
                return;
            }
            guardEntityTick(this::tickNonPassenger, entity);
        });
    }

    public boolean isTickingEntity(final Entity entity) {
        return this.tickingEntities.contains(entity);
    }

    @Override // net.minecraft.world.level.Level
    public boolean shouldTickDeath(final Entity entity) {
        return entity.chunkPosition().getChessboardDistance(this.minecraft.player.chunkPosition()) <= this.serverSimulationDistance;
    }

    public void tickNonPassenger(final Entity entity) {
        ProfilerFiller profilerFiller = Profiler.get();
        Holder<EntityType<?>> typeHolder = entity.typeHolder();
        Objects.requireNonNull(typeHolder);
        profilerFiller.push(this::getRegisteredName);
        entity.commonTick();
        entity.tick();
        Profiler.get().pop();
        for (Entity passenger : entity.getPassengers()) {
            tickPassenger(entity, passenger);
        }
    }

    private void tickPassenger(final Entity vehicle, final Entity entity) {
        if (entity.isRemoved() || entity.getVehicle() != vehicle) {
            entity.stopRiding();
        } else if ((entity instanceof Player) || this.tickingEntities.contains(entity)) {
            entity.commonTick();
            entity.rideTick();
            for (Entity passenger : entity.getPassengers()) {
                tickPassenger(entity, passenger);
            }
        }
    }

    public void update() {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("populateLightUpdates");
        pollLightUpdates();
        profiler.popPush("runLightUpdates");
        getChunkSource().getLightEngine().runLightUpdates();
        profiler.pop();
    }

    public void unload(final LevelChunk levelChunk) {
        levelChunk.clearAllBlockEntities();
        this.chunkSource.getLightEngine().setLightEnabled(levelChunk.getPos(), false);
        this.entityStorage.stopTicking(levelChunk.getPos());
    }

    public void onChunkLoaded(final ChunkPos pos) {
        this.tintCaches.forEach(resolver, cache -> {
            cache.invalidateForChunk(pos.x(), pos.z());
        });
        this.entityStorage.startTicking(pos);
    }

    public void clearTintCaches() {
        this.tintCaches.forEach(resolver, cache -> {
            cache.invalidateAll();
        });
    }

    @Override // net.minecraft.world.level.LevelAccessor, net.minecraft.world.level.LevelReader
    public boolean hasChunk(final int chunkX, final int chunkZ) {
        return true;
    }

    public int getEntityCount() {
        return this.entityStorage.count();
    }

    public void addEntity(final Entity entity) {
        removeEntity(entity.getId(), Entity.RemovalReason.DISCARDED);
        this.entityStorage.addEntity(entity);
    }

    public void removeEntity(final int id, final Entity.RemovalReason reason) {
        Entity entity = getEntities().get(id);
        if (entity != null) {
            entity.setRemoved(reason);
            entity.onClientRemoval();
        }
    }

    @Override // net.minecraft.world.level.Level
    public List<Entity> getPushableEntities(final Entity pusher, final AABB boundingBox) {
        LocalPlayer player = this.minecraft.player;
        if (player != null && player != pusher && player.getBoundingBox().intersects(boundingBox) && EntitySelector.pushableBy(pusher).test(player)) {
            return List.of(player);
        }
        return List.of();
    }

    @Override // net.minecraft.world.level.Level
    public Entity getEntity(final int id) {
        return getEntities().get(id);
    }

    public void disconnect(final Component message) {
        this.connection.getConnection().disconnect(message);
    }

    public void animateTick(final int xt, final int yt, final int zt) {
        RandomSource animateRandom = RandomSource.createThreadLocalInstance();
        Block markerParticleTarget = getMarkerParticleTarget();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 667; i++) {
            doAnimateTick(xt, yt, zt, 16, animateRandom, markerParticleTarget, pos);
            doAnimateTick(xt, yt, zt, 32, animateRandom, markerParticleTarget, pos);
        }
    }

    private Block getMarkerParticleTarget() {
        if (this.minecraft.gameMode.getPlayerMode() == GameType.CREATIVE) {
            ItemStack carriedItemStack = this.minecraft.player.getMainHandItem();
            Item carriedItem = carriedItemStack.getItem();
            if (MARKER_PARTICLE_ITEMS.contains(carriedItem) && (carriedItem instanceof BlockItem)) {
                BlockItem blockItem = (BlockItem) carriedItem;
                return blockItem.getBlock();
            }
            return null;
        }
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void doAnimateTick(final int xt, final int yt, final int zt, final int r, final RandomSource animateRandom, final Block markerParticleTarget, final BlockPos.MutableBlockPos pos) {
        int x = (xt + this.random.nextInt(r)) - this.random.nextInt(r);
        int y = (yt + this.random.nextInt(r)) - this.random.nextInt(r);
        int z = (zt + this.random.nextInt(r)) - this.random.nextInt(r);
        pos.set(x, y, z);
        BlockState state = getBlockState(pos);
        state.getBlock().animateTick(state, this, pos, animateRandom);
        FluidState fluidState = getFluidState(pos);
        if (!fluidState.isEmpty()) {
            fluidState.animateTick(this, pos, animateRandom);
            ParticleOptions dripParticle = fluidState.getDripParticle();
            if (dripParticle != null && this.random.nextInt(10) == 0) {
                boolean hasWatertightBottom = state.isFaceSturdy(this, pos, Direction.DOWN);
                BlockPos below = pos.below();
                trySpawnDripParticles(below, getBlockState(below), dripParticle, hasWatertightBottom);
            }
        }
        if (markerParticleTarget == state.getBlock()) {
            addParticle(new BlockParticleOption(ParticleTypes.BLOCK_MARKER, state), x + 0.5d, y + 0.5d, z + 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        if (!state.isCollisionShapeFullBlock(this, pos)) {
            for (AmbientParticle particle : (List) environmentAttributes().getValue(EnvironmentAttributes.AMBIENT_PARTICLES, pos)) {
                if (particle.canSpawn(this.random)) {
                    addParticle(particle.particle(), pos.getX() + this.random.nextDouble(), pos.getY() + this.random.nextDouble(), pos.getZ() + this.random.nextDouble(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
            }
        }
    }

    private void trySpawnDripParticles(final BlockPos pos, final BlockState state, final ParticleOptions dripParticle, final boolean isTopSolid) {
        if (!state.getFluidState().isEmpty()) {
            return;
        }
        VoxelShape collisionShape = state.getCollisionShape(this, pos);
        double topSideHeight = collisionShape.max(Direction.Axis.Y);
        if (topSideHeight < 1.0d) {
            if (isTopSolid) {
                spawnFluidParticle(pos.getX(), pos.getX() + 1, pos.getZ(), pos.getZ() + 1, (pos.getY() + 1) - FLUID_PARTICLE_SPAWN_OFFSET, dripParticle);
            }
        } else if (!state.is((TagKey) BlockTags.IMPERMEABLE)) {
            double bottomSideHeight = collisionShape.min(Direction.Axis.Y);
            if (bottomSideHeight > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                spawnParticle(pos, dripParticle, collisionShape, (pos.getY() + bottomSideHeight) - FLUID_PARTICLE_SPAWN_OFFSET);
                return;
            }
            BlockPos below = pos.below();
            BlockState belowState = getBlockState(below);
            VoxelShape belowShape = belowState.getCollisionShape(this, below);
            double belowTopSideHeight = belowShape.max(Direction.Axis.Y);
            if (belowTopSideHeight < 1.0d && belowState.getFluidState().isEmpty()) {
                spawnParticle(pos, dripParticle, collisionShape, pos.getY() - FLUID_PARTICLE_SPAWN_OFFSET);
            }
        }
    }

    private void spawnParticle(final BlockPos pos, final ParticleOptions dripParticle, final VoxelShape dripShape, final double height) {
        spawnFluidParticle(pos.getX() + dripShape.min(Direction.Axis.X), pos.getX() + dripShape.max(Direction.Axis.X), pos.getZ() + dripShape.min(Direction.Axis.Z), pos.getZ() + dripShape.max(Direction.Axis.Z), height, dripParticle);
    }

    private void spawnFluidParticle(final double x1, final double x2, final double z1, final double z2, final double y, final ParticleOptions dripParticle) {
        addParticle(dripParticle, Mth.lerp(this.random.nextDouble(), x1, x2), y, Mth.lerp(this.random.nextDouble(), z1, z2), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.level.Level
    public CrashReportCategory fillReportDetails(final CrashReport report) {
        CrashReportCategory category = super.fillReportDetails(report);
        category.setDetail("Server brand", () -> {
            return this.minecraft.player.connection.serverBrand();
        });
        category.setDetail("Server type", () -> {
            return this.minecraft.getSingleplayerServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server";
        });
        category.setDetail("Tracked entity count", () -> {
            return String.valueOf(getEntityCount());
        });
        category.setDetail("Client weather", () -> {
            return String.format(Locale.ROOT, "Raining: %b, thundering: %b", Boolean.valueOf(isRaining()), Boolean.valueOf(isThundering()));
        });
        return category;
    }

    @Override // net.minecraft.world.level.Level
    public void playSeededSound(final Entity except, final double x, final double y, final double z, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch, final long seed) {
        if (except == this.minecraft.player) {
            playSound(x, y, z, sound.value(), source, volume, pitch, false, seed);
        }
    }

    @Override // net.minecraft.world.level.Level
    public void playSeededSound(final Entity except, final Entity sourceEntity, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch, final long seed) {
        if (except == this.minecraft.player) {
            this.minecraft.getSoundManager().play(new EntityBoundSoundInstance(sound.value(), source, volume, pitch, sourceEntity, seed));
        }
    }

    @Override // net.minecraft.world.level.Level
    public void playLocalSound(final Entity sourceEntity, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
        this.minecraft.getSoundManager().play(new EntityBoundSoundInstance(sound, source, volume, pitch, sourceEntity, this.random.nextLong()));
    }

    @Override // net.minecraft.world.level.Level
    public void playPlayerSound(final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
        if (this.minecraft.player != null) {
            this.minecraft.getSoundManager().play(new EntityBoundSoundInstance(sound, source, volume, pitch, this.minecraft.player, this.random.nextLong()));
        }
    }

    @Override // net.minecraft.world.level.Level
    public void playLocalSound(final double x, final double y, final double z, final SoundEvent sound, final SoundSource source, final float volume, final float pitch, final boolean distanceDelay) {
        playSound(x, y, z, sound, source, volume, pitch, distanceDelay, this.random.nextLong());
    }

    private void playSound(final double x, final double y, final double z, final SoundEvent sound, final SoundSource source, final float volume, final float pitch, final boolean distanceDelay, final long seed) {
        double distanceToSqr = this.minecraft.gameRenderer.mainCamera().position().distanceToSqr(x, y, z);
        SimpleSoundInstance instance = new SimpleSoundInstance(sound, source, volume, pitch, RandomSource.create(seed), x, y, z);
        if (distanceDelay && distanceToSqr > 100.0d) {
            double delayInSeconds = Math.sqrt(distanceToSqr) / 40.0d;
            this.minecraft.getSoundManager().playDelayed(instance, (int) (delayInSeconds * 20.0d));
            return;
        }
        this.minecraft.getSoundManager().play(instance);
    }

    @Override // net.minecraft.world.level.Level
    public void createFireworks(final double x, final double y, final double z, final double xd, final double yd, final double zd, final List<FireworkExplosion> explosions, final boolean playSound) {
        if (explosions.isEmpty()) {
            for (int i = 0; i < this.random.nextInt(3) + 2; i++) {
                addParticle(ParticleTypes.POOF, x, y, z, this.random.nextGaussian() * FLUID_PARTICLE_SPAWN_OFFSET, 0.005d, this.random.nextGaussian() * FLUID_PARTICLE_SPAWN_OFFSET);
            }
            return;
        }
        this.minecraft.particleEngine.add(new FireworkParticles.Starter(this, x, y, z, xd, yd, zd, this.minecraft.particleEngine, explosions, playSound));
    }

    @Override // net.minecraft.world.level.Level
    public void sendPacketToServer(final Packet<?> packet) {
        this.connection.send(packet);
    }

    @Override // net.minecraft.world.level.CollisionGetter
    public WorldBorder getWorldBorder() {
        return this.worldBorder;
    }

    @Override // net.minecraft.world.level.Level
    public RecipeAccess recipeAccess() {
        return this.connection.recipes();
    }

    @Override // net.minecraft.world.level.Level
    public TickRateManager tickRateManager() {
        return this.tickRateManager;
    }

    @Override // net.minecraft.world.level.Level
    public float getRelativeTickSpeed() {
        float tickrate = this.tickRateManager.tickrate();
        if (tickrate > 20.0f) {
            return tickrate / 20.0f;
        }
        return 1.0f;
    }

    @Override // net.minecraft.world.level.Level
    public ClientClockManager clockManager() {
        return this.connection.clockManager();
    }

    @Override // net.minecraft.world.level.Level, net.minecraft.world.level.LevelReader
    public EnvironmentAttributeSystem environmentAttributes() {
        return this.environmentAttributes;
    }

    @Override // net.minecraft.world.level.ScheduledTickAccess
    public LevelTickAccess<Block> getBlockTicks() {
        return BlackholeTickAccess.emptyLevelList();
    }

    @Override // net.minecraft.world.level.ScheduledTickAccess
    public LevelTickAccess<Fluid> getFluidTicks() {
        return BlackholeTickAccess.emptyLevelList();
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public ClientChunkCache getChunkSource() {
        return this.chunkSource;
    }

    @Override // net.minecraft.world.level.Level
    public MapItemSavedData getMapData(final MapId id) {
        return this.mapData.get(id);
    }

    public void overrideMapData(final MapId id, final MapItemSavedData data) {
        this.mapData.put(id, data);
    }

    @Override // net.minecraft.world.level.Level
    public Scoreboard getScoreboard() {
        return this.connection.scoreboard();
    }

    @Override // net.minecraft.world.level.Level
    public void sendBlockUpdated(final BlockPos pos, final BlockState old, final BlockState current, final int updateFlags) {
        this.levelExtractor.blockChanged(pos, updateFlags);
    }

    @Override // net.minecraft.world.level.Level
    public void setBlocksDirty(final BlockPos pos, final BlockState oldState, final BlockState newState) {
        this.levelExtractor.setBlockDirty(pos, oldState, newState);
    }

    public void setSectionDirtyWithNeighbors(final int chunkX, final int chunkY, final int chunkZ) {
        this.levelExtractor.setSectionDirtyWithNeighbors(chunkX, chunkY, chunkZ);
    }

    public void setSectionRangeDirty(final int minSectionX, final int minSectionY, final int minSectionZ, final int maxSectionX, final int maxSectionY, final int maxSectionZ) {
        this.levelExtractor.setSectionRangeDirty(minSectionX, minSectionY, minSectionZ, maxSectionX, maxSectionY, maxSectionZ);
    }

    @Override // net.minecraft.world.level.Level
    public void destroyBlockProgress(final int id, final BlockPos pos, final int progress) {
        if (progress < 0 || progress >= 10) {
            BlockDestructionProgress removed = (BlockDestructionProgress) this.destroyingBlocks.remove(id);
            if (removed != null) {
                removeProgress(removed);
                return;
            }
            return;
        }
        BlockDestructionProgress entry = (BlockDestructionProgress) this.destroyingBlocks.get(id);
        if (entry != null) {
            removeProgress(entry);
        }
        if (entry == null || entry.getPos().getX() != pos.getX() || entry.getPos().getY() != pos.getY() || entry.getPos().getZ() != pos.getZ()) {
            entry = new BlockDestructionProgress(id, pos);
            this.destroyingBlocks.put(id, entry);
        }
        entry.setProgress(progress);
        entry.updateTick(getGameTime());
        ((SortedSet) this.destructionProgress.computeIfAbsent(entry.getPos().asLong(), k -> {
            return new TreeSet();
        })).add(entry);
    }

    @Override // net.minecraft.world.level.Level
    public void globalLevelEvent(final int type, final BlockPos pos, final int data) {
        this.levelEventHandler.globalLevelEvent(type, pos, data);
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void levelEvent(final Entity source, final int type, final BlockPos pos, final int data) {
        try {
            this.levelEventHandler.levelEvent(type, pos, data);
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Playing level event");
            CrashReportCategory category = report.addCategory("Level event being played");
            category.setDetail("Block coordinates", CrashReportUtil.formatLocation(this, pos));
            category.setDetail("Event source", source);
            category.setDetail("Event type", Integer.valueOf(type));
            category.setDetail("Event data", Integer.valueOf(data));
            throw new ReportedException(report);
        }
    }

    @Override // net.minecraft.world.level.Level, net.minecraft.world.level.LevelAccessor
    public void addParticle(final ParticleOptions particle, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
        doAddParticle(particle, particle.getType().getOverrideLimiter(), false, x, y, z, xd, yd, zd);
    }

    @Override // net.minecraft.world.level.Level
    public void addParticle(final ParticleOptions particle, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
        doAddParticle(particle, particle.getType().getOverrideLimiter() || overrideLimiter, alwaysShow, x, y, z, xd, yd, zd);
    }

    @Override // net.minecraft.world.level.Level
    public void addAlwaysVisibleParticle(final ParticleOptions particle, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
        doAddParticle(particle, false, true, x, y, z, xd, yd, zd);
    }

    @Override // net.minecraft.world.level.Level
    public void addAlwaysVisibleParticle(final ParticleOptions particle, final boolean overrideLimiter, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
        doAddParticle(particle, particle.getType().getOverrideLimiter() || overrideLimiter, true, x, y, z, xd, yd, zd);
    }

    private void doAddParticle(final ParticleOptions particle, final boolean overrideLimiter, final boolean alwaysShowParticles, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
        try {
            Camera camera = this.minecraft.gameRenderer.mainCamera();
            ParticleStatus particleLevel = calculateParticleLevel(alwaysShowParticles);
            if (overrideLimiter) {
                this.minecraft.particleEngine.createParticle(particle, x, y, z, xd, yd, zd);
            } else if (camera.position().distanceToSqr(x, y, z) > 1024.0d || particleLevel == ParticleStatus.MINIMAL) {
            } else {
                this.minecraft.particleEngine.createParticle(particle, x, y, z, xd, yd, zd);
            }
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Exception while adding particle");
            CrashReportCategory category = report.addCategory("Particle being added");
            category.setDetail("ID", BuiltInRegistries.PARTICLE_TYPE.getKey(particle.getType()));
            category.setDetail("Parameters", () -> {
                return ParticleTypes.CODEC.encodeStart(registryAccess().createSerializationContext(NbtOps.INSTANCE), particle).toString();
            });
            category.setDetail(DefaultVertexFormat.POSITION_SEMANTIC_NAME, () -> {
                return CrashReportUtil.formatLocation(this, x, y, z);
            });
            throw new ReportedException(report);
        }
    }

    private ParticleStatus calculateParticleLevel(final boolean alwaysShowParticles) {
        ParticleStatus particleLevel = this.minecraft.options.particles().get();
        if (alwaysShowParticles && particleLevel == ParticleStatus.MINIMAL && this.random.nextInt(10) == 0) {
            particleLevel = ParticleStatus.DECREASED;
        }
        if (particleLevel == ParticleStatus.DECREASED && this.random.nextInt(3) == 0) {
            particleLevel = ParticleStatus.MINIMAL;
        }
        return particleLevel;
    }

    @Override // net.minecraft.world.level.EntityGetter
    public List<AbstractClientPlayer> players() {
        return this.players;
    }

    @Override // net.minecraft.world.level.Level
    public List<EnderDragonPart> dragonParts() {
        return this.dragonParts;
    }

    @Override // net.minecraft.world.level.LevelReader
    public Holder<Biome> getUncachedBiome(final int x, final int y, final int z) {
        return registryAccess().lookupOrThrow((ResourceKey) Registries.BIOME).getOrThrow(Biomes.PLAINS);
    }

    private int getSkyFlashTime() {
        if (this.minecraft.options.hideLightningFlash().get().booleanValue()) {
            return 0;
        }
        return this.skyFlashTime;
    }

    @Override // net.minecraft.world.level.Level
    public void setSkyFlashTime(final int skyFlashTime) {
        this.skyFlashTime = skyFlashTime;
    }

    @Override // net.minecraft.client.renderer.block.BlockAndTintGetter
    public CardinalLighting cardinalLighting() {
        return dimensionType().cardinalLightType().get();
    }

    @Override // net.minecraft.client.renderer.block.BlockAndTintGetter
    public int getBlockTint(final BlockPos pos, final ColorResolver resolver) {
        BlockTintCache cache = (BlockTintCache) this.tintCaches.get(resolver);
        return cache.getColor(pos);
    }

    public int calculateBlockTint(final BlockPos pos, final ColorResolver colorResolver) {
        int dist = Minecraft.getInstance().options.biomeBlendRadius().get().intValue();
        if (dist == 0) {
            return colorResolver.getColor(getBiome(pos).value(), pos.getX(), pos.getZ());
        }
        int count = ((dist * 2) + 1) * ((dist * 2) + 1);
        int totalRed = 0;
        int totalGreen = 0;
        int totalBlue = 0;
        Cursor3D cursor = new Cursor3D(pos.getX() - dist, pos.getY(), pos.getZ() - dist, pos.getX() + dist, pos.getY(), pos.getZ() + dist);
        BlockPos.MutableBlockPos nextPos = new BlockPos.MutableBlockPos();
        while (cursor.advance()) {
            nextPos.set(cursor.nextX(), cursor.nextY(), cursor.nextZ());
            int color = colorResolver.getColor(getBiome(nextPos).value(), nextPos.getX(), nextPos.getZ());
            totalRed += ARGB.red(color);
            totalGreen += ARGB.green(color);
            totalBlue += ARGB.blue(color);
        }
        return ARGB.color(totalRed / count, totalGreen / count, totalBlue / count);
    }

    @Override // net.minecraft.world.level.Level
    public void setRespawnData(final LevelData.RespawnData respawnData) {
        this.levelData.setSpawn(getWorldBorderAdjustedRespawnData(respawnData));
    }

    @Override // net.minecraft.world.level.Level
    public LevelData.RespawnData getRespawnData() {
        return this.levelData.getRespawnData();
    }

    public String toString() {
        return "ClientLevel";
    }

    @Override // net.minecraft.world.level.Level, net.minecraft.world.level.LevelAccessor
    public ClientLevelData getLevelData() {
        return this.clientLevelData;
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void gameEvent(final Holder<GameEvent> gameEvent, final Vec3 pos, final GameEvent.Context context) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Map<MapId, MapItemSavedData> getAllMapData() {
        return ImmutableMap.copyOf(this.mapData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addMapData(final Map<MapId, MapItemSavedData> mapData) {
        this.mapData.putAll(mapData);
    }

    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientLevel$ClientLevelData.class */
    public static class ClientLevelData implements WritableLevelData {
        private final boolean hardcore;
        private final boolean isFlat;
        private LevelData.RespawnData respawnData;
        private long gameTime;
        private Difficulty difficulty;
        private boolean difficultyLocked;

        public ClientLevelData(final Difficulty difficulty, final boolean hardcore, final boolean isFlat) {
            this.difficulty = difficulty;
            this.hardcore = hardcore;
            this.isFlat = isFlat;
        }

        @Override // net.minecraft.world.level.storage.LevelData
        public LevelData.RespawnData getRespawnData() {
            return this.respawnData;
        }

        @Override // net.minecraft.world.level.storage.LevelData
        public long getGameTime() {
            return this.gameTime;
        }

        public void setGameTime(final long time) {
            this.gameTime = time;
        }

        @Override // net.minecraft.world.level.storage.WritableLevelData
        public void setSpawn(final LevelData.RespawnData respawnData) {
            this.respawnData = respawnData;
        }

        @Override // net.minecraft.world.level.storage.LevelData
        public boolean isHardcore() {
            return this.hardcore;
        }

        @Override // net.minecraft.world.level.storage.LevelData
        public Difficulty getDifficulty() {
            return this.difficulty;
        }

        @Override // net.minecraft.world.level.storage.LevelData
        public boolean isDifficultyLocked() {
            return this.difficultyLocked;
        }

        @Override // net.minecraft.world.level.storage.LevelData
        public void fillCrashReportCategory(final CrashReportCategory category, final LevelHeightAccessor levelHeightAccessor) {
            super.fillCrashReportCategory(category, levelHeightAccessor);
        }

        public void setDifficulty(final Difficulty difficulty) {
            this.difficulty = difficulty;
        }

        public void setDifficultyLocked(final boolean locked) {
            this.difficultyLocked = locked;
        }

        public float voidDarknessOnsetRange() {
            if (this.isFlat) {
                return 1.0f;
            }
            return 32.0f;
        }
    }

    @Override // net.minecraft.world.level.Level
    protected LevelEntityGetter<Entity> getEntities() {
        return this.entityStorage.getEntityGetter();
    }

    public TransientEntitySectionManager<Entity> getEntityStorage() {
        return this.entityStorage;
    }

    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientLevel$EntityCallbacks.class */
    private final class EntityCallbacks implements LevelCallback<Entity> {
        final /* synthetic */ ClientLevel this$0;

        /*  JADX ERROR: Dependency scan failed at insn: 0x000B: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x000B: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientLevel.EntityCallbacks.onTrackingStart(net.minecraft.world.entity.Entity):void
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onTrackingStart(net.minecraft.world.entity.Entity r4) {
            /*
                r3 = this;
                r0 = r4
                r1 = r0
                java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
                r5 = r0
                r0 = 0
                r6 = r0
                r0 = r5
                r1 = r6
                // decode failed: Can't encode constant CLASS as encoded value
                r-1[r0] = r1
                r-1 = -1
                r0 = r5
                r1 = 0
                char r0 = r0[r1]
                r1 = r5
                net.minecraft.client.player.AbstractClientPlayer r1 = (net.minecraft.client.player.AbstractClientPlayer) r1
                r7 = r1
                r1 = r3
                net.minecraft.client.multiplayer.ClientLevel r1 = r1.this$0
                java.util.List<net.minecraft.client.player.AbstractClientPlayer> r1 = r1.players
                r2 = r7
                boolean r1 = r1.add(r2)
                goto L5e
                r1 = r5
                net.minecraft.world.entity.boss.enderdragon.EnderDragon r1 = (net.minecraft.world.entity.boss.enderdragon.EnderDragon) r1
                r8 = r1
                r1 = r3
                net.minecraft.client.multiplayer.ClientLevel r1 = r1.this$0
                java.util.List<net.minecraft.world.entity.boss.enderdragon.EnderDragonPart> r1 = r1.dragonParts
                r2 = r8
                net.minecraft.world.entity.boss.enderdragon.EnderDragonPart[] r2 = r2.getSubEntities()
                java.util.List r2 = java.util.Arrays.asList(r2)
                boolean r1 = r1.addAll(r2)
                goto L5e
                return
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientLevel.EntityCallbacks.onTrackingStart(net.minecraft.world.entity.Entity):void");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x000F: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x000F: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientLevel.EntityCallbacks.onTrackingEnd(net.minecraft.world.entity.Entity):void
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onTrackingEnd(net.minecraft.world.entity.Entity r4) {
            /*
                r3 = this;
                r0 = r4
                r0.unRide()
                r0 = r4
                r1 = r0
                java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
                r5 = r0
                r0 = 0
                r6 = r0
                r0 = r5
                r1 = r6
                // decode failed: Can't encode constant CLASS as encoded value
                r-1[r0] = r1
                r-1 = -1
                r0 = r5
                r1 = 0
                char r0 = r0[r1]
                r1 = r5
                net.minecraft.client.player.AbstractClientPlayer r1 = (net.minecraft.client.player.AbstractClientPlayer) r1
                r7 = r1
                r1 = r3
                net.minecraft.client.multiplayer.ClientLevel r1 = r1.this$0
                java.util.List<net.minecraft.client.player.AbstractClientPlayer> r1 = r1.players
                r2 = r7
                boolean r1 = r1.remove(r2)
                goto L62
                r1 = r5
                net.minecraft.world.entity.boss.enderdragon.EnderDragon r1 = (net.minecraft.world.entity.boss.enderdragon.EnderDragon) r1
                r8 = r1
                r1 = r3
                net.minecraft.client.multiplayer.ClientLevel r1 = r1.this$0
                java.util.List<net.minecraft.world.entity.boss.enderdragon.EnderDragonPart> r1 = r1.dragonParts
                r2 = r8
                net.minecraft.world.entity.boss.enderdragon.EnderDragonPart[] r2 = r2.getSubEntities()
                java.util.List r2 = java.util.Arrays.asList(r2)
                boolean r1 = r1.removeAll(r2)
                goto L62
                return
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientLevel.EntityCallbacks.onTrackingEnd(net.minecraft.world.entity.Entity):void");
        }

        private EntityCallbacks(final ClientLevel this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onCreated(final Entity entity) {
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onDestroyed(final Entity entity) {
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onTickingStart(final Entity entity) {
            this.this$0.tickingEntities.add(entity);
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onTickingEnd(final Entity entity) {
            this.this$0.tickingEntities.remove(entity);
        }

        @Override // net.minecraft.world.level.entity.LevelCallback
        public void onSectionChange(final Entity entity) {
        }
    }

    @Override // net.minecraft.world.level.Level
    public void addDestroyBlockEffect(final BlockPos pos, final BlockState blockState) {
        if (blockState.isAir() || !blockState.shouldSpawnTerrainParticles()) {
            return;
        }
        VoxelShape shape = blockState.getShape(this, pos);
        shape.forAllBoxes(x1, y1, z1, x2, y2, z2 -> {
            double widthX = Math.min(1.0d, x2 - x1);
            double widthY = Math.min(1.0d, y2 - y1);
            double widthZ = Math.min(1.0d, z2 - z1);
            int countX = Math.max(2, Mth.ceil(widthX / 0.25d));
            int countY = Math.max(2, Mth.ceil(widthY / 0.25d));
            int countZ = Math.max(2, Mth.ceil(widthZ / 0.25d));
            for (int xx = 0; xx < countX; xx++) {
                for (int yy = 0; yy < countY; yy++) {
                    for (int zz = 0; zz < countZ; zz++) {
                        double relX = (xx + 0.5d) / countX;
                        double relY = (yy + 0.5d) / countY;
                        double relZ = (zz + 0.5d) / countZ;
                        double x = (relX * widthX) + x1;
                        double y = (relY * widthY) + y1;
                        double z = (relZ * widthZ) + z1;
                        this.minecraft.particleEngine.add(new TerrainParticle(this, pos.getX() + x, pos.getY() + y, pos.getZ() + z, relX - 0.5d, relY - 0.5d, relZ - 0.5d, blockState, pos));
                    }
                }
            }
        });
    }

    public void addBreakingBlockEffects(final BlockPos pos, final Direction direction, final boolean playSound) {
        BlockState blockState = getBlockState(pos);
        if (blockState.isAir()) {
            return;
        }
        if (playSound) {
            playBreakingSound(pos, blockState);
        }
        if (blockState.getRenderShape() != RenderShape.INVISIBLE && blockState.shouldSpawnTerrainParticles()) {
            addBreakingParticles(pos, direction, blockState);
        }
    }

    private void addBreakingParticles(final BlockPos pos, final Direction direction, final BlockState blockState) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        AABB shape = blockState.getShape(this, pos).bounds();
        double xp = x + (this.random.nextDouble() * ((shape.maxX - shape.minX) - 0.20000000298023224d)) + 0.10000000149011612d + shape.minX;
        double yp = y + (this.random.nextDouble() * ((shape.maxY - shape.minY) - 0.20000000298023224d)) + 0.10000000149011612d + shape.minY;
        double zp = z + (this.random.nextDouble() * ((shape.maxZ - shape.minZ) - 0.20000000298023224d)) + 0.10000000149011612d + shape.minZ;
        if (direction == Direction.DOWN) {
            yp = (y + shape.minY) - 0.10000000149011612d;
        }
        if (direction == Direction.UP) {
            yp = y + shape.maxY + 0.10000000149011612d;
        }
        if (direction == Direction.NORTH) {
            zp = (z + shape.minZ) - 0.10000000149011612d;
        }
        if (direction == Direction.SOUTH) {
            zp = z + shape.maxZ + 0.10000000149011612d;
        }
        if (direction == Direction.WEST) {
            xp = (x + shape.minX) - 0.10000000149011612d;
        }
        if (direction == Direction.EAST) {
            xp = x + shape.maxX + 0.10000000149011612d;
        }
        this.minecraft.particleEngine.add(new TerrainParticle(this, xp, yp, zp, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, blockState, pos).setPower(0.2f).scale(0.6f));
    }

    private void playBreakingSound(final BlockPos pos, final BlockState blockState) {
        BlockSoundSet blockSoundSet = blockState.getSounds(this);
        blockSoundSet.hitSound().ifPresent(hitSound -> {
            this.minecraft.getSoundManager().play(new SimpleSoundInstance(hitSound, SoundSource.BLOCKS, (blockSoundSet.volume() + 1.0f) / 8.0f, blockSoundSet.pitch() * 0.5f, SoundInstance.createUnseededRandom(), pos));
        });
    }

    public void setServerSimulationDistance(final int serverSimulationDistance) {
        this.serverSimulationDistance = serverSimulationDistance;
    }

    public int getServerSimulationDistance() {
        return this.serverSimulationDistance;
    }

    @Override // net.minecraft.world.level.LevelReader
    public FeatureFlagSet enabledFeatures() {
        return this.connection.enabledFeatures();
    }

    @Override // net.minecraft.world.level.Level
    public void explode(final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final double x, final double y, final double z, final float r, final boolean fire, final Level.ExplosionInteraction interactionType, final ParticleOptions smallExplosionParticles, final ParticleOptions largeExplosionParticles, final WeightedList<ExplosionParticleInfo> secondaryParticles, final Holder<SoundEvent> explosionSound) {
    }

    @Override // net.minecraft.world.level.LevelReader
    public int getSeaLevel() {
        return this.seaLevel;
    }

    @Override // net.minecraft.world.level.Level
    public int getClientLeafTintColor(final BlockPos pos) {
        BlockState state = getBlockState(pos);
        BlockTintSource tintSource = Minecraft.getInstance().getBlockColors().getTintSource(state, 0);
        if (tintSource != null) {
            return tintSource.colorInWorld(state, this, pos);
        }
        return -1;
    }

    @Override // net.minecraft.client.multiplayer.CacheSlot.Cleaner
    public void registerForCleaning(final CacheSlot<ClientLevel, ?> slot) {
        this.connection.registerForCleaning(slot);
    }

    public void trackExplosionEffects(final Vec3 center, final float radius, final int blockCount, final WeightedList<ExplosionParticleInfo> blockParticles) {
        this.explosionTracker.track(center, radius, blockCount, blockParticles);
    }
}
