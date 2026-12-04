package net.minecraft.server.level.progress;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/server/level/progress/LevelLoadListener.class */
public interface LevelLoadListener {

    /* loaded from: client (1).jar:net/minecraft/server/level/progress/LevelLoadListener$Stage.class */
    public enum Stage {
        START_SERVER,
        PREPARE_GLOBAL_SPAWN,
        LOAD_INITIAL_CHUNKS,
        LOAD_PLAYER_CHUNKS
    }

    void start(Stage stage, int totalChunks);

    void update(Stage stage, int currentChunks, int totalChunks);

    void finish(Stage stage);

    void updateFocus(ResourceKey<Level> dimension, ChunkPos chunkPos);

    static LevelLoadListener compose(final LevelLoadListener first, final LevelLoadListener second) {
        return new LevelLoadListener() { // from class: net.minecraft.server.level.progress.LevelLoadListener.1
            @Override // net.minecraft.server.level.progress.LevelLoadListener
            public void start(final Stage stage, final int totalChunks) {
                LevelLoadListener.this.start(stage, totalChunks);
                second.start(stage, totalChunks);
            }

            @Override // net.minecraft.server.level.progress.LevelLoadListener
            public void update(final Stage stage, final int currentChunks, final int totalChunks) {
                LevelLoadListener.this.update(stage, currentChunks, totalChunks);
                second.update(stage, currentChunks, totalChunks);
            }

            @Override // net.minecraft.server.level.progress.LevelLoadListener
            public void finish(final Stage stage) {
                LevelLoadListener.this.finish(stage);
                second.finish(stage);
            }

            @Override // net.minecraft.server.level.progress.LevelLoadListener
            public void updateFocus(final ResourceKey<Level> dimension, final ChunkPos chunkPos) {
                LevelLoadListener.this.updateFocus(dimension, chunkPos);
                second.updateFocus(dimension, chunkPos);
            }
        };
    }
}
