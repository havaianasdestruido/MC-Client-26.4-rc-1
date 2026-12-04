package com.mojang.blaze3d.audio;

/* loaded from: client (1).jar:com/mojang/blaze3d/audio/DeviceTracker.class */
public interface DeviceTracker {
    DeviceList currentDevices();

    void tick();

    void forceRefresh();
}
