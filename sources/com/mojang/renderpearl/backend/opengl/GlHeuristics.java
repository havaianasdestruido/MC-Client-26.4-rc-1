package com.mojang.renderpearl.backend.opengl;

import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.device.DeviceFeatures;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.device.DeviceLimits;
import com.mojang.renderpearl.api.device.DeviceType;
import com.mojang.renderpearl.api.device.HintsAndWorkarounds;
import com.mojang.renderpearl.util.PlatformUtil;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.opengl.GLCapabilities;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlHeuristics.class */
public class GlHeuristics {
    public static final int MINIMUM_SUPPORTED_MAX_TEXTURE_SIZE = 1024;
    private final boolean isGlOnDx12;
    private final boolean isAmd;
    private final boolean isNvidia;
    private final boolean couldBeIntelGen7;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<String> DEVICE_NAMES_THAT_IMPLY_CPU = List.of("mesa offscreen", "llvmpipe");
    private static final List<String> DEVICE_NAMES_THAT_IMPLY_VIRTUAL = List.of("virtgl");

    /* JADX INFO: Access modifiers changed from: package-private */
    public GlHeuristics(final String deviceName, final String vendor) {
        this.isGlOnDx12 = isGlOnDx12(deviceName);
        this.isAmd = isAmd(deviceName);
        this.isNvidia = isNvidia(deviceName);
        this.couldBeIntelGen7 = couldBeIntelGen7(deviceName.toLowerCase(Locale.ROOT), vendor.toLowerCase(Locale.ROOT));
    }

    public boolean isGlOnDx12() {
        return this.isGlOnDx12;
    }

    public boolean isAmd() {
        return this.isAmd;
    }

    public boolean isNvidia() {
        return this.isNvidia;
    }

    public boolean couldBeIntelGen7() {
        return this.couldBeIntelGen7;
    }

    private static boolean isGlOnDx12(final String deviceName) {
        boolean isWindowsArm64 = PlatformUtil.IS_WINDOWS && PlatformUtil.IS_AARCH64;
        return isWindowsArm64 || deviceName.startsWith("D3D12");
    }

    private static boolean isAmd(final String deviceName) {
        return deviceName.contains("AMD");
    }

    private static boolean isNvidia(final String deviceName) {
        return deviceName.toLowerCase(Locale.ROOT).contains("nvidia");
    }

    private static int getMaxSupportedTextureSize() {
        int maxReported = GL33C.glGetInteger((int) GlConst.GL_MAX_TEXTURE_SIZE);
        int max = Math.max(32768, maxReported);
        while (true) {
            int texSize = max;
            if (texSize >= 1024) {
                GL33C.glTexImage2D((int) GlConst.GL_PROXY_TEXTURE_2D, 0, (int) GlConst.GL_RGBA, texSize, texSize, 0, (int) GlConst.GL_RGBA, (int) GlConst.GL_UNSIGNED_BYTE, (ByteBuffer) null);
                int width = GL33C.glGetTexLevelParameteri((int) GlConst.GL_PROXY_TEXTURE_2D, 0, 4096);
                if (width == 0) {
                    max = texSize >> 1;
                } else {
                    return texSize;
                }
            } else {
                int maxSupportedTextureSize = Math.max(maxReported, 1024);
                LOGGER.info("Failed to determine maximum texture size by probing, trying GL_MAX_TEXTURE_SIZE = {}", Integer.valueOf(maxSupportedTextureSize));
                return maxSupportedTextureSize;
            }
        }
    }

    public DeviceInfo createDeviceInfo(final GLCapabilities capabilities, final int maxSupportedAnisotropy, final Set<String> enabledExtensions) {
        String renderer = GL33C.glGetString(7937);
        String vendor = GL33C.glGetString(7936);
        String rendererLowerCase = renderer.toLowerCase(Locale.ROOT);
        String vendorLowerCase = vendor.toLowerCase(Locale.ROOT);
        int drawIndirectCount = enabledExtensions.contains("GL_ARB_multi_draw_indirect") ? Integer.MAX_VALUE : enabledExtensions.contains("GL_ARB_draw_indirect") ? 1 : 0;
        int glMaxTexelSize = GL33C.glGetInteger(35883);
        int maxTexelBufferElements = Integer.compareUnsigned(glMaxTexelSize, Integer.MAX_VALUE) > 0 ? Integer.MAX_VALUE : glMaxTexelSize;
        return new DeviceInfo(renderer, vendor, GL33C.glGetString(7938), capabilities.GL_ARB_clip_control, "OpenGL", 1.0f, new DeviceLimits(maxSupportedAnisotropy, GL33C.glGetInteger(35380), getMaxSupportedTextureSize(), DynamicGraphMinFixedPoint.SOURCE, 0, drawIndirectCount, maxTexelBufferElements), new DeviceFeatures(false, true, enabledExtensions.contains("GL_ARB_shader_draw_parameters"), false, true, enabledExtensions.contains("GL_ARB_multi_draw_indirect"), enabledExtensions.contains("GL_ARB_draw_indirect"), enabledExtensions.contains("GL_ARB_base_instance"), enabledExtensions.contains("GL_ARB_buffer_storage")), Collections.unmodifiableSet(enabledExtensions), new HintsAndWorkarounds(isGlOnDx12(), isAmd(), PlatformUtil.isAppleSiliconMac(renderer), (vendorLowerCase.contains("intel") && !rendererLowerCase.contains("arc")) || isGlOnDx12()), guessDeviceType(rendererLowerCase, vendorLowerCase));
    }

    private static boolean couldBeIntelGen7(final String renderer, final String vendor) {
        if (!vendor.contains("intel")) {
            return false;
        }
        if (renderer.contains("2500") || renderer.contains("4000") || renderer.contains("hd graphics (byt)") || renderer.endsWith("hd graphics")) {
            return true;
        }
        return false;
    }

    private DeviceType guessDeviceType(final String renderer, final String vendor) {
        if (vendor.contains("intel")) {
            if (renderer.contains("arc")) {
                return DeviceType.DISCRETE;
            }
            return DeviceType.INTEGRATED;
        }
        for (String string : DEVICE_NAMES_THAT_IMPLY_CPU) {
            if (renderer.contains(string)) {
                return DeviceType.CPU;
            }
        }
        for (String string2 : DEVICE_NAMES_THAT_IMPLY_VIRTUAL) {
            if (renderer.contains(string2)) {
                return DeviceType.VIRTUAL;
            }
        }
        return DeviceType.OTHER;
    }
}
