package net.minecraft.client.gui.components.debug;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryBiome.class */
public class DebugEntryBiome implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (entity == null || minecraft.level == null) {
            return;
        }
        BlockPos feetPos = entity.blockPosition();
        if (minecraft.level.isInsideBuildHeight(feetPos.getY())) {
            if (SharedConstants.DEBUG_SHOW_SERVER_DEBUG_VALUES && (serverOrClientLevel instanceof ServerLevel)) {
                displayer.addFactToGroup(DebugGroups.POSITION, "Client Biome", fact -> {
                    fact.value(printBiome(minecraft.level.getBiome(feetPos)));
                });
                displayer.addFactToGroup(DebugGroups.POSITION, "Server Biome", fact2 -> {
                    fact2.value(printBiome(serverOrClientLevel.getBiome(feetPos)));
                });
                return;
            }
            displayer.addFactToGroup(DebugGroups.POSITION, "Biome", fact3 -> {
                fact3.value(printBiome(minecraft.level.getBiome(feetPos)));
            });
        }
    }

    private static String printBiome(final Holder<Biome> biome) {
        return (String) biome.unwrap().map(key -> {
            return key.identifier().toString();
        }, l -> {
            return "[unregistered " + String.valueOf(l) + "]";
        });
    }
}
