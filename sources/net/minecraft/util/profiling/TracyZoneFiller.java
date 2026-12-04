package net.minecraft.util.profiling;

import com.mojang.jtracy.Plot;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import java.lang.StackWalker;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.DevUtil;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.metrics.MetricCategory;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/profiling/TracyZoneFiller.class */
public class TracyZoneFiller implements ProfilerFiller {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final StackWalker STACK_WALKER = StackWalker.getInstance(Set.of(StackWalker.Option.RETAIN_CLASS_REFERENCE), 5);
    private final List<com.mojang.jtracy.Zone> activeZones = new ArrayList();
    private final Map<String, PlotAndValue> plots = new HashMap();
    private final String name = Thread.currentThread().getName();

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void startTick() {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void endTick() {
        for (PlotAndValue plotAndValue : this.plots.values()) {
            plotAndValue.set(0);
        }
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void push(final String name) {
        String function = LocalTime.ROOT_LOCALE;
        String file = LocalTime.ROOT_LOCALE;
        int line = 0;
        if (DevUtil.IS_RUNNING_IN_IDE) {
            Optional<StackWalker.StackFrame> result = (Optional) STACK_WALKER.walk(s -> {
                return s.filter(frame -> {
                    return (frame.getDeclaringClass() == TracyZoneFiller.class || frame.getDeclaringClass() == ProfilerFiller.CombinedProfileFiller.class) ? false : true;
                }).findFirst();
            });
            if (result.isPresent()) {
                StackWalker.StackFrame frame = result.get();
                function = frame.getMethodName();
                file = frame.getFileName();
                line = frame.getLineNumber();
            }
        }
        com.mojang.jtracy.Zone zone = TracyClient.beginZone(name, function, file, line);
        this.activeZones.add(zone);
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void push(final Supplier<String> name) {
        push(name.get());
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void pop() {
        if (this.activeZones.isEmpty()) {
            LOGGER.error("Tried to pop one too many times! Mismatched push() and pop()?");
            return;
        }
        com.mojang.jtracy.Zone zone = (com.mojang.jtracy.Zone) this.activeZones.removeLast();
        zone.close();
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void popPush(final String name) {
        pop();
        push(name);
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void popPush(final Supplier<String> name) {
        pop();
        push(name.get());
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void markForCharting(final MetricCategory category) {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void incrementCounter(final String name, final int amount) {
        this.plots.computeIfAbsent(name, s -> {
            return new PlotAndValue(this.name + " " + name);
        }).add(amount);
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void incrementCounter(final Supplier<String> name, final int amount) {
        incrementCounter(name.get(), amount);
    }

    private com.mojang.jtracy.Zone activeZone() {
        return (com.mojang.jtracy.Zone) this.activeZones.getLast();
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void addZoneText(final String text) {
        activeZone().addText(text);
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void addZoneValue(final long value) {
        activeZone().addValue(value);
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void setZoneColor(final int color) {
        activeZone().setColor(color);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/profiling/TracyZoneFiller$PlotAndValue.class */
    public static final class PlotAndValue {
        private final Plot plot;
        private int value = 0;

        private PlotAndValue(final String name) {
            this.plot = TracyClient.createPlot(name);
        }

        public void set(final int value) {
            this.value = value;
            this.plot.setValue(value);
        }

        public void add(final int amount) {
            set(this.value + amount);
        }
    }
}
