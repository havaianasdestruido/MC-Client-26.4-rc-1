package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.PostChainConfig;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/* loaded from: client (1).jar:net/minecraft/client/renderer/PostChain.class */
public class PostChain implements AutoCloseable {
    public static final Identifier MAIN_TARGET_ID = Identifier.withDefaultNamespace("main");
    private final Identifier id;
    private final List<PostPass> passes;
    private final Map<Identifier, PostChainConfig.InternalTarget> internalTargets;
    private final Set<Identifier> externalTargets;
    private final Map<Identifier, RenderTarget> persistentTargets = new HashMap();
    private final Projection projection;
    private final ProjectionMatrixBuffer projectionMatrixBuffer;

    /*  JADX ERROR: Dependency scan failed at insn: 0x0119: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x0119: INVOKE_CUSTOM, method: net.minecraft.client.renderer.PostChain.createPass(net.minecraft.client.renderer.texture.TextureManager, net.minecraft.client.renderer.PostChainConfig$Pass, net.minecraft.resources.Identifier):net.minecraft.client.renderer.PostPass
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
    private static net.minecraft.client.renderer.PostPass createPass(net.minecraft.client.renderer.texture.TextureManager r9, net.minecraft.client.renderer.PostChainConfig.Pass r10, net.minecraft.resources.Identifier r11) throws net.minecraft.client.renderer.ShaderManager.CompilationException {
        /*
            Method dump skipped, instructions count: 603
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.PostChain.createPass(net.minecraft.client.renderer.texture.TextureManager, net.minecraft.client.renderer.PostChainConfig$Pass, net.minecraft.resources.Identifier):net.minecraft.client.renderer.PostPass");
    }

    private PostChain(final Identifier id, final List<PostPass> passes, final Map<Identifier, PostChainConfig.InternalTarget> internalTargets, final Set<Identifier> externalTargets, final Projection projection, final ProjectionMatrixBuffer projectionMatrixBuffer) {
        this.id = id;
        this.passes = passes;
        this.internalTargets = internalTargets;
        this.externalTargets = externalTargets;
        this.projection = projection;
        this.projectionMatrixBuffer = projectionMatrixBuffer;
    }

    public Identifier id() {
        return this.id;
    }

    public static PostChain load(final PostChainConfig config, final TextureManager textureManager, final Set<Identifier> allowedExternalTargets, final Identifier id, final Projection projection, final ProjectionMatrixBuffer projectionMatrixBuffer) throws ShaderManager.CompilationException {
        Set<Identifier> referencedExternalTargets = getReferencedExternalTargets(config);
        Sets.SetView difference = Sets.difference(referencedExternalTargets, allowedExternalTargets);
        if (!difference.isEmpty()) {
            throw new ShaderManager.CompilationException("Referenced external targets are not available in this context: " + String.valueOf(difference));
        }
        ImmutableList.Builder<PostPass> passes = ImmutableList.builder();
        for (int i = 0; i < config.passes().size(); i++) {
            PostChainConfig.Pass pass = config.passes().get(i);
            passes.add(createPass(textureManager, pass, id.withSuffix("/" + i)));
        }
        return new PostChain(id, passes.build(), config.internalTargets(), referencedExternalTargets, projection, projectionMatrixBuffer);
    }

    public static Set<Identifier> getReferencedExternalTargets(final PostChainConfig config) {
        return (Set) config.passes().stream().flatMap((v0) -> {
            return v0.referencedTargets();
        }).filter(targetId -> {
            return !config.internalTargets().containsKey(targetId);
        }).collect(Collectors.toSet());
    }

    public void addToFrame(final FrameGraphBuilder frame, final int screenWidth, final int screenHeight, final TargetBundle providedTargets) {
        this.projection.setSize(screenWidth, screenHeight);
        GpuBufferSlice projectionBuffer = this.projectionMatrixBuffer.getBuffer(this.projection);
        Map<Identifier, ResourceHandle<RenderTarget>> targets = new HashMap<>(this.internalTargets.size() + this.externalTargets.size());
        for (Identifier id : this.externalTargets) {
            targets.put(id, providedTargets.getOrThrow(id));
        }
        for (Map.Entry<Identifier, PostChainConfig.InternalTarget> entry : this.internalTargets.entrySet()) {
            Identifier id2 = entry.getKey();
            PostChainConfig.InternalTarget target = entry.getValue();
            RenderTargetDescriptor descriptor = new RenderTargetDescriptor(target.width().orElse(Integer.valueOf(screenWidth)).intValue(), target.height().orElse(Integer.valueOf(screenHeight)).intValue(), new RenderTargetDescriptor.TextureProperties(ARGB.vector4fFromARGB32(target.clearColor()), GpuFormat.RGBA8_UNORM), RenderTargetDescriptor.TextureProperties.DEFAULT_DEPTH);
            if (target.persistent()) {
                RenderTarget persistentTarget = getOrCreatePersistentTarget(id2, descriptor);
                targets.put(id2, frame.importExternal(id2.toString(), persistentTarget));
            } else {
                targets.put(id2, frame.createInternal(id2.toString(), descriptor));
            }
        }
        for (PostPass pass : this.passes) {
            pass.addToFrame(frame, targets, projectionBuffer);
        }
        for (Identifier id3 : this.externalTargets) {
            providedTargets.replace(id3, targets.get(id3));
        }
    }

    @Deprecated
    public void process(final RenderTarget mainTarget, final GraphicsResourceAllocator resourceAllocator) {
        FrameGraphBuilder frame = new FrameGraphBuilder();
        TargetBundle targets = TargetBundle.of(MAIN_TARGET_ID, frame.importExternal("main", mainTarget));
        addToFrame(frame, mainTarget.width, mainTarget.height, targets);
        frame.execute(resourceAllocator);
    }

    private RenderTarget getOrCreatePersistentTarget(final Identifier id, final RenderTargetDescriptor descriptor) {
        RenderTarget target = this.persistentTargets.get(id);
        if (target == null || target.width != descriptor.width() || target.height != descriptor.height()) {
            if (target != null) {
                target.destroyBuffers();
            }
            target = descriptor.allocate();
            descriptor.prepare(target);
            this.persistentTargets.put(id, target);
        }
        return target;
    }

    public void closePersistentTargets() {
        this.persistentTargets.values().forEach((v0) -> {
            v0.destroyBuffers();
        });
        this.persistentTargets.clear();
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        closePersistentTargets();
        for (PostPass pass : this.passes) {
            pass.close();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/PostChain$TargetBundle.class */
    public interface TargetBundle {
        void replace(Identifier id, ResourceHandle<RenderTarget> handle);

        ResourceHandle<RenderTarget> get(Identifier id);

        static TargetBundle of(final Identifier targetId, final ResourceHandle<RenderTarget> target) {
            return new TargetBundle() { // from class: net.minecraft.client.renderer.PostChain.TargetBundle.1
                private ResourceHandle<RenderTarget> handle;

                {
                    this.handle = ResourceHandle.this;
                }

                @Override // net.minecraft.client.renderer.PostChain.TargetBundle
                public void replace(final Identifier id, final ResourceHandle<RenderTarget> handle) {
                    if (id.equals(targetId)) {
                        this.handle = handle;
                        return;
                    }
                    throw new IllegalArgumentException("No target with id " + String.valueOf(id));
                }

                @Override // net.minecraft.client.renderer.PostChain.TargetBundle
                public ResourceHandle<RenderTarget> get(final Identifier id) {
                    if (id.equals(targetId)) {
                        return this.handle;
                    }
                    return null;
                }
            };
        }

        default ResourceHandle<RenderTarget> getOrThrow(final Identifier id) {
            ResourceHandle<RenderTarget> handle = get(id);
            if (handle == null) {
                throw new IllegalArgumentException("Missing target with id " + String.valueOf(id));
            }
            return handle;
        }
    }
}
