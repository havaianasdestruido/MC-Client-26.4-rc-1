package net.minecraft.client.gui.navigation;

import it.unimi.dsi.fastutil.ints.IntComparator;

/* loaded from: client (1).jar:net/minecraft/client/gui/navigation/ScreenDirection.class */
public enum ScreenDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT;
    
    private final IntComparator coordinateValueComparator = k1, k2 -> {
        if (k1 == k2) {
            return 0;
        }
        return isBefore(k1, k2) ? -1 : 1;
    };

    ScreenDirection() {
    }

    public ScreenAxis getAxis() {
        switch (ordinal()) {
            case 0:
            case 1:
                return ScreenAxis.VERTICAL;
            case 2:
            case 3:
                return ScreenAxis.HORIZONTAL;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public ScreenDirection getOpposite() {
        switch (ordinal()) {
            case 0:
                return DOWN;
            case 1:
                return UP;
            case 2:
                return RIGHT;
            case 3:
                return LEFT;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public boolean isPositive() {
        switch (ordinal()) {
            case 0:
            case 2:
                return false;
            case 1:
            case 3:
                return true;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public boolean isAfter(final int a, final int b) {
        return isPositive() ? a > b : b > a;
    }

    public boolean isBefore(final int a, final int b) {
        return isPositive() ? a < b : b < a;
    }

    public IntComparator coordinateValueComparator() {
        return this.coordinateValueComparator;
    }
}
