package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/EditBox.class */
public class EditBox extends AbstractWidget {
    public static final int BACKWARDS = -1;
    public static final int FORWARDS = 1;
    public static final int DEFAULT_TEXT_COLOR = -2039584;
    private final Font font;
    private String value;
    private int maxLength;
    private int maxWidth;
    private boolean bordered;
    private boolean canLoseFocus;
    private boolean isEditable;
    private boolean centered;
    private boolean textShadow;
    private boolean invertHighlightedTextColor;
    private boolean canChangeValue;
    private int displayPos;
    private int cursorPos;
    private int highlightPos;
    private int textColor;
    private int textColorUneditable;
    private String suggestion;
    private Consumer<String> responder;
    private final List<TextFormatter> formatters;
    private Component hint;
    private IMEPreeditOverlay preeditOverlay;
    private long focusedTime;
    private int textX;
    private int textY;
    private static final WidgetSprites SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("widget/text_field"), Identifier.withDefaultNamespace("widget/text_field_highlighted"));
    public static final Style DEFAULT_HINT_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_GRAY);
    public static final Style SEARCH_HINT_STYLE = Style.EMPTY.applyFormats(ChatFormatting.GRAY, ChatFormatting.ITALIC);

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/EditBox$TextFormatter.class */
    public interface TextFormatter {
        FormattedCharSequence format(final String text, final int offset);
    }

    public EditBox(final Font font, final Component narration) {
        this(font, 150, 20, narration);
    }

    public EditBox(final Font font, final int width, final int height, final Component narration) {
        this(font, 0, 0, width, height, narration);
    }

    public EditBox(final Font font, final int x, final int y, final int width, final int height, final Component narration) {
        this(font, x, y, width, height, null, narration);
    }

    public EditBox(final Font font, final int x, final int y, final int width, final int height, final EditBox oldBox, final Component narration) {
        super(x, y, width, height, narration);
        this.value = LocalTime.ROOT_LOCALE;
        this.maxLength = 32;
        this.maxWidth = Integer.MAX_VALUE;
        this.bordered = true;
        this.canLoseFocus = true;
        this.isEditable = true;
        this.centered = false;
        this.textShadow = true;
        this.invertHighlightedTextColor = true;
        this.canChangeValue = true;
        this.textColor = -2039584;
        this.textColorUneditable = -9408400;
        this.formatters = new ArrayList();
        this.focusedTime = Util.getMillis();
        this.font = font;
        if (oldBox != null) {
            setValue(oldBox.getValue());
        }
        updateTextPosition();
    }

    public void setResponder(final Consumer<String> responder) {
        this.responder = responder;
    }

    public void addFormatter(final TextFormatter formatter) {
        this.formatters.add(formatter);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public MutableComponent createNarrationMessage() {
        Component message = getMessage();
        return Component.translatable("gui.narrate.editBox", message, this.value);
    }

    public void setValue(final String value) {
        this.value = value;
        if (value.length() > this.maxLength) {
            this.value = value.substring(0, this.maxLength);
        }
        moveCursorToEnd(false);
        setHighlightPos(this.cursorPos);
        onValueChange(value);
    }

    private boolean canChangeValueTo(final String newValue) {
        int newWidth;
        return this.font == null || (newWidth = this.font.width(newValue)) <= this.maxWidth || newWidth <= this.font.width(this.value);
    }

    public String getValue() {
        return this.value;
    }

    public String getHighlighted() {
        int start = Math.min(this.cursorPos, this.highlightPos);
        int end = Math.max(this.cursorPos, this.highlightPos);
        return this.value.substring(start, end);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
    public void setX(final int x) {
        super.setX(x);
        updateTextPosition();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
    public void setY(final int y) {
        super.setY(y);
        updateTextPosition();
    }

    public void insertText(final String input) {
        int start = Math.min(this.cursorPos, this.highlightPos);
        int end = Math.max(this.cursorPos, this.highlightPos);
        int maxInsertionLength = (this.maxLength - this.value.length()) - (start - end);
        if (maxInsertionLength <= 0) {
            return;
        }
        String text = StringUtil.filterText(input);
        int insertionLength = text.length();
        if (maxInsertionLength < insertionLength) {
            if (Character.isHighSurrogate(text.charAt(maxInsertionLength - 1))) {
                maxInsertionLength--;
            }
            text = text.substring(0, maxInsertionLength);
            insertionLength = maxInsertionLength;
        }
        String newValue = new StringBuilder(this.value).replace(start, end, text).toString();
        if (canChangeValueTo(newValue)) {
            this.value = newValue;
            setCursorPosition(start + insertionLength);
            setHighlightPos(this.cursorPos);
            onValueChange(this.value);
        }
    }

    private void onValueChange(final String value) {
        if (this.responder != null) {
            this.responder.accept(value);
        }
        updateTextPosition();
    }

    private void deleteText(final int dir, final boolean wholeWord) {
        if (wholeWord) {
            deleteWords(dir);
        } else {
            deleteChars(dir);
        }
    }

    public void deleteWords(final int dir) {
        if (this.value.isEmpty()) {
            return;
        }
        if (this.highlightPos != this.cursorPos) {
            insertText(LocalTime.ROOT_LOCALE);
        } else {
            deleteCharsToPos(getWordPosition(dir));
        }
    }

    public void deleteChars(final int dir) {
        deleteCharsToPos(getCursorPos(dir));
    }

    public void deleteCharsToPos(final int pos) {
        if (this.value.isEmpty()) {
            return;
        }
        if (this.highlightPos != this.cursorPos) {
            insertText(LocalTime.ROOT_LOCALE);
            return;
        }
        int start = Math.min(pos, this.cursorPos);
        int end = Math.max(pos, this.cursorPos);
        if (start == end) {
            return;
        }
        this.value = new StringBuilder(this.value).delete(start, end).toString();
        setCursorPosition(start);
        onValueChange(this.value);
        moveCursorTo(start, false);
    }

    public int getWordPosition(final int dir) {
        return getWordPosition(dir, getCursorPosition());
    }

    private int getWordPosition(final int dir, final int from) {
        return getWordPosition(dir, from, true);
    }

    private int getWordPosition(final int dir, final int from, final boolean stripSpaces) {
        int result = from;
        boolean reverse = dir < 0;
        int abs = Math.abs(dir);
        for (int i = 0; i < abs; i++) {
            if (reverse) {
                while (stripSpaces && result > 0 && this.value.charAt(result - 1) == ' ') {
                    result--;
                }
                while (result > 0 && this.value.charAt(result - 1) != ' ') {
                    result--;
                }
            } else {
                int length = this.value.length();
                result = this.value.indexOf(32, result);
                if (result == -1) {
                    result = length;
                } else {
                    while (stripSpaces && result < length && this.value.charAt(result) == ' ') {
                        result++;
                    }
                }
            }
        }
        return result;
    }

    public void moveCursor(final int dir, final boolean hasShiftDown) {
        moveCursorTo(getCursorPos(dir), hasShiftDown);
    }

    private int getCursorPos(final int dir) {
        return Util.offsetByCodepoints(this.value, this.cursorPos, dir);
    }

    public void moveCursorTo(final int dir, final boolean extendSelection) {
        setCursorPosition(dir);
        if (!extendSelection) {
            setHighlightPos(this.cursorPos);
        }
        updateTextPosition();
    }

    public void setCursorPosition(final int pos) {
        this.cursorPos = Math.clamp(pos, 0, this.value.length());
        scrollTo(this.cursorPos);
    }

    public void moveCursorToStart(final boolean hasShiftDown) {
        moveCursorTo(0, hasShiftDown);
    }

    public void moveCursorToEnd(final boolean hasShiftDown) {
        moveCursorTo(this.value.length(), hasShiftDown);
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (!isActive() || !isFocused()) {
            return false;
        }
        if (!isInEditMode()) {
            if (event.isSelection()) {
                setCanChangeValue(true);
                return true;
            }
            return false;
        }
        switch (event.shortcutKey()) {
            case 8:
                if (this.isEditable) {
                    deleteText(-1, event.hasControlDownWithQuirk());
                    return true;
                }
                return true;
            case 127:
                if (this.isEditable) {
                    deleteText(1, event.hasControlDownWithQuirk());
                    return true;
                }
                return true;
            case InputConstants.KEYCODE_HOME /* 1073741898 */:
                moveCursorToStart(event.hasShiftDown());
                return true;
            case InputConstants.KEYCODE_END /* 1073741901 */:
                moveCursorToEnd(event.hasShiftDown());
                return true;
            case InputConstants.KEYCODE_RIGHT /* 1073741903 */:
                if (event.hasControlDownWithQuirk()) {
                    moveCursorTo(getWordPosition(1), event.hasShiftDown());
                    return true;
                }
                moveCursor(1, event.hasShiftDown());
                return true;
            case InputConstants.KEYCODE_LEFT /* 1073741904 */:
                if (event.hasControlDownWithQuirk()) {
                    moveCursorTo(getWordPosition(-1), event.hasShiftDown());
                    return true;
                }
                moveCursor(-1, event.hasShiftDown());
                return true;
            default:
                if (event.isSelectAll()) {
                    moveCursorToEnd(false);
                    setHighlightPos(0);
                    return true;
                } else if (event.isCopy()) {
                    Minecraft.getInstance().keyboardHandler.setClipboard(getHighlighted());
                    return true;
                } else if (event.isPaste()) {
                    if (isEditable()) {
                        insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
                        return true;
                    }
                    return true;
                } else if (event.isCut()) {
                    Minecraft.getInstance().keyboardHandler.setClipboard(getHighlighted());
                    if (isEditable()) {
                        insertText(LocalTime.ROOT_LOCALE);
                        return true;
                    }
                    return true;
                } else {
                    return false;
                }
        }
    }

    public boolean canConsumeInput() {
        return isActive() && isFocused() && isEditable();
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean capturesInput() {
        return canConsumeInput() && isInEditMode();
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean charTyped(final CharacterEvent event) {
        if (canConsumeInput() && isInEditMode() && event.isAllowedChatCharacter()) {
            if (this.isEditable) {
                insertText(event.codepointAsString());
                return true;
            }
            return true;
        }
        return false;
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

    private int findClickedPositionInText(final MouseButtonEvent event) {
        int positionInText = Math.min(Mth.floor(event.x()) - this.textX, getInnerWidth());
        String displayed = this.value.substring(this.displayPos);
        return this.displayPos + this.font.plainSubstrByWidth(displayed, positionInText).length();
    }

    private void selectWord(final MouseButtonEvent event) {
        int clickedPosition = findClickedPositionInText(event);
        int wordStart = getWordPosition(-1, clickedPosition);
        int wordEnd = getWordPosition(1, clickedPosition);
        moveCursorTo(wordStart, false);
        moveCursorTo(wordEnd, true);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        setCanChangeValue(true);
        if (doubleClick) {
            selectWord(event);
        } else {
            moveCursorTo(findClickedPositionInText(event), event.hasShiftDown());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void onDrag(final MouseButtonEvent event, final double dx, final double dy) {
        moveCursorTo(findClickedPositionInText(event), true);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void playDownSound(final SoundManager soundManager) {
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        if (!isVisible()) {
            return;
        }
        if (isBordered()) {
            Identifier sprite = SPRITES.get(isActive(), isInEditMode() || isHighlighted());
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, getX(), getY(), getWidth(), getHeight());
        }
        int color = this.isEditable ? this.textColor : this.textColorUneditable;
        int relCursorPos = this.cursorPos - this.displayPos;
        String displayed = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), getInnerWidth());
        boolean cursorOnScreen = relCursorPos >= 0 && relCursorPos <= displayed.length();
        boolean showCursor = isInEditMode() && TextCursorUtils.isCursorVisible(Util.getMillis() - this.focusedTime) && cursorOnScreen;
        int drawX = this.textX;
        int relHighlightPos = Math.clamp(this.highlightPos - this.displayPos, 0, displayed.length());
        if (!displayed.isEmpty()) {
            String half = cursorOnScreen ? displayed.substring(0, relCursorPos) : displayed;
            FormattedCharSequence charSequence = applyFormat(half, this.displayPos);
            graphics.text(this.font, charSequence, drawX, this.textY, color, this.textShadow);
            drawX += this.font.width(charSequence) + 1;
        }
        boolean insert = this.cursorPos < this.value.length() || this.value.length() >= getMaxLength();
        int cursorX = drawX;
        if (!cursorOnScreen) {
            cursorX = relCursorPos > 0 ? this.textX + this.width : this.textX;
        } else if (insert) {
            cursorX--;
            drawX--;
        }
        if (!displayed.isEmpty() && cursorOnScreen && relCursorPos < displayed.length()) {
            graphics.text(this.font, applyFormat(displayed.substring(relCursorPos), this.cursorPos), drawX, this.textY, color, this.textShadow);
        }
        if (this.hint != null && displayed.isEmpty() && !isInEditMode()) {
            graphics.text(this.font, this.hint, drawX, this.textY, color);
        }
        if (!insert && this.suggestion != null) {
            graphics.text(this.font, this.suggestion, cursorX - 1, this.textY, CommonColors.GRAY, this.textShadow);
        }
        if (relHighlightPos != relCursorPos) {
            int highlightX = this.textX + this.font.width(displayed.substring(0, relHighlightPos));
            int min = Math.min(highlightX - 1, getX() + this.width);
            Objects.requireNonNull(this.font);
            graphics.textHighlight(Math.min(cursorX, getX() + this.width), this.textY - 1, min, this.textY + 1 + 9, this.invertHighlightedTextColor);
        }
        if (showCursor) {
            if (insert) {
                int i = this.textY;
                Objects.requireNonNull(this.font);
                TextCursorUtils.extractInsertCursor(graphics, cursorX, i, color, 9 + 1);
            } else {
                TextCursorUtils.extractAppendCursor(graphics, this.font, cursorX, this.textY, color, this.textShadow);
            }
        }
        if (isHovered()) {
            graphics.requestCursor(isEditable() ? CursorTypes.IBEAM : CursorTypes.NOT_ALLOWED);
        }
        if (this.preeditOverlay == null) {
            if (canConsumeInput()) {
                int i2 = this.textY;
                Objects.requireNonNull(this.font);
                Minecraft.getInstance().textInputManager().setTextInputArea(cursorX, this.textY, cursorX + 1, i2 + 9 + 1);
                return;
            }
            return;
        }
        this.preeditOverlay.updateInputPosition(cursorX, this.textY);
        graphics.setPreeditOverlay(this.preeditOverlay);
    }

    private FormattedCharSequence applyFormat(final String text, final int offset) {
        for (TextFormatter formatter : this.formatters) {
            FormattedCharSequence formattedCharSequence = formatter.format(text, offset);
            if (formattedCharSequence != null) {
                return formattedCharSequence;
            }
        }
        return FormattedCharSequence.forward(text, Style.EMPTY);
    }

    private void updateTextPosition() {
        if (this.font == null) {
            return;
        }
        String displayed = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), getInnerWidth());
        this.textX = getX() + (isCentered() ? (getWidth() - this.font.width(displayed)) / 2 : this.bordered ? 4 : 0);
        this.textY = this.bordered ? getY() + ((this.height - 8) / 2) : getY();
    }

    public void setMaxLength(final int maxLength) {
        this.maxLength = maxLength;
        if (this.value.length() > maxLength) {
            this.value = this.value.substring(0, maxLength);
            onValueChange(this.value);
        }
    }

    public void setMaxWidth(final int maxWidth) {
        this.maxWidth = maxWidth;
    }

    private int getMaxLength() {
        return this.maxLength;
    }

    public int getCursorPosition() {
        return this.cursorPos;
    }

    public boolean isBordered() {
        return this.bordered;
    }

    public void setBordered(final boolean bordered) {
        this.bordered = bordered;
        updateTextPosition();
    }

    public void setTextColor(final int textColor) {
        this.textColor = textColor;
    }

    public void setTextColorUneditable(final int textColorUneditable) {
        this.textColorUneditable = textColorUneditable;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public void setFocused(final boolean focused) {
        if (!this.canLoseFocus && !focused) {
            return;
        }
        super.setFocused(focused);
        if (focused) {
            this.focusedTime = Util.getMillis();
        } else {
            this.canChangeValue = true;
        }
        updateTextInput();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        ComponentPath path = super.nextFocusPath(navigationEvent);
        if (path != null && !isFocused()) {
            this.canChangeValue = !(navigationEvent instanceof FocusNavigationEvent.ArrowNavigation);
        }
        return path;
    }

    private boolean isInEditMode() {
        return isFocused() && this.canChangeValue;
    }

    public void setCanChangeValue(final boolean canChangeValue) {
        if (isFocused() && this.canChangeValue != canChangeValue) {
            this.canChangeValue = canChangeValue;
            updateTextInput();
        }
    }

    private void updateTextInput() {
        if (isEditable()) {
            Minecraft.getInstance().onTextInputFocusChange(this, isInEditMode());
        }
    }

    private boolean isEditable() {
        return this.isEditable;
    }

    public void setEditable(final boolean isEditable) {
        if (isFocused()) {
            Minecraft.getInstance().onTextInputFocusChange(this, isEditable && isInEditMode());
        }
        this.isEditable = isEditable;
    }

    private boolean isCentered() {
        return this.centered;
    }

    public void setCentered(final boolean centered) {
        this.centered = centered;
        updateTextPosition();
    }

    public void setTextShadow(final boolean textShadow) {
        this.textShadow = textShadow;
    }

    public void setInvertHighlightedTextColor(final boolean invertHighlightedTextColor) {
        this.invertHighlightedTextColor = invertHighlightedTextColor;
    }

    public int getInnerWidth() {
        return isBordered() ? this.width - 8 : this.width;
    }

    public void setHighlightPos(final int pos) {
        this.highlightPos = Math.clamp(pos, 0, this.value.length());
        scrollTo(this.highlightPos);
    }

    private void scrollTo(final int pos) {
        if (this.font == null) {
            return;
        }
        this.displayPos = Math.min(this.displayPos, this.value.length());
        int innerWidth = getInnerWidth();
        String displayed = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), innerWidth);
        int lastPos = displayed.length() + this.displayPos;
        if (pos == this.displayPos) {
            this.displayPos -= this.font.plainSubstrByWidth(this.value, innerWidth, true).length();
        }
        if (pos > lastPos) {
            this.displayPos += pos - lastPos;
        } else if (pos <= this.displayPos) {
            this.displayPos -= this.displayPos - pos;
        }
        this.displayPos = Math.clamp(this.displayPos, 0, this.value.length());
    }

    public void setCanLoseFocus(final boolean canLoseFocus) {
        this.canLoseFocus = canLoseFocus;
    }

    public void setSuggestion(final String suggestion) {
        this.suggestion = suggestion;
    }

    public int getScreenX(final int charIndex) {
        if (charIndex > this.value.length()) {
            return getX();
        }
        return getX() + this.font.width(this.value.substring(0, charIndex));
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, createNarrationMessage());
    }

    public void setHint(final Component hint) {
        boolean hasNoStyle = hint.getStyle().equals(Style.EMPTY);
        this.hint = hasNoStyle ? hint.copy().withStyle(DEFAULT_HINT_STYLE) : hint;
    }
}
