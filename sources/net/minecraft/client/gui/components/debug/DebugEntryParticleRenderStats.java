package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryParticleRenderStats.class */
public class DebugEntryParticleRenderStats implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Particles", fact -> {
            fact.value(Minecraft.getInstance().particleEngine.countParticles());
        });
    }
}
