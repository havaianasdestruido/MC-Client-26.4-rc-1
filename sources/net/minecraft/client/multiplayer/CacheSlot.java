package net.minecraft.client.multiplayer;

import java.util.function.Function;
import net.minecraft.client.multiplayer.CacheSlot.Cleaner;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/CacheSlot.class */
public class CacheSlot<C extends Cleaner<C>, D> {
    private final Function<C, D> operation;
    private C context;
    private D value;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/CacheSlot$Cleaner.class */
    public interface Cleaner<C extends Cleaner<C>> {
        void registerForCleaning(CacheSlot<C, ?> slot);
    }

    public CacheSlot(final Function<C, D> operation) {
        this.operation = operation;
    }

    public D compute(final C context) {
        if (context == this.context && this.value != null) {
            return this.value;
        }
        D newValue = this.operation.apply(context);
        this.value = newValue;
        this.context = context;
        context.registerForCleaning(this);
        return newValue;
    }

    public void clear() {
        this.value = null;
        this.context = null;
    }
}
