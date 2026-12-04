package net.minecraft.client.gui.components.debug;

import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.timeline.Timeline;
import net.minecraft.world.timeline.Timelines;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryDayCount.class */
public class DebugEntryDayCount implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        if (serverOrClientLevel != null) {
            ClockManager clockManager = serverOrClientLevel.clockManager();
            serverOrClientLevel.registryAccess().get(Timelines.OVERWORLD_DAY).ifPresent(timeline -> {
                displayer.addFactToGroup(DebugGroups.MISC, "Day", fact -> {
                    fact.value(((Timeline) timeline.value()).getPeriodCount(clockManager));
                });
            });
        }
    }
}
