package net.minecraft.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;

/* loaded from: client (1).jar:net/minecraft/client/StringSplitter.class */
public class StringSplitter {
    private final WidthProvider widthProvider;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/StringSplitter$LinePosConsumer.class */
    public interface LinePosConsumer {
        void accept(Style style, int start, int end);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/StringSplitter$WidthProvider.class */
    public interface WidthProvider {
        float getWidth(int codepoint, Style style);
    }

    public StringSplitter(final WidthProvider widthProvider) {
        this.widthProvider = widthProvider;
    }

    public float stringWidth(final String str) {
        if (str == null) {
            return 0.0f;
        }
        MutableFloat result = new MutableFloat();
        StringDecomposer.iterateFormatted(str, Style.EMPTY, i, style, codepoint -> {
            result.add(this.widthProvider.getWidth(codepoint, style));
            return true;
        });
        return result.floatValue();
    }

    public float stringWidth(final FormattedText text) {
        MutableFloat result = new MutableFloat();
        StringDecomposer.iterateFormatted(text, Style.EMPTY, i, style, codepoint -> {
            result.add(this.widthProvider.getWidth(codepoint, style));
            return true;
        });
        return result.floatValue();
    }

    public float stringWidth(final FormattedCharSequence text) {
        MutableFloat result = new MutableFloat();
        text.accept(i, style, codepoint -> {
            result.add(this.widthProvider.getWidth(codepoint, style));
            return true;
        });
        return result.floatValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/StringSplitter$WidthLimitedCharSink.class */
    public class WidthLimitedCharSink implements FormattedCharSink {
        private float maxWidth;
        private int position;
        final /* synthetic */ StringSplitter this$0;

        public WidthLimitedCharSink(final StringSplitter this$0, final float maxWidth) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.maxWidth = maxWidth;
        }

        @Override // net.minecraft.util.FormattedCharSink
        public boolean accept(final int position, final Style style, final int codepoint) {
            this.maxWidth -= this.this$0.widthProvider.getWidth(codepoint, style);
            if (this.maxWidth >= 0.0f) {
                this.position = position + Character.charCount(codepoint);
                return true;
            }
            return false;
        }

        public int getPosition() {
            return this.position;
        }

        public void resetPosition() {
            this.position = 0;
        }
    }

    public int plainIndexAtWidth(final String str, final int maxWidth, final Style style) {
        WidthLimitedCharSink output = new WidthLimitedCharSink(this, maxWidth);
        StringDecomposer.iterate(str, style, output);
        return output.getPosition();
    }

    public String plainHeadByWidth(final String str, final int maxWidth, final Style style) {
        return str.substring(0, plainIndexAtWidth(str, maxWidth, style));
    }

    public String plainTailByWidth(final String str, final int maxWidth, final Style style) {
        MutableFloat currentWidth = new MutableFloat();
        MutableInt result = new MutableInt(str.length());
        StringDecomposer.iterateBackwards(str, style, position, s, codepoint -> {
            float w = currentWidth.addAndGet(this.widthProvider.getWidth(codepoint, s));
            if (w > maxWidth) {
                return false;
            }
            result.setValue(position);
            return true;
        });
        return str.substring(result.intValue());
    }

    public FormattedText headByWidth(final FormattedText text, final int width, final Style initialStyle) {
        final WidthLimitedCharSink output = new WidthLimitedCharSink(this, width);
        return (FormattedText) text.visitUnbounded(new FormattedText.StyledContentConsumer<FormattedText>(this) { // from class: net.minecraft.client.StringSplitter.1
            private final ComponentCollector collector;
            private int count;

            {
                Objects.requireNonNull(this);
                this.collector = new ComponentCollector();
            }

            @Override // net.minecraft.network.chat.FormattedText.StyledContentConsumer
            public Optional<FormattedText> accept(final Style style, final String contents) {
                int i = this.count + 1;
                this.count = i;
                if (i > 65536) {
                    return Optional.of(this.collector.getResultOrEmpty());
                }
                output.resetPosition();
                if (!StringDecomposer.iterateFormatted(contents, style, output)) {
                    String partial = contents.substring(0, output.getPosition());
                    if (!partial.isEmpty()) {
                        this.collector.append(FormattedText.of(partial, style));
                    }
                    return Optional.of(this.collector.getResultOrEmpty());
                }
                if (!contents.isEmpty()) {
                    this.collector.append(FormattedText.of(contents, style));
                }
                return Optional.empty();
            }
        }, initialStyle).orElse(text);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/StringSplitter$LineBreakFinder.class */
    public class LineBreakFinder implements FormattedCharSink {
        private final float maxWidth;
        private int lineBreak;
        private Style lineBreakStyle;
        private int lineBreakCodepoint;
        private boolean hadNonZeroWidthChar;
        private float width;
        private int lastSpace;
        private Style lastSpaceStyle;
        private int offset;
        final /* synthetic */ StringSplitter this$0;

        public LineBreakFinder(final StringSplitter this$0, final float maxWidth) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.lineBreak = -1;
            this.lineBreakStyle = Style.EMPTY;
            this.lineBreakCodepoint = -1;
            this.lastSpace = -1;
            this.lastSpaceStyle = Style.EMPTY;
            this.maxWidth = Math.max(maxWidth, 1.0f);
        }

        public void resetForNewLine() {
            this.lineBreak = -1;
            this.lineBreakStyle = Style.EMPTY;
            this.lineBreakCodepoint = -1;
            this.hadNonZeroWidthChar = false;
            this.width = 0.0f;
            this.lastSpace = -1;
            this.lastSpaceStyle = Style.EMPTY;
            this.offset = 0;
        }

        @Override // net.minecraft.util.FormattedCharSink
        public boolean accept(final int position, final Style style, final int codepoint) {
            int adjustedPosition = position + this.offset;
            switch (codepoint) {
                case 10:
                    return lineBreakFound(adjustedPosition, 10, style);
                case 32:
                    this.lastSpace = adjustedPosition;
                    this.lastSpaceStyle = style;
                    break;
            }
            float charWidth = this.this$0.widthProvider.getWidth(codepoint, style);
            this.width += charWidth;
            if (this.hadNonZeroWidthChar && this.width > this.maxWidth) {
                if (this.lastSpace != -1) {
                    return lineBreakFound(this.lastSpace, 32, this.lastSpaceStyle);
                }
                return lineBreakFound(adjustedPosition, codepoint, style);
            }
            this.hadNonZeroWidthChar |= charWidth != 0.0f;
            return true;
        }

        private boolean lineBreakFound(final int index, final int codepoint, final Style style) {
            this.lineBreak = index;
            this.lineBreakCodepoint = codepoint;
            this.lineBreakStyle = style;
            return false;
        }

        public int getSplitPosition() {
            if (this.lineBreak == -1) {
                throw new IllegalStateException("No line break found");
            }
            return this.lineBreak;
        }

        public int getSplitCodepoint() {
            if (this.lineBreakCodepoint == -1) {
                throw new IllegalStateException("No line break found");
            }
            return this.lineBreakCodepoint;
        }

        public Style getSplitStyle() {
            return this.lineBreakStyle;
        }

        public void addToOffset(final int delta) {
            this.offset += delta;
        }
    }

    public int findLineBreak(final String input, final int max, final Style initialStyle) {
        LineBreakFinder finder = new LineBreakFinder(this, max);
        boolean reachedLineEnd = StringDecomposer.iterateFormatted(input, initialStyle, finder);
        return reachedLineEnd ? input.length() : finder.getSplitPosition();
    }

    public static int getWordPosition(final String text, final int dir, final int from, final boolean stripSpaces) {
        int result = from;
        boolean reverse = dir < 0;
        int abs = Math.abs(dir);
        for (int i = 0; i < abs; i++) {
            if (reverse) {
                while (stripSpaces && result > 0 && (text.charAt(result - 1) == ' ' || text.charAt(result - 1) == '\n')) {
                    result--;
                }
                while (result > 0 && text.charAt(result - 1) != ' ' && text.charAt(result - 1) != '\n') {
                    result--;
                }
            } else {
                int length = text.length();
                int index1 = text.indexOf(32, result);
                int index2 = text.indexOf(10, result);
                if (index1 == -1 && index2 == -1) {
                    result = -1;
                } else if (index1 != -1 && index2 != -1) {
                    result = Math.min(index1, index2);
                } else if (index1 != -1) {
                    result = index1;
                } else {
                    result = index2;
                }
                if (result == -1) {
                    result = length;
                } else {
                    while (stripSpaces && result < length && (text.charAt(result) == ' ' || text.charAt(result) == '\n')) {
                        result++;
                    }
                }
            }
        }
        return result;
    }

    public void splitLines(final String input, final int maxWidth, final Style initialStyle, final boolean includeAll, final LinePosConsumer output) {
        int start = 0;
        int size = input.length();
        Style workStyle = initialStyle;
        LineBreakFinder finder = new LineBreakFinder(this, maxWidth);
        while (start < size) {
            boolean endOfText = StringDecomposer.iterateFormatted(input, start, workStyle, initialStyle, finder);
            if (endOfText) {
                output.accept(workStyle, start, size);
                return;
            }
            int lineBreak = finder.getSplitPosition();
            int lineBreakCodepoint = finder.getSplitCodepoint();
            int adjustedBreak = (lineBreakCodepoint == 10 || lineBreakCodepoint == 32) ? lineBreak + 1 : lineBreak;
            output.accept(workStyle, start, includeAll ? adjustedBreak : lineBreak);
            start = adjustedBreak;
            workStyle = finder.getSplitStyle();
            finder.resetForNewLine();
        }
    }

    public List<FormattedText> splitLines(final String input, final int maxWidth, final Style initialStyle) {
        List<FormattedText> result = new ArrayList<>();
        splitLines(input, maxWidth, initialStyle, false, style, start, end -> {
            result.add(FormattedText.of(input.substring(start, end), style));
        });
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/StringSplitter$LineComponent.class */
    public static final class LineComponent extends Record implements FormattedText {
        private final String contents;
        private final Style style;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.StringSplitter.LineComponent.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.StringSplitter.LineComponent.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.StringSplitter.LineComponent.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.StringSplitter.LineComponent.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.StringSplitter.LineComponent.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.StringSplitter.LineComponent.equals(java.lang.Object):boolean");
        }

        private LineComponent(String contents, Style style) {
            this.contents = contents;
            this.style = style;
        }

        public String contents() {
            return this.contents;
        }

        public Style style() {
            return this.style;
        }

        @Override // net.minecraft.network.chat.FormattedText
        public <T> Optional<T> visitUnbounded(final FormattedText.ContentConsumer<T> output) {
            return output.accept(this.contents);
        }

        @Override // net.minecraft.network.chat.FormattedText
        public <T> Optional<T> visitUnbounded(final FormattedText.StyledContentConsumer<T> output, final Style parentStyle) {
            return output.accept(this.style.applyTo(parentStyle), this.contents);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/StringSplitter$FlatComponents.class */
    public static class FlatComponents {
        private final Deque<LineComponent> parts;
        private String currentText;
        private int currentPosition;
        private Style currentStyle = Style.EMPTY;
        private LineComponent currentFullPart;

        public FlatComponents(final Deque<LineComponent> parts) {
            this.parts = parts;
        }

        public void splitAt(final int prefixSize, final int discardSize, final Style splitStyle, final ComponentCollector output) {
            int cutPosition = prefixSize;
            boolean discarding = false;
            while (true) {
                if (this.currentText != null || !this.parts.isEmpty()) {
                    if (this.currentText == null) {
                        fetchNextPart();
                    }
                    int contentsSize = this.currentText.length();
                    if (!discarding) {
                        if (cutPosition > contentsSize) {
                            outputCurrentPart(output);
                            discardCurrentPart();
                            cutPosition -= contentsSize;
                        } else {
                            outputCurrentPart(output, cutPosition);
                            cutPosition += discardSize;
                            discarding = true;
                        }
                    }
                    if (discarding) {
                        if (cutPosition > contentsSize) {
                            discardCurrentPart();
                            cutPosition -= contentsSize;
                        } else {
                            consumeFromCurrentPart(cutPosition, splitStyle);
                            return;
                        }
                    }
                } else {
                    return;
                }
            }
        }

        private void fetchNextPart() {
            LineComponent element = this.parts.removeFirst();
            this.currentFullPart = element;
            this.currentText = element.contents;
            this.currentStyle = element.style;
            this.currentPosition = 0;
        }

        private void outputCurrentPart(final ComponentCollector output) {
            if (this.currentFullPart != null) {
                output.append(this.currentFullPart);
                return;
            }
            String currentText = (String) Objects.requireNonNull(this.currentText);
            output.append(FormattedText.of(currentText.substring(this.currentPosition), this.currentStyle));
        }

        private void outputCurrentPart(final ComponentCollector output, final int cutPosition) {
            String beforeSplit = ((String) Objects.requireNonNull(this.currentText)).substring(this.currentPosition, cutPosition);
            if (!beforeSplit.isEmpty()) {
                output.append(FormattedText.of(beforeSplit, this.currentStyle));
            }
        }

        private void consumeFromCurrentPart(final int cutPosition, final Style splitStyle) {
            String currentText = (String) Objects.requireNonNull(this.currentText);
            if (cutPosition == currentText.length()) {
                discardCurrentPart();
                return;
            }
            this.currentPosition = cutPosition;
            this.currentStyle = splitStyle;
            this.currentFullPart = null;
        }

        private void discardCurrentPart() {
            this.currentText = null;
            this.currentFullPart = null;
        }

        public void getRemainder(final ComponentCollector result) {
            if (this.currentText != null) {
                result.append(FormattedText.of(this.currentText.substring(this.currentPosition), this.currentStyle));
                discardCurrentPart();
            }
            Deque<LineComponent> deque = this.parts;
            Objects.requireNonNull(result);
            deque.forEach((v1) -> {
                r1.append(v1);
            });
            this.parts.clear();
        }

        public boolean findNextLineBreak(final LineBreakFinder finder, final Style initialStyle) {
            if (this.currentText != null) {
                boolean foundLineBreak = !StringDecomposer.iterateFormatted(this.currentText, this.currentPosition, this.currentStyle, initialStyle, finder);
                if (foundLineBreak) {
                    return true;
                }
                finder.addToOffset(this.currentText.length());
            }
            for (LineComponent part : this.parts) {
                boolean foundLineBreak2 = !StringDecomposer.iterateFormatted(part.contents, 0, part.style, initialStyle, finder);
                if (foundLineBreak2) {
                    return true;
                }
                finder.addToOffset(part.contents.length());
            }
            return false;
        }
    }

    public List<FormattedText> splitLines(final FormattedText input, final int maxWidth, final Style initialStyle) {
        List<FormattedText> result = new ArrayList<>();
        splitLines(input, maxWidth, initialStyle, text, bool -> {
            result.add(text);
        });
        return result;
    }

    public void splitLines(final FormattedText input, final int maxWidth, final Style initialStyle, final BiConsumer<FormattedText, Boolean> output) {
        Deque<LineComponent> partList = new ArrayDeque<>();
        input.visitWithoutResult(style, contents -> {
            if (!contents.isEmpty()) {
                partList.addLast(new LineComponent(contents, style));
            }
            return Optional.empty();
        }, initialStyle);
        FlatComponents parts = new FlatComponents(partList);
        boolean shouldContinue = true;
        boolean forceNewLine = false;
        boolean isWrapped = false;
        LineBreakFinder finder = new LineBreakFinder(this, maxWidth);
        ComponentCollector componentCollector = new ComponentCollector();
        while (shouldContinue) {
            shouldContinue = false;
            if (parts.findNextLineBreak(finder, initialStyle)) {
                int lineBreak = finder.getSplitPosition();
                Style lineBreakStyle = finder.getSplitStyle();
                int lineSplitCodepoint = finder.getSplitCodepoint();
                boolean isNewLine = lineSplitCodepoint == 10;
                boolean skipNextChar = isNewLine || lineSplitCodepoint == 32;
                forceNewLine = isNewLine;
                parts.splitAt(lineBreak, skipNextChar ? 1 : 0, lineBreakStyle, componentCollector);
                FormattedText result = componentCollector.getResultOrEmpty();
                componentCollector.reset();
                output.accept(result, Boolean.valueOf(isWrapped));
                isWrapped = !isNewLine;
                finder.resetForNewLine();
                shouldContinue = true;
            }
        }
        parts.getRemainder(componentCollector);
        FormattedText lastLine = componentCollector.getResult();
        if (lastLine != null) {
            output.accept(lastLine, Boolean.valueOf(isWrapped));
        } else if (forceNewLine) {
            output.accept(FormattedText.EMPTY, false);
        }
    }
}
