package net.minecraft.world.scores;

import java.util.Objects;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;

/* loaded from: client (1).jar:net/minecraft/world/scores/ReadOnlyScoreInfo.class */
public interface ReadOnlyScoreInfo {
    int value();

    boolean isLocked();

    NumberFormat numberFormat();

    default MutableComponent formatValue(final NumberFormat defaultFormat) {
        return ((NumberFormat) Objects.requireNonNullElse(numberFormat(), defaultFormat)).format(value());
    }
}
