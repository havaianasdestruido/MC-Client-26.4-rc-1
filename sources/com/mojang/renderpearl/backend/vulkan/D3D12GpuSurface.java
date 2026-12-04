package com.mojang.renderpearl.backend.vulkan;

import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.device.GpuSurface;
import com.mojang.renderpearl.api.device.SurfaceException;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
import com.mojang.renderpearl.backend.api.GpuSurfaceBackend;
import com.mojang.renderpearl.backend.vulkan.init.FeatureSet;
import com.mojang.renderpearl.util.PlatformUtil;
import com.mojang.renderpearl.util.dx.DXConst;
import com.mojang.renderpearl.util.dx.DXUtils;
import com.mojang.renderpearl.util.dx.Win32Handle;
import com.mojang.renderpearl.util.dx.d3d12.D3D12CommandAllocator;
import com.mojang.renderpearl.util.dx.d3d12.D3D12CommandQueue;
import com.mojang.renderpearl.util.dx.d3d12.D3D12CommandQueueDesc;
import com.mojang.renderpearl.util.dx.d3d12.D3D12Device;
import com.mojang.renderpearl.util.dx.d3d12.D3D12Fence;
import com.mojang.renderpearl.util.dx.d3d12.D3D12GraphicsCommandList;
import com.mojang.renderpearl.util.dx.d3d12.D3D12HeapProperties;
import com.mojang.renderpearl.util.dx.d3d12.D3D12Resource;
import com.mojang.renderpearl.util.dx.d3d12.D3D12ResourceDesc;
import com.mojang.renderpearl.util.dx.dxgi.DXGIAdapter;
import com.mojang.renderpearl.util.dx.dxgi.DXGIFactory5;
import com.mojang.renderpearl.util.dx.dxgi.DXGISampleDesc;
import com.mojang.renderpearl.util.dx.dxgi.DXGISwapchain3;
import com.mojang.renderpearl.util.dx.dxgi.DXGISwapchainDesc1;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.nio.LongBuffer;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import org.lwjgl.sdl.SDLProperties;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.system.JNI;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.KHRExternalMemoryWin32;
import org.lwjgl.vulkan.KHRSynchronization2;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkDependencyInfo;
import org.lwjgl.vulkan.VkExternalImageFormatProperties;
import org.lwjgl.vulkan.VkExternalMemoryImageCreateInfo;
import org.lwjgl.vulkan.VkExternalSemaphoreProperties;
import org.lwjgl.vulkan.VkImageBlit;
import org.lwjgl.vulkan.VkImageCreateInfo;
import org.lwjgl.vulkan.VkImageFormatProperties2;
import org.lwjgl.vulkan.VkImageMemoryBarrier2;
import org.lwjgl.vulkan.VkImageSubresourceLayers;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.lwjgl.vulkan.VkImportMemoryWin32HandleInfoKHR;
import org.lwjgl.vulkan.VkImportSemaphoreWin32HandleInfoKHR;
import org.lwjgl.vulkan.VkMemoryAllocateInfo;
import org.lwjgl.vulkan.VkMemoryBarrier2;
import org.lwjgl.vulkan.VkMemoryDedicatedAllocateInfo;
import org.lwjgl.vulkan.VkMemoryRequirements;
import org.lwjgl.vulkan.VkMemoryWin32HandlePropertiesKHR;
import org.lwjgl.vulkan.VkOffset3D;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceExternalImageFormatInfo;
import org.lwjgl.vulkan.VkPhysicalDeviceExternalSemaphoreInfo;
import org.lwjgl.vulkan.VkPhysicalDeviceIDProperties;
import org.lwjgl.vulkan.VkPhysicalDeviceImageFormatInfo2;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties2;
import org.lwjgl.vulkan.VkSemaphoreCreateInfo;
import org.lwjgl.vulkan.VkSemaphoreTypeCreateInfo;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/D3D12GpuSurface.class */
public class D3D12GpuSurface implements GpuSurfaceBackend {
    private static final Logger LOGGER;
    private final VulkanDevice vulkanDevice;
    private final long win32Window;
    private final D3D12Device d3d12Device;
    private final int nodeMask;
    private final D3D12CommandQueue commandQueue;
    private final D3D12Fence fence;
    private final Win32Handle fenceSharedHandle;
    private final long vkImportedSemaphore;
    private boolean blitModeActive;
    private DXGISwapchain3 swapchain;
    private int swapchainWidth;
    private int swapchainHeight;
    private D3D12GraphicsCommandList commandList;
    static final /* synthetic */ boolean $assertionsDisabled;
    private final DXGIFactory5 dxgiFactory = DXGIFactory5.create();
    private long fenceValue = 0;
    private final List<D3D12Resource> dxImagesToClose = new ReferenceArrayList();
    private final List<D3D12Resource> dxgiSwapchainImages = new ReferenceArrayList();
    private final List<D3D12Resource> d3dBlitTargets = new ReferenceArrayList();
    private final List<Win32Handle> blitTargetHandles = new ReferenceArrayList();
    private final LongList vkImportedImages = new LongArrayList();
    private final LongList vkImportedImageMemories = new LongArrayList();
    private GpuSurface.PresentMode mode = GpuSurface.PresentMode.IMMEDIATE;
    private final List<D3D12CommandAllocator> allocators = new ReferenceArrayList();
    private final boolean allowTearing = this.dxgiFactory.checkTearingSupport();

    static {
        $assertionsDisabled = !D3D12GpuSurface.class.desiredAssertionStatus();
        LOGGER = LogUtils.getLogger();
    }

    public static boolean available(final VkPhysicalDevice device, final FeatureSet enabledFeatureSet) {
        if (!environmentMeetsBasicRequirements()) {
            return false;
        }
        return checkPhysicalDeviceImportCapabilities(device, enabledFeatureSet);
    }

    private static boolean environmentMeetsBasicRequirements() {
        if (!PlatformUtil.IS_WINDOWS || PlatformUtil.IS_AARCH64) {
            return false;
        }
        if ("1".equals(System.getenv("ENABLE_VULKAN_RENDERDOC_CAPTURE"))) {
            LOGGER.info("DXGI disabled with renderdoc attached");
            return false;
        } else if ("1".equals(System.getenv("RENDERPEARL_DISABLE_DXGI_PRESENT"))) {
            LOGGER.info("DXGI manually disabled");
            return false;
        } else {
            boolean dllLoadFailed = false;
            Path sys32 = Path.of(System.getenv("SystemRoot"), new String[]{"System32"});
            try {
                System.load(sys32.resolve("dxgi.dll").toAbsolutePath().toString());
            } catch (Throwable e) {
                LOGGER.warn("Failed to load DXGI", e);
                dllLoadFailed = true;
            }
            try {
                System.load(sys32.resolve("d3d12.dll").toAbsolutePath().toString());
            } catch (Throwable e2) {
                LOGGER.warn("Failed to load D3D12", e2);
                dllLoadFailed = true;
            }
            return !dllLoadFailed;
        }
    }

    private static boolean checkPhysicalDeviceImportCapabilities(final VkPhysicalDevice device, final FeatureSet enabledFeatureSet) {
        if (!enabledFeatureSet.contains(VulkanFeatureSets.DXGI_FEATURESET)) {
            return false;
        }
        boolean capable = true;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPhysicalDeviceImageFormatInfo2 info = VkPhysicalDeviceImageFormatInfo2.calloc(stack).sType$Default();
            VkPhysicalDeviceExternalImageFormatInfo externalInfo = VkPhysicalDeviceExternalImageFormatInfo.calloc(stack).sType$Default();
            info.pNext(externalInfo);
            info.format(37);
            info.type(1);
            info.tiling(0);
            info.usage(2);
            externalInfo.handleType(64);
            VkImageFormatProperties2 properties2 = VkImageFormatProperties2.calloc(stack).sType$Default();
            VkExternalImageFormatProperties externalProperties = VkExternalImageFormatProperties.calloc(stack).sType$Default();
            properties2.pNext(externalProperties);
            VK12.vkGetPhysicalDeviceImageFormatProperties2(device, info, properties2);
            if ((externalProperties.externalMemoryProperties().externalMemoryFeatures() & 4) == 0) {
                LOGGER.info("Vulkan unable to import D3D12 images");
                capable = false;
            }
            if (stack != null) {
                stack.close();
            }
            stack = MemoryStack.stackPush();
            try {
                VkPhysicalDeviceExternalSemaphoreInfo info2 = VkPhysicalDeviceExternalSemaphoreInfo.calloc(stack).sType$Default();
                info2.handleType(8);
                VkExternalSemaphoreProperties properties = VkExternalSemaphoreProperties.calloc(stack).sType$Default();
                VK12.vkGetPhysicalDeviceExternalSemaphoreProperties(device, info2, properties);
                if ((properties.externalSemaphoreFeatures() & 2) == 0) {
                    LOGGER.info("Vulkan unable to import D3D12 fence");
                    capable = false;
                }
                if (stack != null) {
                    stack.close();
                }
                MemoryStack stack2 = MemoryStack.stackPush();
                try {
                    VkPhysicalDeviceProperties2 deviceProperties = VkPhysicalDeviceProperties2.calloc(stack2).sType$Default();
                    VkPhysicalDeviceIDProperties deviceIDProperties = VkPhysicalDeviceIDProperties.calloc(stack2).sType$Default();
                    deviceProperties.pNext(deviceIDProperties);
                    VK12.vkGetPhysicalDeviceProperties2(device, deviceProperties);
                    if (deviceIDProperties.deviceLUIDValid()) {
                        DXGIFactory5 dxgiFactory = DXGIFactory5.create();
                        if (!dxgiFactory.adapterWithLuidExists(MemorySegment.ofAddress(deviceIDProperties.deviceLUID().getLong(0)))) {
                            LOGGER.info("Unable to find D3D12 device with LUID matching Vulkan device");
                            capable = false;
                        }
                        if (dxgiFactory != null) {
                            dxgiFactory.close();
                        }
                    } else {
                        LOGGER.info("Vulkan device doesn't have D3D12 LUID");
                        capable = false;
                    }
                    if (stack2 != null) {
                        stack2.close();
                    }
                    return capable;
                } finally {
                    if (stack2 != null) {
                        try {
                            stack2.close();
                        } catch (Throwable th) {
                            th.addSuppressed(th);
                        }
                    }
                }
            } finally {
            }
        } finally {
        }
    }

    public D3D12GpuSurface(final VulkanDevice vulkanDevice, final long window) {
        this.vulkanDevice = vulkanDevice;
        this.win32Window = SDLProperties.SDL_GetPointerProperty(SDLVideo.SDL_GetWindowProperties(window), "SDL.window.win32.hwnd", 0L);
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPhysicalDeviceProperties2 deviceProperties = VkPhysicalDeviceProperties2.calloc(stack).sType$Default();
            VkPhysicalDeviceIDProperties deviceIDProperties = VkPhysicalDeviceIDProperties.calloc(stack).sType$Default();
            deviceProperties.pNext(deviceIDProperties);
            VK12.vkGetPhysicalDeviceProperties2(vulkanDevice.vkDevice().getPhysicalDevice(), deviceProperties);
            this.nodeMask = deviceIDProperties.deviceNodeMask();
            DXGIAdapter adapter = this.dxgiFactory.enumAdapterByLuid(MemorySegment.ofAddress(deviceIDProperties.deviceLUID().getLong(0)));
            this.d3d12Device = adapter.createD3D12Device(DXConst.D3D_FEATURE_LEVEL_11_0);
            if (adapter != null) {
                adapter.close();
            }
            if (stack != null) {
                stack.close();
            }
            Arena arena = Arena.ofConfined();
            try {
                D3D12CommandQueueDesc desc = new D3D12CommandQueueDesc(arena);
                desc.type(0);
                desc.priority(0);
                desc.flags(0);
                desc.nodeMask(this.nodeMask);
                this.commandQueue = this.d3d12Device.createCommandQueue(desc);
                if (arena != null) {
                    arena.close();
                }
                this.fence = this.d3d12Device.createFence(0L, 1);
                this.fenceSharedHandle = this.d3d12Device.createSharedHandle(this.fence);
                stack = MemoryStack.stackPush();
                try {
                    VkSemaphoreTypeCreateInfo semaphoreTypeCreateInfo = VkSemaphoreTypeCreateInfo.calloc(stack).sType$Default();
                    semaphoreTypeCreateInfo.semaphoreType(1);
                    semaphoreTypeCreateInfo.initialValue(0L);
                    VkSemaphoreCreateInfo semaphoreCreateInfo = VkSemaphoreCreateInfo.calloc(stack).sType$Default();
                    semaphoreCreateInfo.pNext(semaphoreTypeCreateInfo);
                    LongBuffer semaphoreHandlePtr = stack.callocLong(1);
                    VulkanUtils.crashIfFailure(vulkanDevice, VK12.vkCreateSemaphore(vulkanDevice.vkDevice(), semaphoreCreateInfo, (VkAllocationCallbacks) null, semaphoreHandlePtr), "Failed to create present VkSemaphore");
                    this.vkImportedSemaphore = semaphoreHandlePtr.get(0);
                    VkImportSemaphoreWin32HandleInfoKHR importInfo = VkImportSemaphoreWin32HandleInfoKHR.calloc(stack).sType$Default();
                    importInfo.semaphore(this.vkImportedSemaphore);
                    importInfo.handleType(8);
                    importInfo.handle(this.fenceSharedHandle.handle());
                    VulkanUtils.crashIfFailure(vulkanDevice, JNI.callPPI(vulkanDevice.vkDevice().address(), importInfo.address(), vulkanDevice.vkDevice().getCapabilities().vkImportSemaphoreWin32HandleKHR), "Failed to import D3D12 Fence");
                    if (stack != null) {
                        stack.close();
                    }
                } finally {
                }
            } catch (Throwable th) {
                if (arena != null) {
                    try {
                        arena.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } finally {
        }
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        destroySwapchain();
        VK12.vkDestroySemaphore(this.vulkanDevice.vkDevice(), this.vkImportedSemaphore, (VkAllocationCallbacks) null);
        this.fenceSharedHandle.close();
        this.fence.close();
        this.commandQueue.close();
        this.d3d12Device.close();
        this.dxgiFactory.close();
    }

    private void destroySwapchain() {
        if (this.swapchain == null) {
            return;
        }
        VK12.vkDeviceWaitIdle(this.vulkanDevice.vkDevice());
        D3D12CommandQueue d3D12CommandQueue = this.commandQueue;
        D3D12Fence d3D12Fence = this.fence;
        long j = this.fenceValue + 1;
        this.fenceValue = j;
        d3D12CommandQueue.signal(d3D12Fence, j);
        this.fence.waitValue(this.fenceValue);
        for (int i = 0; i < this.vkImportedImages.size(); i++) {
            VK12.vkDestroyImage(this.vulkanDevice.vkDevice(), this.vkImportedImages.getLong(i), (VkAllocationCallbacks) null);
            VK12.vkFreeMemory(this.vulkanDevice.vkDevice(), this.vkImportedImageMemories.getLong(i), (VkAllocationCallbacks) null);
        }
        this.blitTargetHandles.forEach((v0) -> {
            v0.close();
        });
        this.dxImagesToClose.forEach((v0) -> {
            v0.close();
        });
        this.allocators.forEach((v0) -> {
            v0.close();
        });
        if (this.commandList != null) {
            this.commandList.close();
            this.commandList = null;
        }
        this.swapchain.close();
        this.swapchain = null;
        this.vkImportedImages.clear();
        this.vkImportedImageMemories.clear();
        this.blitTargetHandles.clear();
        this.d3dBlitTargets.clear();
        this.dxgiSwapchainImages.clear();
        this.dxImagesToClose.clear();
        this.allocators.clear();
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public boolean isDXGI() {
        return true;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void configure(final GpuSurface.Configuration config) throws SurfaceException {
        this.mode = config.presentMode();
        if (this.swapchainWidth == config.width() && this.swapchainHeight == config.height()) {
            return;
        }
        destroySwapchain();
        this.swapchainWidth = config.width();
        this.swapchainHeight = config.height();
        this.blitModeActive = true;
        Arena arena = Arena.ofConfined();
        try {
            DXGISwapchainDesc1 swapchainDesc = new DXGISwapchainDesc1(arena);
            swapchainDesc.width(this.swapchainWidth);
            swapchainDesc.height(this.swapchainHeight);
            swapchainDesc.format(28);
            swapchainDesc.stereo(false);
            DXGISampleDesc sampleDesc = swapchainDesc.sampleDesc();
            sampleDesc.count(1);
            sampleDesc.quality(0);
            swapchainDesc.bufferUsage(0);
            swapchainDesc.bufferCount(3);
            swapchainDesc.scaling(0);
            swapchainDesc.swapEffect(4);
            swapchainDesc.alphaMode(3);
            swapchainDesc.flags(this.allowTearing ? 2048 : 0);
            this.swapchain = this.dxgiFactory.createSwapchain(this.commandQueue, this.win32Window, swapchainDesc);
            this.dxgiFactory.makeWindowAssociation(this.win32Window, 3);
            this.swapchain.setMaximumLatency(2);
            if (arena != null) {
                arena.close();
            }
            for (int i = 0; i < 3; i++) {
                D3D12Resource image = this.swapchain.getBuffer(i);
                this.dxgiSwapchainImages.add(image);
                this.dxImagesToClose.add(image);
                if (!this.blitModeActive) {
                    this.d3dBlitTargets.add(image);
                }
            }
            if (this.blitModeActive) {
                arena = Arena.ofConfined();
                try {
                    D3D12HeapProperties heapProperties = new D3D12HeapProperties(arena);
                    heapProperties.type(1);
                    heapProperties.cpuPageProperty(0);
                    heapProperties.memoryPoolPreference(0);
                    heapProperties.creationNodeMask(this.nodeMask);
                    heapProperties.visibleNodeMask(this.nodeMask);
                    D3D12ResourceDesc desc = new D3D12ResourceDesc(arena);
                    desc.dimension(3);
                    desc.width(this.swapchainWidth);
                    desc.height(this.swapchainHeight);
                    desc.depthOrArrayStride((short) 1);
                    desc.mipLevels((short) 1);
                    desc.format(28);
                    desc.sampleDesc().count(1);
                    desc.sampleDesc().quality(0);
                    desc.layout(0);
                    desc.flags(0);
                    D3D12Resource blitTarget = this.d3d12Device.createCommittedResource(heapProperties, 1, desc, 0);
                    this.d3dBlitTargets.add(blitTarget);
                    this.dxImagesToClose.add(blitTarget);
                    if (arena != null) {
                        arena.close();
                    }
                    for (int i2 = 0; i2 < 3; i2++) {
                        this.allocators.add(this.d3d12Device.createCommandAllocator(0));
                    }
                    this.commandList = this.d3d12Device.createCommandList(this.nodeMask, 0, (D3D12CommandAllocator) this.allocators.getFirst());
                } finally {
                }
            }
            int sharedImageCount = this.d3dBlitTargets.size();
            for (int i3 = 0; i3 < sharedImageCount; i3++) {
                this.blitTargetHandles.add(this.d3d12Device.createSharedHandle(this.d3dBlitTargets.get(i3)));
            }
            MemoryStack stack = MemoryStack.stackPush();
            try {
                VkExternalMemoryImageCreateInfo externalMemoryImageCreateInfo = VkExternalMemoryImageCreateInfo.calloc(stack).sType$Default();
                externalMemoryImageCreateInfo.handleTypes(64);
                VkImageCreateInfo imageCreateInfo = VkImageCreateInfo.calloc(stack).sType$Default();
                imageCreateInfo.pNext(externalMemoryImageCreateInfo);
                imageCreateInfo.imageType(1);
                imageCreateInfo.format(37);
                imageCreateInfo.extent().set(this.swapchainWidth, this.swapchainHeight, 1);
                imageCreateInfo.mipLevels(1);
                imageCreateInfo.arrayLayers(1);
                imageCreateInfo.samples(1);
                imageCreateInfo.tiling(0);
                imageCreateInfo.usage(2);
                imageCreateInfo.initialLayout(0);
                LongBuffer handleReturn = stack.callocLong(1);
                for (int i4 = 0; i4 < sharedImageCount; i4++) {
                    VulkanUtils.crashIfFailure(this.vulkanDevice, VK12.vkCreateImage(this.vulkanDevice.vkDevice(), imageCreateInfo, (VkAllocationCallbacks) null, handleReturn), "Failed to create swapchain image for import");
                    this.vkImportedImages.add(handleReturn.get(0));
                }
                VkMemoryWin32HandlePropertiesKHR handleMemoryRequirements = VkMemoryWin32HandlePropertiesKHR.calloc(stack).sType$Default();
                VkMemoryRequirements vulkanMemoryRequirements = VkMemoryRequirements.calloc(stack);
                VkMemoryDedicatedAllocateInfo dedicatedInfo = VkMemoryDedicatedAllocateInfo.calloc(stack).sType$Default();
                VkImportMemoryWin32HandleInfoKHR importInfo = VkImportMemoryWin32HandleInfoKHR.calloc(stack).sType$Default();
                VkMemoryAllocateInfo allocInfo = VkMemoryAllocateInfo.calloc(stack).sType$Default();
                allocInfo.pNext(importInfo).pNext(dedicatedInfo);
                for (int i5 = 0; i5 < sharedImageCount; i5++) {
                    VulkanUtils.crashIfFailure(this.vulkanDevice, KHRExternalMemoryWin32.vkGetMemoryWin32HandlePropertiesKHR(this.vulkanDevice.vkDevice(), 64, this.blitTargetHandles.get(i5).handle(), handleMemoryRequirements), "Failed to get D3D12 memory requirements");
                    VK12.vkGetImageMemoryRequirements(this.vulkanDevice.vkDevice(), this.vkImportedImages.getLong(i5), vulkanMemoryRequirements);
                    int memoryTypeBits = handleMemoryRequirements.memoryTypeBits() & vulkanMemoryRequirements.memoryTypeBits();
                    int memoryTypeIndex = Integer.numberOfTrailingZeros(memoryTypeBits);
                    if (memoryTypeBits == 0) {
                        throw new IllegalStateException("No available memory type " + Integer.toBinaryString(handleMemoryRequirements.memoryTypeBits()) + " & " + Integer.toBinaryString(vulkanMemoryRequirements.memoryTypeBits()));
                    }
                    dedicatedInfo.image(this.vkImportedImages.getLong(i5));
                    importInfo.handleType(64);
                    importInfo.handle(this.blitTargetHandles.get(i5).handle());
                    allocInfo.allocationSize(vulkanMemoryRequirements.size());
                    allocInfo.memoryTypeIndex(memoryTypeIndex);
                    handleReturn.put(0, 0L);
                    VulkanUtils.crashIfFailure(this.vulkanDevice, VK12.vkAllocateMemory(this.vulkanDevice.vkDevice(), allocInfo, (VkAllocationCallbacks) null, handleReturn), "Failed to import D3D12 image memory");
                    this.vkImportedImageMemories.add(handleReturn.get(0));
                }
                for (int i6 = 0; i6 < sharedImageCount; i6++) {
                    VulkanUtils.crashIfFailure(this.vulkanDevice, VK12.vkBindImageMemory(this.vulkanDevice.vkDevice(), this.vkImportedImages.getLong(i6), this.vkImportedImageMemories.getLong(i6), 0L), "Failed to bind swapchain image memory");
                }
                if (stack != null) {
                    stack.close();
                }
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
        } finally {
        }
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public boolean isSuboptimal() {
        return false;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void acquireNextTexture() throws SurfaceException {
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void blitFromTexture(final CommandEncoderBackend commandEncoder, final GpuTextureView textureView) {
        if (this.swapchain == null) {
            throw new IllegalStateException();
        }
        int currentImageIndex = this.swapchain.currentBackBufferIndex();
        VulkanCommandEncoder vulkanCommandEncoder = (VulkanCommandEncoder) commandEncoder;
        VkCommandBuffer blitCommandBuffer = vulkanCommandEncoder.allocateAndBeginTransientCommandBuffer();
        long vkBlitTarget = this.vkImportedImages.getLong(currentImageIndex % this.vkImportedImages.size());
        D3D12Resource d3dBlitTarget = this.d3dBlitTargets.get(currentImageIndex % this.vkImportedImages.size());
        MemoryStack stack = MemoryStack.stackGet();
        MemoryStack push = stack.push();
        try {
            VkImageMemoryBarrier2.Buffer imageBarrier = VkImageMemoryBarrier2.calloc(1, stack).sType$Default();
            imageBarrier.srcStageMask(0L);
            imageBarrier.srcAccessMask(0L);
            imageBarrier.dstStageMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
            imageBarrier.dstAccessMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
            imageBarrier.oldLayout(0);
            imageBarrier.newLayout(7);
            imageBarrier.srcQueueFamilyIndex(-1);
            imageBarrier.dstQueueFamilyIndex(-1);
            imageBarrier.image(vkBlitTarget);
            VkImageSubresourceRange subresourceRange = imageBarrier.subresourceRange();
            subresourceRange.aspectMask(1);
            subresourceRange.baseMipLevel(0);
            subresourceRange.levelCount(1);
            subresourceRange.baseArrayLayer(0);
            subresourceRange.layerCount(1);
            VkDependencyInfo depinfo = VkDependencyInfo.calloc(stack).sType$Default();
            depinfo.pImageMemoryBarriers(imageBarrier);
            KHRSynchronization2.vkCmdPipelineBarrier2KHR(blitCommandBuffer, depinfo);
            if (push != null) {
                push.close();
            }
            MemoryStack push2 = stack.push();
            try {
                int copyWidth = Math.min(this.swapchainWidth, textureView.getWidth(0));
                int copyHeight = Math.min(this.swapchainHeight, textureView.getHeight(0));
                VkOffset3D.Buffer srcOffsets = VkOffset3D.calloc(2, stack);
                srcOffsets.x(0).y(0).z(0);
                srcOffsets.position(1);
                srcOffsets.x(copyWidth).y(copyHeight).z(1);
                srcOffsets.position(0);
                VkOffset3D.Buffer dstOffsets = VkOffset3D.calloc(2, stack);
                dstOffsets.x(0).y(copyHeight).z(0);
                dstOffsets.position(1);
                dstOffsets.x(copyWidth).y(0).z(1);
                dstOffsets.position(0);
                VkImageSubresourceLayers srcSubresource = VkImageSubresourceLayers.calloc(stack);
                srcSubresource.aspectMask(1);
                srcSubresource.mipLevel(textureView.baseMipLevel());
                srcSubresource.baseArrayLayer(0);
                srcSubresource.layerCount(1);
                VkImageSubresourceLayers dstSubresource = VkImageSubresourceLayers.calloc(stack);
                dstSubresource.aspectMask(1);
                dstSubresource.mipLevel(0);
                dstSubresource.baseArrayLayer(0);
                dstSubresource.layerCount(1);
                VkImageBlit.Buffer blitRegion = VkImageBlit.calloc(1, stack);
                blitRegion.srcSubresource(srcSubresource);
                blitRegion.srcOffsets(srcOffsets);
                blitRegion.dstSubresource(dstSubresource);
                blitRegion.dstOffsets(dstOffsets);
                VK12.vkCmdBlitImage(blitCommandBuffer, ((VulkanGpuTexture) textureView.texture()).vkImage(), 1, vkBlitTarget, 7, blitRegion, 0);
                if (push2 != null) {
                    push2.close();
                }
                push2 = stack.push();
                try {
                    VkImageMemoryBarrier2.Buffer imageBarrier2 = VkImageMemoryBarrier2.calloc(1, stack).sType$Default();
                    imageBarrier2.srcStageMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
                    imageBarrier2.srcAccessMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
                    imageBarrier2.dstStageMask(65536L);
                    imageBarrier2.dstAccessMask(0L);
                    imageBarrier2.oldLayout(7);
                    imageBarrier2.newLayout(1);
                    imageBarrier2.srcQueueFamilyIndex(this.vulkanDevice.graphicsQueue().queueFamilyIndex());
                    imageBarrier2.dstQueueFamilyIndex(-2);
                    imageBarrier2.image(vkBlitTarget);
                    VkImageSubresourceRange subresourceRange2 = imageBarrier2.subresourceRange();
                    subresourceRange2.aspectMask(1);
                    subresourceRange2.baseMipLevel(0);
                    subresourceRange2.levelCount(1);
                    subresourceRange2.baseArrayLayer(0);
                    subresourceRange2.layerCount(1);
                    VkMemoryBarrier2.Buffer memoryBarrier = VkMemoryBarrier2.calloc(1, stack).sType$Default();
                    memoryBarrier.srcStageMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
                    memoryBarrier.srcAccessMask(2048L);
                    memoryBarrier.dstStageMask(65536L);
                    memoryBarrier.dstAccessMask(98304L);
                    VkDependencyInfo depinfo2 = VkDependencyInfo.calloc(stack).sType$Default();
                    depinfo2.pMemoryBarriers(memoryBarrier);
                    depinfo2.pImageMemoryBarriers(imageBarrier2);
                    KHRSynchronization2.vkCmdPipelineBarrier2KHR(blitCommandBuffer, depinfo2);
                    if (push2 != null) {
                        push2.close();
                    }
                    VulkanUtils.crashIfFailure(this.vulkanDevice, VK12.vkEndCommandBuffer(blitCommandBuffer), "Failed to end VkCommandBuffer");
                    vulkanCommandEncoder.execute(blitCommandBuffer);
                    long j = this.vkImportedSemaphore;
                    long j2 = this.fenceValue + 1;
                    this.fenceValue = j2;
                    vulkanCommandEncoder.signalSemaphore(j, j2, NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
                    DXUtils.crashIfFailure(this.commandQueue.wait(this.fence, this.fenceValue));
                    if (this.blitModeActive) {
                        D3D12CommandAllocator allocator = this.allocators.get(currentImageIndex);
                        allocator.reset();
                        if (!$assertionsDisabled && this.commandList == null) {
                            throw new AssertionError();
                        }
                        this.commandList.reset(allocator);
                        this.commandList.copyResource(this.dxgiSwapchainImages.get(currentImageIndex), d3dBlitTarget);
                        this.commandList.end();
                        this.commandQueue.executeCommandList(this.commandList);
                    }
                } finally {
                }
            } finally {
            }
        } finally {
            if (push != null) {
                try {
                    push.close();
                } catch (Throwable th) {
                    th.addSuppressed(th);
                }
            }
        }
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void present() {
        int present;
        if (this.swapchain == null) {
            throw new IllegalStateException();
        }
        switch (this.mode) {
            case IMMEDIATE:
                present = this.swapchain.present(0, 512);
                break;
            case MAILBOX:
                present = this.swapchain.present(1, 4);
                break;
            case FIFO:
                present = this.swapchain.present(1, 0);
                break;
            case FIFO_RELAXED:
                throw new IllegalStateException();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        int presentCode = present;
        DXUtils.crashIfFailure(presentCode);
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public Collection<GpuSurface.PresentMode> supportedPresentModes() {
        if (this.allowTearing) {
            return Set.of(GpuSurface.PresentMode.IMMEDIATE, GpuSurface.PresentMode.MAILBOX, GpuSurface.PresentMode.FIFO);
        }
        return Set.of(GpuSurface.PresentMode.MAILBOX, GpuSurface.PresentMode.FIFO);
    }
}
