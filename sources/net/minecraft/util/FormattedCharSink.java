package net.minecraft.util;

import net.minecraft.network.chat.Style;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/util/FormattedCharSink.class */
public interface FormattedCharSink {
    boolean accept(int position, Style style, int codepoint);
}
