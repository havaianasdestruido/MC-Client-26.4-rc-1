package net.minecraft.client.gui.components.debug;

import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugEntryPostEffects.class */
public class DebugEntryPostEffects implements DebugScreenEntry {
    @Override // net.minecraft.client.gui.components.debug.DebugScreenEntry
    public void display(final DebugScreenDisplayer displayer, final Level serverOrClientLevel, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        List<Identifier> effectIds = minecraft.gameRenderer.getAppliedPostEffects();
        if (!effectIds.isEmpty()) {
            displayer.addFactToGroup(DebugGroups.MISC, "Post Effects", fact -> {
                fact.value((String) effectIds.stream().map((v0) -> {
                    return v0.toString();
                }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT)));
            });
        }
    }
}
