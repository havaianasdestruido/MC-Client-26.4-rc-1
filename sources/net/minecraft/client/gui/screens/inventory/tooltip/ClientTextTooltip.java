package net.minecraft.client.gui.screens.inventory.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/tooltip/ClientTextTooltip.class */
public class ClientTextTooltip implements ClientTooltipComponent {
    private final FormattedCharSequence text;

    public ClientTextTooltip(final FormattedCharSequence text) {
        this.text = text;
    }

    @Override // net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
    public int getWidth(final Font font) {
        return font.width(this.text);
    }

    @Override // net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
    public int getHeight(final Font font) {
        return 10;
    }

    @Override // net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
    public void extractText(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y) {
        graphics.text(font, this.text, x, y, -1, true);
    }
}
