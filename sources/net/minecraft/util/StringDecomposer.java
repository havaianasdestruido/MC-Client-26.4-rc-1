package net.minecraft.util;

import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

/* loaded from: client (1).jar:net/minecraft/util/StringDecomposer.class */
public class StringDecomposer {
    private static final char REPLACEMENT_CHAR = 65533;

    private static boolean feedChar(final Style style, final FormattedCharSink output, final int pos, final char ch) {
        if (Character.isSurrogate(ch)) {
            return output.accept(pos, style, REPLACEMENT_CHAR);
        }
        return output.accept(pos, style, ch);
    }

    public static boolean iterate(final String string, final Style style, final FormattedCharSink output) {
        int size = string.length();
        int i = 0;
        while (i < size) {
            char ch = string.charAt(i);
            if (Character.isHighSurrogate(ch)) {
                if (i + 1 >= size) {
                    if (!output.accept(i, style, REPLACEMENT_CHAR)) {
                        return false;
                    }
                    return true;
                }
                char low = string.charAt(i + 1);
                if (Character.isLowSurrogate(low)) {
                    if (!output.accept(i, style, Character.toCodePoint(ch, low))) {
                        return false;
                    }
                    i++;
                } else if (!output.accept(i, style, REPLACEMENT_CHAR)) {
                    return false;
                }
            } else if (!feedChar(style, output, i, ch)) {
                return false;
            }
            i++;
        }
        return true;
    }

    public static boolean iterateBackwards(final String string, final Style style, final FormattedCharSink output) {
        int size = string.length();
        int i = size - 1;
        while (i >= 0) {
            char ch = string.charAt(i);
            if (Character.isLowSurrogate(ch)) {
                if (i - 1 < 0) {
                    if (!output.accept(0, style, REPLACEMENT_CHAR)) {
                        return false;
                    }
                    return true;
                }
                char high = string.charAt(i - 1);
                if (Character.isHighSurrogate(high)) {
                    i--;
                    if (!output.accept(i, style, Character.toCodePoint(high, ch))) {
                        return false;
                    }
                } else if (!output.accept(i, style, REPLACEMENT_CHAR)) {
                    return false;
                }
            } else if (!feedChar(style, output, i, ch)) {
                return false;
            }
            i--;
        }
        return true;
    }

    public static boolean iterateFormatted(final String string, final Style style, final FormattedCharSink output) {
        return iterateFormatted(string, 0, style, output);
    }

    public static boolean iterateFormatted(final String string, final int offset, final Style style, final FormattedCharSink output) {
        return iterateFormatted(string, offset, style, style, output);
    }

    public static boolean iterateFormatted(final String string, final int offset, final Style currentStyle, final Style resetStyle, final FormattedCharSink output) {
        int size = string.length();
        Style style = currentStyle;
        int i = offset;
        while (i < size) {
            char ch = string.charAt(i);
            if (ch == 167) {
                if (i + 1 < size) {
                    char code = string.charAt(i + 1);
                    ChatFormatting formatting = ChatFormatting.getByCode(code);
                    if (formatting != null) {
                        style = formatting == ChatFormatting.RESET ? resetStyle : style.applyLegacyFormat(formatting);
                    }
                    i++;
                } else {
                    return true;
                }
            } else if (Character.isHighSurrogate(ch)) {
                if (i + 1 >= size) {
                    if (!output.accept(i, style, REPLACEMENT_CHAR)) {
                        return false;
                    }
                    return true;
                }
                char low = string.charAt(i + 1);
                if (Character.isLowSurrogate(low)) {
                    if (!output.accept(i, style, Character.toCodePoint(ch, low))) {
                        return false;
                    }
                    i++;
                } else if (!output.accept(i, style, REPLACEMENT_CHAR)) {
                    return false;
                }
            } else if (!feedChar(style, output, i, ch)) {
                return false;
            }
            i++;
        }
        return true;
    }

    public static boolean iterateFormatted(final FormattedText component, final Style rootStyle, final FormattedCharSink output) {
        return component.visit(style, contents -> {
            return iterateFormatted(contents, 0, style, output) ? Optional.empty() : FormattedText.STOP_ITERATION;
        }, Unit.INSTANCE, rootStyle).isEmpty();
    }

    public static String filterBrokenSurrogates(final String input) {
        StringBuilder builder = new StringBuilder();
        iterate(input, Style.EMPTY, position, style, codepoint -> {
            builder.appendCodePoint(codepoint);
            return true;
        });
        return builder.toString();
    }

    public static String getPlainText(final FormattedText input) {
        StringBuilder builder = new StringBuilder();
        iterateFormatted(input, Style.EMPTY, position, style, codepoint -> {
            builder.appendCodePoint(codepoint);
            return true;
        });
        return builder.toString();
    }
}
