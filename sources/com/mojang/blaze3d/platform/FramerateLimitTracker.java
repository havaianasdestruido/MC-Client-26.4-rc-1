package com.mojang.blaze3d.platform;

import net.minecraft.client.InactivityFpsLimit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/FramerateLimitTracker.class */
public class FramerateLimitTracker {
    private static final int OUT_OF_LEVEL_MENU_LIMIT = 60;
    private static final int ICONIFIED_WINDOW_LIMIT = 10;
    private static final int AFK_LIMIT = 30;
    private static final int LONG_AFK_LIMIT = 10;
    private static final long AFK_THRESHOLD_MS = 60000;
    private static final long LONG_AFK_THRESHOLD_MS = 600000;
    private final Options options;
    private final Minecraft minecraft;
    private int framerateLimit;
    private long latestInputTime;

    /* loaded from: client (1).jar:com/mojang/blaze3d/platform/FramerateLimitTracker$FramerateThrottleReason.class */
    public enum FramerateThrottleReason {
        NONE,
        WINDOW_ICONIFIED,
        LONG_AFK,
        SHORT_AFK,
        OUT_OF_LEVEL_MENU
    }

    public FramerateLimitTracker(final Options options, final Minecraft minecraft) {
        this.options = options;
        this.minecraft = minecraft;
        this.framerateLimit = options.framerateLimit().get().intValue();
    }

    public int getFramerateLimit() {
        switch (getThrottleReason().ordinal()) {
            case 0:
                return this.framerateLimit;
            case 1:
                return 10;
            case 2:
                return 10;
            case 3:
                return Math.min(this.framerateLimit, 30);
            case 4:
                return 60;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public FramerateThrottleReason getThrottleReason() {
        InactivityFpsLimit inactivityFpsLimit = this.options.inactivityFpsLimit().get();
        if (this.minecraft.getWindow().isIconified()) {
            return FramerateThrottleReason.WINDOW_ICONIFIED;
        }
        if (inactivityFpsLimit == InactivityFpsLimit.AFK) {
            long afkTimeMillis = Util.getMillis() - this.latestInputTime;
            if (afkTimeMillis > LONG_AFK_THRESHOLD_MS) {
                return FramerateThrottleReason.LONG_AFK;
            }
            if (afkTimeMillis > AFK_THRESHOLD_MS) {
                return FramerateThrottleReason.SHORT_AFK;
            }
        }
        if (this.minecraft.level == null && (this.minecraft.gui.screen() != null || this.minecraft.gui.overlay() != null)) {
            return FramerateThrottleReason.OUT_OF_LEVEL_MENU;
        }
        return FramerateThrottleReason.NONE;
    }

    public boolean isHeavilyThrottled() {
        FramerateThrottleReason reason = getThrottleReason();
        return reason == FramerateThrottleReason.WINDOW_ICONIFIED || reason == FramerateThrottleReason.LONG_AFK;
    }

    public void setFramerateLimit(final int value) {
        this.framerateLimit = value;
    }

    public void onInputReceived() {
        this.latestInputTime = Util.getMillis();
    }
}
