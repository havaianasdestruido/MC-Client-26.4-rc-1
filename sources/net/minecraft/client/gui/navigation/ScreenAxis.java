package net.minecraft.client.gui.navigation;

/* loaded from: client (1).jar:net/minecraft/client/gui/navigation/ScreenAxis.class */
public enum ScreenAxis {
    HORIZONTAL,
    VERTICAL;

    public ScreenAxis orthogonal() {
        switch (ordinal()) {
            case 0:
                return VERTICAL;
            case 1:
                return HORIZONTAL;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public ScreenDirection getPositive() {
        switch (ordinal()) {
            case 0:
                return ScreenDirection.RIGHT;
            case 1:
                return ScreenDirection.DOWN;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public ScreenDirection getNegative() {
        switch (ordinal()) {
            case 0:
                return ScreenDirection.LEFT;
            case 1:
                return ScreenDirection.UP;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public ScreenDirection getDirection(final boolean positive) {
        return positive ? getPositive() : getNegative();
    }
}
