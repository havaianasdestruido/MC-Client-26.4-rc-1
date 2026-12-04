package net.minecraft.client.gui.components.debug;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryNoop.class */
public class DebugEntryNoop implements DebugScreenEntry {
    private final boolean isAllowedWithReducedDebugInfo;

    public DebugEntryNoop() {
        this(false);
    }

    public DebugEntryNoop(final boolean isAllowedWithReducedDebugInfo) {
        this.isAllowedWithReducedDebugInfo = isAllowedWithReducedDebugInfo;
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return this.isAllowedWithReducedDebugInfo || !reducedDebugInfo;
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public DebugEntryCategory category() {
        return DebugEntryCategory.RENDERER;
    }
}
