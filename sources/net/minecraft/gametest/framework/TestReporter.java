package net.minecraft.gametest.framework;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/TestReporter.class */
public interface TestReporter {
    void onTestFailed(GameTestInfo testInfo);

    void onTestSuccess(GameTestInfo testInfo);

    default void finish() {
    }
}
