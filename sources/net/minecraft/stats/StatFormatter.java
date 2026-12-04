package net.minecraft.stats;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/stats/StatFormatter.class */
public interface StatFormatter {
    public static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("########0.00", DecimalFormatSymbols.getInstance(Locale.ROOT));
    public static final StatFormatter DEFAULT;
    public static final StatFormatter DIVIDE_BY_TEN;
    public static final StatFormatter DISTANCE;
    public static final StatFormatter TIME;

    String format(int value);

    static {
        NumberFormat integerInstance = NumberFormat.getIntegerInstance(Locale.US);
        Objects.requireNonNull(integerInstance);
        DEFAULT = (v1) -> {
            return r0.format(v1);
        };
        DIVIDE_BY_TEN = value -> {
            return DECIMAL_FORMAT.format(value * 0.1d);
        };
        DISTANCE = cm -> {
            double meters = cm / 100.0d;
            double kilometers = meters / 1000.0d;
            if (kilometers > 0.5d) {
                return DECIMAL_FORMAT.format(kilometers) + " km";
            }
            if (meters > 0.5d) {
                return DECIMAL_FORMAT.format(meters) + " m";
            }
            return cm + " cm";
        };
        TIME = value2 -> {
            double seconds = value2 / 20.0d;
            double minutes = seconds / 60.0d;
            double hours = minutes / 60.0d;
            double days = hours / 24.0d;
            double years = days / 365.0d;
            if (years > 0.5d) {
                return DECIMAL_FORMAT.format(years) + " y";
            }
            if (days > 0.5d) {
                return DECIMAL_FORMAT.format(days) + " d";
            }
            if (hours > 0.5d) {
                return DECIMAL_FORMAT.format(hours) + " h";
            }
            if (minutes > 0.5d) {
                return DECIMAL_FORMAT.format(minutes) + " min";
            }
            return seconds + " s";
        };
    }
}
