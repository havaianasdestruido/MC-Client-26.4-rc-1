package com.mojang.renderpearl.backend.opengl;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.backend.opengl.Uniform;
import com.mojang.renderpearl.util.ShaderCompileException;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import it.unimi.dsi.fastutil.ints.Int2ReferenceMap;
import it.unimi.dsi.fastutil.ints.Int2ReferenceOpenHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import net.minecraft.network.chat.ComponentUtils;
import org.lwjgl.opengl.GL33C;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlProgram.class */
public class GlProgram implements UncheckedAutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int MAX_LOG_LENGTH = 32768;
    private final Int2ReferenceMap<Uniform> uniforms = new Int2ReferenceOpenHashMap();
    private int maxUniformBinding = 0;
    private Uniform.Ubo pushConstant = null;
    private final int programId;
    private final String debugLabel;

    private GlProgram(final int programId, final String debugLabel) {
        this.programId = programId;
        this.debugLabel = debugLabel;
    }

    public static GlProgram link(final List<GlShaderModule> compiledShaders, final String debugLabel) throws ShaderCompileException {
        int programId = GL33C.glCreateProgram();
        if (programId <= 0) {
            throw new ShaderCompileException("Could not create shader program (returned program ID " + programId + ")");
        }
        for (GlShaderModule shaderModule : compiledShaders) {
            GL33C.glAttachShader(programId, shaderModule.getShaderId());
        }
        GL33C.glLinkProgram(programId);
        int linkStatus = GL33C.glGetProgrami(programId, (int) GlConst.GL_LINK_STATUS);
        String linkMessage = GL33C.glGetProgramInfoLog(programId, 32768);
        if (linkStatus == 0 || linkMessage.contains("Failed for unknown reason")) {
            throw new ShaderCompileException("Error encountered when linking program containing " + shaderList(compiledShaders) + ". Log output: " + linkMessage);
        }
        if (!linkMessage.isEmpty()) {
            LOGGER.info("Info log when linking program containing {}. Log output: {}", shaderList(compiledShaders), linkMessage);
        }
        return new GlProgram(programId, debugLabel);
    }

    private static String shaderList(final List<GlShaderModule> compiledShaders) {
        return (String) compiledShaders.stream().map(shader -> {
            return String.valueOf(shader.getType()) + " " + shader.getLabel();
        }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT));
    }

    public void setupBindGroupLayouts(final GlStateManager stateManager, final List<CompiledRenderPipeline.CreateInfo.Uniform> uniforms) {
        Uniform inputAttachment;
        int nextUboBinding = 0;
        int nextSamplerIndex = 0;
        GL33C.glUseProgram(this.programId);
        int pushConstantBlock = GL33C.glGetUniformBlockIndex(this.programId, GlPipelineRecompiler.PUSH_CONSTANT_BLOCK_NAME);
        if (pushConstantBlock != -1) {
            nextUboBinding = 0 + 1;
            GL33C.glUniformBlockBinding(this.programId, pushConstantBlock, 0);
            this.pushConstant = new Uniform.Ubo(0);
        }
        for (int i = 0; i < uniforms.size(); i++) {
            CompiledRenderPipeline.CreateInfo.Uniform uniformDescription = uniforms.get(i);
            String uniformName = String.format(Locale.ROOT, GlPipelineRecompiler.UNIFORM_FORMAT_STRING, 0, Integer.valueOf(uniformDescription.binding()));
            switch (uniformDescription.type()) {
                case UNIFORM_BUFFER:
                    int index = GL33C.glGetUniformBlockIndex(this.programId, uniformName);
                    if (index == -1) {
                        inputAttachment = null;
                        break;
                    } else {
                        int uboBinding = nextUboBinding;
                        nextUboBinding++;
                        GL33C.glUniformBlockBinding(this.programId, index, uboBinding);
                        inputAttachment = new Uniform.Ubo(uboBinding);
                        break;
                    }
                case TEXEL_BUFFER:
                    int location = GL33C.glGetUniformLocation(this.programId, uniformName);
                    if (location == -1) {
                        inputAttachment = null;
                        break;
                    } else {
                        int samplerIndex = nextSamplerIndex;
                        nextSamplerIndex++;
                        GL33C.glUniform1i(location, samplerIndex);
                        inputAttachment = new Uniform.Utb(stateManager, samplerIndex, (GpuFormat) Objects.requireNonNull(uniformDescription.gpuFormat()));
                        break;
                    }
                case COMBINED_IMAGE_SAMPLER:
                case INPUT_ATTACHMENT:
                    int location2 = GL33C.glGetUniformLocation(this.programId, uniformName);
                    if (location2 == -1) {
                        inputAttachment = null;
                        break;
                    } else {
                        int samplerIndex2 = nextSamplerIndex;
                        nextSamplerIndex++;
                        GL33C.glUniform1i(location2, samplerIndex2);
                        if (uniformDescription.type() == UniformType.COMBINED_IMAGE_SAMPLER) {
                            inputAttachment = new Uniform.Sampler(samplerIndex2);
                            break;
                        } else {
                            inputAttachment = new Uniform.InputAttachment(samplerIndex2);
                            break;
                        }
                    }
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
            Uniform uniform = inputAttachment;
            this.uniforms.put(uniformDescription.binding(), uniform);
        }
        GL33C.glUseProgram(0);
        int maxBinding = 0;
        for (CompiledRenderPipeline.CreateInfo.Uniform uniform2 : uniforms) {
            maxBinding = Math.max(maxBinding, uniform2.binding());
        }
        this.maxUniformBinding = maxBinding;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        this.uniforms.values().forEach((v0) -> {
            UncheckedAutoCloseable.safeClose(v0);
        });
        GL33C.glDeleteProgram(this.programId);
    }

    public Uniform getUniform(final int binding) {
        return (Uniform) this.uniforms.get(binding);
    }

    public int maxUniformBinding() {
        return this.maxUniformBinding;
    }

    @VisibleForTesting
    public int getProgramId() {
        return this.programId;
    }

    public String toString() {
        return this.debugLabel;
    }

    public String getDebugLabel() {
        return this.debugLabel;
    }

    public Uniform.Ubo pushConstant() {
        return this.pushConstant;
    }
}
