package net.minecraft.util.profiling;

import java.util.function.Supplier;
import net.minecraft.util.profiling.metrics.MetricCategory;

/* loaded from: client (1).jar:net/minecraft/util/profiling/ProfilerFiller.class */
public interface ProfilerFiller {
    public static final String ROOT = "root";

    void startTick();

    void endTick();

    void push(String name);

    void push(Supplier<String> name);

    void pop();

    void popPush(String name);

    void popPush(Supplier<String> name);

    void markForCharting(MetricCategory category);

    void incrementCounter(String name, int amount);

    void incrementCounter(Supplier<String> name, int amount);

    default void addZoneText(final String text) {
    }

    default void addZoneValue(final long value) {
    }

    default void setZoneColor(final int color) {
    }

    default Zone zone(final String name) {
        push(name);
        return new Zone(this);
    }

    default Zone zone(final Supplier<String> name) {
        push(name);
        return new Zone(this);
    }

    default void incrementCounter(final String name) {
        incrementCounter(name, 1);
    }

    default void incrementCounter(final Supplier<String> name) {
        incrementCounter(name, 1);
    }

    static ProfilerFiller combine(final ProfilerFiller first, final ProfilerFiller second) {
        if (first == InactiveProfiler.INSTANCE) {
            return second;
        }
        if (second == InactiveProfiler.INSTANCE) {
            return first;
        }
        return new CombinedProfileFiller(first, second);
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/ProfilerFiller$CombinedProfileFiller.class */
    public static class CombinedProfileFiller implements ProfilerFiller {
        private final ProfilerFiller first;
        private final ProfilerFiller second;

        public CombinedProfileFiller(final ProfilerFiller first, final ProfilerFiller second) {
            this.first = first;
            this.second = second;
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void startTick() {
            this.first.startTick();
            this.second.startTick();
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void endTick() {
            this.first.endTick();
            this.second.endTick();
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void push(final String name) {
            this.first.push(name);
            this.second.push(name);
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void push(final Supplier<String> name) {
            this.first.push(name);
            this.second.push(name);
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void markForCharting(final MetricCategory category) {
            this.first.markForCharting(category);
            this.second.markForCharting(category);
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void pop() {
            this.first.pop();
            this.second.pop();
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void popPush(final String name) {
            this.first.popPush(name);
            this.second.popPush(name);
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void popPush(final Supplier<String> name) {
            this.first.popPush(name);
            this.second.popPush(name);
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void incrementCounter(final String name, final int amount) {
            this.first.incrementCounter(name, amount);
            this.second.incrementCounter(name, amount);
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void incrementCounter(final Supplier<String> name, final int amount) {
            this.first.incrementCounter(name, amount);
            this.second.incrementCounter(name, amount);
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void addZoneText(final String text) {
            this.first.addZoneText(text);
            this.second.addZoneText(text);
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void addZoneValue(final long value) {
            this.first.addZoneValue(value);
            this.second.addZoneValue(value);
        }

        @Override // net.minecraft.util.profiling.ProfilerFiller
        public void setZoneColor(final int color) {
            this.first.setZoneColor(color);
            this.second.setZoneColor(color);
        }
    }
}
