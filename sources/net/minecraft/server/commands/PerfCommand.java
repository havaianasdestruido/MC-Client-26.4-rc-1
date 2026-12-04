package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.FileUtil;
import net.minecraft.util.FileZipper;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/commands/PerfCommand.class */
public class PerfCommand {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final SimpleCommandExceptionType ERROR_NOT_RUNNING = new SimpleCommandExceptionType(Component.translatable("commands.perf.notRunning"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_RUNNING = new SimpleCommandExceptionType(Component.translatable("commands.perf.alreadyRunning"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("perf").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS)).then(Commands.literal("start").executes(c -> {
            return startProfilingDedicatedServer((CommandSourceStack) c.getSource());
        })).then(Commands.literal("stop").executes(c2 -> {
            return stopProfilingDedicatedServer((CommandSourceStack) c2.getSource());
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int startProfilingDedicatedServer(final CommandSourceStack source) throws CommandSyntaxException {
        MinecraftServer server = source.getServer();
        if (server.isRecordingMetrics()) {
            throw ERROR_ALREADY_RUNNING.create();
        }
        Consumer<ProfileResults> onStopped = results -> {
            whenStopped(source, results);
        };
        Consumer<Path> onReportFinished = profilingLogs -> {
            saveResults(source, profilingLogs, server);
        };
        server.startRecordingMetrics(onStopped, onReportFinished);
        source.sendSuccess(() -> {
            return Component.translatable("commands.perf.started");
        }, false);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int stopProfilingDedicatedServer(final CommandSourceStack source) throws CommandSyntaxException {
        MinecraftServer server = source.getServer();
        if (!server.isRecordingMetrics()) {
            throw ERROR_NOT_RUNNING.create();
        }
        server.finishRecordingMetrics();
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void saveResults(final CommandSourceStack source, final Path report, final MinecraftServer server) {
        String profilingName = String.format(Locale.ROOT, "%s-%s-%s", Util.getFilenameFormattedDateTime(), server.getWorldData().getLevelName(), SharedConstants.getCurrentVersion().id());
        try {
            String zipFile = FileUtil.findAvailableName(MetricsPersister.PROFILING_RESULTS_DIR, profilingName, ".zip");
            FileZipper fileZipper = new FileZipper(MetricsPersister.PROFILING_RESULTS_DIR.resolve(zipFile));
            try {
                fileZipper.add(Paths.get("system.txt", new String[0]), server.fillSystemReport(new SystemReport()).toLineSeparatedString());
                fileZipper.add(report);
                fileZipper.close();
                try {
                    FileUtils.forceDelete(report.toFile());
                } catch (IOException e) {
                    LOGGER.warn("Failed to delete temporary profiling file {}", report, e);
                }
                source.sendSuccess(() -> {
                    return Component.translatable("commands.perf.reportSaved", zipFile);
                }, false);
            } catch (Throwable th) {
                try {
                    fileZipper.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException e2) {
            source.sendFailure(Component.translatable("commands.perf.reportFailed"));
            LOGGER.error("Failed to create report name", e2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void whenStopped(final CommandSourceStack source, final ProfileResults results) {
        if (results == EmptyProfileResults.EMPTY) {
            return;
        }
        int ticks = results.getTickDuration();
        double durationInSeconds = results.getNanoDuration() / TimeUtil.NANOSECONDS_PER_SECOND;
        source.sendSuccess(() -> {
            return Component.translatable("commands.perf.stopped", String.format(Locale.ROOT, "%.2f", Double.valueOf(durationInSeconds)), Integer.valueOf(ticks), String.format(Locale.ROOT, "%.2f", Double.valueOf(ticks / durationInSeconds)));
        }, false);
    }
}
