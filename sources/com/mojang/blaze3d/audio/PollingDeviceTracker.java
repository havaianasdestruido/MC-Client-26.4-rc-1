package com.mojang.blaze3d.audio;

import net.minecraft.util.Util;

/* loaded from: client (1).jar:com/mojang/blaze3d/audio/PollingDeviceTracker.class */
public class PollingDeviceTracker extends AbstractDeviceTracker {
    private static final long DEFAULT_DEVICE_CHECK_INTERVAL_MS = 1000;
    private long lastDeviceCheckTime;

    public PollingDeviceTracker(final DeviceList deviceList) {
        super(deviceList);
    }

    @Override // com.mojang.blaze3d.audio.AbstractDeviceTracker
    protected boolean isUpdateRequested() {
        return Util.getMillis() - this.lastDeviceCheckTime >= 1000;
    }

    @Override // com.mojang.blaze3d.audio.AbstractDeviceTracker
    protected void discardUpdateRequest() {
        this.lastDeviceCheckTime = Util.getMillis();
    }
}
