package net.minecraft.client;

import com.mojang.renderpearl.api.device.GpuBackend;
import com.mojang.renderpearl.backend.opengl.GlBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanBackend;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/client/PreferredGraphicsApi.class */
public enum PreferredGraphicsApi implements StringRepresentable {
    DEFAULT("default", "options.graphicsApi.default"),
    OPENGL("opengl", "options.graphicsApi.opengl"),
    VULKAN("vulkan", "options.graphicsApi.vulkanNonExperimental");
    
    public static final Codec<PreferredGraphicsApi> CODEC = StringRepresentable.fromEnum(PreferredGraphicsApi::values);
    private final String serializedName;
    private final Component key;

    PreferredGraphicsApi(final String serializedName, final String key) {
        this.serializedName = serializedName;
        this.key = Component.translatable(key);
    }

    public Component caption() {
        return this.key;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.serializedName;
    }

    public GpuBackend[] getBackendsToTry() {
        GlBackend gl = new GlBackend();
        VulkanBackend vulkan = new VulkanBackend();
        switch (ordinal()) {
            case 0:
            case 2:
                return new GpuBackend[]{vulkan, gl};
            case 1:
                return new GpuBackend[]{gl, vulkan};
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
