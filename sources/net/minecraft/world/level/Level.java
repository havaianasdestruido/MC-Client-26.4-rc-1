package net.minecraft.world.level;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Continuation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;
import org.apache.commons.lang3.mutable.MutableBoolean;

/* loaded from: client (1).jar:net/minecraft/world/level/Level.class */
public abstract class Level implements LevelAccessor, AutoCloseable {
    public static final int MAX_LEVEL_SIZE = 30000000;
    public static final int ACROSS_THE_WHOLE_WORLD = 60000000;
    public static final int LONG_PARTICLE_CLIP_RANGE = 512;
    public static final int SHORT_PARTICLE_CLIP_RANGE = 32;
    public static final int MAX_BRIGHTNESS = 15;
    public static final int MAX_ENTITY_SPAWN_Y = 20000000;
    public static final int MIN_ENTITY_SPAWN_Y = -20000000;
    protected final CollectingNeighborUpdater neighborUpdater;
    private boolean tickingBlockEntities;
    private int skyDarken;
    protected float oRainLevel;
    protected float rainLevel;
    protected float oThunderLevel;
    protected float thunderLevel;
    private final Holder<DimensionType> dimensionTypeRegistration;
    protected final WritableLevelData levelData;
    private final boolean isClientSide;
    private final ResourceKey<Level> dimension;
    private final RegistryAccess registryAccess;
    private final DamageSources damageSources;
    private final PalettedContainerFactory palettedContainerFactory;
    private long subTickCount;
    public static final Codec<ResourceKey<Level>> RESOURCE_KEY_CODEC = ResourceKey.codec(Registries.DIMENSION);
    public static final ResourceKey<Level> OVERWORLD = ResourceKey.create(Registries.DIMENSION, Identifier.withDefaultNamespace("overworld"));
    public static final ResourceKey<Level> NETHER = ResourceKey.create(Registries.DIMENSION, Identifier.withDefaultNamespace("the_nether"));
    public static final ResourceKey<Level> END = ResourceKey.create(Registries.DIMENSION, Identifier.withDefaultNamespace("the_end"));
    private static final WeightedList<ExplosionParticleInfo> DEFAULT_EXPLOSION_BLOCK_PARTICLES = WeightedList.builder().add(new ExplosionParticleInfo(ParticleTypes.POOF, 0.5f, 1.0f)).add(new ExplosionParticleInfo(ParticleTypes.SMOKE, 1.0f, 1.0f)).build();
    protected final List<TickingBlockEntity> blockEntityTickers = new ArrayList();
    private final List<TickingBlockEntity> pendingBlockEntityTickers = new ArrayList();
    protected int randValue = RandomSource.createThreadLocalInstance().nextInt();
    protected final int addend = 1013904223;
    protected final RandomSource random = RandomSource.create();
    @Deprecated
    private final RandomSource soundSeedGenerator = RandomSource.createThreadSafe();
    private final Thread thread = Thread.currentThread();

    public abstract void sendBlockUpdated(BlockPos pos, BlockState old, BlockState current, int updateFlags);

    public abstract void playSeededSound(Entity except, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed);

    public abstract void playSeededSound(final Entity except, final Entity sourceEntity, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch, final long seed);

    public abstract void explode(Entity source, DamageSource damageSource, ExplosionDamageCalculator damageCalculator, double x, double y, double z, float r, boolean fire, ExplosionInteraction interactionType, ParticleOptions smallExplosionParticles, ParticleOptions largeExplosionParticles, WeightedList<ExplosionParticleInfo> blockParticles, Holder<SoundEvent> explosionSound);

    public abstract void setRespawnData(final LevelData.RespawnData respawnData);

    public abstract LevelData.RespawnData getRespawnData();

    public abstract Entity getEntity(int id);

    public abstract Collection<EnderDragonPart> dragonParts();

    public abstract TickRateManager tickRateManager();

    public abstract MapItemSavedData getMapData(MapId id);

    public abstract void destroyBlockProgress(final int id, final BlockPos blockPos, final int progress);

    public abstract Scoreboard getScoreboard();

    public abstract RecipeAccess recipeAccess();

    protected abstract LevelEntityGetter<Entity> getEntities();

    public abstract ClockManager clockManager();

    @Override // net.minecraft.world.level.LevelReader
    public abstract EnvironmentAttributeSystem environmentAttributes();

    /* JADX INFO: Access modifiers changed from: protected */
    public Level(final WritableLevelData levelData, final ResourceKey<Level> dimension, final RegistryAccess registryAccess, final Holder<DimensionType> dimensionTypeRegistration, final boolean isClientSide, final int maxChainedNeighborUpdates) {
        this.levelData = levelData;
        this.dimensionTypeRegistration = dimensionTypeRegistration;
        this.dimension = dimension;
        this.isClientSide = isClientSide;
        this.neighborUpdater = new CollectingNeighborUpdater(this, maxChainedNeighborUpdates);
        this.registryAccess = registryAccess;
        this.palettedContainerFactory = PalettedContainerFactory.create(registryAccess);
        this.damageSources = new DamageSources(registryAccess);
    }

    public int getNextEntityId() {
        return 0;
    }

    @Override // net.minecraft.world.level.LevelReader
    public boolean isClientSide() {
        return this.isClientSide;
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public MinecraftServer getServer() {
        return null;
    }

    public boolean isInWorldBounds(final BlockPos pos) {
        return isInsideBuildHeight(pos) && isInWorldBoundsHorizontal(pos);
    }

    public boolean isInValidBounds(final BlockPos pos) {
        return isInsideBuildHeight(pos) && isInValidBoundsHorizontal(pos);
    }

    public static boolean isInSpawnableBounds(final BlockPos pos) {
        return !isOutsideSpawnableHeight(pos.getY()) && isInWorldBoundsHorizontal(pos);
    }

    private static boolean isInWorldBoundsHorizontal(final BlockPos pos) {
        return pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000;
    }

    private static boolean isInValidBoundsHorizontal(final BlockPos pos) {
        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
        return ChunkPos.isValid(chunkX, chunkZ);
    }

    private static boolean isOutsideSpawnableHeight(final int y) {
        return y < -20000000 || y >= 20000000;
    }

    public LevelChunk getChunkAt(final BlockPos pos) {
        return getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    @Override // net.minecraft.world.level.LevelReader
    public LevelChunk getChunk(final int chunkX, final int chunkZ) {
        return (LevelChunk) getChunk(chunkX, chunkZ, ChunkStatus.FULL);
    }

    @Override // net.minecraft.world.level.LevelReader
    public ChunkAccess getChunk(final int chunkX, final int chunkZ, final ChunkStatus status, final boolean loadOrGenerate) {
        ChunkAccess chunk = getChunkSource().getChunk(chunkX, chunkZ, status, loadOrGenerate);
        if (chunk == null && loadOrGenerate) {
            throw new IllegalStateException("Should always be able to create a chunk!");
        }
        return chunk;
    }

    public boolean setBlock(final BlockPos pos, final BlockState blockState, final int updateFlags, final int updateLimit) {
        if (!isInValidBounds(pos)) {
            return false;
        }
        LevelChunk chunk = getChunkAt(pos);
        Block block = blockState.getBlock();
        BlockState oldState = chunk.setBlockState(pos, blockState, updateFlags);
        if (oldState != null) {
            BlockState newState = getBlockState(pos);
            if (newState == blockState) {
                if (oldState != newState) {
                    setBlocksDirty(pos, oldState, newState);
                }
                if ((updateFlags & 2) != 0 && ((!isClientSide() || (updateFlags & 4) == 0) && (isClientSide() || (chunk.getFullStatus() != null && chunk.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING))))) {
                    sendBlockUpdated(pos, oldState, blockState, updateFlags);
                }
                if ((updateFlags & 1) != 0) {
                    updateNeighborsAt(pos, oldState.getBlock());
                    if (!isClientSide() && blockState.hasAnalogOutputSignal()) {
                        updateNeighbourForOutputSignal(pos, block);
                    }
                }
                if ((updateFlags & 16) == 0 && updateLimit > 0) {
                    int neighbourUpdateFlags = updateFlags & (-34);
                    oldState.updateIndirectNeighbourShapes(this, pos, neighbourUpdateFlags, updateLimit - 1);
                    blockState.updateNeighbourShapes(this, pos, neighbourUpdateFlags, updateLimit - 1);
                    blockState.updateIndirectNeighbourShapes(this, pos, neighbourUpdateFlags, updateLimit - 1);
                }
                updatePOIOnBlockStateChange(pos, oldState, newState);
                return true;
            }
            return true;
        }
        return false;
    }

    public void updatePOIOnBlockStateChange(final BlockPos pos, final BlockState oldState, final BlockState newState) {
    }

    @Override // net.minecraft.world.level.LevelWriter
    public boolean removeBlock(final BlockPos pos, final boolean movedByPiston) {
        FluidState fluidState = getFluidState(pos);
        return setBlock(pos, fluidState.createLegacyBlock(), 3 | (movedByPiston ? 64 : 0));
    }

    @Override // net.minecraft.world.level.LevelWriter
    public boolean destroyBlock(final BlockPos pos, final boolean dropResources, final Entity breaker, final int updateLimit) {
        BlockState blockState = getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        }
        blockState.getBlock().spawnDestroyParticles(this, pos, blockState);
        if (dropResources) {
            BlockEntity blockEntity = blockState.hasBlockEntity() ? getBlockEntity(pos) : null;
            Block.dropResources(blockState, this, pos, blockEntity, breaker, ItemStack.EMPTY);
        }
        FluidState fluidState = getFluidState(pos);
        boolean destroyed = setBlock(pos, fluidState.createLegacyBlock(), 3, updateLimit);
        if (destroyed) {
            gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(breaker, blockState));
        }
        return destroyed;
    }

    public void addDestroyBlockEffect(final BlockPos pos, final BlockState blockState) {
    }

    public void setBlocksDirty(final BlockPos pos, final BlockState oldState, final BlockState newState) {
    }

    public void updateNeighborsAt(final BlockPos pos, final Block sourceBlock, final Orientation orientation) {
    }

    public void updateNeighborsAtExceptFromFacing(final BlockPos pos, final Block blockObject, final Direction skipDirection, final Orientation orientation) {
    }

    public void neighborChanged(final BlockPos pos, final Block changedBlock, final Orientation orientation) {
    }

    public void neighborChanged(final BlockState state, final BlockPos pos, final Block changedBlock, final Orientation orientation, final boolean movedByPiston) {
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void neighborShapeChanged(final Direction direction, final BlockPos pos, final BlockPos neighborPos, final BlockState neighborState, final int updateFlags, final int updateLimit) {
        this.neighborUpdater.shapeUpdate(direction, neighborState, pos, neighborPos, updateFlags, updateLimit);
    }

    @Override // net.minecraft.world.level.LevelReader
    public int getHeight(final Heightmap.Types type, final int x, final int z) {
        int y;
        if (x < -30000000 || z < -30000000 || x >= 30000000 || z >= 30000000) {
            y = getSeaLevel() + 1;
        } else if (hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))) {
            y = getChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z)).getHeight(type, x & 15, z & 15) + 1;
        } else {
            y = getMinY();
        }
        return y;
    }

    @Override // net.minecraft.world.level.BlockAndLightGetter
    public LevelLightEngine getLightEngine() {
        return getChunkSource().getLightEngine();
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockState getBlockState(final BlockPos pos) {
        if (!isInValidBounds(pos)) {
            return Blocks.VOID_AIR.defaultBlockState();
        }
        LevelChunk chunk = getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return chunk.getBlockState(pos);
    }

    @Override // net.minecraft.world.level.BlockGetter
    public FluidState getFluidState(final BlockPos pos) {
        if (!isInValidBounds(pos)) {
            return Fluids.EMPTY.defaultFluidState();
        }
        LevelChunk chunk = getChunkAt(pos);
        return chunk.getFluidState(pos);
    }

    public boolean isBrightOutside() {
        return !dimensionType().hasFixedTime() && this.skyDarken < 4;
    }

    public boolean isDarkOutside() {
        return (dimensionType().hasFixedTime() || isBrightOutside()) ? false : true;
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void playSound(final Entity except, final BlockPos pos, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
        playSound(except, pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, sound, source, volume, pitch);
    }

    public void playSeededSound(final Entity except, final double x, final double y, final double z, final SoundEvent sound, final SoundSource source, final float volume, final float pitch, final long seed) {
        playSeededSound(except, x, y, z, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), source, volume, pitch, seed);
    }

    public void playSound(final Entity except, final double x, final double y, final double z, final SoundEvent sound, final SoundSource source) {
        playSound(except, x, y, z, sound, source, 1.0f, 1.0f);
    }

    public void playSound(final Entity except, final double x, final double y, final double z, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
        playSeededSound(except, x, y, z, sound, source, volume, pitch, this.soundSeedGenerator.nextLong());
    }

    public void playSound(final Entity except, final double x, final double y, final double z, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch) {
        playSeededSound(except, x, y, z, sound, source, volume, pitch, this.soundSeedGenerator.nextLong());
    }

    public void playSound(final Entity except, final Entity sourceEntity, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
        playSeededSound(except, sourceEntity, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), source, volume, pitch, this.soundSeedGenerator.nextLong());
    }

    public void playSound(final Entity except, final Entity sourceEntity, final SoundEvent sound, final SoundSource source) {
        playSound(except, sourceEntity, sound, source, 1.0f, 1.0f);
    }

    public void playSound(final Entity except, final Entity sourceEntity, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch) {
        playSeededSound(except, sourceEntity, sound, source, volume, pitch, this.soundSeedGenerator.nextLong());
    }

    public void playSound(final Entity except, final Entity sourceEntity, final Holder<SoundEvent> sound, final SoundSource source) {
        playSound(except, sourceEntity, sound, source, 1.0f, 1.0f);
    }

    public void playLocalSound(final BlockPos pos, final SoundEvent sound, final SoundSource source, final float volume, final float pitch, final boolean distanceDelay) {
        playLocalSound(pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, sound, source, volume, pitch, distanceDelay);
    }

    public void playLocalSound(final BlockPos pos, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch, final boolean distanceDelay) {
        playLocalSound(pos, sound.value(), source, volume, pitch, distanceDelay);
    }

    public void playLocalSound(final Entity sourceEntity, final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
    }

    public void playLocalSound(final Entity sourceEntity, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch) {
        playLocalSound(sourceEntity, sound.value(), source, volume, pitch);
    }

    public void playLocalSound(final double x, final double y, final double z, final SoundEvent sound, final SoundSource source, final float volume, final float pitch, final boolean distanceDelay) {
    }

    public void playPlayerSound(final SoundEvent sound, final SoundSource source, final float volume, final float pitch) {
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public void addParticle(final ParticleOptions particle, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
    }

    public void addParticle(final ParticleOptions particle, final boolean overrideLimiter, final boolean alwaysShow, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
    }

    public void addAlwaysVisibleParticle(final ParticleOptions particle, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
    }

    public void addAlwaysVisibleParticle(final ParticleOptions particle, final boolean overrideLimiter, final double x, final double y, final double z, final double xd, final double yd, final double zd) {
    }

    public void addBlockEntityTicker(final TickingBlockEntity ticker) {
        (this.tickingBlockEntities ? this.pendingBlockEntityTickers : this.blockEntityTickers).add(ticker);
    }

    public void tickBlockEntities() {
        this.tickingBlockEntities = true;
        if (!this.pendingBlockEntityTickers.isEmpty()) {
            this.blockEntityTickers.addAll(this.pendingBlockEntityTickers);
            this.pendingBlockEntityTickers.clear();
        }
        Iterator<TickingBlockEntity> iterator = this.blockEntityTickers.iterator();
        boolean tickBlockEntities = tickRateManager().runsNormally();
        while (iterator.hasNext()) {
            TickingBlockEntity ticker = iterator.next();
            if (ticker.isRemoved()) {
                iterator.remove();
            } else if (tickBlockEntities && shouldTickBlocksAt(ticker.getPos())) {
                ticker.tick();
            }
        }
        this.tickingBlockEntities = false;
    }

    public <T extends Entity> void guardEntityTick(final Consumer<T> tick, final T entity) {
        try {
            tick.accept(entity);
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Ticking entity");
            CrashReportCategory category = report.addCategory("Entity being ticked");
            entity.fillCrashReportCategory(category);
            throw new ReportedException(report);
        }
    }

    public boolean shouldTickDeath(final Entity entity) {
        return true;
    }

    public boolean shouldTickBlocksAt(final long chunkPos) {
        return true;
    }

    public boolean shouldTickBlocksAt(final BlockPos pos) {
        return shouldTickBlocksAt(ChunkPos.pack(pos));
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/Level$ExplosionInteraction.class */
    public enum ExplosionInteraction implements StringRepresentable {
        NONE("none"),
        BLOCK("block"),
        MOB("mob"),
        TNT("tnt"),
        TRIGGER("trigger");
        
        public static final Codec<ExplosionInteraction> CODEC = StringRepresentable.fromEnum(ExplosionInteraction::values);
        private final String id;

        ExplosionInteraction(final String id) {
            this.id = id;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.id;
        }
    }

    public void explode(final Entity source, final double x, final double y, final double z, final float r, final ExplosionInteraction blockInteraction) {
        explode(source, Explosion.getDefaultDamageSource(this, source), null, x, y, z, r, false, blockInteraction, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, DEFAULT_EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE);
    }

    public void explode(final Entity source, final double x, final double y, final double z, final float r, final boolean fire, final ExplosionInteraction blockInteraction) {
        explode(source, Explosion.getDefaultDamageSource(this, source), null, x, y, z, r, fire, blockInteraction, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, DEFAULT_EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE);
    }

    public void explode(final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final Vec3 boomPos, final float r, final boolean fire, final ExplosionInteraction blockInteraction) {
        explode(source, damageSource, damageCalculator, boomPos.x(), boomPos.y(), boomPos.z(), r, fire, blockInteraction, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, DEFAULT_EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE);
    }

    public void explode(final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final double x, final double y, final double z, final float r, final boolean fire, final ExplosionInteraction interactionType) {
        explode(source, damageSource, damageCalculator, x, y, z, r, fire, interactionType, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, DEFAULT_EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE);
    }

    @Override // net.minecraft.world.level.BlockGetter
    public BlockEntity getBlockEntity(final BlockPos pos) {
        if (!isInValidBounds(pos)) {
            return null;
        }
        if (!isClientSide() && Thread.currentThread() != this.thread) {
            return null;
        }
        return getChunkAt(pos).getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
    }

    public void setBlockEntity(final BlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        if (!isInValidBounds(pos)) {
            return;
        }
        getChunkAt(pos).addAndRegisterBlockEntity(blockEntity);
    }

    public void removeBlockEntity(final BlockPos pos) {
        if (!isInValidBounds(pos)) {
            return;
        }
        getChunkAt(pos).removeBlockEntity(pos);
    }

    public boolean isLoaded(final BlockPos pos) {
        if (!isInValidBounds(pos)) {
            return false;
        }
        return getChunkSource().hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    public boolean loadedAndEntityCanStandOnFace(final BlockPos pos, final Entity entity, final Direction faceDirection) {
        ChunkAccess chunk;
        if (!isInValidBounds(pos) || (chunk = getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.FULL, false)) == null) {
            return false;
        }
        return chunk.getBlockState(pos).entityCanStandOnFace(this, pos, entity, faceDirection);
    }

    public boolean loadedAndEntityCanStandOn(final BlockPos pos, final Entity entity) {
        return loadedAndEntityCanStandOnFace(pos, entity, Direction.UP);
    }

    public void updateSkyBrightness() {
        this.skyDarken = (int) (15.0f - ((Float) environmentAttributes().getDimensionValue(EnvironmentAttributes.SKY_LIGHT_LEVEL)).floatValue());
    }

    public void setSpawnSettings(final boolean spawnEnemies) {
        getChunkSource().setSpawnSettings(spawnEnemies);
    }

    public LevelData.RespawnData getWorldBorderAdjustedRespawnData(final LevelData.RespawnData respawnData) {
        WorldBorder worldBorder = getWorldBorder();
        if (!worldBorder.isWithinBounds(respawnData.pos())) {
            BlockPos newPos = getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(worldBorder.getCenterX(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, worldBorder.getCenterZ()));
            return LevelData.RespawnData.of(respawnData.dimension(), newPos, respawnData.yaw(), respawnData.pitch());
        }
        return respawnData;
    }

    public void close() throws IOException {
        getChunkSource().close();
    }

    @Override // net.minecraft.world.level.LevelReader, net.minecraft.world.level.CollisionGetter
    public BlockGetter getChunkForCollisions(final int chunkX, final int chunkZ) {
        return getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
    }

    @Override // net.minecraft.world.level.EntityGetter
    public List<Entity> getEntities(final Entity except, final AABB bb, final Predicate<? super Entity> selector) {
        Profiler.get().incrementCounter("getEntities");
        List<Entity> output = new ArrayList<>();
        getEntities().get(bb, entity -> {
            if (entity != except && selector.test(entity)) {
                output.add(entity);
            }
        });
        for (EnderDragonPart dragonPart : dragonParts()) {
            if (dragonPart != except && dragonPart.parentMob != except && selector.test(dragonPart) && bb.intersects(dragonPart.getBoundingBox())) {
                output.add(dragonPart);
            }
        }
        return output;
    }

    @Override // net.minecraft.world.level.EntityGetter
    public <T extends Entity> List<T> getEntities(final EntityTypeTest<Entity, T> type, final AABB bb, final Predicate<? super T> selector) {
        ArrayList arrayList = new ArrayList();
        getEntities(type, bb, selector, arrayList);
        return arrayList;
    }

    public <T extends Entity> void getEntities(final EntityTypeTest<Entity, T> type, final AABB bb, final Predicate<? super T> selector, final List<? super T> output) {
        getEntities(type, bb, selector, output, Integer.MAX_VALUE);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T extends Entity> void getEntities(final EntityTypeTest<Entity, T> type, final AABB bb, final Predicate<? super T> selector, final List<? super T> output, final int maxResults) {
        Profiler.get().incrementCounter("getEntities");
        getEntities().get(type, bb, e -> {
            if (selector.test(e)) {
                output.add(e);
                if (output.size() >= maxResults) {
                    return Continuation.ABORT;
                }
            }
            if (e instanceof EnderDragon) {
                EnderDragon enderDragon = (EnderDragon) e;
                EnderDragonPart[] arr$ = enderDragon.getSubEntities();
                for (EnderDragonPart subEntity : arr$) {
                    Entity entity = (Entity) type.tryCast(subEntity);
                    if (entity != null && selector.test(entity)) {
                        output.add(entity);
                        if (output.size() >= maxResults) {
                            return Continuation.ABORT;
                        }
                    }
                }
            }
            return Continuation.CONTINUE;
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T extends Entity> boolean hasEntities(final EntityTypeTest<Entity, T> type, final AABB bb, final Predicate<? super T> selector) {
        Profiler.get().incrementCounter("hasEntities");
        MutableBoolean hasEntities = new MutableBoolean();
        getEntities().get(type, bb, e -> {
            if (selector.test(e)) {
                hasEntities.setTrue();
                return Continuation.ABORT;
            }
            if (e instanceof EnderDragon) {
                EnderDragon enderDragon = (EnderDragon) e;
                EnderDragonPart[] arr$ = enderDragon.getSubEntities();
                for (EnderDragonPart subEntity : arr$) {
                    Entity entity = (Entity) type.tryCast(subEntity);
                    if (entity != null && selector.test(entity)) {
                        hasEntities.setTrue();
                        return Continuation.ABORT;
                    }
                }
            }
            return Continuation.CONTINUE;
        });
        return hasEntities.isTrue();
    }

    public List<Entity> getPushableEntities(final Entity pusher, final AABB boundingBox) {
        return getEntities(pusher, boundingBox, EntitySelector.pushableBy(pusher));
    }

    public Entity getEntity(final UUID uuid) {
        return getEntities().get(uuid);
    }

    public Entity getEntityInAnyDimension(final UUID uuid) {
        return getEntity(uuid);
    }

    public Player getPlayerInAnyDimension(final UUID uuid) {
        return getPlayerByUUID(uuid);
    }

    public void blockEntityChanged(final BlockPos pos) {
        if (hasChunkAt(pos)) {
            getChunkAt(pos).markUnsaved();
        }
    }

    public void onBlockEntityAdded(final BlockEntity blockEntity) {
    }

    public long getOverworldClockTime() {
        return getClockTimeTicks(registryAccess().get(WorldClocks.OVERWORLD));
    }

    public long getDefaultClockTime() {
        return getClockTimeTicks(dimensionType().defaultClock());
    }

    private long getClockTimeTicks(final Optional<? extends Holder<WorldClock>> clock) {
        return ((Long) clock.map(holder -> {
            return Long.valueOf(clockManager().getInstance(holder).totalTicks());
        }).orElse(0L)).longValue();
    }

    public boolean mayInteract(final Entity entity, final BlockPos pos) {
        return true;
    }

    public void broadcastEntityEvent(final Entity entity, final byte event) {
    }

    public void broadcastDamageEvent(final Entity entity, final DamageSource source) {
    }

    public void blockEvent(final BlockPos pos, final Block block, final int b0, final int b1) {
        getBlockState(pos).triggerEvent(this, pos, b0, b1);
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public LevelData getLevelData() {
        return this.levelData;
    }

    public float getRelativeTickSpeed() {
        return 1.0f;
    }

    public float getThunderLevel(final float a) {
        return Mth.lerp(a, this.oThunderLevel, this.thunderLevel) * getRainLevel(a);
    }

    public void setThunderLevel(final float thunderLevel) {
        float clampedThunderLevel = Math.clamp(thunderLevel, 0.0f, 1.0f);
        this.oThunderLevel = clampedThunderLevel;
        this.thunderLevel = clampedThunderLevel;
    }

    public float getRainLevel(final float a) {
        return Mth.lerp(a, this.oRainLevel, this.rainLevel);
    }

    public void setRainLevel(final float rainLevel) {
        float clampedRainLevel = Math.clamp(rainLevel, 0.0f, 1.0f);
        this.oRainLevel = clampedRainLevel;
        this.rainLevel = clampedRainLevel;
    }

    public boolean canHaveWeather() {
        return (!dimensionType().hasSkyLight() || dimensionType().hasCeiling() || dimension() == END) ? false : true;
    }

    public boolean isThundering() {
        return canHaveWeather() && ((double) getThunderLevel(1.0f)) > 0.9d;
    }

    public boolean isRaining() {
        return canHaveWeather() && ((double) getRainLevel(1.0f)) > 0.2d;
    }

    public boolean isRainingAt(final BlockPos pos) {
        return precipitationAt(pos) == Biome.Precipitation.RAIN;
    }

    public Biome.Precipitation precipitationAt(final BlockPos pos) {
        if (!isRaining()) {
            return Biome.Precipitation.NONE;
        }
        if (!canSeeSky(pos)) {
            return Biome.Precipitation.NONE;
        }
        if (getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() > pos.getY()) {
            return Biome.Precipitation.NONE;
        }
        Biome biome = getBiome(pos).value();
        return biome.getPrecipitationAt(pos, getSeaLevel());
    }

    public void globalLevelEvent(final int type, final BlockPos pos, final int data) {
    }

    public CrashReportCategory fillReportDetails(final CrashReport report) {
        CrashReportCategory category = report.addCategory("Affected level", 1);
        category.setDetail("Players in level", () -> {
            List<? extends Player> players = players();
            return players.size() + " total; " + ((String) players.stream().map(p -> {
                return p.debugInfo(false);
            }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT)));
        });
        ChunkSource chunkSource = getChunkSource();
        Objects.requireNonNull(chunkSource);
        category.setDetail("Chunk stats", this::gatherStats);
        category.setDetail("Level dimension", () -> {
            return dimension().identifier().toString();
        });
        category.setDetail("Level time", () -> {
            return String.format(Locale.ROOT, "%d game time, %d day time", Long.valueOf(getGameTime()), Long.valueOf(getOverworldClockTime()));
        });
        try {
            this.levelData.fillCrashReportCategory(category, this);
        } catch (Throwable t) {
            category.setDetailError("Level Data Unobtainable", t);
        }
        return category;
    }

    public void createFireworks(final double x, final double y, final double z, final double xd, final double yd, final double zd, final List<FireworkExplosion> explosions, final boolean playSound) {
    }

    public void updateNeighbourForOutputSignal(final BlockPos pos, final Block changedBlock) {
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BlockPos relativePos = pos.relative(direction);
            if (hasChunkAt(relativePos)) {
                BlockState state = getBlockState(relativePos);
                if (state.is((BlockState) Blocks.COMPARATOR)) {
                    neighborChanged(state, relativePos, changedBlock, null, false);
                } else if (state.isRedstoneConductor(this, relativePos)) {
                    BlockPos relativePos2 = relativePos.relative(direction);
                    BlockState state2 = getBlockState(relativePos2);
                    if (state2.is((BlockState) Blocks.COMPARATOR)) {
                        neighborChanged(state2, relativePos2, changedBlock, null, false);
                    }
                }
            }
        }
    }

    @Override // net.minecraft.world.level.LevelReader
    public int getSkyDarken() {
        return this.skyDarken;
    }

    public void setSkyFlashTime(final int skyFlashTime) {
    }

    public void sendPacketToServer(final Packet<?> packet) {
        throw new UnsupportedOperationException("Can't send packets to server unless you're on the client.");
    }

    @Override // net.minecraft.world.level.LevelReader
    public DimensionType dimensionType() {
        return this.dimensionTypeRegistration.value();
    }

    public Holder<DimensionType> dimensionTypeRegistration() {
        return this.dimensionTypeRegistration;
    }

    public ResourceKey<Level> dimension() {
        return this.dimension;
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public RandomSource getRandom() {
        return this.random;
    }

    @Override // net.minecraft.world.level.LevelSimulatedReader
    public boolean isStateAtPosition(final BlockPos pos, final Predicate<BlockState> predicate) {
        return predicate.test(getBlockState(pos));
    }

    @Override // net.minecraft.world.level.LevelSimulatedReader
    public boolean isFluidAtPosition(final BlockPos pos, final Predicate<FluidState> predicate) {
        return predicate.test(getFluidState(pos));
    }

    public BlockPos getBlockRandomPos(final int xo, final int yo, final int zo, final int yMask) {
        this.randValue = (this.randValue * 3) + 1013904223;
        int val = this.randValue >> 2;
        return new BlockPos(xo + (val & 15), yo + ((val >> 16) & yMask), zo + ((val >> 8) & 15));
    }

    public boolean noSave() {
        return false;
    }

    @Override // net.minecraft.world.level.LevelAccessor
    public long nextSubTickCount() {
        long j = this.subTickCount;
        this.subTickCount = j + 1;
        return j;
    }

    @Override // net.minecraft.world.level.LevelReader
    public RegistryAccess registryAccess() {
        return this.registryAccess;
    }

    public DamageSources damageSources() {
        return this.damageSources;
    }

    public int getClientLeafTintColor(final BlockPos pos) {
        return 0;
    }

    public PalettedContainerFactory palettedContainerFactory() {
        return this.palettedContainerFactory;
    }
}
