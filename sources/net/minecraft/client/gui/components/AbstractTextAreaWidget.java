package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractTextAreaWidget.class */
public abstract class AbstractTextAreaWidget extends AbstractScrollArea {
    private static final WidgetSprites BACKGROUND_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("widget/text_field"), Identifier.withDefaultNamespace("widget/text_field_highlighted"));
    private static final int INNER_PADDING = 4;
    public static final int DEFAULT_TOTAL_PADDING = 8;
    private boolean showBackground;
    private boolean showDecorations;

    protected abstract int getInnerHeight();

    protected abstract void extractContents(final GuiGraphicsExtractor graphics);

    public AbstractTextAreaWidget(final int x, final int y, final int width, final int height, final Component narration, final AbstractScrollArea.ScrollbarSettings scrollbarSettings) {
        super(x, y, width, height, narration, scrollbarSettings);
        this.showBackground = true;
        this.showDecorations = true;
    }

    public AbstractTextAreaWidget(final int x, final int y, final int width, final int height, final Component narration, final AbstractScrollArea.ScrollbarSettings scrollbarSettings, final boolean showBackground, final boolean showDecorations) {
        this(x, y, width, height, narration, scrollbarSettings);
        this.showBackground = showBackground;
        this.showDecorations = showDecorations;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        boolean scrolling = updateScrolling(event);
        return super.mouseClicked(event, doubleClick) || scrolling;
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        boolean isUp = event.isUp();
        boolean isDown = event.isDown();
        if (isUp || isDown) {
            double previousScrollAmount = scrollAmount();
            setScrollAmount(scrollAmount() + ((isUp ? -1 : 1) * scrollRate()));
            if (previousScrollAmount != scrollAmount()) {
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        if (!isVisible()) {
            return;
        }
        if (this.showBackground) {
            extractBackground(graphics);
        }
        graphics.enableScissor(getX() + 1, getY() + 1, (getX() + this.width) - 1, (getY() + this.height) - 1);
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0f, (float) (-scrollAmount()));
        extractContents(graphics);
        graphics.pose().popMatrix();
        graphics.disableScissor();
        extractScrollbar(graphics);
        if (this.showDecorations) {
            extractDecorations(graphics);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractDecorations(final GuiGraphicsExtractor graphics) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int innerPadding() {
        return 4;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int totalInnerPadding() {
        return innerPadding() * 2;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean isMouseOver(final double mouseX, final double mouseY) {
        return this.active && isVisible() && mouseX >= ((double) getX()) && mouseY >= ((double) getY()) && mouseX < ((double) (getRight() + scrollbarWidth())) && mouseY < ((double) getBottom());
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int scrollBarX() {
        return getRight();
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int contentHeight() {
        return getInnerHeight() + totalInnerPadding();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        extractBorder(graphics, getX(), getY(), getWidth(), getHeight());
    }

    protected void extractBorder(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height) {
        Identifier sprite = BACKGROUND_SPRITES.get(isActive(), isHighlighted());
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean withinContentAreaTopBottom(final int top, final int bottom) {
        return ((double) bottom) - scrollAmount() >= ((double) getY()) && ((double) top) - scrollAmount() <= ((double) (getY() + this.height));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getInnerLeft() {
        return getX() + innerPadding();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getInnerTop() {
        return getY() + innerPadding();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void playDownSound(final SoundManager soundManager) {
    }
}
