package net.minecraft.client.gui.components.debug;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryDetailedMemory.class */
public class DebugEntryDetailedMemory implements DebugScreenEntry {
    private final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        displayer.addFactToGroup(DebugGroups.MEMORY, "Heap", fact -> {
            getMemoryUsage(fact, this.memoryBean.getHeapMemoryUsage());
        });
        displayer.addFactToGroup(DebugGroups.MEMORY, "Non-heap", fact2 -> {
            getMemoryUsage(fact2, this.memoryBean.getNonHeapMemoryUsage());
        });
    }

    private static long bytesToMebibytes(final long used) {
        return (used / 1024) / 1024;
    }

    private static void getMemoryUsage(final DebugFact fact, final MemoryUsage memoryUsage) {
        fact.text("i=").formattedValue("%03d", Long.valueOf(bytesToMebibytes(memoryUsage.getInit()))).text("MiB u=").formattedValue("%03d", Long.valueOf(bytesToMebibytes(memoryUsage.getUsed()))).text("MiB c=").formattedValue("%03d", Long.valueOf(bytesToMebibytes(memoryUsage.getCommitted()))).text("MiB m=").formattedValue("%03d", Long.valueOf(bytesToMebibytes(memoryUsage.getMax()))).text("MiB");
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }
}
