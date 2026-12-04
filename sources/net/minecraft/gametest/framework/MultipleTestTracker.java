package net.minecraft.gametest.framework;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/MultipleTestTracker.class */
public class MultipleTestTracker {
    private static final char NOT_STARTED_TEST_CHAR = ' ';
    private static final char ONGOING_TEST_CHAR = '_';
    private static final char SUCCESSFUL_TEST_CHAR = '+';
    private static final char FAILED_OPTIONAL_TEST_CHAR = 'x';
    private static final char FAILED_REQUIRED_TEST_CHAR = 'X';
    private final Collection<GameTestInfo> tests = new ArrayList();
    private final Collection<GameTestListener> listeners = new ArrayList();

    public MultipleTestTracker() {
    }

    public MultipleTestTracker(final Collection<GameTestInfo> tests) {
        this.tests.addAll(tests);
    }

    public void addTestToTrack(final GameTestInfo testInfo) {
        this.tests.add(testInfo);
        Collection<GameTestListener> collection = this.listeners;
        Objects.requireNonNull(testInfo);
        collection.forEach(this::addListener);
    }

    public void addListener(final GameTestListener listener) {
        this.listeners.add(listener);
        this.tests.forEach(testInfo -> {
            testInfo.addListener(listener);
        });
    }

    public void addFailureListener(final Consumer<GameTestInfo> listener) {
        addListener(new GameTestListener(this) { // from class: net.minecraft.gametest.framework.MultipleTestTracker.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.gametest.framework.GameTestListener
            public void testStructureLoaded(final GameTestInfo testInfo) {
            }

            @Override // net.minecraft.gametest.framework.GameTestListener
            public void testPassed(final GameTestInfo testInfo, final GameTestRunner runner) {
            }

            @Override // net.minecraft.gametest.framework.GameTestListener
            public void testFailed(final GameTestInfo testInfo, final GameTestRunner runner) {
                listener.accept(testInfo);
            }

            @Override // net.minecraft.gametest.framework.GameTestListener
            public void testAddedForRerun(final GameTestInfo original, final GameTestInfo copy, final GameTestRunner runner) {
            }
        });
    }

    public int getFailedRequiredCount() {
        return (int) this.tests.stream().filter((v0) -> {
            return v0.hasFailed();
        }).filter((v0) -> {
            return v0.isRequired();
        }).count();
    }

    public int getFailedOptionalCount() {
        return (int) this.tests.stream().filter((v0) -> {
            return v0.hasFailed();
        }).filter((v0) -> {
            return v0.isOptional();
        }).count();
    }

    public int getDoneCount() {
        return (int) this.tests.stream().filter((v0) -> {
            return v0.isDone();
        }).count();
    }

    public boolean hasFailedRequired() {
        return getFailedRequiredCount() > 0;
    }

    public boolean hasFailedOptional() {
        return getFailedOptionalCount() > 0;
    }

    public Collection<GameTestInfo> getFailedRequired() {
        return (Collection) this.tests.stream().filter((v0) -> {
            return v0.hasFailed();
        }).filter((v0) -> {
            return v0.isRequired();
        }).collect(Collectors.toList());
    }

    public Collection<GameTestInfo> getFailedOptional() {
        return (Collection) this.tests.stream().filter((v0) -> {
            return v0.hasFailed();
        }).filter((v0) -> {
            return v0.isOptional();
        }).collect(Collectors.toList());
    }

    public int getTotalCount() {
        return this.tests.size();
    }

    public boolean isDone() {
        return getDoneCount() == getTotalCount();
    }

    public String getProgressBar() {
        StringBuffer buf = new StringBuffer();
        buf.append('[');
        this.tests.forEach(test -> {
            if (!test.hasStarted()) {
                buf.append(' ');
            } else if (test.hasSucceeded()) {
                buf.append('+');
            } else if (test.hasFailed()) {
                buf.append(test.isRequired() ? 'X' : 'x');
            } else {
                buf.append('_');
            }
        });
        buf.append(']');
        return buf.toString();
    }

    public String toString() {
        return getProgressBar();
    }

    public void remove(final GameTestInfo testInfo) {
        this.tests.remove(testInfo);
    }
}
