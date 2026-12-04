package com.mojang.renderpearl.api.device;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/device/GpuBackend.class */
public interface GpuBackend {
    String getName();

    void loadLibrary() throws BackendCreationException;

    void unloadLibrary();

    long createWindow(String title, int width, int height, long flags);

    GpuDevice createDevice(String applicationName, int applicationVersion, GpuDebugOptions debugOptions) throws BackendCreationException;
}
