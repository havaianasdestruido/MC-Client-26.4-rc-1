package com.mojang.renderpearl.util;

import org.lwjgl.system.Platform;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/PlatformUtil.class */
public class PlatformUtil {
    public static final boolean IS_WINDOWS;
    public static final boolean IS_MACOS;
    public static final boolean IS_AARCH64;

    static {
        IS_WINDOWS = Platform.get() == Platform.WINDOWS;
        IS_MACOS = Platform.get() == Platform.MACOSX;
        IS_AARCH64 = Platform.getArchitecture() == Platform.Architecture.ARM64;
    }

    public static boolean isAppleSiliconMac(final String renderer) {
        return renderer.startsWith("Apple");
    }
}
