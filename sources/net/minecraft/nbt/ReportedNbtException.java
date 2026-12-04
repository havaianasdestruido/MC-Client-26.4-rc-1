package net.minecraft.nbt;

import net.minecraft.CrashReport;
import net.minecraft.ReportedException;

/* loaded from: client (1).jar:net/minecraft/nbt/ReportedNbtException.class */
public class ReportedNbtException extends ReportedException {
    public ReportedNbtException(final CrashReport report) {
        super(report);
    }
}
