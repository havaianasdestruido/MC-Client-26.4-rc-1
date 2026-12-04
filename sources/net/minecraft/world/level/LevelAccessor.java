package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;

/* loaded from: client (1).jar:net/minecraft/world/level/LevelAccessor.class */
public interface LevelAccessor extends CommonLevelAccessor, ScheduledTickAccess {
    long nextSubTickCount();

    LevelData getLevelData();

    MinecraftServer getServer();

    ChunkSource getChunkSource();

    RandomSource getRandom();

    void playSound(Entity except, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch);

    void addParticle(final ParticleOptions particle, final double x, final double y, final double z, final double xd, final double yd, final double zd);

    void levelEvent(final Entity source, final int type, final BlockPos pos, final int data);

    void gameEvent(Holder<GameEvent> gameEvent, Vec3 position, GameEvent.Context context);

    @Override // net.minecraft.world.level.ScheduledTickAccess
    default <T> ScheduledTick<T> createTick(final BlockPos pos, final T type, final int tickDelay, final TickPriority priority) {
        return new ScheduledTick<>(type, pos, getGameTime() + tickDelay, priority, nextSubTickCount());
    }

    @Override // net.minecraft.world.level.ScheduledTickAccess
    default <T> ScheduledTick<T> createTick(final BlockPos pos, final T type, final int tickDelay) {
        return new ScheduledTick<>(type, pos, getGameTime() + tickDelay, nextSubTickCount());
    }

    default long getGameTime() {
        return getLevelData().getGameTime();
    }

    default Difficulty getDifficulty() {
        return getLevelData().getDifficulty();
    }

    @Override // net.minecraft.world.level.LevelReader
    default boolean hasChunk(final int chunkX, final int chunkZ) {
        return getChunkSource().hasChunk(chunkX, chunkZ);
    }

    default void updateNeighborsAt(final BlockPos pos, final Block sourceBlock) {
    }

    default void neighborShapeChanged(final Direction direction, final BlockPos pos, final BlockPos neighborPos, final BlockState neighborState, final int updateFlags, final int updateLimit) {
        NeighborUpdater.executeShapeUpdate(this, direction, pos, neighborPos, neighborState, updateFlags, updateLimit - 1);
    }

    default void playSound(final Entity except, final BlockPos pos, final SoundEvent soundEvent, final SoundSource source) {
        playSound(except, pos, soundEvent, source, 1.0f, 1.0f);
    }

    default void playSound(final Entity except, final BlockPos pos, final Holder<SoundEvent> sound, final SoundSource source, final float volume, final float pitch) {
        playSound(except, pos, sound.value(), source, volume, pitch);
    }

    default void playSound(final Entity except, final BlockPos pos, final Holder<SoundEvent> sound, final SoundSource source) {
        playSound(except, pos, sound, source, 1.0f, 1.0f);
    }

    default void levelEvent(final int type, final BlockPos pos, final int data) {
        levelEvent(null, type, pos, data);
    }

    default void gameEvent(final Entity sourceEntity, final Holder<GameEvent> gameEvent, final Vec3 pos) {
        gameEvent(gameEvent, pos, new GameEvent.Context(sourceEntity, null));
    }

    default void gameEvent(final Entity sourceEntity, final Holder<GameEvent> gameEvent, final BlockPos pos) {
        gameEvent(gameEvent, pos, new GameEvent.Context(sourceEntity, null));
    }

    default void gameEvent(final Holder<GameEvent> gameEvent, final BlockPos pos, final GameEvent.Context context) {
        gameEvent(gameEvent, Vec3.atCenterOf(pos), context);
    }

    default void gameEvent(final ResourceKey<GameEvent> gameEvent, final BlockPos pos, final GameEvent.Context context) {
        gameEvent(registryAccess().lookupOrThrow((ResourceKey) Registries.GAME_EVENT).getOrThrow(gameEvent), pos, context);
    }
}
