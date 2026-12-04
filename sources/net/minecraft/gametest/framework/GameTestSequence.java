package net.minecraft.gametest.framework;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestSequence.class */
public class GameTestSequence {
    private final GameTestInfo parent;
    private final List<GameTestEvent> events = new ArrayList();
    private int lastTick;

    /* loaded from: client (1).jar:net/minecraft/gametest/framework/GameTestSequence$Condition.class */
    public class Condition {
        private static final int NOT_TRIGGERED = -1;
        private int triggerTime;
        final /* synthetic */ GameTestSequence this$0;

        public Condition(final GameTestSequence this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.triggerTime = -1;
        }

        public void trigger(final int time) {
            if (this.triggerTime != -1) {
                throw new IllegalStateException("Condition already triggered at " + this.triggerTime);
            }
            this.triggerTime = time;
        }

        public void assertTriggeredThisTick() {
            int tick = this.this$0.parent.getTick();
            if (this.triggerTime != tick) {
                if (this.triggerTime == -1) {
                    throw new GameTestAssertException(Component.translatable("test.error.sequence.condition_not_triggered"), tick);
                }
                throw new GameTestAssertException(Component.translatable("test.error.sequence.condition_already_triggered", Integer.valueOf(this.triggerTime)), tick);
            }
        }
    }

    public GameTestSequence(final GameTestInfo parent) {
        this.parent = parent;
        this.lastTick = parent.getTick();
    }

    public GameTestSequence thenWaitUntil(final Runnable assertion) {
        this.events.add(GameTestEvent.create(assertion));
        return this;
    }

    public GameTestSequence thenWaitUntil(final long expectedDelay, final Runnable assertion) {
        this.events.add(GameTestEvent.create(expectedDelay, assertion));
        return this;
    }

    public GameTestSequence thenWaitAtLeast(final long minimumDelay, final Runnable assertion) {
        this.events.add(GameTestEvent.createWithMinimumDelay(minimumDelay, assertion));
        return this;
    }

    public GameTestSequence thenIdle(final int delta) {
        return thenExecuteAfter(delta, () -> {
        });
    }

    public GameTestSequence thenExecute(final Runnable assertion) {
        this.events.add(GameTestEvent.create(() -> {
            executeWithoutFail(assertion);
        }));
        return this;
    }

    public GameTestSequence thenExecuteAfter(final int delta, final Runnable after) {
        this.events.add(GameTestEvent.create(() -> {
            if (this.parent.getTick() < this.lastTick + delta) {
                throw new GameTestAssertException(Component.translatable("test.error.sequence.not_completed"), this.parent.getTick());
            }
            executeWithoutFail(after);
        }));
        return this;
    }

    public GameTestSequence thenExecuteFor(final int delta, final Runnable check) {
        this.events.add(GameTestEvent.create(() -> {
            if (this.parent.getTick() < this.lastTick + delta) {
                executeWithoutFail(check);
                throw new GameTestAssertException(Component.translatable("test.error.sequence.not_completed"), this.parent.getTick());
            }
        }));
        return this;
    }

    public void thenSucceed() {
        List<GameTestEvent> list = this.events;
        GameTestInfo gameTestInfo = this.parent;
        Objects.requireNonNull(gameTestInfo);
        list.add(GameTestEvent.create(this::succeed));
    }

    public void thenFail(final Supplier<GameTestException> e) {
        this.events.add(GameTestEvent.create(() -> {
            this.parent.fail((GameTestException) e.get());
        }));
    }

    public Condition thenTrigger() {
        Condition result = new Condition(this);
        this.events.add(GameTestEvent.create(() -> {
            result.trigger(this.parent.getTick());
        }));
        return result;
    }

    public void tickAndContinue(final int tick) {
        try {
            tick(tick);
        } catch (GameTestAssertException e) {
        }
    }

    public void tickAndFailIfNotComplete(final int tick) {
        try {
            tick(tick);
        } catch (GameTestAssertException e) {
            this.parent.fail(e);
        }
    }

    private void executeWithoutFail(final Runnable assertion) {
        try {
            assertion.run();
        } catch (GameTestAssertException e) {
            this.parent.fail(e);
        }
    }

    private void tick(final int tick) {
        Iterator<GameTestEvent> iterator = this.events.iterator();
        while (iterator.hasNext()) {
            GameTestEvent event = iterator.next();
            event.assertion.run();
            iterator.remove();
            int delay = tick - this.lastTick;
            int prevTick = this.lastTick;
            this.lastTick = tick;
            if (event.minimumDelay != null && event.minimumDelay.longValue() > delay) {
                this.parent.fail(new GameTestAssertException(Component.translatable("test.error.sequence.minimum_tick", Long.valueOf(prevTick + event.minimumDelay.longValue())), tick));
                return;
            } else if (event.expectedDelay != null && event.expectedDelay.longValue() != delay) {
                this.parent.fail(new GameTestAssertException(Component.translatable("test.error.sequence.invalid_tick", Long.valueOf(prevTick + event.expectedDelay.longValue())), tick));
                return;
            }
        }
    }
}
