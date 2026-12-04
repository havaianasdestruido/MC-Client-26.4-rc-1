package net.minecraft.client.gui.components.debug;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryLookingAtEntity.class */
public class DebugEntryLookingAtEntity implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.crosshairPickEntity;
        if (entity != null) {
            displayer.addFactToGroup(DebugGroups.LOOKING_AT_ENTITY, "Coordinates", fact -> {
                fact.formattedValue("%.2f", Double.valueOf(entity.getX())).text(ComponentUtils.DEFAULT_SEPARATOR_TEXT).formattedValue("%.2f", Double.valueOf(entity.getY())).text(ComponentUtils.DEFAULT_SEPARATOR_TEXT).formattedValue("%.2f", Double.valueOf(entity.getZ()));
            });
            displayer.addFactToGroup(DebugGroups.LOOKING_AT_ENTITY, "Type", fact2 -> {
                fact2.value(entity.typeHolder().getRegisteredName());
            });
        }
    }
}
