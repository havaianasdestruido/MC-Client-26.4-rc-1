package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.util.Arrays;
import java.util.Set;
import java.util.function.BiFunction;
import org.lwjgl.opengl.ARBVertexAttribBinding;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.opengl.GLCapabilities;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/VertexArray.class */
public abstract class VertexArray implements UncheckedAutoCloseable {
    protected final int vertexArrayId = GL33C.glGenVertexArrays();

    public abstract void bind(final GpuBufferSlice[] vertexBuffers);

    public static BiFunction<GlProgram, CompiledRenderPipeline.CreateInfo, VertexArray> createSource(final GLCapabilities capabilities, final Set<String> enabledExtensions) {
        if (capabilities.GL_ARB_vertex_attrib_binding && GlDevice.USE_GL_ARB_vertex_attrib_binding) {
            enabledExtensions.add("GL_ARB_vertex_attrib_binding");
            return Separate::new;
        }
        return Emulated::new;
    }

    private VertexArray() {
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        GL33C.glDeleteVertexArrays(this.vertexArrayId);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/VertexArray$Emulated.class */
    public static final class Emulated extends VertexArray {
        private final int[] bufferStride = new int[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS];
        private final int[] bufferDivisor = new int[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS];
        private final int[] bufferIndex = new int[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS];
        private final int[] channelCount = new int[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS];
        private final int[] glType = new int[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS];
        private final boolean[] isInteger = new boolean[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS];
        private final boolean[] isNormalized = new boolean[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS];
        private final int[] elementOffset = new int[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS];

        private Emulated(final GlProgram program, final CompiledRenderPipeline.CreateInfo createInfo) {
            GL33C.glBindVertexArray(this.vertexArrayId);
            for (CompiledRenderPipeline.CreateInfo.VertexBuffer vertexBuffer : createInfo.vertexBuffers()) {
                this.bufferStride[vertexBuffer.bufferSlot()] = vertexBuffer.stride();
                this.bufferDivisor[vertexBuffer.bufferSlot()] = vertexBuffer.stepRate();
            }
            Arrays.fill(this.bufferIndex, -1);
            for (CompiledRenderPipeline.CreateInfo.AttribBinding attribBinding : createInfo.attribBindings()) {
                int attribLocation = attribBinding.location();
                GL33C.glEnableVertexAttribArray(attribLocation);
                this.bufferIndex[attribLocation] = attribBinding.bufferSlot();
                int glExternalId = GlConst.toGlExternalId(attribBinding.format());
                this.glType[attribLocation] = GlConst.toGlType(attribBinding.format());
                this.isInteger[attribLocation] = GlConst.isGlFormatInteger(glExternalId);
                this.isNormalized[attribLocation] = GlConst.isFormatNormalized(attribBinding.format());
                this.channelCount[attribLocation] = GlConst.glFormatChannelCount(glExternalId);
                this.elementOffset[attribLocation] = attribBinding.offset();
            }
            GL33C.glBindVertexArray(0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.VertexArray
        public void bind(final GpuBufferSlice[] vertexBuffers) {
            GL33C.glBindVertexArray(this.vertexArrayId);
            for (int attributeIndex = 0; attributeIndex < CompiledRenderPipeline.CreateInfo.MAX_VERTEX_ATTRIBS; attributeIndex++) {
                if (this.bufferIndex[attributeIndex] != -1) {
                    int vertexBufferIndex = this.bufferIndex[attributeIndex];
                    if (vertexBuffers[vertexBufferIndex] == null) {
                        throw new IllegalStateException("Vertex buffer slot " + vertexBufferIndex + " not specified but required");
                    }
                    GL33C.glBindBuffer((int) GlConst.GL_ARRAY_BUFFER, ((GlBuffer) vertexBuffers[vertexBufferIndex].buffer()).handle());
                    long totalOffset = vertexBuffers[vertexBufferIndex].offset() + this.elementOffset[attributeIndex];
                    if (this.isInteger[attributeIndex]) {
                        GL33C.glVertexAttribIPointer(attributeIndex, this.channelCount[attributeIndex], this.glType[attributeIndex], this.bufferStride[vertexBufferIndex], totalOffset);
                    } else {
                        GL33C.glVertexAttribPointer(attributeIndex, this.channelCount[attributeIndex], this.glType[attributeIndex], this.isNormalized[attributeIndex], this.bufferStride[vertexBufferIndex], totalOffset);
                    }
                    GL33C.glVertexAttribDivisor(attributeIndex, this.bufferDivisor[vertexBufferIndex]);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/VertexArray$Separate.class */
    public static final class Separate extends VertexArray {
        private final boolean needsMesaWorkaround;
        private final int[] strides = new int[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS];

        private Separate(final GlProgram program, final CompiledRenderPipeline.CreateInfo createInfo) {
            if ("Mesa".equals(GL33C.glGetString(7936))) {
                String version = GL33C.glGetString(7938);
                this.needsMesaWorkaround = version.contains("25.0.0") || version.contains("25.0.1") || version.contains("25.0.2");
            } else {
                this.needsMesaWorkaround = false;
            }
            GL33C.glBindVertexArray(this.vertexArrayId);
            for (CompiledRenderPipeline.CreateInfo.VertexBuffer vertexBuffer : createInfo.vertexBuffers()) {
                this.strides[vertexBuffer.bufferSlot()] = vertexBuffer.stride();
                ARBVertexAttribBinding.glVertexBindingDivisor(vertexBuffer.bufferSlot(), vertexBuffer.stepRate());
            }
            for (CompiledRenderPipeline.CreateInfo.AttribBinding attribBinding : createInfo.attribBindings()) {
                int attribLocation = attribBinding.location();
                GL33C.glEnableVertexAttribArray(attribLocation);
                int glExternalId = GlConst.toGlExternalId(attribBinding.format());
                int glType = GlConst.toGlType(attribBinding.format());
                boolean isIntegerFormat = GlConst.isGlFormatInteger(glExternalId);
                boolean isNormalizedFormat = GlConst.isFormatNormalized(attribBinding.format());
                int channelCount = GlConst.glFormatChannelCount(glExternalId);
                if (isIntegerFormat) {
                    ARBVertexAttribBinding.glVertexAttribIFormat(attribLocation, channelCount, glType, attribBinding.offset());
                } else {
                    ARBVertexAttribBinding.glVertexAttribFormat(attribLocation, channelCount, glType, isNormalizedFormat, attribBinding.offset());
                }
                ARBVertexAttribBinding.glVertexAttribBinding(attribLocation, attribBinding.bufferSlot());
            }
            GL33C.glBindVertexArray(0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.VertexArray
        public void bind(final GpuBufferSlice[] vertexBuffers) {
            GL33C.glBindVertexArray(this.vertexArrayId);
            for (int i = 0; i < vertexBuffers.length; i++) {
                if (this.strides[i] != 0) {
                    GpuBufferSlice vertexBufferSlice = vertexBuffers[i];
                    if (vertexBufferSlice == null) {
                        throw new IllegalStateException("Vertex buffer slot " + i + " not specified but required");
                    }
                    GlBuffer vertexBuffer = (GlBuffer) vertexBufferSlice.buffer();
                    if (this.needsMesaWorkaround) {
                        ARBVertexAttribBinding.glBindVertexBuffer(i, 0, 0L, 0);
                    }
                    ARBVertexAttribBinding.glBindVertexBuffer(i, vertexBuffer.handle(), vertexBufferSlice.offset(), this.strides[i]);
                }
            }
        }
    }
}
