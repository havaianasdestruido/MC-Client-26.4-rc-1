package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryPlayerSpeed.class */
public class DebugEntryPlayerSpeed implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        if (Minecraft.getInstance().getCameraEntity() == null) {
            return;
        }
        displayer.addFactToGroup(DebugGroups.POSITION, "Speed", fact -> {
            fact.formattedValue("%.3f", Double.valueOf(Minecraft.getInstance().getCameraEntity().getKnownSpeed().length())).text(" blocks/tick");
        });
    }
}
