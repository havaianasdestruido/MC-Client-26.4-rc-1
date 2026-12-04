package net.minecraft.client.gui.components.debug;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryMemory.class */
public class DebugEntryMemory implements DebugScreenEntry {
    private final AllocationRateCalculator allocationRateCalculator = new AllocationRateCalculator();

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        long max = Runtime.getRuntime().maxMemory();
        long total = Runtime.getRuntime().totalMemory();
        long free = Runtime.getRuntime().freeMemory();
        long used = total - free;
        displayer.addFactToGroup(DebugGroups.MEMORY, "Used", fact -> {
            fact.formattedValue("%2d", Long.valueOf((used * 100) / max)).text("% ").formattedValue("%03d", Long.valueOf(bytesToMebibytes(used))).text("/").formattedValue("%03d", Long.valueOf(bytesToMebibytes(max))).text("MiB");
        });
        displayer.addFactToGroup(DebugGroups.MEMORY, "Alloc rate", fact2 -> {
            fact2.formattedValue("%03d", Long.valueOf(bytesToMebibytes(this.allocationRateCalculator.bytesAllocatedPerSecond(used)))).text("MiB/s");
        });
        displayer.addFactToGroup(DebugGroups.MEMORY, "Allocated", fact3 -> {
            fact3.formattedValue("%2d", Long.valueOf((total * 100) / max)).text("% ").formattedValue("%03d", Long.valueOf(bytesToMebibytes(total))).text("MiB");
        });
    }

    private static long bytesToMebibytes(final long used) {
        return (used / 1024) / 1024;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryMemory$AllocationRateCalculator.class */
    private static class AllocationRateCalculator {
        private static final int UPDATE_INTERVAL_MS = 500;
        private static final List<GarbageCollectorMXBean> GC_MBEANS = ManagementFactory.getGarbageCollectorMXBeans();
        private long lastTime = 0;
        private long lastHeapUsage = -1;
        private long lastGcCounts = -1;
        private long lastRate = 0;

        private AllocationRateCalculator() {
        }

        private long bytesAllocatedPerSecond(final long currentHeapUsage) {
            long time = System.currentTimeMillis();
            if (time - this.lastTime < 500) {
                return this.lastRate;
            }
            long gcCounts = gcCounts();
            if (this.lastTime != 0 && gcCounts == this.lastGcCounts) {
                double multiplier = TimeUnit.SECONDS.toMillis(1L) / (time - this.lastTime);
                long delta = currentHeapUsage - this.lastHeapUsage;
                this.lastRate = Math.round(delta * multiplier);
            }
            this.lastTime = time;
            this.lastHeapUsage = currentHeapUsage;
            this.lastGcCounts = gcCounts;
            return this.lastRate;
        }

        private static long gcCounts() {
            long total = 0;
            for (GarbageCollectorMXBean gcBean : GC_MBEANS) {
                total += gcBean.getCollectionCount();
            }
            return total;
        }
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }
}
