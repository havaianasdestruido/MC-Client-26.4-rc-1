package com.mojang.realmsclient.exception;

import java.lang.Thread;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/exception/RealmsDefaultUncaughtExceptionHandler.class */
public class RealmsDefaultUncaughtExceptionHandler implements Thread.UncaughtExceptionHandler {
    private final Logger logger;

    public RealmsDefaultUncaughtExceptionHandler(final Logger logger) {
        this.logger = logger;
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public void uncaughtException(final Thread t, final Throwable e) {
        this.logger.error("Caught previously unhandled exception", e);
    }
}
