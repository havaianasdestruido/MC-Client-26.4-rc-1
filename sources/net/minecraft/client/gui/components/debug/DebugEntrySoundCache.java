package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntrySoundCache.class */
public class DebugEntrySoundCache implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        SoundBufferLibrary.DebugOutput.Counter counter = new SoundBufferLibrary.DebugOutput.Counter();
        Minecraft.getInstance().getSoundManager().getSoundCacheDebugStats(counter);
        displayer.addFactToGroup(DebugGroups.MISC, "Sound Cache", fact -> {
            fact.value(counter.totalCount()).text(" buffers, ").value(bytesToMegabytes(counter.totalSize())).text(" MiB");
        });
    }

    private static long bytesToMegabytes(final long used) {
        return Mth.ceilLong((used / 1024.0d) / 1024.0d);
    }
}
