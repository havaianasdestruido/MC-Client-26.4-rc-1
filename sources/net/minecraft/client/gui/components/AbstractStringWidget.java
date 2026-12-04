package net.minecraft.client.gui.components;

import java.util.function.Consumer;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractStringWidget.class */
public abstract class AbstractStringWidget extends AbstractWidget {
    private Consumer<Style> componentClickHandler;
    private final Font font;

    public abstract void visitLines(ActiveTextCollector output);

    public AbstractStringWidget(final int x, final int y, final int width, final int height, final Component message, final Font font) {
        super(x, y, width, height, message);
        this.componentClickHandler = null;
        this.font = font;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        GuiGraphicsExtractor.HoveredTextEffects effects;
        if (isHovered()) {
            if (this.componentClickHandler != null) {
                effects = GuiGraphicsExtractor.HoveredTextEffects.TOOLTIP_AND_CURSOR;
            } else {
                effects = GuiGraphicsExtractor.HoveredTextEffects.TOOLTIP_ONLY;
            }
        } else {
            effects = GuiGraphicsExtractor.HoveredTextEffects.NONE;
        }
        visitLines(graphics.textRendererForWidget(this, effects));
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        if (this.componentClickHandler != null) {
            ActiveTextCollector.ClickableStyleFinder finder = new ActiveTextCollector.ClickableStyleFinder(getFont(), (int) event.x(), (int) event.y());
            visitLines(finder);
            Style clickedStyle = finder.result();
            if (clickedStyle != null) {
                this.componentClickHandler.accept(clickedStyle);
                return;
            }
        }
        super.onClick(event, doubleClick);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final Font getFont() {
        return this.font;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void setMessage(final Component message) {
        super.setMessage(message);
        setWidth(getFont().width(message.getVisualOrderText()));
    }

    public AbstractStringWidget setComponentClickHandler(final Consumer<Style> clickEventConsumer) {
        this.componentClickHandler = clickEventConsumer;
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean handleStyleClick(final Style style) {
        if (this.componentClickHandler != null && style.getClickEvent() != null) {
            this.componentClickHandler.accept(style);
            return true;
        }
        return false;
    }
}
