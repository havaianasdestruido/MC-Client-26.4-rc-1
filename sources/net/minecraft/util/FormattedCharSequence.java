package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.chat.Style;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/util/FormattedCharSequence.class */
public interface FormattedCharSequence {
    public static final FormattedCharSequence EMPTY = output -> {
        return true;
    };

    boolean accept(final FormattedCharSink output);

    static FormattedCharSequence codepoint(final int codepoint, final Style style) {
        return output -> {
            return output.accept(0, style, codepoint);
        };
    }

    static FormattedCharSequence forward(final String plainText, final Style style) {
        if (plainText.isEmpty()) {
            return EMPTY;
        }
        return output -> {
            return StringDecomposer.iterate(plainText, style, output);
        };
    }

    static FormattedCharSequence forward(final String plainText, final Style style, final Int2IntFunction modifier) {
        if (plainText.isEmpty()) {
            return EMPTY;
        }
        return output -> {
            return StringDecomposer.iterate(plainText, style, decorateOutput(output, modifier));
        };
    }

    static FormattedCharSequence backward(final String plainText, final Style style) {
        if (plainText.isEmpty()) {
            return EMPTY;
        }
        return output -> {
            return StringDecomposer.iterateBackwards(plainText, style, output);
        };
    }

    static FormattedCharSequence backward(final String plainText, final Style style, final Int2IntFunction modifier) {
        if (plainText.isEmpty()) {
            return EMPTY;
        }
        return output -> {
            return StringDecomposer.iterateBackwards(plainText, style, decorateOutput(output, modifier));
        };
    }

    static FormattedCharSink decorateOutput(final FormattedCharSink output, final Int2IntFunction modifier) {
        return p, s, ch -> {
            return output.accept(p, s, ((Integer) modifier.apply(Integer.valueOf(ch))).intValue());
        };
    }

    static FormattedCharSequence composite() {
        return EMPTY;
    }

    static FormattedCharSequence composite(final FormattedCharSequence part) {
        return part;
    }

    static FormattedCharSequence composite(final FormattedCharSequence first, final FormattedCharSequence second) {
        return fromPair(first, second);
    }

    static FormattedCharSequence composite(final FormattedCharSequence... parts) {
        return fromList(ImmutableList.copyOf(parts));
    }

    static FormattedCharSequence composite(final List<FormattedCharSequence> parts) {
        int size = parts.size();
        switch (size) {
            case 0:
                return EMPTY;
            case 1:
                return parts.get(0);
            case 2:
                return fromPair(parts.get(0), parts.get(1));
            default:
                return fromList(ImmutableList.copyOf(parts));
        }
    }

    static FormattedCharSequence fromPair(final FormattedCharSequence first, final FormattedCharSequence second) {
        return output -> {
            return first.accept(output) && second.accept(output);
        };
    }

    static FormattedCharSequence fromList(final List<FormattedCharSequence> partCopy) {
        return output -> {
            Iterator i$ = partCopy.iterator();
            while (i$.hasNext()) {
                FormattedCharSequence part = (FormattedCharSequence) i$.next();
                if (!part.accept(output)) {
                    return false;
                }
            }
            return true;
        };
    }
}
