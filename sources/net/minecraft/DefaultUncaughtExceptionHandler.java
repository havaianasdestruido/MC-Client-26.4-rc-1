package net.minecraft;

import java.lang.Thread;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/DefaultUncaughtExceptionHandler.class */
public class DefaultUncaughtExceptionHandler implements Thread.UncaughtExceptionHandler {
    private final Logger logger;

    public DefaultUncaughtExceptionHandler(final Logger logger) {
        this.logger = logger;
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public void uncaughtException(final Thread t, final Throwable e) {
        this.logger.error("Caught previously unhandled exception :", e);
    }
}
