package net.minecraft.gametest.framework;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestListener.class */
public interface GameTestListener {
    void testStructureLoaded(GameTestInfo testInfo);

    void testPassed(GameTestInfo testInfo, GameTestRunner runner);

    void testFailed(GameTestInfo testInfo, GameTestRunner runner);

    void testAddedForRerun(GameTestInfo original, GameTestInfo copy, GameTestRunner runner);
}
