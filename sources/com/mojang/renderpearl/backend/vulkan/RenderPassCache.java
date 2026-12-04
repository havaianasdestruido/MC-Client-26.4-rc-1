package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import it.unimi.dsi.fastutil.ints.IntIntImmutablePair;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkAttachmentDescription2;
import org.lwjgl.vulkan.VkAttachmentReference2;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkRenderPassCreateInfo2;
import org.lwjgl.vulkan.VkSubpassDependency2;
import org.lwjgl.vulkan.VkSubpassDescription2;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/RenderPassCache.class */
public class RenderPassCache implements Destroyable {
    private final VulkanDevice device;
    private final Object2ReferenceOpenHashMap<RenderPassLayout, Object2LongMap<PermutationKey>> renderpasses = new Object2ReferenceOpenHashMap<>();

    public RenderPassCache(final VulkanDevice device) {
        this.device = device;
    }

    @Override // com.mojang.renderpearl.backend.vulkan.Destroyable
    public void destroy() {
        this.renderpasses.values().forEach(renderpassLayout -> {
            renderpassLayout.values().forEach(renderpass -> {
                VK12.vkDestroyRenderPass(this.device.vkDevice(), renderpass, (VkAllocationCallbacks) null);
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/RenderPassCache$PermutationKey.class */
    public static final class PermutationKey extends Record {
        private final long loadOpClear;
        private final long loadOpLoad;
        private final long storeOpStore;
        private static final PermutationKey DEFAULT;
        static final /* synthetic */ boolean $assertionsDisabled;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.RenderPassCache.PermutationKey.toString():java.lang.String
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.RenderPassCache.PermutationKey.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.RenderPassCache.PermutationKey.hashCode():int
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.RenderPassCache.PermutationKey.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.RenderPassCache.PermutationKey.equals(java.lang.Object):boolean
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.RenderPassCache.PermutationKey.equals(java.lang.Object):boolean");
        }

        private PermutationKey(long loadOpClear, long loadOpLoad, long storeOpStore) {
            this.loadOpClear = loadOpClear;
            this.loadOpLoad = loadOpLoad;
            this.storeOpStore = storeOpStore;
        }

        public long loadOpClear() {
            return this.loadOpClear;
        }

        public long loadOpLoad() {
            return this.loadOpLoad;
        }

        public long storeOpStore() {
            return this.storeOpStore;
        }

        static {
            $assertionsDisabled = !RenderPassCache.class.desiredAssertionStatus();
            DEFAULT = new PermutationKey();
        }

        private PermutationKey() {
            this(0L, 0L, 0L);
        }

        private int loadOp(final int attachmentIndex) {
            if (VulkanUtils.hasBit(this.loadOpClear, attachmentIndex)) {
                if ($assertionsDisabled || !VulkanUtils.hasBit(this.loadOpLoad, attachmentIndex)) {
                    return 1;
                }
                throw new AssertionError();
            } else if (VulkanUtils.hasBit(this.loadOpLoad, attachmentIndex)) {
                return 0;
            } else {
                return 2;
            }
        }

        private int storeOp(final int attachmentIndex) {
            if (VulkanUtils.hasBit(this.storeOpStore, attachmentIndex)) {
                return 0;
            }
            return 1;
        }
    }

    private synchronized long getRenderPass(final RenderPassLayout layout, final PermutationKey permutation) {
        VkSubpassDependency2.Buffer subpassDependencies;
        VkAttachmentReference2.Buffer inputAttachmentReferences;
        VkAttachmentReference2.Buffer colorAttachmentReferences;
        VkAttachmentReference2 depthStencilAttachmentReference;
        Object2LongMap<PermutationKey> permutations = (Object2LongMap) this.renderpasses.computeIfAbsent(layout, obj -> {
            return new Object2LongOpenHashMap();
        });
        long cachedRenderPass = permutations.getLong(permutation);
        if (cachedRenderPass != 0) {
            return cachedRenderPass;
        }
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkAttachmentDescription2.Buffer attachmentDescriptions = VkAttachmentDescription2.calloc(layout.attachmentFormats().size(), stack);
            int[] firstSubpassUsingAttachment = new int[layout.attachmentFormats().size()];
            Arrays.fill(firstSubpassUsingAttachment, 64);
            int[] lastSubpassUsingAttachment = new int[layout.attachmentFormats().size()];
            Arrays.fill(lastSubpassUsingAttachment, -1);
            for (int attachmentIndex = 0; attachmentIndex < layout.attachmentFormats().size(); attachmentIndex++) {
                int loadOp = permutation.loadOp(attachmentIndex);
                int storeOp = permutation.storeOp(attachmentIndex);
                if (loadOp != 2) {
                    firstSubpassUsingAttachment[attachmentIndex] = -1;
                }
                if (storeOp != 1) {
                    lastSubpassUsingAttachment[attachmentIndex] = 64;
                }
                VkAttachmentDescription2 attachment = attachmentDescriptions.get(attachmentIndex);
                attachment.format(VulkanConst.toVk(layout.attachmentFormats().get(attachmentIndex))).sType$Default();
                attachment.samples(1);
                attachment.loadOp(loadOp);
                attachment.storeOp(storeOp);
                attachment.stencilLoadOp(loadOp);
                attachment.stencilStoreOp(storeOp);
                attachment.initialLayout(loadOp != 2 ? 1 : 0);
                attachment.finalLayout(1);
            }
            VkSubpassDescription2.Buffer subpasses = VkSubpassDescription2.calloc(layout.subpasses().size(), stack);
            long[] subpassUsedAttachments = new long[layout.subpasses().size()];
            for (int subpassIndex = 0; subpassIndex < layout.subpasses().size(); subpassIndex++) {
                RenderPassLayout.Subpass subpass = layout.subpasses().get(subpassIndex);
                if (!subpass.inputAttachments().isEmpty()) {
                    inputAttachmentReferences = VkAttachmentReference2.calloc(subpass.inputAttachments().size(), stack);
                    for (int inputAttachmentLocation = 0; inputAttachmentLocation < subpass.inputAttachments().size(); inputAttachmentLocation++) {
                        int inputAttachmentIndex = subpass.inputAttachments().getByte(inputAttachmentLocation);
                        VkAttachmentReference2 attachmentReference = inputAttachmentReferences.get(inputAttachmentLocation).sType$Default();
                        attachmentReference.attachment(inputAttachmentIndex);
                        attachmentReference.layout(1);
                        if (inputAttachmentIndex != -1) {
                            attachmentReference.aspectMask(VulkanConst.formatAspectMask(layout.attachmentFormats().get(inputAttachmentIndex)));
                            int i = subpassIndex;
                            subpassUsedAttachments[i] = subpassUsedAttachments[i] | (1 << inputAttachmentIndex);
                            firstSubpassUsingAttachment[inputAttachmentIndex] = Math.min(firstSubpassUsingAttachment[inputAttachmentIndex], subpassIndex);
                            lastSubpassUsingAttachment[inputAttachmentIndex] = Math.max(lastSubpassUsingAttachment[inputAttachmentIndex], subpassIndex);
                        }
                    }
                } else {
                    inputAttachmentReferences = null;
                }
                if (!subpass.colorAttachments().isEmpty()) {
                    colorAttachmentReferences = VkAttachmentReference2.calloc(subpass.colorAttachments().size(), stack);
                    for (int colorAttachmentLocation = 0; colorAttachmentLocation < subpass.colorAttachments().size(); colorAttachmentLocation++) {
                        int colorAttachmentIndex = subpass.colorAttachments().getByte(colorAttachmentLocation);
                        VkAttachmentReference2 attachmentReference2 = colorAttachmentReferences.get(colorAttachmentLocation).sType$Default();
                        attachmentReference2.attachment(colorAttachmentIndex);
                        attachmentReference2.layout(1);
                        if (colorAttachmentIndex != -1) {
                            attachmentReference2.aspectMask(VulkanConst.formatAspectMask(layout.attachmentFormats().get(colorAttachmentIndex)));
                            int i2 = subpassIndex;
                            subpassUsedAttachments[i2] = subpassUsedAttachments[i2] | (1 << colorAttachmentIndex);
                            firstSubpassUsingAttachment[colorAttachmentIndex] = Math.min(firstSubpassUsingAttachment[colorAttachmentIndex], subpassIndex);
                            lastSubpassUsingAttachment[colorAttachmentIndex] = Math.max(lastSubpassUsingAttachment[colorAttachmentIndex], subpassIndex);
                        }
                    }
                } else {
                    colorAttachmentReferences = null;
                }
                if (subpass.depthStencilAttachment() != -1) {
                    int i3 = subpassIndex;
                    subpassUsedAttachments[i3] = subpassUsedAttachments[i3] | (1 << subpass.depthStencilAttachment());
                    firstSubpassUsingAttachment[subpass.depthStencilAttachment()] = Math.min(firstSubpassUsingAttachment[subpass.depthStencilAttachment()], subpassIndex);
                    lastSubpassUsingAttachment[subpass.depthStencilAttachment()] = Math.max(lastSubpassUsingAttachment[subpass.depthStencilAttachment()], subpassIndex);
                    depthStencilAttachmentReference = VkAttachmentReference2.calloc(stack).sType$Default();
                    depthStencilAttachmentReference.attachment(subpass.depthStencilAttachment());
                    depthStencilAttachmentReference.layout(1);
                    depthStencilAttachmentReference.aspectMask(VulkanConst.formatAspectMask(layout.attachmentFormats().get(subpass.depthStencilAttachment())));
                } else {
                    depthStencilAttachmentReference = null;
                }
                VkSubpassDescription2 vkSubpass = subpasses.get(subpassIndex).sType$Default();
                vkSubpass.pInputAttachments(inputAttachmentReferences);
                if (colorAttachmentReferences != null) {
                    vkSubpass.colorAttachmentCount(colorAttachmentReferences.limit());
                    vkSubpass.pColorAttachments(colorAttachmentReferences);
                }
                vkSubpass.pDepthStencilAttachment(depthStencilAttachmentReference);
            }
            for (int subpassIndex2 = 0; subpassIndex2 < layout.subpasses().size(); subpassIndex2++) {
                long preserveAttachmentMask = 0;
                for (int attachmentIndex2 = 0; attachmentIndex2 < layout.attachmentFormats().size(); attachmentIndex2++) {
                    if (firstSubpassUsingAttachment[attachmentIndex2] <= subpassIndex2 && lastSubpassUsingAttachment[attachmentIndex2] >= subpassIndex2 && !VulkanUtils.hasBit(subpassUsedAttachments[subpassIndex2], attachmentIndex2)) {
                        preserveAttachmentMask |= 1 << attachmentIndex2;
                    }
                }
                if (preserveAttachmentMask != 0) {
                    VkSubpassDescription2 subpass2 = subpasses.get(subpassIndex2);
                    IntBuffer preserveAttachments = stack.callocInt(Long.bitCount(preserveAttachmentMask));
                    for (int attachmentIndex3 = 0; attachmentIndex3 < layout.attachmentFormats().size(); attachmentIndex3++) {
                        if (VulkanUtils.hasBit(preserveAttachmentMask, attachmentIndex3)) {
                            preserveAttachments.put(attachmentIndex3);
                        }
                    }
                    preserveAttachments.flip();
                    subpass2.pPreserveAttachments(preserveAttachments);
                }
            }
            long[] subpassDependencyMask = new long[layout.subpasses().size()];
            ReferenceArrayList referenceArrayList = new ReferenceArrayList();
            for (int currentSubpassIndex = 1; currentSubpassIndex < layout.subpasses().size(); currentSubpassIndex++) {
                long currentSubpassUsed = subpassUsedAttachments[currentSubpassIndex];
                for (int previousSubpassIndex = currentSubpassIndex - 1; previousSubpassIndex >= 0; previousSubpassIndex--) {
                    if (!VulkanUtils.hasBit(subpassDependencyMask[currentSubpassIndex], previousSubpassIndex)) {
                        long previousSubpassUsed = subpassUsedAttachments[previousSubpassIndex];
                        if (VulkanUtils.hasAnyBit(currentSubpassUsed, previousSubpassUsed)) {
                            int i4 = currentSubpassIndex;
                            subpassDependencyMask[i4] = subpassDependencyMask[i4] | (1 << previousSubpassIndex);
                            int i5 = currentSubpassIndex;
                            subpassDependencyMask[i5] = subpassDependencyMask[i5] | subpassDependencyMask[previousSubpassIndex];
                            referenceArrayList.add(new IntIntImmutablePair(previousSubpassIndex, currentSubpassIndex));
                        }
                    }
                }
            }
            if (!referenceArrayList.isEmpty()) {
                subpassDependencies = VkSubpassDependency2.calloc(referenceArrayList.size(), stack);
                for (int i6 = 0; i6 < referenceArrayList.size(); i6++) {
                    VkSubpassDependency2 subpassDependency = subpassDependencies.get(i6).sType$Default();
                    subpassDependency.srcSubpass(((IntIntPair) referenceArrayList.get(i6)).firstInt());
                    subpassDependency.dstSubpass(((IntIntPair) referenceArrayList.get(i6)).secondInt());
                    subpassDependency.srcStageMask(1920);
                    subpassDependency.dstStageMask(1920);
                    subpassDependency.srcAccessMask(1936);
                    subpassDependency.dstAccessMask(1936);
                    subpassDependency.dependencyFlags(1);
                }
            } else {
                subpassDependencies = null;
            }
            VkRenderPassCreateInfo2 createInfo = VkRenderPassCreateInfo2.calloc(stack).sType$Default();
            createInfo.pAttachments(attachmentDescriptions);
            createInfo.pSubpasses(subpasses);
            createInfo.pDependencies(subpassDependencies);
            LongBuffer returnPtr = stack.callocLong(1);
            VulkanUtils.crashIfFailure(this.device, VK12.vkCreateRenderPass2(this.device.vkDevice(), createInfo, (VkAllocationCallbacks) null, returnPtr), "Failed to create VkRenderPass");
            long oldRenderPass = permutations.put(permutation, returnPtr.get(0));
            if (oldRenderPass != 0) {
                throw new IllegalStateException();
            }
            long renderPass = returnPtr.get(0);
            StringBuilder nameBuilder = new StringBuilder();
            nameBuilder.append("RenderPass(Cached) ");
            nameBuilder.append(layout.name());
            nameBuilder.append('[');
            for (int i7 = 0; i7 < layout.attachmentFormats().size(); i7++) {
                int loadOp2 = permutation.loadOp(i7);
                int storeOp2 = permutation.storeOp(i7);
                if (loadOp2 == 1) {
                    nameBuilder.append('C');
                } else if (loadOp2 == 0) {
                    nameBuilder.append('L');
                } else {
                    nameBuilder.append('D');
                }
                if (storeOp2 == 0) {
                    nameBuilder.append('S');
                } else {
                    nameBuilder.append('D');
                }
                nameBuilder.append(':');
            }
            nameBuilder.setCharAt(nameBuilder.length() - 1, ']');
            VulkanDebug debug = this.device.instance().debug();
            VkDevice vkDevice = this.device.vkDevice();
            Objects.requireNonNull(nameBuilder);
            debug.setObjectName(vkDevice, 18, renderPass, this::toString);
            if (stack != null) {
                stack.close();
            }
            return renderPass;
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

    public long getRenderPass(final RenderPassLayout layout, final List<RenderPassDescriptor.Attachment> attachments) {
        long loadOpClear = 0;
        long loadOpLoad = 0;
        long storeOpStore = 0;
        for (int i = 0; i < attachments.size(); i++) {
            RenderPassDescriptor.Attachment attachment = attachments.get(i);
            if (attachment.clearValue() != null) {
                loadOpClear |= 1 << i;
            } else if (attachment.load()) {
                loadOpLoad |= 1 << i;
            }
            if (attachment.store()) {
                storeOpStore |= 1 << i;
            }
        }
        return getRenderPass(layout, new PermutationKey(loadOpClear, loadOpLoad, storeOpStore));
    }

    public long getRenderPass(final RenderPassLayout layout) {
        return getRenderPass(layout, PermutationKey.DEFAULT);
    }
}
