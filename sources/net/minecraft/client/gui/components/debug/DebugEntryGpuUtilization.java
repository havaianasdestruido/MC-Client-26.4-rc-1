package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryGpuUtilization.class */
public class DebugEntryGpuUtilization implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        displayer.addFactToGroup(DebugGroups.MISC, "GPU Utilization", fact -> {
            if (minecraft.getGpuUtilization() > 100.0d) {
                fact.text(Component.literal("100%").withColor(CommonColors.RED));
            } else {
                fact.value((int) Math.round(minecraft.getGpuUtilization())).text("%");
            }
        });
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }
}
