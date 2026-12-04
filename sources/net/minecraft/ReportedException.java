package net.minecraft;

/* loaded from: client (1).jar:net/minecraft/ReportedException.class */
public class ReportedException extends RuntimeException {
    private final CrashReport report;

    public ReportedException(final CrashReport report) {
        this.report = report;
    }

    public CrashReport getReport() {
        return this.report;
    }

    @Override // java.lang.Throwable
    public Throwable getCause() {
        return this.report.getException();
    }

    @Override // java.lang.Throwable
    public String getMessage() {
        return this.report.getTitle();
    }
}
