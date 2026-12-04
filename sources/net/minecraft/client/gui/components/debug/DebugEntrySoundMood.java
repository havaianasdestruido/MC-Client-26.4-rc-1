package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntrySoundMood.class */
public class DebugEntrySoundMood implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        displayer.addFactToGroup(DebugGroups.MISC, "Sounds", fact -> {
            minecraft.getSoundManager().fillChannelDebug(fact);
        });
        displayer.addFactToGroup(DebugGroups.MISC, "Mood", fact2 -> {
            fact2.formattedValue("%.2f", Float.valueOf(minecraft.player.getCurrentMood() * 100.0f)).text("%");
        });
    }
}
