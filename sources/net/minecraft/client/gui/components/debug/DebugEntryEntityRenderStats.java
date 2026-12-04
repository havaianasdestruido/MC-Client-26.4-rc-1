package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryEntityRenderStats.class */
public class DebugEntryEntityRenderStats implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        ClientLevel clientLevel = Minecraft.getInstance().level;
        if (clientLevel == null) {
            return;
        }
        LevelExtractor levelExtractor = Minecraft.getInstance().levelExtractor;
        displayer.addFactToGroup(DebugGroups.MISC, "Entities", fact -> {
            fact.value(levelExtractor.getRenderedEntityCount()).text(" / ").value(levelExtractor.getTotalEntityCount());
        });
        displayer.addFactToGroup(DebugGroups.MISC, "Simulation Distance", fact2 -> {
            fact2.value(clientLevel.getServerSimulationDistance());
        });
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }
}
