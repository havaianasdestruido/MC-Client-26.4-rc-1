package net.minecraft.nbt;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.crypto.SigningCryptoUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/nbt/TextComponentTagVisitor.class */
public class TextComponentTagVisitor implements TagVisitor {
    private static final int INLINE_LIST_THRESHOLD = 8;
    private static final int MAX_DEPTH = 64;
    private static final int MAX_LENGTH = 128;
    private final String indentation;
    private final Styling styling;
    private final boolean sortKeys;
    private int indentDepth;
    private int depth;
    private final MutableComponent result;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Pattern SIMPLE_VALUE = Pattern.compile("[A-Za-z0-9._+-]+");
    private static final Component NEWLINE = Component.literal(SigningCryptoUtils.MIME_LINE_SEPARATOR);
    private static final Component ELEMENT_SPACING = Component.literal(" ");

    /* loaded from: client (1).jar:net/minecraft/nbt/TextComponentTagVisitor$Styling.class */
    public interface Styling {
        Style keyStyle();

        Style stringStyle();

        Style numberStyle();

        Component token(final Token token);
    }

    public TextComponentTagVisitor(final String indentation) {
        this(indentation, RichStyling.INSTANCE);
    }

    public TextComponentTagVisitor(final String indentation, final Styling styling) {
        this(indentation, styling, LOGGER.isDebugEnabled());
    }

    public TextComponentTagVisitor(final String indentation, final Styling styling, final boolean sortKeys) {
        this.result = Component.empty();
        this.indentation = indentation;
        this.styling = styling;
        this.sortKeys = sortKeys;
    }

    public Component visit(final Tag tag) {
        tag.accept(this);
        return this.result;
    }

    private TextComponentTagVisitor append(final String string, final Style style) {
        this.result.append(Component.literal(string).withStyle(style));
        return this;
    }

    private TextComponentTagVisitor append(final Component component) {
        this.result.append(component);
        return this;
    }

    private TextComponentTagVisitor append(final Token token) {
        this.result.append(this.styling.token(token));
        return this;
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitString(final StringTag tag) {
        String quoted = StringTag.quoteAndEscape(tag.value());
        Component quote = Component.literal(quoted.substring(0, 1));
        append(quote).append(quoted.substring(1, quoted.length() - 1), this.styling.stringStyle()).append(quote);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitByte(final ByteTag tag) {
        append(String.valueOf((int) tag.value()), this.styling.numberStyle()).append(Token.BYTE_SUFFIX);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitShort(final ShortTag tag) {
        append(String.valueOf((int) tag.value()), this.styling.numberStyle()).append(Token.SHORT_SUFFIX);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitInt(final IntTag tag) {
        append(String.valueOf(tag.value()), this.styling.numberStyle());
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitLong(final LongTag tag) {
        append(String.valueOf(tag.value()), this.styling.numberStyle()).append(Token.LONG_SUFFIX);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitFloat(final FloatTag tag) {
        append(String.valueOf(tag.value()), this.styling.numberStyle()).append(Token.FLOAT_SUFFIX);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitDouble(final DoubleTag tag) {
        append(String.valueOf(tag.value()), this.styling.numberStyle()).append(Token.DOUBLE_SUFFIX);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitByteArray(final ByteArrayTag tag) {
        append(Token.LIST_OPEN).append(Token.BYTE_ARRAY_PREFIX).append(Token.LIST_TYPE_SEPARATOR);
        byte[] data = tag.getAsByteArray();
        for (int i = 0; i < data.length && i < 128; i++) {
            append(ELEMENT_SPACING).append(String.valueOf((int) data[i]), this.styling.numberStyle()).append(Token.BYTE_SUFFIX);
            if (i != data.length - 1) {
                append(Token.ELEMENT_SEPARATOR);
            }
        }
        if (data.length > 128) {
            append(Token.FOLDED);
        }
        append(Token.LIST_CLOSE);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitIntArray(final IntArrayTag tag) {
        append(Token.LIST_OPEN).append(Token.INT_ARRAY_PREFIX).append(Token.LIST_TYPE_SEPARATOR);
        int[] data = tag.getAsIntArray();
        for (int i = 0; i < data.length && i < 128; i++) {
            append(ELEMENT_SPACING).append(String.valueOf(data[i]), this.styling.numberStyle());
            if (i != data.length - 1) {
                append(Token.ELEMENT_SEPARATOR);
            }
        }
        if (data.length > 128) {
            append(Token.FOLDED);
        }
        append(Token.LIST_CLOSE);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitLongArray(final LongArrayTag tag) {
        append(Token.LIST_OPEN).append(Token.LONG_ARRAY_PREFIX).append(Token.LIST_TYPE_SEPARATOR);
        long[] data = tag.getAsLongArray();
        for (int i = 0; i < data.length && i < 128; i++) {
            append(ELEMENT_SPACING).append(String.valueOf(data[i]), this.styling.numberStyle()).append(Token.LONG_SUFFIX);
            if (i != data.length - 1) {
                append(Token.ELEMENT_SEPARATOR);
            }
        }
        if (data.length > 128) {
            append(Token.FOLDED);
        }
        append(Token.LIST_CLOSE);
    }

    private static boolean shouldWrapListElements(final ListTag list) {
        if (list.size() >= 8) {
            return false;
        }
        Iterator<Tag> it = list.iterator();
        while (it.hasNext()) {
            Tag element = it.next();
            if (!(element instanceof NumericTag)) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitList(final ListTag tag) {
        if (tag.isEmpty()) {
            append(Token.LIST_OPEN).append(Token.LIST_CLOSE);
        } else if (this.depth >= 64) {
            append(Token.LIST_OPEN).append(Token.FOLDED).append(Token.LIST_CLOSE);
        } else if (!shouldWrapListElements(tag)) {
            append(Token.LIST_OPEN);
            for (int i = 0; i < tag.size(); i++) {
                if (i != 0) {
                    append(Token.ELEMENT_SEPARATOR).append(ELEMENT_SPACING);
                }
                appendSubTag(tag.get(i), false);
            }
            append(Token.LIST_CLOSE);
        } else {
            append(Token.LIST_OPEN);
            if (!this.indentation.isEmpty()) {
                append(NEWLINE);
            }
            Component entryIndent = Component.literal(this.indentation.repeat(this.indentDepth + 1));
            Component elementSpacing = this.indentation.isEmpty() ? ELEMENT_SPACING : NEWLINE;
            for (int i2 = 0; i2 < tag.size() && i2 < 128; i2++) {
                append(entryIndent);
                appendSubTag(tag.get(i2), true);
                if (i2 != tag.size() - 1) {
                    append(Token.ELEMENT_SEPARATOR).append(elementSpacing);
                }
            }
            if (tag.size() > 128) {
                append(entryIndent).append(Token.FOLDED);
            }
            if (!this.indentation.isEmpty()) {
                append(NEWLINE).append(Component.literal(this.indentation.repeat(this.indentDepth)));
            }
            append(Token.LIST_CLOSE);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.nbt.TagVisitor
    public void visitCompound(final CompoundTag tag) {
        Collection<String> keys;
        if (tag.isEmpty()) {
            append(Token.STRUCT_OPEN).append(Token.STRUCT_CLOSE);
        } else if (this.depth >= 64) {
            append(Token.STRUCT_OPEN).append(Token.FOLDED).append(Token.STRUCT_CLOSE);
        } else {
            append(Token.STRUCT_OPEN);
            if (this.sortKeys) {
                List<String> keyCopy = new ArrayList<>(tag.keySet());
                Collections.sort(keyCopy);
                keys = keyCopy;
            } else {
                keys = tag.keySet();
            }
            if (!this.indentation.isEmpty()) {
                append(NEWLINE);
            }
            Component entryIndent = Component.literal(this.indentation.repeat(this.indentDepth + 1));
            Component elementSpacing = this.indentation.isEmpty() ? ELEMENT_SPACING : NEWLINE;
            Iterator<String> iterator = keys.iterator();
            while (iterator.hasNext()) {
                String key = iterator.next();
                append(entryIndent).append(handleEscapePretty(key)).append(Token.NAME_VALUE_SEPARATOR).append(ELEMENT_SPACING);
                appendSubTag(tag.get(key), true);
                if (iterator.hasNext()) {
                    append(Token.ELEMENT_SEPARATOR).append(elementSpacing);
                }
            }
            if (!this.indentation.isEmpty()) {
                append(NEWLINE).append(Component.literal(this.indentation.repeat(this.indentDepth)));
            }
            append(Token.STRUCT_CLOSE);
        }
    }

    private void appendSubTag(final Tag tag, final boolean indent) {
        if (indent) {
            this.indentDepth++;
        }
        this.depth++;
        try {
            tag.accept(this);
            if (indent) {
                this.indentDepth--;
            }
            this.depth--;
        } catch (Throwable th) {
            if (indent) {
                this.indentDepth--;
            }
            this.depth--;
            throw th;
        }
    }

    private Component handleEscapePretty(final String input) {
        if (SIMPLE_VALUE.matcher(input).matches()) {
            return Component.literal(input).withStyle(this.styling.keyStyle());
        }
        String quoted = StringTag.quoteAndEscape(input);
        String quote = quoted.substring(0, 1);
        Component inner = Component.literal(quoted.substring(1, quoted.length() - 1)).withStyle(this.styling.keyStyle());
        return Component.literal(quote).append(inner).append(quote);
    }

    @Override // net.minecraft.nbt.TagVisitor
    public void visitEnd(final EndTag tag) {
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/TextComponentTagVisitor$Token.class */
    public enum Token {
        FOLDED("<...>"),
        ELEMENT_SEPARATOR(","),
        LIST_CLOSE("]"),
        LIST_OPEN("["),
        LIST_TYPE_SEPARATOR(";"),
        STRUCT_CLOSE("}"),
        STRUCT_OPEN("{"),
        NAME_VALUE_SEPARATOR(":"),
        BYTE_SUFFIX("b"),
        BYTE_ARRAY_PREFIX("B"),
        SHORT_SUFFIX("s"),
        INT_ARRAY_PREFIX("I"),
        LONG_SUFFIX("L"),
        LONG_ARRAY_PREFIX("L"),
        FLOAT_SUFFIX("f"),
        DOUBLE_SUFFIX("d");
        
        public final String text;

        Token(final String text) {
            this.text = text;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/TextComponentTagVisitor$RichStyling.class */
    public static class RichStyling implements Styling {
        private final Map<Token, Component> tokens = new HashMap();
        private static final Style SYNTAX_HIGHLIGHTING_NUMBER_TYPE = Style.EMPTY.withColor(ChatFormatting.RED);
        public static final Styling INSTANCE = new RichStyling();
        private static final Style SYNTAX_HIGHLIGHTING_KEY = Style.EMPTY.withColor(ChatFormatting.AQUA);
        private static final Style SYNTAX_HIGHLIGHTING_STRING = Style.EMPTY.withColor(ChatFormatting.GREEN);
        private static final Style SYNTAX_HIGHLIGHTING_NUMBER = Style.EMPTY.withColor(ChatFormatting.GOLD);

        private RichStyling() {
            Token[] values;
            overrideToken(Token.FOLDED, Style.EMPTY.withColor(ChatFormatting.GRAY));
            overrideToken(Token.BYTE_SUFFIX, SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
            overrideToken(Token.BYTE_ARRAY_PREFIX, SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
            overrideToken(Token.SHORT_SUFFIX, SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
            overrideToken(Token.INT_ARRAY_PREFIX, SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
            overrideToken(Token.LONG_SUFFIX, SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
            overrideToken(Token.LONG_ARRAY_PREFIX, SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
            overrideToken(Token.FLOAT_SUFFIX, SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
            overrideToken(Token.DOUBLE_SUFFIX, SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
            for (Token value : Token.values()) {
                this.tokens.putIfAbsent(value, Component.literal(value.text));
            }
        }

        private void overrideToken(final Token token, final Style style) {
            this.tokens.put(token, Component.literal(token.text).withStyle(style));
        }

        @Override // net.minecraft.nbt.TextComponentTagVisitor.Styling
        public Style keyStyle() {
            return SYNTAX_HIGHLIGHTING_KEY;
        }

        @Override // net.minecraft.nbt.TextComponentTagVisitor.Styling
        public Style stringStyle() {
            return SYNTAX_HIGHLIGHTING_STRING;
        }

        @Override // net.minecraft.nbt.TextComponentTagVisitor.Styling
        public Style numberStyle() {
            return SYNTAX_HIGHLIGHTING_NUMBER;
        }

        @Override // net.minecraft.nbt.TextComponentTagVisitor.Styling
        public Component token(final Token token) {
            return (Component) Objects.requireNonNull(this.tokens.get(token));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/TextComponentTagVisitor$PlainStyling.class */
    public static class PlainStyling implements Styling {
        public static final Styling INSTANCE = new PlainStyling();
        private final Map<Token, Component> tokens = new HashMap();

        private PlainStyling() {
            Token[] values;
            for (Token value : Token.values()) {
                this.tokens.put(value, Component.literal(value.text));
            }
        }

        @Override // net.minecraft.nbt.TextComponentTagVisitor.Styling
        public Style keyStyle() {
            return Style.EMPTY;
        }

        @Override // net.minecraft.nbt.TextComponentTagVisitor.Styling
        public Style stringStyle() {
            return Style.EMPTY;
        }

        @Override // net.minecraft.nbt.TextComponentTagVisitor.Styling
        public Style numberStyle() {
            return Style.EMPTY;
        }

        @Override // net.minecraft.nbt.TextComponentTagVisitor.Styling
        public Component token(final Token token) {
            return (Component) Objects.requireNonNull(this.tokens.get(token));
        }
    }
}
