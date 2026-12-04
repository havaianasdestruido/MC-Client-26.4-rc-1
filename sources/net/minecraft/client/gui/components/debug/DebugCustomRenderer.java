package net.minecraft.client.gui.components.debug;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/debug/DebugCustomRenderer.class */
public interface DebugCustomRenderer {
    void extract(final GuiGraphicsExtractor graphics, final int left, final int top, final DebugColumn.Side side);

    int height();

    int width(int groupWidth);
}
