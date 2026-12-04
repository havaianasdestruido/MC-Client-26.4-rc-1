package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/LoggedPrintStream.class */
public class LoggedPrintStream extends PrintStream {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected final String name;

    public LoggedPrintStream(final String name, final OutputStream out) {
        super(out, false, StandardCharsets.UTF_8);
        this.name = name;
    }

    @Override // java.io.PrintStream
    public void println(final String string) {
        logLine(string);
    }

    @Override // java.io.PrintStream
    public void println(final Object object) {
        logLine(String.valueOf(object));
    }

    protected void logLine(final String out) {
        LOGGER.info("[{}]: {}", this.name, out);
    }
}
