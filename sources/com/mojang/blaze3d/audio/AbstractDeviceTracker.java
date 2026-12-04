package com.mojang.blaze3d.audio;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:com/mojang/blaze3d/audio/AbstractDeviceTracker.class */
public abstract class AbstractDeviceTracker implements DeviceTracker {
    private volatile DeviceList deviceList;
    private final AtomicBoolean updatePending = new AtomicBoolean();

    protected abstract boolean isUpdateRequested();

    protected abstract void discardUpdateRequest();

    public AbstractDeviceTracker(final DeviceList deviceList) {
        this.deviceList = deviceList;
    }

    @Override // com.mojang.blaze3d.audio.DeviceTracker
    public DeviceList currentDevices() {
        return this.deviceList;
    }

    @Override // com.mojang.blaze3d.audio.DeviceTracker
    public void forceRefresh() {
        discardUpdateRequest();
        this.deviceList = DeviceList.query();
    }

    @Override // com.mojang.blaze3d.audio.DeviceTracker
    public void tick() {
        if (isUpdateRequested()) {
            discardUpdateRequest();
            if (this.updatePending.compareAndSet(false, true)) {
                Util.ioPool().execute(() -> {
                    this.deviceList = DeviceList.query();
                    this.updatePending.set(false);
                });
            }
        }
    }
}
