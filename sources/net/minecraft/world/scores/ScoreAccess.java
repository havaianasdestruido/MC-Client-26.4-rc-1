package net.minecraft.world.scores;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;

/* loaded from: client (1).jar:net/minecraft/world/scores/ScoreAccess.class */
public interface ScoreAccess {
    int get();

    void set(int value);

    boolean locked();

    void unlock();

    void lock();

    Component display();

    void display(final Component display);

    void numberFormatOverride(NumberFormat numberFormat);

    default int add(final int count) {
        int newValue = get() + count;
        set(newValue);
        return newValue;
    }

    default int increment() {
        return add(1);
    }

    default void reset() {
        set(0);
    }
}
