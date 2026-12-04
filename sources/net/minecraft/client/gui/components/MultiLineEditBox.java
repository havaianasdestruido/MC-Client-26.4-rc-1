package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/MultiLineEditBox.class */
public class MultiLineEditBox extends AbstractTextAreaWidget {
    private static final int CURSOR_COLOR = -3092272;
    private static final int PLACEHOLDER_TEXT_COLOR = ARGB.color(204, -2039584);
    private final Font font;
    private final Component placeholder;
    private final MultilineTextField textField;
    private int textColor;
    private final boolean textShadow;
    private final int cursorColor;
    private IMEPreeditOverlay preeditOverlay;
    private long focusedTime;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    private MultiLineEditBox(final Font font, final int x, final int y, final int width, final int height, final Component placeholder, final Component narration, final int textColor, final boolean textShadow, final int cursorColor, final boolean showBackground, final boolean showDecorations) {
        super(x, y, width, height, narration, AbstractScrollArea.defaultSettings((int) (9.0d / 2.0d)), showBackground, showDecorations);
        Objects.requireNonNull(font);
        this.focusedTime = Util.getMillis();
        this.font = font;
        this.textShadow = textShadow;
        this.textColor = textColor;
        this.cursorColor = cursorColor;
        this.placeholder = placeholder;
        this.textField = new MultilineTextField(font, width - totalInnerPadding());
        this.textField.setCursorListener(this::scrollToCursor);
    }

    public void setCharacterLimit(final int characterLimit) {
        this.textField.setCharacterLimit(characterLimit);
    }

    public void setLineLimit(final int lineLimit) {
        this.textField.setLineLimit(lineLimit);
    }

    public void setValueListener(final Consumer<String> valueListener) {
        this.textField.setValueListener(valueListener);
    }

    public void setValue(final String value) {
        setValue(value, false);
    }

    public void setValue(final String value, final boolean allowOverflowLineLimit) {
        this.textField.setValue(value, allowOverflowLineLimit);
    }

    public String getValue() {
        return this.textField.value();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, Component.translatable("gui.narrate.editBox", getMessage(), getValue()));
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        if (doubleClick) {
            this.textField.selectWordAtCursor();
            return;
        }
        this.textField.setSelecting(event.hasShiftDown());
        seekCursorScreen(event.x(), event.y());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onDrag(final MouseButtonEvent event, final double dx, final double dy) {
        this.textField.setSelecting(true);
        seekCursorScreen(event.x(), event.y());
        this.textField.setSelecting(event.hasShiftDown());
    }

    @Override // net.minecraft.client.gui.components.AbstractTextAreaWidget, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        return this.textField.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean charTyped(final CharacterEvent event) {
        if (!isVisible() || !isFocused() || !event.isAllowedChatCharacter()) {
            return false;
        }
        this.textField.insertText(event.codepointAsString());
        return true;
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean capturesInput() {
        return this.visible && isFocused();
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean preeditUpdated(final PreeditEvent event) {
        IMEPreeditOverlay iMEPreeditOverlay;
        if (event != null) {
            Font font = this.font;
            Objects.requireNonNull(this.font);
            iMEPreeditOverlay = new IMEPreeditOverlay(event, font, 9 + 1);
        } else {
            iMEPreeditOverlay = null;
        }
        this.preeditOverlay = iMEPreeditOverlay;
        return true;
    }

    @Override // net.minecraft.client.gui.components.AbstractTextAreaWidget
    protected void extractContents(final GuiGraphicsExtractor graphics) {
        int drawEnd;
        String value = this.textField.value();
        if (value.isEmpty() && !isFocused()) {
            graphics.textWithWordWrap(this.font, this.placeholder, getInnerLeft(), getInnerTop(), this.width - totalInnerPadding(), PLACEHOLDER_TEXT_COLOR);
            return;
        }
        int cursor = this.textField.cursor();
        boolean showCursor = isFocused() && TextCursorUtils.isCursorVisible(Util.getMillis() - this.focusedTime);
        boolean needsValidCursorPos = capturesInput();
        boolean insertCursor = cursor < value.length();
        int cursorX = 0;
        int cursorY = 0;
        int drawTop = getInnerTop();
        int innerLeft = getInnerLeft();
        boolean hasDrawnCursor = false;
        for (MultilineTextField.StringView lineView : this.textField.iterateLines()) {
            Objects.requireNonNull(this.font);
            boolean lineWithinVisibleBounds = withinContentAreaTopBottom(drawTop, drawTop + 9);
            if (!hasDrawnCursor && ((needsValidCursorPos || showCursor) && insertCursor && cursor >= lineView.beginIndex() && cursor <= lineView.endIndex())) {
                String textBeforeCursor = value.substring(lineView.beginIndex(), cursor);
                int textBeforeCursorPosRight = innerLeft + this.font.width(textBeforeCursor);
                cursorX = textBeforeCursorPosRight;
                cursorY = drawTop;
                if (lineWithinVisibleBounds) {
                    String textAfterCursor = value.substring(cursor, lineView.endIndex());
                    graphics.text(this.font, textBeforeCursor, innerLeft, drawTop, this.textColor, this.textShadow);
                    graphics.text(this.font, textAfterCursor, textBeforeCursorPosRight, drawTop, this.textColor, this.textShadow);
                    if (showCursor) {
                        int i = this.cursorColor;
                        Objects.requireNonNull(this.font);
                        TextCursorUtils.extractInsertCursor(graphics, cursorX, cursorY, i, 9 + 1);
                    }
                }
                hasDrawnCursor = true;
            } else {
                String substring = value.substring(lineView.beginIndex(), lineView.endIndex());
                if (lineWithinVisibleBounds) {
                    graphics.text(this.font, substring, innerLeft, drawTop, this.textColor, this.textShadow);
                }
                if ((needsValidCursorPos || showCursor) && !insertCursor) {
                    cursorX = innerLeft + this.font.width(substring);
                    cursorY = drawTop;
                }
            }
            Objects.requireNonNull(this.font);
            drawTop += 9;
        }
        if (showCursor && !insertCursor) {
            Objects.requireNonNull(this.font);
            if (withinContentAreaTopBottom(cursorY, cursorY + 9)) {
                TextCursorUtils.extractAppendCursor(graphics, this.font, cursorX, cursorY, this.cursorColor, this.textShadow);
            }
        }
        if (this.textField.hasSelection()) {
            MultilineTextField.StringView selection = this.textField.getSelected();
            int drawX = getInnerLeft();
            int drawTop2 = getInnerTop();
            for (MultilineTextField.StringView lineView2 : this.textField.iterateLines()) {
                if (selection.beginIndex() > lineView2.endIndex()) {
                    Objects.requireNonNull(this.font);
                    drawTop2 += 9;
                } else if (lineView2.beginIndex() > selection.endIndex()) {
                    break;
                } else {
                    Objects.requireNonNull(this.font);
                    if (withinContentAreaTopBottom(drawTop2, drawTop2 + 9)) {
                        int drawBegin = this.font.width(value.substring(lineView2.beginIndex(), Math.max(selection.beginIndex(), lineView2.beginIndex())));
                        if (selection.endIndex() > lineView2.endIndex()) {
                            drawEnd = this.width - innerPadding();
                        } else {
                            drawEnd = this.font.width(value.substring(lineView2.beginIndex(), selection.endIndex()));
                        }
                        Objects.requireNonNull(this.font);
                        graphics.textHighlight(drawX + drawBegin, drawTop2, drawX + drawEnd, drawTop2 + 9, true);
                    }
                    Objects.requireNonNull(this.font);
                    drawTop2 += 9;
                }
            }
        }
        if (isHovered()) {
            graphics.requestCursor(CursorTypes.IBEAM);
        }
        if (this.preeditOverlay == null) {
            if (capturesInput()) {
                Objects.requireNonNull(this.font);
                Minecraft.getInstance().textInputManager().setTextInputArea(cursorX, cursorY, cursorX + 1, cursorY + 9 + 1);
                return;
            }
            return;
        }
        this.preeditOverlay.updateInputPosition(cursorX, cursorY);
        graphics.setPreeditOverlay(this.preeditOverlay);
    }

    @Override // net.minecraft.client.gui.components.AbstractTextAreaWidget
    protected void extractDecorations(final GuiGraphicsExtractor graphics) {
        super.extractDecorations(graphics);
        if (this.textField.hasCharacterLimit()) {
            int characterLimit = this.textField.characterLimit();
            Component countText = Component.translatable("gui.multiLineEditBox.character_limit", Integer.valueOf(this.textField.value().length()), Integer.valueOf(characterLimit));
            graphics.text(this.font, countText, (getX() + this.width) - this.font.width(countText), getY() + this.height + 4, CommonColors.LIGHT_GRAY);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractTextAreaWidget
    public int getInnerHeight() {
        Objects.requireNonNull(this.font);
        return 9 * this.textField.getLineCount();
    }

    private void scrollToCursor() {
        double scrollAmount = scrollAmount();
        MultilineTextField multilineTextField = this.textField;
        Objects.requireNonNull(this.font);
        MultilineTextField.StringView firstFullyVisibleLine = multilineTextField.getLineView((int) (scrollAmount / 9.0d));
        if (this.textField.cursor() <= firstFullyVisibleLine.beginIndex()) {
            int lineAtCursor = this.textField.getLineAtCursor();
            Objects.requireNonNull(this.font);
            scrollAmount = lineAtCursor * 9;
        } else {
            Objects.requireNonNull(this.font);
            MultilineTextField.StringView lastFullyVisibleLine = this.textField.getLineView(((int) ((scrollAmount + this.height) / 9.0d)) - 1);
            if (this.textField.cursor() > lastFullyVisibleLine.endIndex()) {
                int lineAtCursor2 = this.textField.getLineAtCursor();
                Objects.requireNonNull(this.font);
                int i = (lineAtCursor2 * 9) - this.height;
                Objects.requireNonNull(this.font);
                scrollAmount = i + 9 + totalInnerPadding();
            }
        }
        setScrollAmount(scrollAmount);
    }

    private void seekCursorScreen(final double x, final double y) {
        double mouseX = (x - getX()) - innerPadding();
        double mouseY = ((y - getY()) - innerPadding()) + scrollAmount();
        this.textField.seekCursorToPoint(mouseX, mouseY);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public void setFocused(final boolean focused) {
        super.setFocused(focused);
        if (focused) {
            this.focusedTime = Util.getMillis();
        }
        Minecraft.getInstance().onTextInputFocusChange(this, focused);
    }

    public static Builder builder() {
        return new Builder();
    }

    public void setTextColor(final int color) {
        this.textColor = color;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/MultiLineEditBox$Builder.class */
    public static class Builder {
        private int x;
        private int y;
        private Component placeholder = CommonComponents.EMPTY;
        private int textColor = -2039584;
        private boolean textShadow = true;
        private int cursorColor = MultiLineEditBox.CURSOR_COLOR;
        private boolean showBackground = true;
        private boolean showDecorations = true;

        public Builder setX(final int x) {
            this.x = x;
            return this;
        }

        public Builder setY(final int y) {
            this.y = y;
            return this;
        }

        public Builder setPlaceholder(final Component placeholder) {
            this.placeholder = placeholder;
            return this;
        }

        public Builder setTextColor(final int textColor) {
            this.textColor = textColor;
            return this;
        }

        public Builder setTextShadow(final boolean textShadow) {
            this.textShadow = textShadow;
            return this;
        }

        public Builder setCursorColor(final int cursorColor) {
            this.cursorColor = cursorColor;
            return this;
        }

        public Builder setShowBackground(final boolean showBackground) {
            this.showBackground = showBackground;
            return this;
        }

        public Builder setShowDecorations(final boolean showDecorations) {
            this.showDecorations = showDecorations;
            return this;
        }

        public MultiLineEditBox build(final Font font, final int width, final int height, final Component narration) {
            return new MultiLineEditBox(font, this.x, this.y, width, height, this.placeholder, narration, this.textColor, this.textShadow, this.cursorColor, this.showBackground, this.showDecorations);
        }
    }
}
