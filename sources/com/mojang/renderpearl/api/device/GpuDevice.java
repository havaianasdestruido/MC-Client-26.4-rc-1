package com.mojang.renderpearl.api.device;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.util.ShaderCompileException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.OptionalDouble;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/device/GpuDevice.class */
public interface GpuDevice {
    GpuSurface createSurface(long windowHandle, final BooleanSupplier isIconified, boolean dxgi);

    CommandEncoder createCommandEncoder();

    GpuSampler createSampler(AddressMode addressModeU, AddressMode addressModeV, FilterMode minFilter, FilterMode magFilter, int maxAnisotropy, OptionalDouble maxLod);

    GpuTexture createTexture(Supplier<String> label, int usage, GpuFormat format, int width, int height, int depthOrLayers, int mipLevels);

    GpuTexture createTexture(String label, int usage, GpuFormat format, int width, int height, int depthOrLayers, int mipLevels);

    GpuTextureView createTextureView(GpuTexture texture);

    GpuTextureView createTextureView(GpuTexture texture, int baseMipLevel, int mipLevels);

    GpuBuffer createBuffer(Supplier<String> label, int usage, long size);

    GpuBuffer createBuffer(Supplier<String> label, int usage, ByteBuffer data);

    List<String> getLastDebugMessages();

    boolean isDebuggingEnabled();

    SpvModule createSpvModule(String name, ByteBuffer spv, ShaderType type, String entryPoint) throws ShaderCompileException;

    CompiledRenderPipeline.Pending compilePipeline(CompiledRenderPipeline.CreateInfo createInfo);

    void close();

    GpuQueryPool createTimestampQueryPool(int size);

    DeviceInfo getDeviceInfo();
}
