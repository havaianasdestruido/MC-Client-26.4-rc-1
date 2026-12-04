package net.minecraft.client.gui.components.debug;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntrySpawnCounts.class */
public class DebugEntrySpawnCounts implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        ServerLevel serverLevel;
        MobCategory[] values;
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (serverOrClientLevel instanceof ServerLevel) {
            ServerLevel level = (ServerLevel) serverOrClientLevel;
            serverLevel = level;
        } else {
            serverLevel = null;
        }
        ServerLevel serverLevel2 = serverLevel;
        if (entity == null || serverLevel2 == null) {
            return;
        }
        ServerChunkCache chunkSource = serverLevel2.getChunkSource();
        NaturalSpawner.SpawnState lastSpawnState = chunkSource.getLastSpawnState();
        if (lastSpawnState != null) {
            Object2IntMap<MobCategory> mobCategoryCounts = lastSpawnState.getMobCategoryCounts();
            int chunkCount = lastSpawnState.getSpawnableChunkCount();
            displayer.addFactToGroup(DebugGroups.SPAWN_COUNTS, "Chunks", fact -> {
                fact.value(chunkCount);
            });
            for (MobCategory category : MobCategory.values()) {
                displayer.addFactToGroup(DebugGroups.SPAWN_COUNTS, category.getDebugName(), fact2 -> {
                    fact2.value(mobCategoryCounts.getInt(category));
                });
            }
        }
    }
}
