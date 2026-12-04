package net.minecraft.world.level.chunk.storage;

import java.util.Objects;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.world.level.ChunkPos;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/storage/ChunkIOErrorReporter.class */
public interface ChunkIOErrorReporter {
    void reportChunkLoadFailure(Throwable throwable, RegionStorageInfo storageInfo, ChunkPos pos);

    void reportChunkSaveFailure(Throwable throwable, RegionStorageInfo storageInfo, ChunkPos pos);

    static ReportedException createMisplacedChunkReport(final ChunkPos storedPos, final ChunkPos requestedPos) {
        CrashReport report = CrashReport.forThrowable(new IllegalStateException("Retrieved chunk position " + String.valueOf(storedPos) + " does not match requested " + String.valueOf(requestedPos)), "Chunk found in invalid location");
        CrashReportCategory category = report.addCategory("Misplaced Chunk");
        Objects.requireNonNull(storedPos);
        category.setDetail("Stored Position", this::toString);
        return new ReportedException(report);
    }

    default void reportMisplacedChunk(final ChunkPos storedPos, final ChunkPos requestedPos, final RegionStorageInfo storageInfo) {
        reportChunkLoadFailure(createMisplacedChunkReport(storedPos, requestedPos), storageInfo, requestedPos);
    }
}
