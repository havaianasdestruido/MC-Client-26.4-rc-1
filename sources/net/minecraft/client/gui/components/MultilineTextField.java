package net.minecraft.client.gui.components;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.util.crypto.SigningCryptoUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/MultilineTextField.class */
public class MultilineTextField {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int NO_LIMIT = Integer.MAX_VALUE;
    private static final int LINE_SEEK_PIXEL_BIAS = 2;
    private final Font font;
    private String value;
    private int cursor;
    private int selectCursor;
    private boolean selecting;
    private final int width;
    private final List<StringView> displayLines = new ArrayList();
    private int characterLimit = Integer.MAX_VALUE;
    private int lineLimit = Integer.MAX_VALUE;
    private Consumer<String> valueListener = s -> {
    };
    private Runnable cursorListener = () -> {
    };

    public MultilineTextField(final Font font, final int width) {
        this.font = font;
        this.width = width;
        setValue(LocalTime.ROOT_LOCALE);
    }

    public int characterLimit() {
        return this.characterLimit;
    }

    public void setCharacterLimit(final int characterLimit) {
        if (characterLimit < 0) {
            throw new IllegalArgumentException("Character limit cannot be negative");
        }
        this.characterLimit = characterLimit;
    }

    public void setLineLimit(final int lineLimit) {
        if (lineLimit < 0) {
            throw new IllegalArgumentException("Character limit cannot be negative");
        }
        this.lineLimit = lineLimit;
    }

    public boolean hasCharacterLimit() {
        return this.characterLimit != Integer.MAX_VALUE;
    }

    public boolean hasLineLimit() {
        return this.lineLimit != Integer.MAX_VALUE;
    }

    public void setValueListener(final Consumer<String> valueListener) {
        this.valueListener = valueListener;
    }

    public void setCursorListener(final Runnable cursorListener) {
        this.cursorListener = cursorListener;
    }

    public void setValue(final String value) {
        setValue(value, false);
    }

    public void setValue(final String value, final boolean allowOverflowLineLimit) {
        String newValue = truncateFullText(value);
        if (!allowOverflowLineLimit && overflowsLineLimit(newValue)) {
            return;
        }
        this.value = newValue;
        this.cursor = this.value.length();
        this.selectCursor = this.cursor;
        onValueChange();
    }

    public String value() {
        return this.value;
    }

    public void insertText(final String input) {
        if (input.isEmpty() && !hasSelection()) {
            return;
        }
        String text = truncateInsertionText(StringUtil.filterText(input, true));
        StringView selected = getSelected();
        String newValue = new StringBuilder(this.value).replace(selected.beginIndex, selected.endIndex, text).toString();
        if (overflowsLineLimit(newValue)) {
            return;
        }
        this.value = newValue;
        this.cursor = selected.beginIndex + text.length();
        this.selectCursor = this.cursor;
        onValueChange();
    }

    public void deleteText(final int dir) {
        if (!hasSelection()) {
            this.selectCursor = Math.clamp(this.cursor + dir, 0, this.value.length());
        }
        insertText(LocalTime.ROOT_LOCALE);
    }

    public int cursor() {
        return this.cursor;
    }

    public void setSelecting(final boolean selecting) {
        this.selecting = selecting;
    }

    public StringView getSelected() {
        return new StringView(Math.min(this.selectCursor, this.cursor), Math.max(this.selectCursor, this.cursor));
    }

    public int getLineCount() {
        return this.displayLines.size();
    }

    public int getLineAtCursor() {
        for (int i = 0; i < this.displayLines.size(); i++) {
            StringView view = this.displayLines.get(i);
            if (this.cursor >= view.beginIndex && this.cursor <= view.endIndex) {
                return i;
            }
        }
        return -1;
    }

    public StringView getLineView(final int lineIndex) {
        return this.displayLines.get(Math.clamp(lineIndex, 0, this.displayLines.size() - 1));
    }

    public void seekCursor(final Whence whence, final int cursor) {
        switch (whence) {
            case ABSOLUTE:
                this.cursor = cursor;
                break;
            case RELATIVE:
                this.cursor += cursor;
                break;
            case END:
                this.cursor = this.value.length() + cursor;
                break;
        }
        this.cursor = Math.clamp(this.cursor, 0, this.value.length());
        this.cursorListener.run();
        if (!this.selecting) {
            this.selectCursor = this.cursor;
        }
    }

    public void seekCursorLine(final int lineOffset) {
        if (lineOffset == 0) {
            return;
        }
        int oldCursorLeft = this.font.width(this.value.substring(getCursorLineView().beginIndex, this.cursor)) + 2;
        StringView lineView = getCursorLineView(lineOffset);
        int newCursor = this.font.plainSubstrByWidth(this.value.substring(lineView.beginIndex, lineView.endIndex), oldCursorLeft).length();
        seekCursor(Whence.ABSOLUTE, lineView.beginIndex + newCursor);
    }

    public void seekCursorToPoint(final double x, final double y) {
        int left = Mth.floor(x);
        Objects.requireNonNull(this.font);
        int top = Mth.floor(y / 9.0d);
        StringView lineView = this.displayLines.get(Math.clamp(top, 0, this.displayLines.size() - 1));
        int clickedColumn = this.font.plainSubstrByWidth(this.value.substring(lineView.beginIndex, lineView.endIndex), left).length();
        seekCursor(Whence.ABSOLUTE, lineView.beginIndex + clickedColumn);
    }

    public void selectWordAtCursor() {
        StringView wordView = getPreviousWord();
        seekCursor(Whence.ABSOLUTE, wordView.beginIndex);
        setSelecting(true);
        seekCursor(Whence.ABSOLUTE, wordView.endIndex);
    }

    public boolean keyPressed(final KeyEvent event) {
        this.selecting = event.hasShiftDown();
        if (event.isSelectAll()) {
            this.cursor = this.value.length();
            this.selectCursor = 0;
            return true;
        } else if (event.isCopy()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(getSelectedText());
            return true;
        } else if (event.isPaste()) {
            insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
            return true;
        } else if (event.isCut()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(getSelectedText());
            insertText(LocalTime.ROOT_LOCALE);
            return true;
        } else {
            switch (event.shortcutKey()) {
                case 8:
                    if (event.hasControlDownWithQuirk()) {
                        StringView wordView = getPreviousWord();
                        deleteText(wordView.beginIndex - this.cursor);
                        return true;
                    }
                    deleteText(-1);
                    return true;
                case 13:
                case InputConstants.KEYCODE_NUMPADENTER /* 1073741912 */:
                    insertText(SigningCryptoUtils.MIME_LINE_SEPARATOR);
                    return true;
                case 127:
                    if (event.hasControlDownWithQuirk()) {
                        StringView wordView2 = getNextWord();
                        deleteText(wordView2.beginIndex - this.cursor);
                        return true;
                    }
                    deleteText(1);
                    return true;
                case InputConstants.KEYCODE_HOME /* 1073741898 */:
                    if (event.hasControlDownWithQuirk()) {
                        seekCursor(Whence.ABSOLUTE, 0);
                        return true;
                    }
                    seekCursor(Whence.ABSOLUTE, getCursorLineView().beginIndex);
                    return true;
                case InputConstants.KEYCODE_PAGEUP /* 1073741899 */:
                    seekCursor(Whence.ABSOLUTE, 0);
                    return true;
                case InputConstants.KEYCODE_END /* 1073741901 */:
                    if (event.hasControlDownWithQuirk()) {
                        seekCursor(Whence.END, 0);
                        return true;
                    }
                    seekCursor(Whence.ABSOLUTE, getCursorLineView().endIndex);
                    return true;
                case InputConstants.KEYCODE_PAGEDOWN /* 1073741902 */:
                    seekCursor(Whence.END, 0);
                    return true;
                case InputConstants.KEYCODE_RIGHT /* 1073741903 */:
                    if (event.hasControlDownWithQuirk()) {
                        StringView wordView3 = getNextWord();
                        seekCursor(Whence.ABSOLUTE, wordView3.beginIndex);
                        return true;
                    }
                    seekCursor(Whence.RELATIVE, 1);
                    return true;
                case InputConstants.KEYCODE_LEFT /* 1073741904 */:
                    if (event.hasControlDownWithQuirk()) {
                        StringView wordView4 = getPreviousWord();
                        seekCursor(Whence.ABSOLUTE, wordView4.beginIndex);
                        return true;
                    }
                    seekCursor(Whence.RELATIVE, -1);
                    return true;
                case 1073741905:
                    if (!event.hasControlDownWithQuirk()) {
                        seekCursorLine(1);
                        return true;
                    }
                    return true;
                case 1073741906:
                    if (!event.hasControlDownWithQuirk()) {
                        seekCursorLine(-1);
                        return true;
                    }
                    return true;
                default:
                    return false;
            }
        }
    }

    public Iterable<StringView> iterateLines() {
        return this.displayLines;
    }

    public boolean hasSelection() {
        return this.selectCursor != this.cursor;
    }

    @VisibleForTesting
    public String getSelectedText() {
        StringView selected = getSelected();
        return this.value.substring(selected.beginIndex, selected.endIndex);
    }

    private StringView getCursorLineView() {
        return getCursorLineView(0);
    }

    private StringView getCursorLineView(final int lineOffset) {
        int lineIndex = getLineAtCursor();
        if (lineIndex < 0) {
            LOGGER.error("Cursor is not within text (cursor = {}, length = {})", Integer.valueOf(this.cursor), Integer.valueOf(this.value.length()));
            return (StringView) this.displayLines.getLast();
        }
        return this.displayLines.get(Math.clamp(lineIndex + lineOffset, 0, this.displayLines.size() - 1));
    }

    @VisibleForTesting
    public StringView getPreviousWord() {
        if (this.value.isEmpty()) {
            return StringView.EMPTY;
        }
        int startPosition = Math.clamp(this.cursor, 0, this.value.length() - 1);
        while (startPosition > 0 && Character.isWhitespace(this.value.charAt(startPosition - 1))) {
            startPosition--;
        }
        while (startPosition > 0 && !Character.isWhitespace(this.value.charAt(startPosition - 1))) {
            startPosition--;
        }
        return new StringView(startPosition, getWordEndPosition(startPosition));
    }

    @VisibleForTesting
    public StringView getNextWord() {
        if (this.value.isEmpty()) {
            return StringView.EMPTY;
        }
        int startPosition = Math.clamp(this.cursor, 0, this.value.length() - 1);
        while (startPosition < this.value.length() && !Character.isWhitespace(this.value.charAt(startPosition))) {
            startPosition++;
        }
        while (startPosition < this.value.length() && Character.isWhitespace(this.value.charAt(startPosition))) {
            startPosition++;
        }
        return new StringView(startPosition, getWordEndPosition(startPosition));
    }

    private int getWordEndPosition(final int from) {
        int end = from;
        while (end < this.value.length() && !Character.isWhitespace(this.value.charAt(end))) {
            end++;
        }
        return end;
    }

    private void onValueChange() {
        reflowDisplayLines();
        this.valueListener.accept(this.value);
        this.cursorListener.run();
    }

    private void reflowDisplayLines() {
        this.displayLines.clear();
        if (this.value.isEmpty()) {
            this.displayLines.add(StringView.EMPTY);
            return;
        }
        this.font.getSplitter().splitLines(this.value, this.width, Style.EMPTY, false, style, start, end -> {
            this.displayLines.add(new StringView(start, end));
        });
        if (this.value.charAt(this.value.length() - 1) == '\n') {
            this.displayLines.add(new StringView(this.value.length(), this.value.length()));
        }
    }

    private String truncateFullText(final String input) {
        if (hasCharacterLimit()) {
            return StringUtil.truncateStringIfNecessary(input, this.characterLimit, false);
        }
        return input;
    }

    private String truncateInsertionText(final String input) {
        String truncatedInput = input;
        if (hasCharacterLimit()) {
            int remainingCharacters = this.characterLimit - this.value.length();
            truncatedInput = StringUtil.truncateStringIfNecessary(input, remainingCharacters, false);
        }
        return truncatedInput;
    }

    private boolean overflowsLineLimit(final String newValue) {
        if (hasLineLimit()) {
            if (this.font.getSplitter().splitLines(newValue, this.width, Style.EMPTY).size() + (StringUtil.endsWithNewLine(newValue) ? 1 : 0) > this.lineLimit) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/MultilineTextField$StringView.class */
    public static final class StringView extends Record {
        private final int beginIndex;
        private final int endIndex;
        private static final StringView EMPTY = new StringView(0, 0);

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.MultilineTextField.StringView.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.MultilineTextField.StringView.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.MultilineTextField.StringView.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.MultilineTextField.StringView.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.MultilineTextField.StringView.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.MultilineTextField.StringView.equals(java.lang.Object):boolean");
        }

        protected StringView(int beginIndex, int endIndex) {
            this.beginIndex = beginIndex;
            this.endIndex = endIndex;
        }

        public int beginIndex() {
            return this.beginIndex;
        }

        public int endIndex() {
            return this.endIndex;
        }
    }
}
