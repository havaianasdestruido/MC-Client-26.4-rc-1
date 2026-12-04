package net.minecraft.client.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/ItemDisplayWidget.class */
public class ItemDisplayWidget extends AbstractWidget {
    private final Minecraft minecraft;
    private final int offsetX;
    private final int offsetY;
    private final ItemStack itemStack;
    private final boolean decorations;
    private final boolean tooltip;

    public ItemDisplayWidget(final Minecraft minecraft, final int offsetX, final int offsetY, final int width, final int height, final Component message, final ItemStack itemStack, final boolean decorations, final boolean tooltip) {
        super(0, 0, width, height, message);
        this.minecraft = minecraft;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.itemStack = itemStack;
        this.decorations = decorations;
        this.tooltip = tooltip;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        graphics.item(this.itemStack, getX() + this.offsetX, getY() + this.offsetY, 0);
        if (this.decorations) {
            graphics.itemDecorations(this.minecraft.font, this.itemStack, getX() + this.offsetX, getY() + this.offsetY, null);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, Component.translatable("narration.item", this.itemStack.getHoverName()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractTooltipForNextRenderPass(final GuiGraphicsExtractor graphics) {
        if (this.tooltip && (isHovered() || (isFocused() && this.minecraft.getLastInputType().isKeyboard()))) {
            setTooltip(Tooltip.createForItem(Screen.getTooltipFromItem(this.minecraft, this.itemStack), this.itemStack));
        }
        super.extractTooltipForNextRenderPass(graphics);
    }
}
