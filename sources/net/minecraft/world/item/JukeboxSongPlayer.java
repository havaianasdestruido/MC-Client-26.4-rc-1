package net.minecraft.world.item;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/item/JukeboxSongPlayer.class */
public class JukeboxSongPlayer {
    public static final int PLAY_EVENT_INTERVAL_TICKS = 20;
    private long ticksSinceSongStarted;
    private Holder<JukeboxSong> song;
    private final BlockPos blockPos;
    private final OnSongChanged onSongChanged;
    private final BooleanSupplier shouldEmitParticlesHigher;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/item/JukeboxSongPlayer$OnSongChanged.class */
    public interface OnSongChanged {
        void notifyChange();
    }

    public JukeboxSongPlayer(final OnSongChanged onSongChanged, final BlockPos blockPos, final BooleanSupplier shouldEmitParticlesHigher) {
        this.onSongChanged = onSongChanged;
        this.blockPos = blockPos;
        this.shouldEmitParticlesHigher = shouldEmitParticlesHigher;
    }

    public boolean isPlaying() {
        return this.song != null;
    }

    public JukeboxSong getSong() {
        if (this.song == null) {
            return null;
        }
        return this.song.value();
    }

    public long getTicksSinceSongStarted() {
        return this.ticksSinceSongStarted;
    }

    public void setSongWithoutPlaying(final Holder<JukeboxSong> song, final long ticksSinceSongStarted) {
        if (song.value().hasFinished(ticksSinceSongStarted)) {
            return;
        }
        this.song = song;
        this.ticksSinceSongStarted = ticksSinceSongStarted;
    }

    public void play(final LevelAccessor level, final Holder<JukeboxSong> song) {
        this.song = song;
        this.ticksSinceSongStarted = 0L;
        int songId = level.registryAccess().lookupOrThrow((ResourceKey) Registries.JUKEBOX_SONG).getId(this.song.value());
        level.levelEvent(null, LevelEvent.SOUND_PLAY_JUKEBOX_SONG, this.blockPos, songId);
        this.onSongChanged.notifyChange();
    }

    public void stop(final LevelAccessor level, final BlockState blockState) {
        if (this.song == null) {
            return;
        }
        this.song = null;
        this.ticksSinceSongStarted = 0L;
        level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, this.blockPos, GameEvent.Context.of(blockState));
        level.levelEvent(LevelEvent.SOUND_STOP_JUKEBOX_SONG, this.blockPos, 0);
        this.onSongChanged.notifyChange();
    }

    public void tick(final LevelAccessor level, final BlockState blockState) {
        if (this.song == null) {
            return;
        }
        if (this.song.value().hasFinished(this.ticksSinceSongStarted)) {
            stop(level, blockState);
            return;
        }
        if (shouldEmitJukeboxPlayingEvent()) {
            level.gameEvent(GameEvent.JUKEBOX_PLAY, this.blockPos, GameEvent.Context.of(blockState));
            spawnMusicParticles(level);
        }
        this.ticksSinceSongStarted++;
    }

    private boolean shouldEmitJukeboxPlayingEvent() {
        return this.ticksSinceSongStarted % 20 == 0;
    }

    private void spawnMusicParticles(final LevelAccessor level) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            float y = 1.2f + (this.shouldEmitParticlesHigher.getAsBoolean() ? 1.0f : 0.0f);
            Vec3 pos = Vec3.atBottomCenterOf(this.blockPos).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, y, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            float randomColor = level.getRandom().nextInt(4) / 24.0f;
            serverLevel.sendParticles(ParticleTypes.NOTE, pos.x(), pos.y(), pos.z(), 0, randomColor, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
        }
    }
}
