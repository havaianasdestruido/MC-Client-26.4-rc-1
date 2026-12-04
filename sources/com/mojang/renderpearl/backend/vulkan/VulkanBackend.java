package com.mojang.renderpearl.backend.vulkan;

import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.device.BackendCreationException;
import com.mojang.renderpearl.api.device.GpuBackend;
import com.mojang.renderpearl.api.device.GpuDebugOptions;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanUtils;
import com.mojang.renderpearl.backend.vulkan.checkpoints.AmdCheckpointExtension;
import com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension;
import com.mojang.renderpearl.backend.vulkan.checkpoints.NoopCheckpointExtension;
import com.mojang.renderpearl.backend.vulkan.checkpoints.NvidiaCheckpointExtension;
import com.mojang.renderpearl.backend.vulkan.init.FeatureSet;
import com.mojang.renderpearl.backend.vulkan.init.VulkanFeature;
import com.mojang.renderpearl.frontend.FrontendGpuDevice;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.lwjgl.PointerBuffer;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDLVulkan;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.util.vma.VmaAllocatorCreateInfo;
import org.lwjgl.util.vma.VmaVulkanFunctions;
import org.lwjgl.vulkan.VK;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkDeviceCreateInfo;
import org.lwjgl.vulkan.VkDeviceQueueCreateInfo;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures2;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties2;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanBackend.class */
public class VulkanBackend implements GpuBackend {
    private static final Logger LOGGER;
    private boolean libraryLoaded;
    private BackendCreationException libraryLoadFailure;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !VulkanBackend.class.desiredAssertionStatus();
        LOGGER = LogUtils.getLogger();
    }

    private static boolean isVulkanLoaderAvailable() {
        try {
            VK.getFunctionProvider();
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public String getName() {
        return "Vulkan";
    }

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public void loadLibrary() throws BackendCreationException {
        if (this.libraryLoaded) {
            return;
        }
        if (this.libraryLoadFailure != null) {
            throw this.libraryLoadFailure;
        }
        if (!isVulkanLoaderAvailable()) {
            this.libraryLoadFailure = new BackendCreationException("Vulkan loader library is missing", BackendCreationException.Reason.VULKAN_LOADER_MISSING);
            throw this.libraryLoadFailure;
        } else if (!SDLVulkan.SDL_Vulkan_LoadLibrary(VK.getFunctionProvider().getPath())) {
            this.libraryLoadFailure = new BackendCreationException("Vulkan is not supported: " + ((String) Objects.requireNonNullElse(SDLError.SDL_GetError(), "<no error>")), BackendCreationException.Reason.PLATFORM_ERROR);
            throw this.libraryLoadFailure;
        } else if (VK.getFunctionProvider().getFunctionAddress("vkGetInstanceProcAddr") != SDLVulkan.SDL_Vulkan_GetVkGetInstanceProcAddr()) {
            this.libraryLoadFailure = new BackendCreationException("vkGetInstanceProcAddr mismatch", BackendCreationException.Reason.PLATFORM_ERROR);
            SDLVulkan.SDL_Vulkan_UnloadLibrary();
            throw this.libraryLoadFailure;
        } else {
            this.libraryLoaded = true;
        }
    }

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public void unloadLibrary() {
        if (!this.libraryLoaded) {
            return;
        }
        SDLVulkan.SDL_Vulkan_UnloadLibrary();
        this.libraryLoaded = false;
    }

    public static BackendCreationException checkBackendAvailable() {
        VulkanBackend probe = new VulkanBackend();
        try {
            probe.loadLibrary();
            try {
                return probe.checkBackendAvailableWithLoadedLibrary();
            } finally {
                probe.unloadLibrary();
            }
        } catch (BackendCreationException e) {
            return e;
        }
    }

    /*  JADX ERROR: JadxRuntimeException in pass: BlockProcessor
        jadx.core.utils.exceptions.JadxRuntimeException: Unreachable block: B:11:0x0032
        	at jadx.core.dex.visitors.blocks.BlockProcessor.checkForUnreachableBlocks(BlockProcessor.java:81)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.processBlocksTree(BlockProcessor.java:47)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.visit(BlockProcessor.java:39)
        */
    private com.mojang.renderpearl.api.device.BackendCreationException checkBackendAvailableWithLoadedLibrary() {
        /*
            r8 = this;
            java.util.Set r0 = com.mojang.renderpearl.backend.vulkan.VulkanFeatureSets.requiredFeatureSets()
            r9 = r0
            java.util.Set r0 = com.mojang.renderpearl.backend.vulkan.VulkanFeatureSets.requiredIfExtensionsAvailableFeatureSets()
            r10 = r0
            com.mojang.renderpearl.backend.vulkan.VulkanInstance r0 = new com.mojang.renderpearl.backend.vulkan.VulkanInstance     // Catch: com.mojang.renderpearl.api.device.BackendCreationException -> L62
            r1 = r0
            java.lang.String r2 = "RenderPearl"
            r3 = 0
            r4 = 0
            r5 = 0
            r6 = 0
            r1.<init>(r2, r3, r4, r5, r6)     // Catch: com.mojang.renderpearl.api.device.BackendCreationException -> L62
            r11 = r0
            r0 = r11
            r1 = r9
            r2 = r10
            com.mojang.renderpearl.backend.vulkan.VulkanPhysicalDevice r0 = findPhysicalDevice(r0, r1, r2)     // Catch: java.lang.Throwable -> L4d com.mojang.renderpearl.api.device.BackendCreationException -> L62
            r12 = r0
            r0 = 0
            r13 = r0
            r0 = r12
            if (r0 == 0) goto L2b
            r0 = r12
            r0.close()     // Catch: java.lang.Throwable -> L4d com.mojang.renderpearl.api.device.BackendCreationException -> L62
        L2b:
            r0 = r11
            r0.close()     // Catch: com.mojang.renderpearl.api.device.BackendCreationException -> L62
            r0 = r13
            return r0
        L32:
            r13 = move-exception
            r0 = r12
            if (r0 == 0) goto L4a
            r0 = r12
            r0.close()     // Catch: java.lang.Throwable -> L41 java.lang.Throwable -> L4d com.mojang.renderpearl.api.device.BackendCreationException -> L62
            goto L4a
        L41:
            r14 = move-exception
            r0 = r13
            r1 = r14
            r0.addSuppressed(r1)     // Catch: java.lang.Throwable -> L4d com.mojang.renderpearl.api.device.BackendCreationException -> L62
        L4a:
            r0 = r13
            throw r0     // Catch: java.lang.Throwable -> L4d com.mojang.renderpearl.api.device.BackendCreationException -> L62
        L4d:
            r12 = move-exception
            r0 = r11
            r0.close()     // Catch: java.lang.Throwable -> L56 com.mojang.renderpearl.api.device.BackendCreationException -> L62
            goto L5f
        L56:
            r13 = move-exception
            r0 = r12
            r1 = r13
            r0.addSuppressed(r1)     // Catch: com.mojang.renderpearl.api.device.BackendCreationException -> L62
        L5f:
            r0 = r12
            throw r0     // Catch: com.mojang.renderpearl.api.device.BackendCreationException -> L62
        L62:
            r11 = move-exception
            r0 = r11
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanBackend.checkBackendAvailableWithLoadedLibrary():com.mojang.renderpearl.api.device.BackendCreationException");
    }

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public long createWindow(final String title, final int width, final int height, final long flags) {
        return SDLVideo.SDL_CreateWindow(title, width, height, 268435456 | flags);
    }

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public GpuDevice createDevice(final String applicationName, final int applicationVersion, final GpuDebugOptions debugOptions) throws BackendCreationException {
        if (!isVulkanLoaderAvailable()) {
            throw new BackendCreationException("Vulkan loader library is missing", BackendCreationException.Reason.VULKAN_LOADER_MISSING);
        }
        Set<FeatureSet> requiredFeatureSets = VulkanFeatureSets.requiredFeatureSets();
        Set<FeatureSet> requiredIfExtensionsAvailableFeatureSets = VulkanFeatureSets.requiredIfExtensionsAvailableFeatureSets();
        Set<FeatureSet> optionalFeatureSets = VulkanFeatureSets.optionalFeatureSets();
        VulkanInstance instance = null;
        VulkanPhysicalDevice physicalDevice = null;
        VkDevice device = null;
        long vma = 0;
        CheckpointExtension checkpointExtension = NoopCheckpointExtension.INSTANCE;
        try {
            boolean renderdocAttached = "1".equals(System.getenv("ENABLE_VULKAN_RENDERDOC_CAPTURE"));
            instance = new VulkanInstance(applicationName, applicationVersion, debugOptions.logLevel(), debugOptions.useLabels() || renderdocAttached, debugOptions.useValidationLayers());
            physicalDevice = findPhysicalDevice(instance, requiredFeatureSets, requiredIfExtensionsAvailableFeatureSets);
            Set<String> deviceExtensions = VulkanUtils.enumerateExtensions(physicalDevice.vkPhysicalDevice());
            ObjectOpenHashSet objectOpenHashSet = new ObjectOpenHashSet(requiredFeatureSets);
            for (FeatureSet featureSet : requiredIfExtensionsAvailableFeatureSets) {
                if (featureSet.isSupported(physicalDevice.vkPhysicalDevice(), deviceExtensions)) {
                    objectOpenHashSet.add(featureSet);
                    LOGGER.info("Enabling required for device FeatureSet [{}]", featureSet.name());
                }
            }
            for (FeatureSet featureSet2 : optionalFeatureSets) {
                if (featureSet2.isSupported(physicalDevice.vkPhysicalDevice(), deviceExtensions)) {
                    if (featureSet2.checkCondition(physicalDevice.vkPhysicalDevice())) {
                        objectOpenHashSet.add(featureSet2);
                        LOGGER.info("Enabling optional FeatureSet [{}]", featureSet2.name());
                    } else {
                        LOGGER.info("Optional FeatureSet [{}] supported but device condition failed and will not be enabled", featureSet2.name());
                    }
                } else {
                    LOGGER.info("Optional FeatureSet [{}] not supported", featureSet2.name());
                }
            }
            if (objectOpenHashSet.contains(VulkanFeatureSets.AMD_BUFFER_MARKER_FEATURESET)) {
                checkpointExtension = new AmdCheckpointExtension();
            } else if (objectOpenHashSet.contains(VulkanFeatureSets.NV_DIAGNOSTIC_CHECKPOINT_FEATURESET)) {
                checkpointExtension = new NvidiaCheckpointExtension();
            }
            FeatureSet enabledFeatures = new FeatureSet("Enabled", objectOpenHashSet);
            device = createDevice(enabledFeatures, physicalDevice);
            vma = createVma(device);
            return new FrontendGpuDevice(new VulkanDevice(instance, physicalDevice, enabledFeatures, device, vma, checkpointExtension), debugOptions);
        } catch (BackendCreationException e) {
            if (vma != 0) {
                Vma.vmaDestroyAllocator(vma);
            }
            if (device != null) {
                VK12.vkDestroyDevice(device, (VkAllocationCallbacks) null);
            }
            if (physicalDevice != null) {
                physicalDevice.close();
            }
            if (instance != null) {
                instance.close();
            }
            throw e;
        }
    }

    private static long createVma(final VkDevice vkDevice) throws BackendCreationException {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VmaVulkanFunctions vmaVulkanFunctions = VmaVulkanFunctions.calloc(stack).set(vkDevice.getPhysicalDevice().getInstance(), vkDevice);
            VmaAllocatorCreateInfo createInfo = VmaAllocatorCreateInfo.calloc(stack).instance(vkDevice.getPhysicalDevice().getInstance()).vulkanApiVersion(VK12.VK_API_VERSION_1_2).device(vkDevice).physicalDevice(vkDevice.getPhysicalDevice()).pVulkanFunctions(vmaVulkanFunctions);
            PointerBuffer pointer = stack.callocPointer(1);
            VulkanUtils.throwIfFailure(Vma.vmaCreateAllocator(createInfo, pointer), "Failed to create VMA allocator", BackendCreationException.Reason.OTHER);
            long j = pointer.get(0);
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

    private static VulkanPhysicalDevice findPhysicalDevice(final VulkanInstance instance, final Set<FeatureSet> requiredFeatureSets, final Set<FeatureSet> requiredIfExtensionsAvailable) throws BackendCreationException {
        BackendCreationException deviceFailureReason = null;
        VkPhysicalDevice selectedDevice = null;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            IntBuffer intBuffer = stack.callocInt(1);
            VulkanUtils.throwIfFailure(VK12.vkEnumeratePhysicalDevices(instance.vkInstance(), intBuffer, (PointerBuffer) null), "Failed to get number of physical devices", BackendCreationException.Reason.VULKAN_NO_DEVICE);
            if (intBuffer.get(0) == 0) {
                throw new BackendCreationException("No Vulkan capable devices", BackendCreationException.Reason.VULKAN_NO_DEVICE);
            }
            PointerBuffer pPhysicalDevices = stack.callocPointer(intBuffer.get(0));
            VulkanUtils.throwIfFailure(VK12.vkEnumeratePhysicalDevices(instance.vkInstance(), intBuffer, pPhysicalDevices), "Failed to get physical devices", BackendCreationException.Reason.VULKAN_NO_DEVICE);
            int numDevices = intBuffer.get(0);
            if (numDevices == 0) {
                throw new BackendCreationException("No Vulkan capable devices", BackendCreationException.Reason.VULKAN_NO_DEVICE);
            }
            boolean allowCPUDevices = System.getProperty("renderpearl.vulkan.allowcpudevice") != null;
            int i = 0;
            while (true) {
                if (i >= numDevices) {
                    break;
                }
                if (pPhysicalDevices.get(i) != 0) {
                    VkPhysicalDevice currentDevice = new VkPhysicalDevice(pPhysicalDevices.get(i), instance.vkInstance());
                    BackendCreationException failureReason = checkDeviceSuitability(currentDevice, requiredFeatureSets, requiredIfExtensionsAvailable);
                    if (failureReason != null) {
                        if (deviceFailureReason == null) {
                            deviceFailureReason = failureReason;
                        }
                    } else if (!allowCPUDevices && isDeviceCpu(currentDevice)) {
                        LOGGER.info("Skipping CPU device: {}", getDeviceName(currentDevice));
                    } else if (selectedDevice == null) {
                        selectedDevice = currentDevice;
                    } else if (isDeviceDiscrete(currentDevice) && !isDeviceDiscrete(selectedDevice)) {
                        LOGGER.info("Preferring discrete GPU: {}", getDeviceName(currentDevice));
                        selectedDevice = currentDevice;
                        break;
                    }
                }
                i++;
            }
            if (stack != null) {
                stack.close();
            }
            if (selectedDevice == null) {
                if (deviceFailureReason == null) {
                    throw new BackendCreationException("No Vulkan capable devices", BackendCreationException.Reason.VULKAN_NO_DEVICE);
                }
                throw deviceFailureReason;
            }
            return new VulkanPhysicalDevice(selectedDevice);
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

    private static boolean deviceMeetsFeatureQueryRequirements(final VkPhysicalDevice vkPhysicalDevice) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPhysicalDeviceProperties properties = VkPhysicalDeviceProperties.calloc(stack);
            VK12.vkGetPhysicalDeviceProperties(vkPhysicalDevice, properties);
            boolean z = properties.apiVersion() >= VK12.VK_API_VERSION_1_1;
            if (stack != null) {
                stack.close();
            }
            return z;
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

    private static boolean isDeviceDiscrete(final VkPhysicalDevice vkPhysicalDevice) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPhysicalDeviceProperties2 deviceProperties = VkPhysicalDeviceProperties2.calloc(stack).sType$Default();
            VK12.vkGetPhysicalDeviceProperties2(vkPhysicalDevice, deviceProperties);
            boolean z = deviceProperties.properties().deviceType() == 2;
            if (stack != null) {
                stack.close();
            }
            return z;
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

    private static boolean isDeviceCpu(final VkPhysicalDevice vkPhysicalDevice) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPhysicalDeviceProperties2 deviceProperties = VkPhysicalDeviceProperties2.calloc(stack).sType$Default();
            VK12.vkGetPhysicalDeviceProperties2(vkPhysicalDevice, deviceProperties);
            boolean z = deviceProperties.properties().deviceType() == 4;
            if (stack != null) {
                stack.close();
            }
            return z;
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

    private static String getDeviceName(final VkPhysicalDevice vkPhysicalDevice) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPhysicalDeviceProperties properties = VkPhysicalDeviceProperties.calloc(stack);
            VK12.vkGetPhysicalDeviceProperties(vkPhysicalDevice, properties);
            String deviceNameString = properties.deviceNameString();
            if (stack != null) {
                stack.close();
            }
            return deviceNameString;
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

    private static BackendCreationException checkDeviceSuitability(final VkPhysicalDevice vkPhysicalDevice, final Set<FeatureSet> requiredFeatureSets, final Set<FeatureSet> requiredIfExtensionsAvailable) throws BackendCreationException {
        if (!deviceMeetsFeatureQueryRequirements(vkPhysicalDevice)) {
            LOGGER.warn("Device [{}] does not support Vulkan 1.1, skipping further capability checks", getDeviceName(vkPhysicalDevice));
            return new BackendCreationException("Device missing capabilities", BackendCreationException.Reason.VULKAN_DEVICE_VERSION_TOO_LOW, List.of("VULKAN_CORE_1_1"));
        }
        VulkanPhysicalDevice physicalDevice = new VulkanPhysicalDevice(vkPhysicalDevice);
        try {
            String deviceName = physicalDevice.deviceName();
            VulkanUtils.DeviceUUID deviceUUID = new VulkanUtils.DeviceUUID(physicalDevice.vkPhysicalDeviceDriverProperties().driverID(), physicalDevice.vkPhysicalDeviceProperties().vendorID(), physicalDevice.vkPhysicalDeviceProperties().deviceID());
            if (VulkanUtils.KNOWN_PROBLEMATIC_DEVICES.contains(deviceUUID)) {
                LOGGER.warn("Device [{}] is known to be problematic, skipping", deviceName);
                BackendCreationException backendCreationException = new BackendCreationException("Device known problematic", BackendCreationException.Reason.VULKAN_KNOWN_PROBLEMATIC, List.of());
                physicalDevice.close();
                return backendCreationException;
            }
            ObjectOpenHashSet<FeatureSet> objectOpenHashSet = new ObjectOpenHashSet(requiredFeatureSets);
            Set<String> deviceExtensions = VulkanUtils.enumerateExtensions(vkPhysicalDevice);
            for (FeatureSet featureSet : requiredIfExtensionsAvailable) {
                if (deviceExtensions.containsAll(featureSet.extensions())) {
                    LOGGER.warn("Device [{}] supports all extensions from FeatureSet [{}], making required", deviceName, featureSet.name());
                    objectOpenHashSet.add(featureSet);
                }
            }
            ReferenceArrayList referenceArrayList = new ReferenceArrayList();
            BackendCreationException.Reason mostProminentReason = null;
            for (FeatureSet featureSet2 : objectOpenHashSet) {
                Set<VulkanFeature> missingFeatures = featureSet2.unsupportedFeatures(vkPhysicalDevice);
                if (!missingFeatures.isEmpty()) {
                    LOGGER.warn("Device [{}] does not support required features from FeatureSet [{}], missing: {}", new Object[]{deviceName, featureSet2.name(), missingFeatures});
                    mostProminentReason = BackendCreationException.Reason.VULKAN_MISSING_FEATURE;
                    for (VulkanFeature missingFeature : missingFeatures) {
                        referenceArrayList.add(missingFeature.name());
                    }
                }
            }
            for (FeatureSet featureSet3 : objectOpenHashSet) {
                Set<String> missingExtensions = featureSet3.unsupportedExtensions(deviceExtensions);
                if (!missingExtensions.isEmpty()) {
                    LOGGER.warn("Device [{}] does not support required extensions from FeatureSet [{}], missing: {}", new Object[]{deviceName, featureSet3.name(), missingExtensions});
                    mostProminentReason = BackendCreationException.Reason.VULKAN_MISSING_EXTENSION;
                    referenceArrayList.addAll(missingExtensions);
                }
            }
            if (physicalDevice.graphicsQueueFamilyAndIndex() == null) {
                LOGGER.warn("Device [{}] does not have a graphics queue", deviceName);
                mostProminentReason = BackendCreationException.Reason.VULKAN_NO_GRAPHICS_QUEUE;
                referenceArrayList.add("COMBINED_GRAPHICS_COMPUTE_PRESENT_QUEUE");
            }
            if (physicalDevice.vkPhysicalDeviceProperties().apiVersion() < VK12.VK_API_VERSION_1_2) {
                LOGGER.warn("Device [{}] does not support Vulkan 1.2", deviceName);
                mostProminentReason = BackendCreationException.Reason.VULKAN_DEVICE_VERSION_TOO_LOW;
                referenceArrayList.add("VULKAN_CORE_1_2");
            }
            if (mostProminentReason != null) {
                LOGGER.debug("Device [{}] is not suitable", deviceName);
                BackendCreationException backendCreationException2 = new BackendCreationException("Device missing capabilities", mostProminentReason, referenceArrayList);
                physicalDevice.close();
                return backendCreationException2;
            } else if ($assertionsDisabled || referenceArrayList.isEmpty()) {
                LOGGER.debug("Device [{}] is suitable", deviceName);
                physicalDevice.close();
                return null;
            } else {
                throw new AssertionError();
            }
        } catch (Throwable th) {
            try {
                physicalDevice.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private static VkDevice createDevice(final FeatureSet featureSet, final VulkanPhysicalDevice physicalDevice) throws BackendCreationException {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPhysicalDeviceFeatures2 deviceFeatures = VkPhysicalDeviceFeatures2.calloc(stack).sType$Default();
            for (VulkanFeature requiredDeviceFeature : featureSet.features()) {
                requiredDeviceFeature.set(deviceFeatures, true, stack);
            }
            Int2IntMap queuesToCreate = physicalDevice.queueFamilyCreateInfoMap();
            VkDeviceQueueCreateInfo.Buffer queueCreationInfo = VkDeviceQueueCreateInfo.calloc(queuesToCreate.size(), stack);
            ObjectIterator it = queuesToCreate.int2IntEntrySet().iterator();
            while (it.hasNext()) {
                Int2IntMap.Entry familyCount = (Int2IntMap.Entry) it.next();
                queueCreationInfo.sType$Default();
                queueCreationInfo.queueFamilyIndex(familyCount.getIntKey());
                queueCreationInfo.pQueuePriorities(stack.callocFloat(familyCount.getIntValue()));
                queueCreationInfo.position(queueCreationInfo.position() + 1);
            }
            queueCreationInfo.position(0);
            PointerBuffer enabledExtensionsBuffer = stack.callocPointer(featureSet.extensions().size());
            for (String name : featureSet.extensions()) {
                enabledExtensionsBuffer.put(stack.UTF8(name));
            }
            enabledExtensionsBuffer.flip();
            VkDeviceCreateInfo deviceCreateInfo = VkDeviceCreateInfo.calloc(stack).sType$Default();
            deviceCreateInfo.pNext(deviceFeatures.pNext());
            deviceCreateInfo.pQueueCreateInfos(queueCreationInfo);
            deviceCreateInfo.ppEnabledExtensionNames(enabledExtensionsBuffer);
            deviceCreateInfo.pEnabledFeatures(deviceFeatures.features());
            PointerBuffer pointer = stack.callocPointer(1);
            VulkanUtils.throwIfFailure(VK12.vkCreateDevice(physicalDevice.vkPhysicalDevice(), deviceCreateInfo, (VkAllocationCallbacks) null, pointer), "Failed to create device", BackendCreationException.Reason.VULKAN_NO_DEVICE);
            VkDevice vkDevice = new VkDevice(pointer.get(0), physicalDevice.vkPhysicalDevice(), deviceCreateInfo);
            if (stack != null) {
                stack.close();
            }
            return vkDevice;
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
}
