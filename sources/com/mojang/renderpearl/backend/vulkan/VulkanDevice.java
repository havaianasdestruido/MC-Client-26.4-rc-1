package com.mojang.renderpearl.backend.vulkan;

import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import com.mojang.renderpearl.api.device.DeviceFeatures;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.device.DeviceLimits;
import com.mojang.renderpearl.api.device.HintsAndWorkarounds;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.BackendRenderPipeline;
import com.mojang.renderpearl.backend.api.GpuDeviceBackend;
import com.mojang.renderpearl.backend.api.GpuSurfaceBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer;
import com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension;
import com.mojang.renderpearl.backend.vulkan.init.FeatureSet;
import com.mojang.renderpearl.util.PlatformUtil;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.vulkan.EXTCalibratedTimestamps;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkBufferCopy;
import org.lwjgl.vulkan.VkCalibratedTimestampInfoEXT;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceLimits;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan11Properties;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanDevice.class */
public class VulkanDevice implements GpuDeviceBackend {
    private static final Logger LOGGER;
    private final VulkanInstance instance;
    private final VkDevice vkDevice;
    private final long vma;
    private final DeviceInfo deviceInfo;
    private final VulkanQueue graphicsQueue;
    private final VulkanQueue computeQueue;
    private final VulkanQueue transferQueue;
    private final boolean isIntegratedIntelMoltenVK;
    private final FeatureSet enabledFeatures;
    private final VulkanCommandEncoder commandEncoder;
    private final CheckpointExtension checkpointExtension;
    private final RenderPassCache renderPassCache = new RenderPassCache(this);
    static final /* synthetic */ boolean $assertionsDisabled;

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public /* bridge */ /* synthetic */ GpuBuffer createBuffer(final Supplier label, final int usage, final long size) {
        return createBuffer((Supplier<String>) label, usage, size);
    }

    static {
        $assertionsDisabled = !VulkanDevice.class.desiredAssertionStatus();
        LOGGER = LogUtils.getLogger();
    }

    public VulkanDevice(final VulkanInstance instance, final VulkanPhysicalDevice physicalDevice, final FeatureSet enabledFeatureSet, final VkDevice vkDevice, final long vma, final CheckpointExtension checkpointExtension) {
        this.instance = instance;
        this.vkDevice = vkDevice;
        this.vma = vma;
        this.enabledFeatures = enabledFeatureSet;
        this.checkpointExtension = checkpointExtension;
        Set<String> extensionNames = new HashSet<>();
        for (String name : instance.getEnabledExtensions()) {
            extensionNames.add(name + " (I)");
        }
        for (String name2 : enabledFeatureSet.extensions()) {
            extensionNames.add(name2 + " (D)");
        }
        VkPhysicalDeviceLimits limits = physicalDevice.vkPhysicalDeviceProperties().limits();
        VkPhysicalDeviceVulkan11Properties vk11Properties = physicalDevice.vkPhysicalDeviceVulkan11Properties();
        int indirectDrawCount = Integer.compareUnsigned(limits.maxDrawIndirectCount(), Integer.MAX_VALUE) > 0 ? Integer.MAX_VALUE : limits.maxDrawIndirectCount();
        int maxTexelBufferElements = Integer.compareUnsigned(limits.maxTexelBufferElements(), Integer.MAX_VALUE) > 0 ? Integer.MAX_VALUE : limits.maxTexelBufferElements();
        this.deviceInfo = new DeviceInfo(physicalDevice.deviceName(), physicalDevice.vendorName(), physicalDevice.driverInfo(), true, "Vulkan", limits.timestampPeriod(), new DeviceLimits((int) limits.maxSamplerAnisotropy(), (int) limits.minUniformBufferOffsetAlignment(), limits.maxImageDimension2D(), vk11Properties.maxMemoryAllocationSize() < 0 ? DynamicGraphMinFixedPoint.SOURCE : vk11Properties.maxMemoryAllocationSize(), physicalDevice.vkPhysicalDeviceMultiDrawPropertiesEXT().maxMultiDrawCount() < 0 ? Integer.MAX_VALUE : physicalDevice.vkPhysicalDeviceMultiDrawPropertiesEXT().maxMultiDrawCount(), indirectDrawCount, maxTexelBufferElements), new DeviceFeatures(D3D12GpuSurface.available(vkDevice.getPhysicalDevice(), enabledFeatureSet), enabledFeatureSet.contains(VulkanFeatureSets.WIREFRAME_FEATURESET), true, enabledFeatureSet.contains(VulkanFeatureSets.MULTI_DRAW_FEATURESET), false, true, true, true, true), Collections.unmodifiableSet(extensionNames), new HintsAndWorkarounds(false, false, PlatformUtil.isAppleSiliconMac(physicalDevice.deviceName()), false), physicalDevice.deviceType());
        IntIntPair graphicsQueueFamily = physicalDevice.graphicsQueueFamilyAndIndex();
        if (!$assertionsDisabled && graphicsQueueFamily == null) {
            throw new AssertionError();
        }
        IntIntPair computeQueueFamily = physicalDevice.computeQueueFamilyAndIndex();
        IntIntPair transferQueueFamily = physicalDevice.transferQueueFamilyAndIndex();
        this.graphicsQueue = new VulkanQueue(this, graphicsQueueFamily.leftInt(), graphicsQueueFamily.rightInt());
        if (computeQueueFamily != null) {
            this.computeQueue = new VulkanQueue(this, computeQueueFamily.leftInt(), computeQueueFamily.rightInt());
        } else {
            this.computeQueue = this.graphicsQueue;
        }
        if (transferQueueFamily != null) {
            this.transferQueue = new VulkanQueue(this, transferQueueFamily.leftInt(), transferQueueFamily.rightInt());
        } else {
            this.transferQueue = this.computeQueue;
        }
        this.isIntegratedIntelMoltenVK = physicalDevice.vkPhysicalDeviceProperties().deviceType() == 1 && physicalDevice.vkPhysicalDeviceProperties().vendorID() == 32902 && physicalDevice.vkPhysicalDeviceDriverProperties().driverID() == 14;
        physicalDevice.close();
        this.commandEncoder = new VulkanCommandEncoder(this);
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public void close() {
        this.renderPassCache.destroy();
        this.checkpointExtension.close();
        this.commandEncoder.destroy();
        Vma.vmaDestroyAllocator(this.vma);
        VK12.vkDestroyDevice(this.vkDevice, (VkAllocationCallbacks) null);
        this.instance.close();
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public DeviceInfo getDeviceInfo() {
        return this.deviceInfo;
    }

    public VulkanInstance instance() {
        return this.instance;
    }

    public VkDevice vkDevice() {
        return this.vkDevice;
    }

    public VulkanQueue graphicsQueue() {
        return this.graphicsQueue;
    }

    public VulkanQueue computeQueue() {
        return this.computeQueue;
    }

    public VulkanQueue transferQueue() {
        return this.transferQueue;
    }

    public long vma() {
        return this.vma;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public GpuSurfaceBackend createSurface(final long windowHandle, final BooleanSupplier isIconified, final boolean dxgi) {
        if (dxgi) {
            if (!this.deviceInfo.features().dxgiSurface()) {
                throw new IllegalArgumentException("DXGI surface unavailable");
            }
            return new D3D12GpuSurface(this, windowHandle);
        }
        return new VulkanGpuSurface(this, windowHandle);
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public VulkanCommandEncoder createCommandEncoder() {
        return this.commandEncoder;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public GpuSampler createSampler(final AddressMode addressModeU, final AddressMode addressModeV, final FilterMode minFilter, final FilterMode magFilter, final int maxAnisotropy, final OptionalDouble maxLod) {
        return new VulkanGpuSampler(this, addressModeU, addressModeV, minFilter, magFilter, maxAnisotropy, maxLod);
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public GpuTexture createTexture(final String label, final int usage, final GpuFormat format, final int width, final int height, final int depthOrLayers, final int mipLevels) {
        return new VulkanGpuTexture(this, usage, (!isDebuggingEnabled() || label == null) ? LocalTime.ROOT_LOCALE : label, format, width, height, depthOrLayers, mipLevels);
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public GpuTextureView createTextureView(final GpuTexture texture, final int baseMipLevel, final int mipLevels) {
        return new VulkanGpuTextureView(this, (VulkanGpuTexture) texture, baseMipLevel, mipLevels);
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public VulkanGpuBuffer createBuffer(final Supplier<String> label, final int usage, final long size) {
        return new VulkanGpuBuffer.Direct(this, label, usage, size, this.isIntegratedIntelMoltenVK);
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public GpuBuffer createBuffer(final Supplier<String> label, final int usage, final ByteBuffer data) {
        VulkanGpuBuffer buffer = createBuffer(label, usage | 8, data.remaining());
        GpuBufferSlice stagingBuffer = this.commandEncoder.transientMemory().uploadStaging(data, 1L, 16);
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkBufferCopy.Buffer regions = VkBufferCopy.calloc(1, stack).srcOffset(stagingBuffer.offset()).dstOffset(0L).size(data.remaining());
            VK12.vkCmdCopyBuffer(this.commandEncoder.objectInitCommandBuffer(), ((VulkanGpuBuffer) stagingBuffer.buffer()).vkBuffer(), buffer.vkBuffer(), regions);
            if (stack != null) {
                stack.close();
            }
            return buffer;
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public List<String> getLastDebugMessages() {
        return List.of();
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public boolean isDebuggingEnabled() {
        return this.instance.debug().enabled();
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public BackendRenderPipeline.Pending compilePipeline(final CompiledRenderPipeline.CreateInfo pipelineCreateInfo) {
        VulkanRenderPipeline pipeline = VulkanRenderPipeline.compile(this, pipelineCreateInfo);
        return () -> {
            return pipeline;
        };
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public GpuQueryPool createTimestampQueryPool(final int size) {
        return new VulkanQueryPool(this, size);
    }

    @Override // com.mojang.renderpearl.backend.api.GpuDeviceBackend
    public long getTimestampCalibrationOffset() {
        double timestampPeriod = this.deviceInfo.timestampPeriod();
        if (!this.enabledFeatures.contains(VulkanFeatureSets.CALIBRATED_TIMESTAMP_FEATURESET)) {
            long deviceTime = this.commandEncoder.getTimestampNow();
            long hostTime = System.nanoTime();
            long deviceTimeInNanos = timestampPeriod == 1.0d ? deviceTime : (long) (deviceTime * timestampPeriod);
            return hostTime - deviceTimeInNanos;
        }
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkCalibratedTimestampInfoEXT.Buffer infos = VkCalibratedTimestampInfoEXT.calloc(2, stack);
            infos.get(0).sType$Default().timeDomain(0);
            infos.get(1).sType$Default().timeDomain(1);
            LongBuffer timestampValues = stack.callocLong(infos.capacity());
            LongBuffer deviation = stack.callocLong(1);
            EXTCalibratedTimestamps.vkGetCalibratedTimestampsEXT(this.vkDevice, infos, timestampValues, deviation);
            long deviceTime2 = timestampValues.get(0);
            long hostTime2 = timestampValues.get(1);
            long deviceInNanos = timestampPeriod == 1.0d ? deviceTime2 : (long) (deviceTime2 * timestampPeriod);
            long j = hostTime2 - deviceInNanos;
            if (stack != null) {
                stack.close();
            }
            return j;
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public CheckpointExtension checkpointExtension() {
        return this.checkpointExtension;
    }

    public RenderPassCache renderpassCache() {
        return this.renderPassCache;
    }
}
