package net.minecraft.client.gui.components.debug;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntrySectionPosition.class */
public class DebugEntrySectionPosition implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (entity == null) {
            return;
        }
        BlockPos feetPos = minecraft.getCameraEntity().blockPosition();
        displayer.addFactToGroup(DebugGroups.POSITION, "Section-Relative", fact -> {
            fact.value(String.format(Locale.ROOT, "%02d %02d %02d", Integer.valueOf(feetPos.getX() & 15), Integer.valueOf(feetPos.getY() & 15), Integer.valueOf(feetPos.getZ() & 15)));
        });
    }

    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }
}
