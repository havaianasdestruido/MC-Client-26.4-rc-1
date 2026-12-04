package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PolygonMode;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceLists;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:com/mojang/blaze3d/pipeline/RenderPipeline.class */
public class RenderPipeline {
    private final Identifier location;
    private final Map<ShaderType, Identifier> shaders;
    private final ShaderDefines shaderDefines;
    private final List<BindGroupLayout> bindGroupLayouts;
    private final DepthStencilState depthStencilState;
    private final PolygonMode polygonMode;
    private final boolean cull;
    private final List<ColorTargetState> colorTargetStates;
    private final List<VertexFormat> vertexFormatPerBuffer;
    private final PrimitiveTopology primitiveTopology;
    private final int pushConstantSize;

    protected RenderPipeline(final Identifier location, final Map<ShaderType, Identifier> shaders, final ShaderDefines shaderDefines, final Collection<BindGroupLayout> bindGroupLayouts, final ColorTargetState[] colorTargetStates, final DepthStencilState depthStencilState, final PolygonMode polygonMode, final boolean cull, final VertexFormat[] vertexFormatPerBuffer, final PrimitiveTopology primitiveTopology, final int pushConstantSize) {
        this.location = location;
        this.shaders = Collections.unmodifiableMap(new EnumMap(shaders));
        this.shaderDefines = shaderDefines;
        this.bindGroupLayouts = List.copyOf(bindGroupLayouts);
        this.depthStencilState = depthStencilState;
        this.polygonMode = polygonMode;
        this.cull = cull;
        this.colorTargetStates = ReferenceLists.unmodifiable(new ReferenceArrayList(colorTargetStates));
        this.vertexFormatPerBuffer = ReferenceLists.unmodifiable(new ReferenceArrayList(vertexFormatPerBuffer));
        this.primitiveTopology = primitiveTopology;
        this.pushConstantSize = pushConstantSize;
    }

    public String toString() {
        return this.location.toString();
    }

    public PolygonMode getPolygonMode() {
        return this.polygonMode;
    }

    public boolean isCull() {
        return this.cull;
    }

    public List<ColorTargetState> getColorTargetStates() {
        return this.colorTargetStates;
    }

    public DepthStencilState getDepthStencilState() {
        return this.depthStencilState;
    }

    public Identifier getLocation() {
        return this.location;
    }

    public List<VertexFormat> getVertexFormatBindings() {
        return this.vertexFormatPerBuffer;
    }

    public VertexFormat getVertexFormatBinding(final int bindingIndex) {
        return this.vertexFormatPerBuffer.get(bindingIndex);
    }

    public PrimitiveTopology getPrimitiveTopology() {
        return this.primitiveTopology;
    }

    public Map<ShaderType, Identifier> getShaders() {
        return this.shaders;
    }

    public ShaderDefines getShaderDefines() {
        return this.shaderDefines;
    }

    public List<BindGroupLayout> getBindGroupLayouts() {
        return this.bindGroupLayouts;
    }

    public boolean wantsDepthTexture() {
        return this.depthStencilState != null;
    }

    public int pushConstantSize() {
        return this.pushConstantSize;
    }

    public static Builder builder(final Snippet... snippets) {
        Builder builder = new Builder();
        for (Snippet snippet : snippets) {
            builder.withSnippet(snippet);
        }
        return builder;
    }

    public static RenderPipeline fromSnippets(final String location, final Snippet... snippets) {
        return builder(snippets).withLocation(location).build();
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/pipeline/RenderPipeline$Builder.class */
    public static class Builder {
        private int activeColorTargetStateCount;
        private Optional<Identifier> location = Optional.empty();
        private final Map<ShaderType, Identifier> shaders = new EnumMap(ShaderType.class);
        private Optional<ShaderDefines.Builder> definesBuilder = Optional.empty();
        private Optional<Set<BindGroupLayout>> bindGroupLayouts = Optional.empty();
        private Optional<DepthStencilState> depthStencilState = Optional.empty();
        private Optional<PolygonMode> polygonMode = Optional.empty();
        private Optional<Boolean> cull = Optional.empty();
        private final ColorTargetState[] colorTargetStates = new ColorTargetState[8];
        private final VertexFormat[] vertexFormatPerBuffer = new VertexFormat[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS];
        private Optional<PrimitiveTopology> primitiveTopology = Optional.empty();
        private int pushConstantSize = 0;

        private Builder() {
        }

        public Builder withLocation(final String location) {
            this.location = Optional.of(Identifier.withDefaultNamespace(location));
            return this;
        }

        public Builder withLocation(final Identifier location) {
            this.location = Optional.of(location);
            return this;
        }

        public Builder withFragmentShader(final String fragmentShader) {
            return withFragmentShader(Identifier.withDefaultNamespace(fragmentShader));
        }

        public Builder withFragmentShader(final Identifier fragmentShader) {
            this.shaders.put(ShaderType.FRAGMENT, fragmentShader);
            return this;
        }

        public Builder withVertexShader(final String vertexShader) {
            return withVertexShader(Identifier.withDefaultNamespace(vertexShader));
        }

        public Builder withVertexShader(final Identifier vertexShader) {
            this.shaders.put(ShaderType.VERTEX, vertexShader);
            return this;
        }

        public Builder withShaderDefine(final String key) {
            if (this.definesBuilder.isEmpty()) {
                this.definesBuilder = Optional.of(ShaderDefines.builder());
            }
            this.definesBuilder.get().define(key);
            return this;
        }

        public Builder withShaderDefine(final String key, final int value) {
            if (this.definesBuilder.isEmpty()) {
                this.definesBuilder = Optional.of(ShaderDefines.builder());
            }
            this.definesBuilder.get().define(key, value);
            return this;
        }

        public Builder withShaderDefine(final String key, final float value) {
            if (this.definesBuilder.isEmpty()) {
                this.definesBuilder = Optional.of(ShaderDefines.builder());
            }
            this.definesBuilder.get().define(key, value);
            return this;
        }

        public Builder withBindGroupLayout(final BindGroupLayout bindGroupLayout) {
            if (this.bindGroupLayouts.isEmpty()) {
                this.bindGroupLayouts = Optional.of(new ObjectOpenHashSet());
            }
            this.bindGroupLayouts.get().add(bindGroupLayout);
            return this;
        }

        public Builder withPolygonMode(final PolygonMode polygonMode) {
            this.polygonMode = Optional.of(polygonMode);
            return this;
        }

        public Builder withCull(final boolean cull) {
            this.cull = Optional.of(Boolean.valueOf(cull));
            return this;
        }

        public Builder withColorTargetState(final int index, final ColorTargetState colorTargetState) {
            this.colorTargetStates[index] = colorTargetState;
            this.activeColorTargetStateCount = Math.max(this.activeColorTargetStateCount, index + 1);
            return this;
        }

        public Builder withColorTargetStates(final int startIindex, final int endIndex, final Supplier<ColorTargetState> colorTargetState) {
            for (int i = startIindex; i <= endIndex; i++) {
                this.colorTargetStates[i] = colorTargetState.get();
                this.activeColorTargetStateCount = Math.max(this.activeColorTargetStateCount, i + 1);
            }
            return this;
        }

        public Builder withUnusedColorTargetState(final int index) {
            this.colorTargetStates[index] = null;
            this.activeColorTargetStateCount = Math.max(this.activeColorTargetStateCount, index + 1);
            return this;
        }

        public Builder withColorTargetState(final ColorTargetState colorTargetState) {
            return withColorTargetState(0, colorTargetState);
        }

        public Builder withDepthStencilState(final DepthStencilState depthStencilState) {
            this.depthStencilState = Optional.of(depthStencilState);
            return this;
        }

        public Builder withDepthStencilState(final Optional<DepthStencilState> depthStencilState) {
            this.depthStencilState = depthStencilState;
            return this;
        }

        public Builder withVertexBinding(final int bindingIndex, final VertexFormat vertexFormat) {
            this.vertexFormatPerBuffer[bindingIndex] = vertexFormat;
            return this;
        }

        public Builder withPrimitiveTopology(final PrimitiveTopology primitiveTopology) {
            this.primitiveTopology = Optional.of(primitiveTopology);
            return this;
        }

        public Builder withPushConstantSize(final int pushConstantSize) {
            this.pushConstantSize = pushConstantSize;
            return this;
        }

        public Builder withSnippet(final Snippet snippet) {
            this.shaders.putAll(snippet.shaders);
            if (snippet.shaderDefines.isPresent()) {
                if (this.definesBuilder.isEmpty()) {
                    this.definesBuilder = Optional.of(ShaderDefines.builder());
                }
                ShaderDefines snippetDefines = snippet.shaderDefines.get();
                for (Map.Entry<String, String> snippetValue : snippetDefines.values().entrySet()) {
                    this.definesBuilder.get().define(snippetValue.getKey(), snippetValue.getValue());
                }
                for (String flag : snippetDefines.flags()) {
                    this.definesBuilder.get().define(flag);
                }
            }
            snippet.bindGroupLayouts.ifPresent(snippetLayouts -> {
                if (this.bindGroupLayouts.isPresent()) {
                    this.bindGroupLayouts.get().addAll(snippetLayouts);
                } else {
                    this.bindGroupLayouts = Optional.of(new ObjectOpenHashSet(snippetLayouts));
                }
            });
            if (snippet.depthStencilState.isPresent()) {
                this.depthStencilState = snippet.depthStencilState;
            }
            if (snippet.cull.isPresent()) {
                this.cull = snippet.cull;
            }
            for (int i = 0; i < snippet.activeColorTargetStateCount; i++) {
                if (this.colorTargetStates[i] == null && snippet.colorTargetStates[i] != null) {
                    this.colorTargetStates[i] = snippet.colorTargetStates[i];
                }
            }
            this.activeColorTargetStateCount = Math.max(this.activeColorTargetStateCount, snippet.activeColorTargetStateCount);
            for (int i2 = 0; i2 < snippet.vertexFormatPerBuffer.length; i2++) {
                VertexFormat vertexFormat = snippet.vertexFormatPerBuffer[i2];
                if (vertexFormat != null) {
                    this.vertexFormatPerBuffer[i2] = vertexFormat;
                }
            }
            if (snippet.vertexFormatMode.isPresent()) {
                this.primitiveTopology = snippet.vertexFormatMode;
            }
            if (snippet.polygonMode.isPresent()) {
                this.polygonMode = snippet.polygonMode;
            }
            this.pushConstantSize = Math.max(this.pushConstantSize, snippet.pushConstantSize);
            return this;
        }

        public Snippet buildSnippet() {
            return new Snippet(Collections.unmodifiableMap(new EnumMap(this.shaders)), this.definesBuilder.map((v0) -> {
                return v0.build();
            }), this.bindGroupLayouts.map((v0) -> {
                return List.copyOf(v0);
            }), this.colorTargetStates, this.activeColorTargetStateCount, this.depthStencilState, this.polygonMode, this.cull, this.vertexFormatPerBuffer, this.primitiveTopology, this.pushConstantSize);
        }

        public RenderPipeline build() {
            ColorTargetState[] activeColorTargetStates;
            if (this.location.isEmpty()) {
                throw new IllegalStateException("Missing location");
            }
            if (!this.shaders.containsKey(ShaderType.VERTEX)) {
                throw new IllegalStateException("Missing vertex shader");
            }
            if (!this.shaders.containsKey(ShaderType.FRAGMENT)) {
                throw new IllegalStateException("Missing fragment shader");
            }
            if (this.primitiveTopology.isEmpty()) {
                throw new IllegalStateException("Missing primitive topology");
            }
            if (this.activeColorTargetStateCount == 0) {
                activeColorTargetStates = new ColorTargetState[0];
            } else {
                activeColorTargetStates = (ColorTargetState[]) Arrays.copyOf(this.colorTargetStates, this.activeColorTargetStateCount);
            }
            return new RenderPipeline(this.location.get(), this.shaders, this.definesBuilder.orElse(ShaderDefines.builder()).build(), this.bindGroupLayouts.orElse(Collections.emptySet()), activeColorTargetStates, this.depthStencilState.orElse(null), this.polygonMode.orElse(PolygonMode.FILL), this.cull.orElse(true).booleanValue(), this.vertexFormatPerBuffer, this.primitiveTopology.get(), this.pushConstantSize);
        }
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/pipeline/RenderPipeline$Snippet.class */
    public static final class Snippet extends Record {
        private final Map<ShaderType, Identifier> shaders;
        private final Optional<ShaderDefines> shaderDefines;
        private final Optional<List<BindGroupLayout>> bindGroupLayouts;
        private final ColorTargetState[] colorTargetStates;
        private final int activeColorTargetStateCount;
        private final Optional<DepthStencilState> depthStencilState;
        private final Optional<PolygonMode> polygonMode;
        private final Optional<Boolean> cull;
        private final VertexFormat[] vertexFormatPerBuffer;
        private final Optional<PrimitiveTopology> vertexFormatMode;
        private final int pushConstantSize;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.pipeline.RenderPipeline.Snippet.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.pipeline.RenderPipeline.Snippet.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.pipeline.RenderPipeline.Snippet.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.pipeline.RenderPipeline.Snippet.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.blaze3d.pipeline.RenderPipeline.Snippet.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.pipeline.RenderPipeline.Snippet.equals(java.lang.Object):boolean");
        }

        public Snippet(Map<ShaderType, Identifier> shaders, Optional<ShaderDefines> shaderDefines, Optional<List<BindGroupLayout>> bindGroupLayouts, ColorTargetState[] colorTargetStates, int activeColorTargetStateCount, Optional<DepthStencilState> depthStencilState, Optional<PolygonMode> polygonMode, Optional<Boolean> cull, VertexFormat[] vertexFormatPerBuffer, Optional<PrimitiveTopology> vertexFormatMode, int pushConstantSize) {
            this.shaders = shaders;
            this.shaderDefines = shaderDefines;
            this.bindGroupLayouts = bindGroupLayouts;
            this.colorTargetStates = colorTargetStates;
            this.activeColorTargetStateCount = activeColorTargetStateCount;
            this.depthStencilState = depthStencilState;
            this.polygonMode = polygonMode;
            this.cull = cull;
            this.vertexFormatPerBuffer = vertexFormatPerBuffer;
            this.vertexFormatMode = vertexFormatMode;
            this.pushConstantSize = pushConstantSize;
        }

        public Map<ShaderType, Identifier> shaders() {
            return this.shaders;
        }

        public Optional<ShaderDefines> shaderDefines() {
            return this.shaderDefines;
        }

        public Optional<List<BindGroupLayout>> bindGroupLayouts() {
            return this.bindGroupLayouts;
        }

        public ColorTargetState[] colorTargetStates() {
            return this.colorTargetStates;
        }

        public int activeColorTargetStateCount() {
            return this.activeColorTargetStateCount;
        }

        public Optional<DepthStencilState> depthStencilState() {
            return this.depthStencilState;
        }

        public Optional<PolygonMode> polygonMode() {
            return this.polygonMode;
        }

        public Optional<Boolean> cull() {
            return this.cull;
        }

        public VertexFormat[] vertexFormatPerBuffer() {
            return this.vertexFormatPerBuffer;
        }

        public Optional<PrimitiveTopology> vertexFormatMode() {
            return this.vertexFormatMode;
        }

        public int pushConstantSize() {
            return this.pushConstantSize;
        }
    }
}
