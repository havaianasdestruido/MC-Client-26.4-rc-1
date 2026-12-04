package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.io.OutputStream;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/DebugLoggedPrintStream.class */
public class DebugLoggedPrintStream extends LoggedPrintStream {
    private static final Logger LOGGER = LogUtils.getLogger();

    public DebugLoggedPrintStream(final String name, final OutputStream out) {
        super(name, out);
    }

    @Override // net.minecraft.server.LoggedPrintStream
    protected void logLine(final String out) {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        StackTraceElement stackTraceElement = stackTrace[Math.min(3, stackTrace.length)];
        LOGGER.info("[{}]@.({}:{}): {}", new Object[]{this.name, stackTraceElement.getFileName(), Integer.valueOf(stackTraceElement.getLineNumber()), out});
    }
}
