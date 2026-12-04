package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.jtracy.TracyClient;
import com.mojang.jtracy.Zone;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.util.ShaderCompileException;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/pipeline/PipelineBuilder.class */
public class PipelineBuilder implements UncheckedAutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final GpuDevice device;
    private final GlslCompiler compiler = new GlslCompiler();

    public PipelineBuilder(final GpuDevice device) {
        this.device = device;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        this.compiler.close();
    }

    private CompiledRenderPipeline.CreateInfo generateBackendCreateInfo(final RenderPipeline pipeline, final RenderPassLayout.Subpass subpass, final ShaderSource shaderSource) {
        int attribLocation;
        EnumMap<ShaderType, SpvModule> shaderSources = new EnumMap<>(ShaderType.class);
        try {
            for (Map.Entry<ShaderType, Identifier> shader : pipeline.getShaders().entrySet()) {
                String source = loadShaderSource(shader.getValue(), shader.getKey(), shaderSource);
                if (source == null) {
                    LOGGER.error("Couldn't find source for {} shader ({})", shader.getKey(), shader.getValue());
                    return null;
                }
                String shaderName = shader.getValue().toString();
                ByteBuffer spirv = this.compiler.compileToSpv(shaderName, source, shader.getKey(), pipeline.getShaderDefines(), shaderSource, this.device.getDeviceInfo());
                SpvModule spvModule = this.device.createSpvModule(shaderName, spirv, shader.getKey(), "main");
                shaderSources.put((EnumMap<ShaderType, SpvModule>) shader.getKey(), (ShaderType) spvModule);
            }
            ReferenceArrayList referenceArrayList = new ReferenceArrayList();
            ReferenceArrayList referenceArrayList2 = new ReferenceArrayList();
            if (shaderSources.containsKey(ShaderType.VERTEX)) {
                SpvModule vertexShader = shaderSources.get(ShaderType.VERTEX);
                List<SpvModule.Reflection.InterfaceVariable> vertexShaderInputs = vertexShader.reflect().inputs();
                Map<String, SpvModule.Reflection.InterfaceVariable> vertexShaderInputsByName = (Map) vertexShaderInputs.stream().collect(Collectors.toUnmodifiableMap((v0) -> {
                    return v0.name();
                }, Function.identity()));
                List<VertexFormat> vertexBindings = pipeline.getVertexFormatBindings();
                String previousElementName = null;
                int previousElementLocation = 0;
                for (int i = 0; i < vertexBindings.size(); i++) {
                    VertexFormat vertexBinding = vertexBindings.get(i);
                    if (vertexBinding != null) {
                        referenceArrayList.add(new CompiledRenderPipeline.CreateInfo.VertexBuffer(i, vertexBinding.getVertexSize(), vertexBinding.getStepRate()));
                        for (VertexFormatElement element : vertexBinding.getElements()) {
                            SpvModule.Reflection.InterfaceVariable input = vertexShaderInputsByName.get(element.name());
                            if (input != null) {
                                if (element.name().equals(previousElementName)) {
                                    attribLocation = previousElementLocation + 1;
                                } else {
                                    attribLocation = input.location();
                                }
                                referenceArrayList2.add(new CompiledRenderPipeline.CreateInfo.AttribBinding(i, attribLocation, element.offset(), element.format()));
                                previousElementName = element.name();
                                previousElementLocation = attribLocation;
                            }
                        }
                    }
                }
            }
            List<BindGroupLayout.UniformDescription> pipelineUniforms = BindGroupLayout.flattenUniforms(pipeline.getBindGroupLayouts());
            Object2ObjectOpenHashMap object2ObjectOpenHashMap = new Object2ObjectOpenHashMap();
            for (BindGroupLayout.UniformDescription pipelineUniform : pipelineUniforms) {
                object2ObjectOpenHashMap.put(pipelineUniform.name(), pipelineUniform);
            }
            Object2IntOpenHashMap<String> uniformBindings = new Object2IntOpenHashMap<>();
            IntArrayList intArrayList = new IntArrayList();
            IntArrayList intArrayList2 = new IntArrayList();
            ReferenceArrayList referenceArrayList3 = new ReferenceArrayList();
            for (SpvModule shader2 : shaderSources.values()) {
                SpvModule.Reflection reflectionInfo = shader2.reflect();
                for (SpvModule.Reflection.Descriptor descriptor : reflectionInfo.descriptors()) {
                    String uniformName = descriptor.name();
                    SpvModule.Reflection.Type type = descriptor.type();
                    BindGroupLayout.UniformDescription pipelineUniform2 = (BindGroupLayout.UniformDescription) object2ObjectOpenHashMap.get(uniformName);
                    if (pipelineUniform2 == null) {
                        throw new ShaderCompileException("Unable to find shader defined uniform (" + uniformName + ")");
                    }
                    int newBinding = uniformBindings.computeIfAbsent(descriptor.name(), obj -> {
                        return uniformBindings.size();
                    });
                    if (newBinding >= intArrayList.size()) {
                        intArrayList.add(descriptor.resourceType());
                        intArrayList2.add(type.dimensions());
                        referenceArrayList3.add(new CompiledRenderPipeline.CreateInfo.Uniform(uniformName, descriptor.inputAttachmentIndex(), newBinding, pipelineUniform2.type(), pipelineUniform2.gpuFormat()));
                    } else if (descriptor.resourceType() != intArrayList.getInt(newBinding)) {
                        throw new ShaderCompileException("Uniform type for " + descriptor.name() + " does not match across all stages");
                    } else {
                        if (type.dimensions() != intArrayList2.getInt(newBinding)) {
                            throw new ShaderCompileException("Uniform dimensions for " + descriptor.name() + " does not match across all stages");
                        }
                    }
                    descriptor.binding(newBinding);
                    descriptor.descriptorSetIndex(0);
                }
            }
            return new CompiledRenderPipeline.CreateInfo(pipeline.getLocation().toString(), List.copyOf(shaderSources.values()), List.copyOf(referenceArrayList), List.copyOf(referenceArrayList2), List.copyOf(referenceArrayList3), pipeline.pushConstantSize(), pipeline.getDepthStencilState(), pipeline.getPolygonMode(), pipeline.isCull(), pipeline.getColorTargetStates(), pipeline.getPrimitiveTopology(), subpass);
        } catch (ShaderCompileException e) {
            LOGGER.error("Couldn't compile pipeline ({}): ", pipeline.getLocation(), e);
            shaderSources.values().forEach((v0) -> {
                v0.close();
            });
            return null;
        }
    }

    public CompletableFuture<CompiledRenderPipeline.Pending> compilePipeline(final RenderPipeline pipeline, final RenderPassLayout.Subpass subpass, final ShaderSource shaderSource, final Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
            return compilePipeline(pipeline, subpass, shaderSource);
        }, executor);
    }

    public CompiledRenderPipeline.Pending compilePipeline(final RenderPipeline pipeline, final RenderPassLayout.Subpass subpass, final ShaderSource shaderSource) {
        Zone tracyZone = TracyClient.beginZone("Frontend Compile and reflection", false);
        try {
            tracyZone.addText(pipeline.getLocation().toString());
            CompiledRenderPipeline.CreateInfo createInfo = generateBackendCreateInfo(pipeline, subpass, shaderSource);
            if (tracyZone != null) {
                tracyZone.close();
            }
            if (createInfo == null) {
                return CompiledRenderPipeline.Pending.NULL;
            }
            CompiledRenderPipeline.Pending pendingPipeline = this.device.compilePipeline(createInfo);
            createInfo.shaders().forEach((v0) -> {
                v0.close();
            });
            return pendingPipeline;
        } catch (Throwable th) {
            if (tracyZone != null) {
                try {
                    tracyZone.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private static String loadShaderSource(final Identifier id, final ShaderType type, final ShaderSource shaderSource) {
        String source = shaderSource.getShader(id, type);
        if (source == null) {
            LOGGER.error("Couldn't find source for {} shader ({})", type, id);
            return null;
        }
        return source;
    }
}
