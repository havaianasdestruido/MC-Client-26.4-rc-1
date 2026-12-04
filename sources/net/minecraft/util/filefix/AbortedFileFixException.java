package net.minecraft.util.filefix;

import java.util.List;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.util.filefix.virtualfilesystem.FileMove;

/* loaded from: client (1).jar:net/minecraft/util/filefix/AbortedFileFixException.class */
public final class AbortedFileFixException extends FileFixException {
    private final List<FileMove> notRevertedMoves;

    public AbortedFileFixException(final Exception cause, final List<FileMove> notRevertedMoves, final FileSystemCapabilities fileSystemCapabilities) {
        super(cause, fileSystemCapabilities);
        this.notRevertedMoves = notRevertedMoves;
    }

    public AbortedFileFixException(final Exception cause) {
        this(cause, List.of(), null);
    }

    public List<FileMove> notRevertedMoves() {
        return this.notRevertedMoves;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.util.filefix.FileFixException
    public CrashReport createCrashReport() {
        CrashReport crashReport = super.createCrashReport();
        CrashReportCategory failedReverts = crashReport.addCategory("Moves that failed to revert");
        for (int i = 0; i < this.notRevertedMoves.size(); i++) {
            FileMove notRevertedMove = this.notRevertedMoves.get(i);
            failedReverts.setDetail(String.valueOf(i), String.valueOf(notRevertedMove.from()) + " -> " + String.valueOf(notRevertedMove.to()));
        }
        return crashReport;
    }
}
