package net.minecraft.util;

/* loaded from: client (1).jar:net/minecraft/util/TriBool.class */
public class TriBool {
    public static Boolean not(final Boolean v) {
        if (v != null) {
            return Boolean.valueOf(!v.booleanValue());
        }
        return null;
    }

    public static Boolean and(final Boolean a, final Boolean b) {
        if (a != null && b != null) {
            return Boolean.valueOf(a.booleanValue() && b.booleanValue());
        } else if (a == Boolean.FALSE || b == Boolean.FALSE) {
            return Boolean.FALSE;
        } else {
            return null;
        }
    }

    public static Boolean or(final Boolean a, final Boolean b) {
        if (a != null && b != null) {
            return Boolean.valueOf(a.booleanValue() || b.booleanValue());
        } else if (a == Boolean.TRUE || b == Boolean.TRUE) {
            return Boolean.TRUE;
        } else {
            return null;
        }
    }
}
