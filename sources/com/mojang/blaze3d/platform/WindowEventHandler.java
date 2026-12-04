package com.mojang.blaze3d.platform;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/WindowEventHandler.class */
public interface WindowEventHandler {
    void framebufferSizeChanged();

    void resizeGui();

    void cursorEntered();

    void fullscreenStateChanged(boolean fullscreen);
}
