package net.minecraft;

import java.lang.Thread;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/DefaultUncaughtExceptionHandlerWithName.class */
public class DefaultUncaughtExceptionHandlerWithName implements Thread.UncaughtExceptionHandler {
    private final Logger logger;

    public DefaultUncaughtExceptionHandlerWithName(final Logger logger) {
        this.logger = logger;
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public void uncaughtException(final Thread t, final Throwable e) {
        this.logger.error("Caught previously unhandled exception in {}", t.getName(), e);
    }
}
