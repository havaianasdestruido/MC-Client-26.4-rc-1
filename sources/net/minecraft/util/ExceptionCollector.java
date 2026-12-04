package net.minecraft.util;

import java.lang.Throwable;

/* loaded from: client (1).jar:net/minecraft/util/ExceptionCollector.class */
public class ExceptionCollector<T extends Throwable> {
    private T result;

    public void add(final T throwable) {
        if (this.result == null) {
            this.result = throwable;
        } else {
            this.result.addSuppressed(throwable);
        }
    }

    public void throwIfPresent() throws Throwable {
        if (this.result != null) {
            throw this.result;
        }
    }
}
