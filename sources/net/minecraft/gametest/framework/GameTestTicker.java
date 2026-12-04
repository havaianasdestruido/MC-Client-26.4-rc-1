package net.minecraft.gametest.framework;

import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.util.DevUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestTicker.class */
public class GameTestTicker {
    public static final GameTestTicker SINGLETON = new GameTestTicker();
    private static final Logger LOGGER = LogUtils.getLogger();
    private GameTestRunner runner;
    private final Collection<GameTestInfo> testInfos = new CopyOnWriteArrayList();
    private State state = State.IDLE;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestTicker$State.class */
    public enum State {
        IDLE,
        RUNNING,
        HALTING
    }

    private GameTestTicker() {
    }

    public void add(final GameTestInfo testInfo) {
        this.testInfos.add(testInfo);
    }

    public void clear() {
        if (this.state != State.IDLE) {
            this.state = State.HALTING;
            return;
        }
        this.testInfos.clear();
        if (this.runner != null) {
            this.runner.stop();
            this.runner = null;
        }
    }

    public void setRunner(final GameTestRunner runner) {
        if (this.runner != null) {
            DevUtil.logAndPauseIfInIde("The runner was already set in GameTestTicker");
        }
        this.runner = runner;
    }

    public void tick() {
        if (this.runner == null) {
            return;
        }
        this.state = State.RUNNING;
        this.testInfos.forEach(i -> {
            i.tick(this.runner);
        });
        this.testInfos.removeIf((v0) -> {
            return v0.isDone();
        });
        State finishingState = this.state;
        this.state = State.IDLE;
        if (finishingState == State.HALTING) {
            clear();
        }
    }
}
