package net.minecraft.client.gui.screens.inventory.tooltip;

import org.joml.Vector2ic;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner.class */
public interface ClientTooltipPositioner {
    Vector2ic positionTooltip(int screenWidth, int screenHeight, int x, int y, int tooltipWidth, int tooltipHeight);
}
