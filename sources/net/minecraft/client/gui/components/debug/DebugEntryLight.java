package net.minecraft.client.gui.components.debug;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.lighting.LevelLightEngine;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLight.class */
public class DebugEntryLight implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (entity == null || minecraft.level == null) {
            return;
        }
        BlockPos feetPos = entity.blockPosition();
        if (SharedConstants.DEBUG_SHOW_SERVER_DEBUG_VALUES) {
            if (serverChunk != null) {
                LevelLightEngine lightEngine = serverChunk.getLevel().getLightEngine();
                displayer.addFactToGroup(DebugGroups.LIGHT, "Server", fact -> {
                    fact.value(lightEngine.getLayerListener(LightLayer.SKY).getLightValue(feetPos)).text("sky, ").value(lightEngine.getLayerListener(LightLayer.BLOCK).getLightValue(feetPos)).text(" block)");
                });
            } else {
                displayer.addFactToGroup(DebugGroups.LIGHT, "Server", fact2 -> {
                    fact2.value("Unavailable");
                });
            }
            displayer.addFactToGroup(DebugGroups.LIGHT, "Client", fact3 -> {
                populateClientLightFact(fact3, minecraft, feetPos);
            });
            return;
        }
        displayer.addFactToGroup(DebugGroups.MISC, "Light", fact4 -> {
            populateClientLightFact(fact4, minecraft, feetPos);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static DebugFact populateClientLightFact(final DebugFact fact, final Minecraft minecraft, final BlockPos feetPos) {
        return fact.value(minecraft.level.getChunkSource().getLightEngine().getRawBrightness(feetPos, 0)).text(" (").value(minecraft.level.getBrightness(LightLayer.SKY, feetPos)).text(" sky, ").value(minecraft.level.getBrightness(LightLayer.BLOCK, feetPos)).text(" block)");
    }
}
