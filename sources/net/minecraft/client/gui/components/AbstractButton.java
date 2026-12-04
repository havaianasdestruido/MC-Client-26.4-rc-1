package net.minecraft.client.gui.components;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractButton.class */
public abstract class AbstractButton extends AbstractWidget.WithInactiveMessage {
    protected static final int TEXT_MARGIN = 2;
    private static final WidgetSprites SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("widget/button"), Identifier.withDefaultNamespace("widget/button_disabled"), Identifier.withDefaultNamespace("widget/button_highlighted"));
    private Supplier<Boolean> overrideRenderHighlightedSprite;

    public abstract void onPress(InputWithModifiers input);

    protected abstract void extractContents(GuiGraphicsExtractor graphics);

    public AbstractButton(final int x, final int y, final int width, final int height, final Component message) {
        super(x, y, width, height, message);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected final void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        extractContents(graphics);
        handleCursor(graphics);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractDefaultLabel(final ActiveTextCollector output) {
        extractScrollingStringOverContents(output, getMessage(), 2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void extractDefaultSprite(final GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, SPRITES.get(this.active, this.overrideRenderHighlightedSprite != null ? this.overrideRenderHighlightedSprite.get().booleanValue() : isHighlighted()), getX(), getY(), getWidth(), getHeight(), ARGB.white(this.alpha));
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        onPress(event);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (isActive() && event.isSelection()) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            onPress(event);
            return true;
        }
        return false;
    }

    public void setOverrideRenderHighlightedSprite(final Supplier<Boolean> overrideRenderHighlightedSprite) {
        this.overrideRenderHighlightedSprite = overrideRenderHighlightedSprite;
    }
}
