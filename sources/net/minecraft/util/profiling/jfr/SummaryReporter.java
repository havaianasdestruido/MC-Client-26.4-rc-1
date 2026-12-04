package net.minecraft.util.profiling.jfr;

import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.profiling.jfr.parse.JfrStatsParser;
import net.minecraft.util.profiling.jfr.parse.JfrStatsResult;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/SummaryReporter.class */
public class SummaryReporter {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Runnable onDeregistration;

    /* JADX INFO: Access modifiers changed from: protected */
    public SummaryReporter(final Runnable onDeregistration) {
        this.onDeregistration = onDeregistration;
    }

    public void recordingStopped(final Path result) {
        if (result == null) {
            return;
        }
        this.onDeregistration.run();
        infoWithFallback(() -> {
            return "Dumped flight recorder profiling to " + String.valueOf(result);
        });
        try {
            JfrStatsResult statsResult = JfrStatsParser.parse(result);
            try {
                Objects.requireNonNull(statsResult);
                infoWithFallback(this::asJson);
                Path jsonReport = result.resolveSibling("jfr-report-" + StringUtils.substringBefore(result.getFileName().toString(), ".jfr") + ".json");
                Files.writeString(jsonReport, statsResult.asJson(), new OpenOption[]{StandardOpenOption.CREATE});
                infoWithFallback(() -> {
                    return "Dumped recording summary to " + String.valueOf(jsonReport);
                });
            } catch (Throwable t) {
                warnWithFallback(() -> {
                    return "Failed to output JFR report";
                }, t);
            }
        } catch (Throwable t2) {
            warnWithFallback(() -> {
                return "Failed to parse JFR recording";
            }, t2);
        }
    }

    private static void infoWithFallback(final Supplier<String> message) {
        if (LogUtils.isLoggerActive()) {
            LOGGER.info("{}", message.get());
        } else {
            Bootstrap.realStdoutPrintln(message.get());
        }
    }

    private static void warnWithFallback(final Supplier<String> message, final Throwable t) {
        if (LogUtils.isLoggerActive()) {
            LOGGER.warn("{}", message.get(), t);
            return;
        }
        Bootstrap.realStdoutPrintln(message.get());
        t.printStackTrace(Bootstrap.STDOUT);
    }
}
