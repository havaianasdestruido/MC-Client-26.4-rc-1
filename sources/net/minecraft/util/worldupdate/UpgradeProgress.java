package net.minecraft.util.worldupdate;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Reference2FloatMap;
import it.unimi.dsi.fastutil.objects.Reference2FloatMaps;
import it.unimi.dsi.fastutil.objects.Reference2FloatOpenHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.notifications.EmptyNotificationService;
import net.minecraft.server.notifications.NotificationService;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/worldupdate/UpgradeProgress.class */
public class UpgradeProgress {
    private static final Logger LOGGER = LogUtils.getLogger();
    private volatile boolean finished;
    private final FileFixStats totalFileFixStats;
    private final FileFixStats typeFileFixStats;
    private final FileFixStats runningFileFixerStats;
    private volatile float totalProgress;
    private final AtomicInteger totalChunks;
    private final AtomicInteger converted;
    private final AtomicInteger skipped;
    private final Reference2FloatMap<ResourceKey<Level>> progressMap;
    private volatile boolean canceled;
    private volatile DataFixTypes dataFixType;
    private volatile Status status;
    private volatile Type type;
    private final AtomicLong lastLoggedProgressTime;
    private final NotificationService notificationService;

    /* loaded from: client (1).jar:net/minecraft/util/worldupdate/UpgradeProgress$Status.class */
    public enum Status {
        COUNTING,
        FAILED,
        FINISHED,
        UPGRADING
    }

    public UpgradeProgress() {
        this(new EmptyNotificationService());
    }

    public UpgradeProgress(final NotificationService notificationService) {
        this.totalFileFixStats = new FileFixStats();
        this.typeFileFixStats = new FileFixStats();
        this.runningFileFixerStats = new FileFixStats();
        this.totalChunks = new AtomicInteger();
        this.converted = new AtomicInteger();
        this.skipped = new AtomicInteger();
        this.progressMap = Reference2FloatMaps.synchronize(new Reference2FloatOpenHashMap());
        this.canceled = false;
        this.status = Status.COUNTING;
        this.lastLoggedProgressTime = new AtomicLong();
        this.notificationService = notificationService;
    }

    /* loaded from: client (1).jar:net/minecraft/util/worldupdate/UpgradeProgress$Type.class */
    public enum Type implements StringRepresentable {
        FILES("files"),
        LEGACY_STRUCTURES("legacy_structures"),
        REGIONS("regions");
        
        private final String id;
        private final Component label = Component.translatable("upgradeWorld.progress.type." + getSerializedName());

        Type(final String id) {
            this.id = id;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.id;
        }

        public Component label() {
            return this.label;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/worldupdate/UpgradeProgress$FileFixStats.class */
    public static class FileFixStats {
        private final AtomicInteger finishedOperations = new AtomicInteger();
        private final AtomicInteger totalOperations = new AtomicInteger();

        public int finishedOperations() {
            return this.finishedOperations.get();
        }

        public int totalOperations() {
            return this.totalOperations.get();
        }

        public void reset() {
            this.finishedOperations.set(0);
            this.totalOperations.set(0);
        }

        public float getProgress() {
            if (totalOperations() == 0) {
                return 0.0f;
            }
            return Math.clamp(finishedOperations() / totalOperations(), 0.0f, 1.0f);
        }
    }

    public boolean isFinished() {
        return this.finished;
    }

    public void setFinished(final boolean finished) {
        this.finished = finished;
    }

    public FileFixStats getTotalFileFixStats() {
        return this.totalFileFixStats;
    }

    public FileFixStats getTypeFileFixStats() {
        return this.typeFileFixStats;
    }

    public FileFixStats getRunningFileFixerStats() {
        return this.runningFileFixerStats;
    }

    public void addTotalFileFixOperations(final int additionalFileFixOperations) {
        this.totalFileFixStats.totalOperations.addAndGet(additionalFileFixOperations);
        this.typeFileFixStats.totalOperations.addAndGet(additionalFileFixOperations);
    }

    public float getTotalProgress() {
        return this.totalProgress;
    }

    public void setTotalProgress(final float totalProgress) {
        this.totalProgress = totalProgress;
    }

    public int getTotalChunks() {
        return this.totalChunks.get();
    }

    public void addTotalChunks(final int additionalTotalChunks) {
        this.totalChunks.addAndGet(additionalTotalChunks);
    }

    public int getConverted() {
        return this.converted.get();
    }

    public void setDimensionProgress(final ResourceKey<Level> dimensionKey, final float currentProgress) {
        this.progressMap.put(dimensionKey, currentProgress);
    }

    public float getDimensionProgress(final ResourceKey<Level> dimensionKey) {
        return this.progressMap.getFloat(dimensionKey);
    }

    public void incrementConverted() {
        this.converted.incrementAndGet();
    }

    public int getSkipped() {
        return this.skipped.get();
    }

    public void incrementSkipped() {
        this.skipped.incrementAndGet();
    }

    public void incrementFinishedOperations() {
        incrementFinishedOperationsBy(1);
    }

    public void incrementFinishedOperationsBy(final int count) {
        this.totalFileFixStats.finishedOperations.addAndGet(count);
        this.typeFileFixStats.finishedOperations.addAndGet(count);
        logProgress();
    }

    public void setCanceled() {
        this.canceled = true;
    }

    public boolean isCanceled() {
        return this.canceled;
    }

    public Status getStatus() {
        return this.status;
    }

    public void setStatus(final Status status) {
        this.status = status;
    }

    public DataFixTypes getDataFixType() {
        return this.dataFixType;
    }

    public void setType(final Type type) {
        this.type = type;
        this.typeFileFixStats.reset();
    }

    public Type getType() {
        return this.type;
    }

    public void setApplicableFixerAmount(final int amount) {
        this.runningFileFixerStats.totalOperations.set(amount);
    }

    public void incrementRunningFileFixer() {
        this.runningFileFixerStats.finishedOperations.incrementAndGet();
    }

    public void reset(final DataFixTypes dataFixType) {
        this.totalFileFixStats.reset();
        this.typeFileFixStats.reset();
        this.totalChunks.set(0);
        this.converted.set(0);
        this.skipped.set(0);
        this.dataFixType = dataFixType;
    }

    public void logProgress() {
        long now = Util.getMillis();
        if (now >= this.lastLoggedProgressTime.get() + 1000) {
            float progress = this.totalFileFixStats.finishedOperations() / this.totalFileFixStats.totalOperations();
            this.lastLoggedProgressTime.set(now);
            LOGGER.info("Upgrading progress: {}%", Integer.valueOf((int) (progress * 100.0f)));
            this.notificationService.worldUpgradeProgress(progress);
        }
    }

    public NotificationService notifications() {
        return this.notificationService;
    }

    /* loaded from: client (1).jar:net/minecraft/util/worldupdate/UpgradeProgress$Noop.class */
    public static class Noop extends UpgradeProgress {
        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void setFinished(final boolean finished) {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void addTotalFileFixOperations(final int additionalFileFixOperations) {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void setTotalProgress(final float totalProgress) {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void addTotalChunks(final int additionalTotalChunks) {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void setDimensionProgress(final ResourceKey<Level> dimensionKey, final float currentProgress) {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void incrementConverted() {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void incrementSkipped() {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void incrementFinishedOperations() {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void incrementFinishedOperationsBy(final int count) {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void setCanceled() {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void setStatus(final Status status) {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void setApplicableFixerAmount(final int amount) {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void incrementRunningFileFixer() {
        }

        @Override // net.minecraft.util.worldupdate.UpgradeProgress
        public void reset(final DataFixTypes dataFixType) {
        }
    }
}
