package net.minecraft.util.profiling;

import java.util.function.Supplier;

/* loaded from: client (1).jar:net/minecraft/util/profiling/Zone.class */
public class Zone implements AutoCloseable {
    public static final Zone INACTIVE = new Zone(null);
    private final ProfilerFiller profiler;

    /* JADX INFO: Access modifiers changed from: package-private */
    public Zone(final ProfilerFiller profiler) {
        this.profiler = profiler;
    }

    public Zone addText(final String text) {
        if (this.profiler != null) {
            this.profiler.addZoneText(text);
        }
        return this;
    }

    public Zone addText(final Supplier<String> text) {
        if (this.profiler != null) {
            this.profiler.addZoneText(text.get());
        }
        return this;
    }

    public Zone addValue(final long value) {
        if (this.profiler != null) {
            this.profiler.addZoneValue(value);
        }
        return this;
    }

    public Zone setColor(final int color) {
        if (this.profiler != null) {
            this.profiler.setZoneColor(color);
        }
        return this;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        if (this.profiler != null) {
            this.profiler.pop();
        }
    }
}
