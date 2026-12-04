package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.entity.TransientEntitySectionManager;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryChunkSourceStats.class */
public class DebugEntryChunkSourceStats implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) {
            displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Client Chunks", fact -> {
                fact.value(minecraft.level.getChunkSource().getLoadedChunksCount()).text(" loaded (").value(minecraft.level.getChunkSource().getMaxChunksCount()).text(" max)");
            });
            TransientEntitySectionManager<Entity> entityStorage = minecraft.level.getEntityStorage();
            displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Client Entities", fact2 -> {
                fact2.value(entityStorage.count()).text(" in ").value(entityStorage.sectionCount()).text(" sections (").value(entityStorage.tickingCount()).text(" ticking chunks)");
            });
        }
        if (serverOrClientLevel instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) serverOrClientLevel;
            displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Server Chunks", fact3 -> {
                fact3.value(serverLevel.getChunkSource().getLoadedChunksCount()).value(" loaded");
            });
            displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Server Entities", fact4 -> {
                fact4.value(serverLevel.getEntityManager().gatherStats());
            });
        }
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }
}
