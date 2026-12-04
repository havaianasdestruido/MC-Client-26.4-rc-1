package com.mojang.realmsclient;

import java.util.Locale;

/* loaded from: client (1).jar:com/mojang/realmsclient/Unit.class */
public enum Unit {
    B,
    KB,
    MB,
    GB;
    
    private static final int BASE_UNIT = 1024;

    public static Unit getLargest(final long bytes) {
        if (bytes < 1024) {
            return B;
        }
        try {
            int exp = (int) (Math.log(bytes) / Math.log(1024.0d));
            String pre = String.valueOf("KMGTPE".charAt(exp - 1));
            return valueOf(pre + "B");
        } catch (Exception e) {
            return GB;
        }
    }

    public static double convertTo(final long bytes, final Unit unit) {
        if (unit == B) {
            return bytes;
        }
        return bytes / Math.pow(1024.0d, unit.ordinal());
    }

    public static String humanReadable(final long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        int exp = (int) (Math.log(bytes) / Math.log(1024.0d));
        String pre = "KMGTPE".charAt(exp - 1);
        return String.format(Locale.ROOT, "%.1f %sB", Double.valueOf(bytes / Math.pow(1024.0d, exp)), pre);
    }

    public static String humanReadable(final long bytes, final Unit unit) {
        return String.format(Locale.ROOT, "%." + (unit == GB ? "1" : "0") + "f %s", Double.valueOf(convertTo(bytes, unit)), unit.name());
    }
}
