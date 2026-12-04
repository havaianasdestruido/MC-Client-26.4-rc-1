package net.minecraft.client.gui.components.debug;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntrySimplePerformanceImpactors.class */
public class DebugEntrySimplePerformanceImpactors implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        Options options = minecraft.options;
        displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "OIT", fact -> {
            fact.value(options.improvedTransparency().get().booleanValue() ? "On" : "Off");
        });
        displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Clouds", fact2 -> {
            fact2.value(options.cloudStatus().get() == CloudStatus.OFF ? "Off" : options.cloudStatus().get() == CloudStatus.FAST ? "Fast" : "Fancy");
        });
        displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Biome Blend", fact3 -> {
            fact3.value(options.biomeBlendRadius().get().intValue());
        });
        TextureFilteringMethod filteringMethod = options.textureFiltering().get();
        if (filteringMethod == TextureFilteringMethod.ANISOTROPIC) {
            displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Filtering", fact4 -> {
                fact4.value(filteringMethod.caption().getString()).text(" ").value(options.maxAnisotropyValue()).text("x");
            });
        } else {
            displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Filtering", fact5 -> {
                fact5.value(filteringMethod.caption().getString());
            });
        }
        boolean isMultiDrawIndirect = minecraft.levelRenderer.isChunkRenderingUsingMultiDrawIndirect();
        displayer.addFactToGroup(DebugGroups.PERFORMANCE_IMPACTORS, "Multi-draw", fact6 -> {
            fact6.value(isMultiDrawIndirect ? "On" : "Off");
        });
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }
}
