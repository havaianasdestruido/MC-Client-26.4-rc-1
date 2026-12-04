package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.packs.PackResources;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/ResourceLoadStateTracker.class */
public class ResourceLoadStateTracker {
    private static final Logger LOGGER = LogUtils.getLogger();
    private ReloadState reloadState;
    private int reloadCount;

    public void startReload(final ReloadReason reloadReason, final List<PackResources> packs) {
        this.reloadCount++;
        if (this.reloadState != null && !this.reloadState.finished) {
            LOGGER.warn("Reload already ongoing, replacing");
        }
        this.reloadState = new ReloadState(reloadReason, (List) packs.stream().map((v0) -> {
            return v0.packId();
        }).collect(ImmutableList.toImmutableList()));
    }

    public void startRecovery(final Throwable reason) {
        if (this.reloadState == null) {
            LOGGER.warn("Trying to signal reload recovery, but nothing was started");
            this.reloadState = new ReloadState(ReloadReason.UNKNOWN, ImmutableList.of());
        }
        this.reloadState.recoveryReloadInfo = new RecoveryInfo(reason);
    }

    public void finishReload() {
        if (this.reloadState == null) {
            LOGGER.warn("Trying to finish reload, but nothing was started");
        } else {
            this.reloadState.finished = true;
        }
    }

    public void fillCrashReport(final CrashReport report) {
        CrashReportCategory category = report.addCategory("Last reload");
        category.setDetail("Reload number", Integer.valueOf(this.reloadCount));
        if (this.reloadState != null) {
            this.reloadState.fillCrashInfo(category);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/ResourceLoadStateTracker$RecoveryInfo.class */
    public static class RecoveryInfo {
        private final Throwable error;

        private RecoveryInfo(final Throwable error) {
            this.error = error;
        }

        public void fillCrashInfo(final CrashReportCategory category) {
            category.setDetail("Recovery", "Yes");
            category.setDetail("Recovery reason", () -> {
                StringWriter writer = new StringWriter();
                this.error.printStackTrace(new PrintWriter(writer));
                return writer.toString();
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/ResourceLoadStateTracker$ReloadState.class */
    public static class ReloadState {
        private final ReloadReason reloadReason;
        private final List<String> packs;
        private RecoveryInfo recoveryReloadInfo;
        private boolean finished;

        private ReloadState(final ReloadReason reloadReason, final List<String> packs) {
            this.reloadReason = reloadReason;
            this.packs = packs;
        }

        public void fillCrashInfo(final CrashReportCategory category) {
            category.setDetail("Reload reason", this.reloadReason.name);
            category.setDetail("Finished", this.finished ? "Yes" : "No");
            category.setDetail("Packs", () -> {
                return String.join(ComponentUtils.DEFAULT_SEPARATOR_TEXT, this.packs);
            });
            if (this.recoveryReloadInfo != null) {
                this.recoveryReloadInfo.fillCrashInfo(category);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/ResourceLoadStateTracker$ReloadReason.class */
    public enum ReloadReason {
        INITIAL("initial"),
        MANUAL("manual"),
        UNKNOWN("unknown");
        
        private final String name;

        ReloadReason(final String name) {
            this.name = name;
        }
    }
}
