package net.minecraft.network.chat.numbers;

import net.minecraft.network.chat.MutableComponent;

/* loaded from: client (1).jar:net/minecraft/network/chat/numbers/NumberFormat.class */
public interface NumberFormat {
    MutableComponent format(int value);

    NumberFormatType<? extends NumberFormat> type();
}
