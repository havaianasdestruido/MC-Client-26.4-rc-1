package net.minecraft.gametest.framework;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestBatchListener.class */
public interface GameTestBatchListener {
    void testBatchStarting(final GameTestBatch batch);

    void testBatchFinished(final GameTestBatch batch);
}
