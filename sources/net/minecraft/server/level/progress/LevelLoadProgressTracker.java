package net.minecraft.server.level.progress;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/server/level/progress/LevelLoadProgressTracker.class */
public class LevelLoadProgressTracker implements LevelLoadListener {
    private static final int PREPARE_SERVER_WEIGHT = 10;
    private static final int EXPECTED_PLAYER_CHUNKS = Mth.square(7);
    private final boolean includePlayerChunks;
    private int totalWeight;
    private int finalizedWeight;
    private int segmentWeight;
    private float segmentFraction;
    private volatile float progress;

    public LevelLoadProgressTracker(final boolean includePlayerChunks) {
        this.includePlayerChunks = includePlayerChunks;
    }

    @Override // net.minecraft.server.level.progress.LevelLoadListener
    public void start(final LevelLoadListener.Stage stage, final int totalChunks) {
        if (!tracksStage(stage)) {
            return;
        }
        switch (stage) {
            case LOAD_INITIAL_CHUNKS:
                int playerChunksWeight = this.includePlayerChunks ? EXPECTED_PLAYER_CHUNKS : 0;
                this.totalWeight = 10 + totalChunks + playerChunksWeight;
                beginSegment(10);
                finishSegment();
                beginSegment(totalChunks);
                return;
            case LOAD_PLAYER_CHUNKS:
                beginSegment(EXPECTED_PLAYER_CHUNKS);
                return;
            default:
                return;
        }
    }

    private void beginSegment(final int weight) {
        this.segmentWeight = weight;
        this.segmentFraction = 0.0f;
        updateProgress();
    }

    @Override // net.minecraft.server.level.progress.LevelLoadListener
    public void update(final LevelLoadListener.Stage stage, final int currentChunks, final int totalChunks) {
        if (tracksStage(stage)) {
            this.segmentFraction = totalChunks == 0 ? 0.0f : currentChunks / totalChunks;
            updateProgress();
        }
    }

    @Override // net.minecraft.server.level.progress.LevelLoadListener
    public void finish(final LevelLoadListener.Stage stage) {
        if (tracksStage(stage)) {
            finishSegment();
        }
    }

    private void finishSegment() {
        this.finalizedWeight += this.segmentWeight;
        this.segmentWeight = 0;
        updateProgress();
    }

    private boolean tracksStage(final LevelLoadListener.Stage stage) {
        switch (stage) {
            case LOAD_INITIAL_CHUNKS:
                return true;
            case LOAD_PLAYER_CHUNKS:
                return this.includePlayerChunks;
            default:
                return false;
        }
    }

    private void updateProgress() {
        if (this.totalWeight == 0) {
            this.progress = 0.0f;
            return;
        }
        float currentWeight = this.finalizedWeight + (this.segmentFraction * this.segmentWeight);
        this.progress = currentWeight / this.totalWeight;
    }

    public float get() {
        return this.progress;
    }

    @Override // net.minecraft.server.level.progress.LevelLoadListener
    public void updateFocus(final ResourceKey<Level> dimension, final ChunkPos chunkPos) {
    }
}
