package net.minecraft.client.gui.components;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/Checkbox.class */
public class Checkbox extends AbstractButton {
    private static final WidgetSprites SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("widget/checkbox_selected"), Identifier.withDefaultNamespace("widget/checkbox"), Identifier.withDefaultNamespace("widget/checkbox_selected_highlighted"), Identifier.withDefaultNamespace("widget/checkbox_highlighted"));
    private static final int SPACING = 4;
    private static final int ROWS = 2;
    private static final int BOX_PADDING = 8;
    private boolean selected;
    private final OnValueChange onValueChange;
    private final MultiLineTextWidget textWidget;

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/Checkbox$OnValueChange.class */
    public interface OnValueChange {
        public static final OnValueChange NOP = checkbox, value -> {
        };

        void onValueChange(Checkbox checkbox, boolean value);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/Checkbox$Builder.class */
    public static class Builder {
        private final Component message;
        private final Font font;
        private int maxWidth;
        private int x = 0;
        private int y = 0;
        private OnValueChange onValueChange = OnValueChange.NOP;
        private boolean selected = false;
        private OptionInstance<Boolean> option = null;
        private Tooltip tooltip = null;

        private Builder(final Component message, final Font font) {
            this.message = message;
            this.font = font;
            this.maxWidth = Checkbox.getDefaultWidth(message, font);
        }

        public Builder pos(final int x, final int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder onValueChange(final OnValueChange onValueChange) {
            this.onValueChange = onValueChange;
            return this;
        }

        public Builder selected(final boolean selected) {
            this.selected = selected;
            this.option = null;
            return this;
        }

        public Builder selected(final OptionInstance<Boolean> option) {
            this.option = option;
            this.selected = option.get().booleanValue();
            return this;
        }

        public Builder tooltip(final Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public Builder maxWidth(final int maxWidth) {
            this.maxWidth = maxWidth;
            return this;
        }

        public Checkbox build() {
            OnValueChange onChange = this.option == null ? this.onValueChange : checkbox, value -> {
                this.option.set(Boolean.valueOf(value));
                this.onValueChange.onValueChange(checkbox, value);
            };
            Checkbox box = new Checkbox(this.x, this.y, this.maxWidth, this.message, this.font, this.selected, onChange);
            if (box.overflowsRowLimit(this.font)) {
                box.setTooltip(this.tooltip);
            }
            return box;
        }
    }

    private Checkbox(final int x, final int y, final int maxWidth, final Component message, final Font font, final boolean selected, final OnValueChange onValueChange) {
        super(x, y, 0, 0, message);
        this.textWidget = new MultiLineTextWidget(message, font);
        this.textWidget.setMaxRows(2);
        this.width = adjustWidth(maxWidth, font);
        this.height = getAdjustedHeight(font);
        this.selected = selected;
        this.onValueChange = onValueChange;
    }

    public int adjustWidth(final int maxWidth, final Font font) {
        this.width = getAdjustedWidth(maxWidth, getMessage(), font);
        this.textWidget.setMaxWidth(this.width);
        return this.width;
    }

    private int getAdjustedWidth(final int maxWidth, final Component message, final Font font) {
        return Math.min(getDefaultWidth(message, font), maxWidth);
    }

    private int getAdjustedHeight(final Font font) {
        return Math.max(getBoxSize(font), this.textWidget.getHeight());
    }

    private static int getDefaultWidth(final Component message, final Font font) {
        return getBoxSize(font) + 4 + font.width(message);
    }

    private boolean overflowsRowLimit(final Font font) {
        return font.getSplitter().splitLines(this.textWidget.getMessage(), this.width, Style.EMPTY).size() > 2;
    }

    public static Builder builder(final Component message, final Font font) {
        return new Builder(message, font);
    }

    public static int getBoxSize(final Font font) {
        Objects.requireNonNull(font);
        return 9 + 8;
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    public void onPress(final InputWithModifiers input) {
        this.selected = !this.selected;
        this.onValueChange.onValueChange(this, this.selected);
    }

    public boolean selected() {
        return this.selected;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, createNarrationMessage());
        if (this.active) {
            if (isFocused()) {
                output.add(NarratedElementType.USAGE, Component.translatable(this.selected ? "narration.checkbox.usage.focused.uncheck" : "narration.checkbox.usage.focused.check"));
            } else {
                output.add(NarratedElementType.USAGE, Component.translatable(this.selected ? "narration.checkbox.usage.hovered.uncheck" : "narration.checkbox.usage.hovered.check"));
            }
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractButton
    public void extractContents(final GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        int boxSize = getBoxSize(font);
        graphics.blitSprite(GuiPipeline.TEXTURED, SPRITES.get(this.selected, isHighlighted()), getX(), getY(), boxSize, boxSize, ARGB.white(this.alpha));
        int textX = getX() + boxSize + 4;
        int textY = (getY() + (boxSize / 2)) - (this.textWidget.getHeight() / 2);
        this.textWidget.setPosition(textX, textY);
        this.textWidget.visitLines(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.notClickable(isHovered())));
    }
}
