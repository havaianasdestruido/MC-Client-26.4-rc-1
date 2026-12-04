package net.minecraft.server.level.progress;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/level/progress/LoggingLevelLoadListener.class */
public class LoggingLevelLoadListener implements LevelLoadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final boolean includePlayerChunks;
    private final LevelLoadProgressTracker progressTracker;
    private boolean closed;
    private long startTime = DynamicGraphMinFixedPoint.SOURCE;
    private long nextLogTime = DynamicGraphMinFixedPoint.SOURCE;

    public LoggingLevelLoadListener(final boolean includePlayerChunks) {
        this.includePlayerChunks = includePlayerChunks;
        this.progressTracker = new LevelLoadProgressTracker(includePlayerChunks);
    }

    public static LoggingLevelLoadListener forDedicatedServer() {
        return new LoggingLevelLoadListener(false);
    }

    public static LoggingLevelLoadListener forSingleplayer() {
        return new LoggingLevelLoadListener(true);
    }

    @Override // net.minecraft.server.level.progress.LevelLoadListener
    public void start(final LevelLoadListener.Stage stage, final int totalChunks) {
        if (this.closed) {
            return;
        }
        if (this.startTime == DynamicGraphMinFixedPoint.SOURCE) {
            long now = Util.getMillis();
            this.startTime = now;
            this.nextLogTime = now;
        }
        this.progressTracker.start(stage, totalChunks);
        switch (stage) {
            case PREPARE_GLOBAL_SPAWN:
                LOGGER.info("Selecting global world spawn...");
                return;
            case LOAD_INITIAL_CHUNKS:
                LOGGER.info("Loading {} persistent chunks...", Integer.valueOf(totalChunks));
                return;
            case LOAD_PLAYER_CHUNKS:
                LOGGER.info("Loading {} chunks for player spawn...", Integer.valueOf(totalChunks));
                return;
            default:
                return;
        }
    }

    @Override // net.minecraft.server.level.progress.LevelLoadListener
    public void update(final LevelLoadListener.Stage stage, final int currentChunks, final int totalChunks) {
        if (this.closed) {
            return;
        }
        this.progressTracker.update(stage, currentChunks, totalChunks);
        if (Util.getMillis() > this.nextLogTime) {
            this.nextLogTime += 500;
            int percent = Mth.floor(this.progressTracker.get() * 100.0f);
            LOGGER.info("{}", Component.translatable("menu.preparingSpawn", Integer.valueOf(percent)).getString());
        }
    }

    @Override // net.minecraft.server.level.progress.LevelLoadListener
    public void finish(final LevelLoadListener.Stage stage) {
        if (this.closed) {
            return;
        }
        this.progressTracker.finish(stage);
        LevelLoadListener.Stage finalStage = this.includePlayerChunks ? LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS : LevelLoadListener.Stage.LOAD_INITIAL_CHUNKS;
        if (stage == finalStage) {
            LOGGER.info("Time elapsed: {} ms", Long.valueOf(Util.getMillis() - this.startTime));
            this.nextLogTime = DynamicGraphMinFixedPoint.SOURCE;
            this.closed = true;
        }
    }

    @Override // net.minecraft.server.level.progress.LevelLoadListener
    public void updateFocus(final ResourceKey<Level> dimension, final ChunkPos chunkPos) {
    }
}
