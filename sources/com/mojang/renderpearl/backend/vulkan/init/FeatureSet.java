package com.mojang.renderpearl.backend.vulkan.init;

import com.mojang.renderpearl.api.device.BackendCreationException;
import com.mojang.renderpearl.backend.vulkan.VulkanUtils;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures2;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/init/FeatureSet.class */
public final class FeatureSet extends Record {
    private final String name;
    private final Set<String> extensions;
    private final Set<VulkanFeature> features;
    private final Condition condition;

    /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.init.FeatureSet.toString():java.lang.String
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final java.lang.String toString() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.init.FeatureSet.toString():java.lang.String");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.init.FeatureSet.hashCode():int
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final int hashCode() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.init.FeatureSet.hashCode():int");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.init.FeatureSet.equals(java.lang.Object):boolean
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public final boolean equals(java.lang.Object r4) {
        /*
            r3 = this;
            r0 = r3
            r1 = r4
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.init.FeatureSet.equals(java.lang.Object):boolean");
    }

    public String name() {
        return this.name;
    }

    public Set<String> extensions() {
        return this.extensions;
    }

    public Set<VulkanFeature> features() {
        return this.features;
    }

    public Condition condition() {
        return this.condition;
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/init/FeatureSet$Condition.class */
    public interface Condition {
        public static final Condition IDENTITY_CONDITION = vkPhysicalDevice -> {
            return true;
        };

        boolean test(VkPhysicalDevice device) throws BackendCreationException;

        static Condition reduce(final Condition a, final Condition b) {
            if (a == b) {
                return a;
            }
            if (a == IDENTITY_CONDITION) {
                return b;
            }
            if (b == IDENTITY_CONDITION) {
                return a;
            }
            return device -> {
                return a.test(device) && b.test(device);
            };
        }
    }

    public FeatureSet(final String name, final Set<String> extensions, final Set<VulkanFeature> features, final Condition condition) {
        this.name = name;
        this.extensions = Set.copyOf(extensions);
        this.features = Set.copyOf(features);
        this.condition = condition;
    }

    public FeatureSet(final String name, final Set<String> extensions, final Set<VulkanFeature> features) {
        this(name, extensions, features, Condition.IDENTITY_CONDITION);
    }

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public FeatureSet(final java.lang.String r7, final java.util.Collection<com.mojang.renderpearl.backend.vulkan.init.FeatureSet> r8) {
        /*
            r6 = this;
            r0 = r8
            java.util.stream.Stream r0 = r0.stream()
            void r1 = (v0) -> { // java.util.function.Function.apply(java.lang.Object):java.lang.Object
                return v0.condition();
            }
            java.util.stream.Stream r0 = r0.map(r1)
            com.mojang.renderpearl.backend.vulkan.init.FeatureSet$Condition r1 = com.mojang.renderpearl.backend.vulkan.init.FeatureSet.Condition.IDENTITY_CONDITION
            void r2 = com.mojang.renderpearl.backend.vulkan.init.FeatureSet.Condition::reduce
            java.lang.Object r0 = r0.reduce(r1, r2)
            com.mojang.renderpearl.backend.vulkan.init.FeatureSet$Condition r0 = (com.mojang.renderpearl.backend.vulkan.init.FeatureSet.Condition) r0
            r9 = r0
            it.unimi.dsi.fastutil.objects.ObjectOpenHashSet r0 = new it.unimi.dsi.fastutil.objects.ObjectOpenHashSet
            r1 = r0
            r1.<init>()
            r10 = r0
            it.unimi.dsi.fastutil.objects.ObjectOpenHashSet r0 = new it.unimi.dsi.fastutil.objects.ObjectOpenHashSet
            r1 = r0
            r1.<init>()
            r11 = r0
            r0 = r8
            java.util.Iterator r0 = r0.iterator()
            r12 = r0
        L3b:
            r0 = r12
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L6e
            r0 = r12
            java.lang.Object r0 = r0.next()
            com.mojang.renderpearl.backend.vulkan.init.FeatureSet r0 = (com.mojang.renderpearl.backend.vulkan.init.FeatureSet) r0
            r13 = r0
            r0 = r10
            r1 = r13
            java.util.Set<java.lang.String> r1 = r1.extensions
            boolean r0 = r0.addAll(r1)
            r0 = r11
            r1 = r13
            java.util.Set<com.mojang.renderpearl.backend.vulkan.init.VulkanFeature> r1 = r1.features
            boolean r0 = r0.addAll(r1)
            goto L3b
        L6e:
            r0 = r6
            r1 = r7
            r2 = r10
            r3 = r11
            r4 = r9
            r0.<init>(r1, r2, r3, r4)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.init.FeatureSet.<init>(java.lang.String, java.util.Collection):void");
    }

    public FeatureSet composite(final FeatureSet other) {
        return new FeatureSet(this.name, List.of(this, other));
    }

    public boolean contains(final FeatureSet other) {
        return this.extensions.containsAll(other.extensions) && this.features.containsAll(other.features);
    }

    public boolean checkCondition(final VkPhysicalDevice device) throws BackendCreationException {
        return this.condition.test(device);
    }

    public boolean isSupported(final VkPhysicalDevice vkPhysicalDevice) throws BackendCreationException {
        return isSupported(vkPhysicalDevice, VulkanUtils.enumerateExtensions(vkPhysicalDevice));
    }

    public boolean isSupported(final VkPhysicalDevice vkPhysicalDevice, final Set<String> deviceSupportedExtensions) throws BackendCreationException {
        if (!deviceSupportedExtensions.containsAll(this.extensions)) {
            return false;
        }
        return allFeaturesSupported(vkPhysicalDevice);
    }

    public boolean allFeaturesSupported(final VkPhysicalDevice vkPhysicalDevice) {
        if (!this.features.isEmpty()) {
            MemoryStack stack = MemoryStack.stackPush();
            try {
                VkPhysicalDeviceFeatures2 supportedFeatures = VulkanUtils.enumerateFeatures(vkPhysicalDevice, this.features, stack);
                for (VulkanFeature feature : this.features) {
                    if (!feature.get(supportedFeatures)) {
                        if (stack != null) {
                            stack.close();
                        }
                        return false;
                    }
                }
                if (stack != null) {
                    stack.close();
                    return true;
                }
                return true;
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
        return true;
    }

    public Set<String> unsupportedExtensions(final Set<String> deviceSupportedExtensions) {
        if (this.extensions.isEmpty()) {
            return Set.of();
        }
        ObjectOpenHashSet objectOpenHashSet = new ObjectOpenHashSet(this.extensions);
        objectOpenHashSet.removeAll(deviceSupportedExtensions);
        if (objectOpenHashSet.isEmpty()) {
            return Set.of();
        }
        return Collections.unmodifiableSet(objectOpenHashSet);
    }

    public Set<String> supportedExtensions(final Set<String> deviceSupportedExtensions) {
        if (this.extensions.isEmpty()) {
            return Set.of();
        }
        ObjectOpenHashSet objectOpenHashSet = new ObjectOpenHashSet();
        for (String extension : this.extensions) {
            if (deviceSupportedExtensions.contains(extension)) {
                objectOpenHashSet.add(extension);
            }
        }
        if (objectOpenHashSet.isEmpty()) {
            return Set.of();
        }
        return Collections.unmodifiableSet(objectOpenHashSet);
    }

    public Set<VulkanFeature> unsupportedFeatures(final VkPhysicalDevice vkPhysicalDevice) {
        ObjectOpenHashSet objectOpenHashSet = new ObjectOpenHashSet();
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPhysicalDeviceFeatures2 featuresChain = VulkanUtils.enumerateFeatures(vkPhysicalDevice, this.features, stack);
            for (VulkanFeature feature : this.features) {
                if (!feature.get(featuresChain)) {
                    objectOpenHashSet.add(feature);
                }
            }
            if (stack != null) {
                stack.close();
            }
            if (objectOpenHashSet.isEmpty()) {
                return Set.of();
            }
            return Collections.unmodifiableSet(objectOpenHashSet);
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

    public Set<VulkanFeature> supportedFeatures(final VkPhysicalDevice vkPhysicalDevice) {
        ObjectOpenHashSet objectOpenHashSet = new ObjectOpenHashSet();
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPhysicalDeviceFeatures2 featuresChain = VulkanUtils.enumerateFeatures(vkPhysicalDevice, this.features, stack);
            for (VulkanFeature feature : this.features) {
                if (feature.get(featuresChain)) {
                    objectOpenHashSet.add(feature);
                }
            }
            if (stack != null) {
                stack.close();
            }
            if (objectOpenHashSet.isEmpty()) {
                return Set.of();
            }
            return Collections.unmodifiableSet(objectOpenHashSet);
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
