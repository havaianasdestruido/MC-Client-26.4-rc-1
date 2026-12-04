package net.minecraft.gametest.framework;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestEvent.class */
public class GameTestEvent {
    public final Long expectedDelay;
    public final Long minimumDelay;
    public final Runnable assertion;

    private GameTestEvent(final Long expectedDelay, final Long minimumDelay, final Runnable assertion) {
        this.expectedDelay = expectedDelay;
        this.minimumDelay = minimumDelay;
        this.assertion = assertion;
    }

    public static GameTestEvent create(final Runnable runnable) {
        return new GameTestEvent(null, null, runnable);
    }

    public static GameTestEvent create(final long expectedTick, final Runnable runnable) {
        return new GameTestEvent(Long.valueOf(expectedTick), null, runnable);
    }

    public static GameTestEvent createWithMinimumDelay(final long minimumDelay, final Runnable runnable) {
        return new GameTestEvent(null, Long.valueOf(minimumDelay), runnable);
    }
}
