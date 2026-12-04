package net.minecraft.util.filefix;

import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;

/* loaded from: client (1).jar:net/minecraft/util/filefix/FileFixException.class */
public class FileFixException extends RuntimeException {
    protected final FileSystemCapabilities fileSystemCapabilities;

    public FileFixException(final Exception cause, final FileSystemCapabilities fileSystemCapabilities) {
        super(cause);
        this.fileSystemCapabilities = fileSystemCapabilities;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public CrashReport createCrashReport() {
        CrashReport crashReport = CrashReport.forThrowable(this, "Upgrading world failed with errors");
        CrashReportCategory fsCapabilities = crashReport.addCategory("File system capabilities");
        fsCapabilities.setDetail("Hard Links", this.fileSystemCapabilities == null ? "null" : Boolean.valueOf(this.fileSystemCapabilities.hardLinks()));
        fsCapabilities.setDetail("Atomic Move", this.fileSystemCapabilities == null ? "null" : Boolean.valueOf(this.fileSystemCapabilities.atomicMove()));
        return crashReport;
    }

    public ReportedException makeReportedException() {
        return new ReportedException(createCrashReport());
    }
}
