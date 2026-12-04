package com.mojang.renderpearl.api.pipeline;

import com.mojang.renderpearl.api.GpuFormat;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteImmutableList;
import it.unimi.dsi.fastutil.bytes.ByteList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/RenderPassLayout.class */
public class RenderPassLayout {
    public static final int MAXIMUM_ATTACHMENTS = 64;
    public static final int MAXIMUM_SUBPASSES = 64;
    public static final int MAX_COLOR_ATTACHMENTS = 4;
    public static final int MAX_INPUT_ATTACHMENTS = 4;
    public static final int ATTACHMENT_UNUSED = -1;
    private final String name;
    private final List<GpuFormat> attachmentFormats;
    private final List<Subpass> subpasses;
    private final ByteList compatibilityKey;
    private final int compatabilityHash;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !RenderPassLayout.class.desiredAssertionStatus();
    }

    public static Builder builder(final String name) {
        return new Builder(name);
    }

    public static RenderPassLayout simple(final String name, final GpuFormat format, final int count) {
        GpuFormat[] formatArray = new GpuFormat[count];
        Arrays.fill(formatArray, format);
        return simple(name, formatArray);
    }

    public static RenderPassLayout simple(final String name, final GpuFormat format, final int count, final GpuFormat depthStencil) {
        GpuFormat[] formatArray = new GpuFormat[count + 1];
        Arrays.fill(formatArray, format);
        formatArray[count] = depthStencil;
        return simple(name, formatArray);
    }

    public static RenderPassLayout simple(final String name, final GpuFormat firstAttachmentFormat, final GpuFormat... additionalAttachmentFormats) {
        GpuFormat[] formatArray = new GpuFormat[additionalAttachmentFormats.length + 1];
        formatArray[0] = firstAttachmentFormat;
        System.arraycopy(additionalAttachmentFormats, 0, formatArray, 1, additionalAttachmentFormats.length);
        return simple(name, formatArray);
    }

    private static RenderPassLayout simple(final String name, final GpuFormat[] formats) {
        if (formats.length < 1) {
            throw new IllegalArgumentException("At least one attachment required");
        }
        boolean hasDepthAttachment = false;
        for (GpuFormat attachmentFormat : formats) {
            if (attachmentFormat.hasDepthAspect() || attachmentFormat.hasStencilAspect()) {
                if (hasDepthAttachment) {
                    throw new IllegalArgumentException("Only one depth/stencil attachment may be specified for a simple RenderPass");
                }
                hasDepthAttachment = true;
            }
        }
        Builder builder = builder(name);
        Builder.Subpass subpass = builder.withSubpass(name);
        for (GpuFormat attachmentFormat2 : formats) {
            Builder.Attachment attachment = builder.withAttachment(attachmentFormat2);
            if (attachmentFormat2.hasColorAspect()) {
                subpass.withColorAttachment(attachment);
            } else {
                subpass.withDepthAttachment(attachment);
            }
        }
        return builder.build();
    }

    private RenderPassLayout(final String name, final List<Builder.Attachment> attachments, final List<Builder.Subpass> builderPasses) {
        this.name = name;
        this.attachmentFormats = attachments.stream().map((v0) -> {
            return v0.format();
        }).toList();
        ReferenceArrayList<Subpass> referenceArrayList = new ReferenceArrayList();
        for (int index = 0; index < builderPasses.size(); index++) {
            Builder.Subpass subpass = builderPasses.get(index);
            ByteArrayList inputAttachments = new ByteArrayList();
            ObjectListIterator it = subpass.inputAttachments.iterator();
            while (it.hasNext()) {
                Builder.Attachment attachment = (Builder.Attachment) it.next();
                if (attachment == null) {
                    inputAttachments.add((byte) -1);
                } else {
                    inputAttachments.add((byte) attachments.indexOf(attachment));
                }
            }
            ByteArrayList colorAttachments = new ByteArrayList();
            ObjectListIterator it2 = subpass.colorAttachments.iterator();
            while (it2.hasNext()) {
                Builder.Attachment attachment2 = (Builder.Attachment) it2.next();
                if (attachment2 == null) {
                    colorAttachments.add((byte) -1);
                } else {
                    colorAttachments.add((byte) attachments.indexOf(attachment2));
                }
            }
            int depthAttachmentIndex = subpass.depthAttachment != null ? attachments.indexOf(subpass.depthAttachment) : -1;
            referenceArrayList.add(new Subpass(subpass.name, this, index, new ByteImmutableList(inputAttachments), new ByteImmutableList(colorAttachments), depthAttachmentIndex));
        }
        this.subpasses = List.copyOf(referenceArrayList);
        ByteArrayList compatKey = new ByteArrayList();
        compatKey.add((byte) this.attachmentFormats.size());
        compatKey.add((byte) referenceArrayList.size());
        if (!$assertionsDisabled && GpuFormat.values().length >= 256) {
            throw new AssertionError();
        }
        for (GpuFormat attachmentFormat : this.attachmentFormats) {
            int ordinal = attachmentFormat.ordinal();
            compatKey.add((byte) ordinal);
            compatKey.add((byte) (ordinal >> 8));
        }
        for (Subpass subpass2 : referenceArrayList) {
            subpass2.addToCompatKey(compatKey);
        }
        this.compatibilityKey = new ByteImmutableList(compatKey);
        this.compatabilityHash = this.compatibilityKey.hashCode();
    }

    public String name() {
        return this.name;
    }

    public List<GpuFormat> attachmentFormats() {
        return this.attachmentFormats;
    }

    public List<Subpass> subpasses() {
        return this.subpasses;
    }

    public Subpass subpass(final int index) {
        if (index < 0 || index > this.subpasses.size()) {
            throw new IllegalArgumentException("Subpass index out of range");
        }
        return this.subpasses.get(index);
    }

    public int hashCode() {
        return this.compatabilityHash;
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof RenderPassLayout)) {
            return false;
        }
        RenderPassLayout other = (RenderPassLayout) obj;
        if (this.compatabilityHash != other.compatabilityHash) {
            return false;
        }
        return this.compatibilityKey.equals(other.compatibilityKey);
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/RenderPassLayout$Subpass.class */
    public static class Subpass {
        private final String name;
        private final RenderPassLayout renderPassLayout;
        private final int index;
        private final ByteList inputAttachments;
        private final ByteList colorAttachments;
        private final int depthStencilAttachment;

        private Subpass(final String name, final RenderPassLayout renderPassLayout, final int index, final ByteList inputAttachments, final ByteList colorAttachments, final int depthStencilAttachment) {
            this.name = name;
            this.renderPassLayout = renderPassLayout;
            this.index = index;
            this.inputAttachments = inputAttachments;
            this.colorAttachments = colorAttachments;
            this.depthStencilAttachment = depthStencilAttachment;
        }

        private void addToCompatKey(final ByteArrayList compatKey) {
            compatKey.add((byte) this.inputAttachments.size());
            compatKey.add((byte) this.colorAttachments.size());
            compatKey.addAll(this.inputAttachments);
            compatKey.addAll(this.colorAttachments);
            compatKey.add((byte) this.depthStencilAttachment);
        }

        public String name() {
            return this.name;
        }

        public RenderPassLayout renderPassLayout() {
            return this.renderPassLayout;
        }

        public int index() {
            return this.index;
        }

        public ByteList inputAttachments() {
            return this.inputAttachments;
        }

        public ByteList colorAttachments() {
            return this.colorAttachments;
        }

        public int depthStencilAttachment() {
            return this.depthStencilAttachment;
        }

        public int hashCode() {
            return this.renderPassLayout.hashCode() ^ this.index;
        }

        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof Subpass)) {
                return false;
            }
            Subpass other = (Subpass) obj;
            if (other.index != this.index) {
                return false;
            }
            return this.renderPassLayout.equals(other.renderPassLayout);
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/RenderPassLayout$Builder.class */
    public static class Builder {
        private final String name;
        private final List<Attachment> attachments = new ReferenceArrayList();
        private final List<Subpass> subpasses = new ReferenceArrayList();

        /* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/RenderPassLayout$Builder$Attachment.class */
        public static final class Attachment extends Record {
            private final GpuFormat format;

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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.api.pipeline.RenderPassLayout.Builder.Attachment.toString():java.lang.String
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
                */
            public final java.lang.String toString() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.api.pipeline.RenderPassLayout.Builder.Attachment.toString():java.lang.String");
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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.api.pipeline.RenderPassLayout.Builder.Attachment.hashCode():int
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
                */
            public final int hashCode() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.api.pipeline.RenderPassLayout.Builder.Attachment.hashCode():int");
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
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.api.pipeline.RenderPassLayout.Builder.Attachment.equals(java.lang.Object):boolean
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
                */
            public final boolean equals(java.lang.Object r4) {
                /*
                    r3 = this;
                    r0 = r3
                    r1 = r4
                    // decode failed: Can't encode constant CLASS as encoded value
                    r2 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.api.pipeline.RenderPassLayout.Builder.Attachment.equals(java.lang.Object):boolean");
            }

            public Attachment(GpuFormat format) {
                this.format = format;
            }

            public GpuFormat format() {
                return this.format;
            }
        }

        public Builder(final String name) {
            this.name = name;
        }

        public RenderPassLayout build() {
            return new RenderPassLayout(this.name, this.attachments, this.subpasses);
        }

        public Attachment withAttachment(final GpuFormat format) {
            if (this.attachments.size() >= 64) {
                throw new IllegalStateException("Cannot add another attachment, maximum reached");
            }
            Attachment attachment = new Attachment(format);
            this.attachments.add(attachment);
            return attachment;
        }

        public List<Attachment> withAttachments(final GpuFormat format, final int count) {
            ReferenceArrayList referenceArrayList = new ReferenceArrayList();
            for (int i = 0; i < count; i++) {
                referenceArrayList.add(withAttachment(format));
            }
            return referenceArrayList;
        }

        public Subpass withSubpass(final String name) {
            if (this.subpasses.size() >= 64) {
                throw new IllegalStateException("Cannot add another subpass, maximum reached");
            }
            Subpass subpass = new Subpass(this, name, this.subpasses.size());
            this.subpasses.add(subpass);
            return subpass;
        }

        /* loaded from: client (1).jar:com/mojang/renderpearl/api/pipeline/RenderPassLayout$Builder$Subpass.class */
        public class Subpass {
            private final String name;
            private final int index;
            private final ReferenceArrayList<Attachment> inputAttachments;
            private final ReferenceArrayList<Attachment> colorAttachments;
            private Attachment depthAttachment;
            final /* synthetic */ Builder this$0;

            public Subpass(final Builder this$0, final String name, final int index) {
                Objects.requireNonNull(this$0);
                this.this$0 = this$0;
                this.inputAttachments = new ReferenceArrayList<>();
                this.colorAttachments = new ReferenceArrayList<>();
                this.name = name;
                this.index = index;
            }

            public int index() {
                return this.index;
            }

            public Subpass withInputAttachments(final List<Attachment> attachments) {
                attachments.forEach(this::withInputAttachment);
                return this;
            }

            public Subpass withInputAttachment(final Attachment attachment) {
                withInputAttachment(attachment, this.inputAttachments.size());
                return this;
            }

            public Subpass withInputAttachment(final Attachment attachment, final int index) {
                if (index > 4) {
                    throw new IllegalArgumentException("input attachment index " + index + " out of range, maximum 4");
                }
                if (this.inputAttachments.size() <= index) {
                    this.inputAttachments.size(index + 1);
                }
                if (this.inputAttachments.get(index) == attachment) {
                    return this;
                }
                if (attachment != null) {
                    if (!this.this$0.attachments.contains(attachment)) {
                        throw new IllegalArgumentException("Subpass attachment must be from parent RenderPass");
                    }
                    if (hasAttachment(attachment)) {
                        throw new IllegalStateException("Attachment may only be used once within a subpass");
                    }
                }
                this.inputAttachments.set(index, attachment);
                return this;
            }

            public Subpass withColorAttachments(final List<Attachment> attachments) {
                attachments.forEach(this::withColorAttachment);
                return this;
            }

            public Subpass withColorAttachment(final Attachment attachment) {
                withColorAttachment(attachment, this.colorAttachments.size());
                return this;
            }

            public Subpass withColorAttachment(final Attachment attachment, final int index) {
                if (index > 4) {
                    throw new IllegalArgumentException("Color attachment index " + index + " out of range, maximum 4");
                }
                if (this.colorAttachments.size() <= index) {
                    this.colorAttachments.size(index + 1);
                }
                if (this.colorAttachments.get(index) == attachment) {
                    return this;
                }
                if (attachment != null) {
                    if (!this.this$0.attachments.contains(attachment)) {
                        throw new IllegalArgumentException("Subpass attachment must be from parent RenderPass");
                    }
                    if (!attachment.format().hasColorAspect()) {
                        throw new IllegalArgumentException("Color attachment format must have color aspect");
                    }
                    if (hasAttachment(attachment)) {
                        throw new IllegalStateException("Attachment may only be used once within a subpass");
                    }
                }
                this.colorAttachments.set(index, attachment);
                return this;
            }

            public Subpass withDepthAttachment(final Attachment attachment) {
                if (this.depthAttachment == attachment) {
                    return this;
                }
                if (attachment != null) {
                    if (!this.this$0.attachments.contains(attachment)) {
                        throw new IllegalArgumentException("Subpass attachment must be from parent RenderPass");
                    }
                    if (!attachment.format().hasDepthAspect() && !attachment.format.hasStencilAspect()) {
                        throw new IllegalArgumentException("Depth attachment format must have at depth or stencil aspect");
                    }
                    if (hasAttachment(attachment)) {
                        throw new IllegalStateException("Attachment may only be used once within a subpass");
                    }
                }
                this.depthAttachment = attachment;
                return this;
            }

            private boolean hasAttachment(final Attachment attachment) {
                if (this.depthAttachment == attachment || this.colorAttachments.contains(attachment)) {
                    return true;
                }
                return this.inputAttachments.contains(attachment);
            }
        }
    }
}
