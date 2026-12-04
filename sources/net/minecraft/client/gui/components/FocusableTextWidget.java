package net.minecraft.client.gui.components;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/FocusableTextWidget.class */
public class FocusableTextWidget extends MultiLineTextWidget {
    public static final int DEFAULT_PADDING = 4;
    private final int padding;
    private final int maxWidth;
    private final boolean alwaysShowBorder;
    private final BackgroundFill backgroundFill;
    private boolean narrateMessage;
    private Component focusedUsageNarration;
    private Component hoveredUsageNarration;

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/FocusableTextWidget$BackgroundFill.class */
    public enum BackgroundFill {
        ALWAYS,
        ON_FOCUS,
        NEVER
    }

    private FocusableTextWidget(final Component message, final Font font, final int padding, final int maxWidth, final BackgroundFill backgroundFill, final boolean alwaysShowBorder) {
        super(message, font);
        this.narrateMessage = true;
        this.active = true;
        this.padding = padding;
        this.maxWidth = maxWidth;
        this.alwaysShowBorder = alwaysShowBorder;
        this.backgroundFill = backgroundFill;
        updateWidth();
        updateHeight();
        setCentered(true);
    }

    @Override // net.minecraft.client.gui.components.AbstractStringWidget, net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
        if (this.narrateMessage) {
            output.add(NarratedElementType.TITLE, getMessage());
        }
        if (this.active) {
            Component usage = isFocused() ? this.focusedUsageNarration : this.hoveredUsageNarration;
            if (usage != null) {
                output.add(NarratedElementType.USAGE, usage);
            }
        }
    }

    public void setNarrateMessage(final boolean narrateMessage) {
        this.narrateMessage = narrateMessage;
    }

    public void setUsageNarration(final Component focused, final Component hovered) {
        this.focusedUsageNarration = focused;
        this.hoveredUsageNarration = hovered;
    }

    @Override // net.minecraft.client.gui.components.AbstractStringWidget, net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        int borderColor = (!this.alwaysShowBorder || isFocused()) ? ARGB.white(this.alpha) : ARGB.color(this.alpha, (int) CommonColors.LIGHT_GRAY);
        switch (this.backgroundFill.ordinal()) {
            case 0:
                graphics.fill(getX() + 1, getY(), getRight(), getBottom(), ARGB.black(this.alpha));
                break;
            case 1:
                if (isFocused()) {
                    graphics.fill(getX() + 1, getY(), getRight(), getBottom(), ARGB.black(this.alpha));
                    break;
                }
                break;
        }
        if (isFocused() || this.alwaysShowBorder) {
            graphics.outline(getX(), getY(), getWidth(), getHeight(), borderColor);
        }
        super.extractWidgetRenderState(graphics);
    }

    @Override // net.minecraft.client.gui.components.MultiLineTextWidget
    protected int getTextX() {
        return getX() + this.padding;
    }

    @Override // net.minecraft.client.gui.components.MultiLineTextWidget
    protected int getTextY() {
        return super.getTextY() + this.padding;
    }

    @Override // net.minecraft.client.gui.components.MultiLineTextWidget
    public MultiLineTextWidget setMaxWidth(final int maxWidth) {
        return super.setMaxWidth(maxWidth - (this.padding * 2));
    }

    @Override // net.minecraft.client.gui.components.MultiLineTextWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
    public int getWidth() {
        return this.width;
    }

    @Override // net.minecraft.client.gui.components.MultiLineTextWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
    public int getHeight() {
        return this.height;
    }

    public int getPadding() {
        return this.padding;
    }

    public void updateWidth() {
        if (this.maxWidth != -1) {
            setWidth(this.maxWidth);
            setMaxWidth(this.maxWidth);
            return;
        }
        setWidth(getFont().width(getMessage()) + (this.padding * 2));
    }

    public void updateHeight() {
        Objects.requireNonNull(getFont());
        int textHeight = 9 * getFont().split(getMessage(), super.getWidth()).size();
        setHeight(textHeight + (this.padding * 2));
    }

    @Override // net.minecraft.client.gui.components.AbstractStringWidget, net.minecraft.client.gui.components.AbstractWidget
    public void setMessage(final Component message) {
        int width;
        this.message = message;
        if (this.maxWidth != -1) {
            width = this.maxWidth;
        } else {
            width = getFont().width(message) + (this.padding * 2);
        }
        setWidth(width);
        updateHeight();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void playDownSound(final SoundManager soundManager) {
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (isActive() && event.isSelection()) {
            Optional<Style> clickableStyle = getMessage().visit(style, text -> {
                return style.getClickEvent() != null ? Optional.of(style) : Optional.empty();
            }, Style.EMPTY, Style.EMPTY);
            if (clickableStyle.isPresent() && handleStyleClick(clickableStyle.get())) {
                return true;
            }
        }
        return super.keyPressed(event);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/FocusableTextWidget$Builder.class */
    public static class Builder {
        private final Component message;
        private final Font font;
        private final int padding;
        private int maxWidth;
        private boolean alwaysShowBorder;
        private BackgroundFill backgroundFill;

        private Builder(final Component message, final Font font) {
            this(message, font, 4);
        }

        private Builder(final Component message, final Font font, final int padding) {
            this.maxWidth = -1;
            this.alwaysShowBorder = true;
            this.backgroundFill = BackgroundFill.ALWAYS;
            this.message = message;
            this.font = font;
            this.padding = padding;
        }

        public Builder maxWidth(final int maxWidth) {
            this.maxWidth = maxWidth;
            return this;
        }

        public Builder textWidth(final int textWidth) {
            this.maxWidth = textWidth + (this.padding * 2);
            return this;
        }

        public Builder alwaysShowBorder(final boolean alwaysShowBorder) {
            this.alwaysShowBorder = alwaysShowBorder;
            return this;
        }

        public Builder backgroundFill(final BackgroundFill backgroundFill) {
            this.backgroundFill = backgroundFill;
            return this;
        }

        public FocusableTextWidget build() {
            return new FocusableTextWidget(this.message, this.font, this.padding, this.maxWidth, this.backgroundFill, this.alwaysShowBorder);
        }
    }

    public static Builder builder(final Component message, final Font font) {
        return new Builder(message, font);
    }

    public static Builder builder(final Component message, final Font font, final int padding) {
        return new Builder(message, font, padding);
    }
}
