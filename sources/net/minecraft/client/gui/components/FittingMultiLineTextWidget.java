package net.minecraft.client.gui.components;

import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/FittingMultiLineTextWidget.class */
public class FittingMultiLineTextWidget extends AbstractTextAreaWidget {
    private final MultiLineTextWidget multilineWidget;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public FittingMultiLineTextWidget(final int x, final int y, final int width, final int height, final Component message, final Font font) {
        super(x, y, width, height, message, AbstractScrollArea.defaultSettings(9));
        Objects.requireNonNull(font);
        this.multilineWidget = new MultiLineTextWidget(message, font).setMaxWidth(getWidth() - totalInnerPadding());
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void setWidth(final int width) {
        super.setWidth(width);
        this.multilineWidget.setMaxWidth(getWidth() - totalInnerPadding());
    }

    @Override // net.minecraft.client.gui.components.AbstractTextAreaWidget
    protected int getInnerHeight() {
        return this.multilineWidget.getHeight();
    }

    public void minimizeHeight() {
        if (!showingScrollBar()) {
            setHeight(getInnerHeight() + totalInnerPadding());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractTextAreaWidget
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
    }

    public boolean showingScrollBar() {
        return super.scrollable();
    }

    @Override // net.minecraft.client.gui.components.AbstractTextAreaWidget
    protected void extractContents(final GuiGraphicsExtractor graphics) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(getInnerLeft(), getInnerTop());
        this.multilineWidget.extractRenderState(graphics);
        graphics.pose().popMatrix();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void setMessage(final Component message) {
        super.setMessage(message);
        this.multilineWidget.setMessage(message);
    }
}
