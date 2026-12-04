package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.StencilTest;
import com.mojang.renderpearl.backend.api.BackendRenderPipeline;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.world.level.block.LevelEvent;
import org.lwjgl.opengl.GL33C;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlRenderPipeline.class */
public final class GlRenderPipeline implements BackendRenderPipeline {
    private final GlDevice device;
    private final GlProgram program;
    private final VertexArray vertexArray;
    private final int primitiveTopology;
    private final boolean cull;
    private final int polygonMode;
    private final boolean depthEnabled;
    private final int depthFunc;
    private final boolean writeDepth;
    private final float depthBiasConstant;
    private final float depthBiasScaleFactor;
    private final StencilTest stencilTest;
    private final int[] writeMasks;
    private final boolean[] blendEnabled;
    private final int srcRgb;
    private final int dstRgb;
    private final int modeRgb;
    private final int srcAlpha;
    private final int dstAlpha;
    private final int modeAlpha;
    private boolean closed = false;

    /* JADX INFO: Access modifiers changed from: package-private */
    public GlRenderPipeline(final GlDevice device, final CompiledRenderPipeline.CreateInfo createInfo, final GlProgram program, final VertexArray vertexArray) {
        this.device = device;
        this.program = program;
        this.vertexArray = vertexArray;
        this.primitiveTopology = GlConst.toGl(createInfo.primitiveTopology());
        this.cull = createInfo.cull();
        this.polygonMode = GlConst.toGl(createInfo.polygonMode());
        this.depthEnabled = createInfo.depthStencilState() != null;
        if (this.depthEnabled) {
            this.depthFunc = GlConst.toGl(createInfo.depthStencilState().depthTest());
            this.writeDepth = createInfo.depthStencilState().writeDepth();
            this.depthBiasConstant = createInfo.depthStencilState().depthBiasConstant();
            this.depthBiasScaleFactor = createInfo.depthStencilState().depthBiasScaleFactor();
            this.stencilTest = createInfo.depthStencilState().stencilTest();
        } else {
            this.depthFunc = 1280;
            this.writeDepth = false;
            this.depthBiasConstant = 0.0f;
            this.depthBiasScaleFactor = 0.0f;
            this.stencilTest = null;
        }
        this.writeMasks = new int[createInfo.colorTargetStates().size()];
        this.blendEnabled = new boolean[createInfo.colorTargetStates().size()];
        for (int i = 0; i < createInfo.colorTargetStates().size(); i++) {
            ColorTargetState state = createInfo.colorTargetStates().get(i);
            if (state != null) {
                this.writeMasks[i] = state.writeMask() & 15;
                this.blendEnabled[i] = state.blendFunction().isPresent();
            } else {
                this.writeMasks[i] = -1;
                this.blendEnabled[i] = false;
            }
        }
        Optional<BlendFunction> representativeBlendState = createInfo.colorTargetStates().stream().filter((v0) -> {
            return Objects.nonNull(v0);
        }).map((v0) -> {
            return v0.blendFunction();
        }).filter((v0) -> {
            return v0.isPresent();
        }).map((v0) -> {
            return v0.get();
        }).findFirst();
        if (representativeBlendState.isPresent()) {
            BlendFunction blendFunction = representativeBlendState.get();
            this.srcRgb = GlConst.toGl(blendFunction.color().sourceFactor());
            this.dstRgb = GlConst.toGl(blendFunction.color().destFactor());
            this.modeRgb = GlConst.toGl(blendFunction.color().op());
            this.srcAlpha = GlConst.toGl(blendFunction.alpha().sourceFactor());
            this.dstAlpha = GlConst.toGl(blendFunction.alpha().destFactor());
            this.modeAlpha = GlConst.toGl(blendFunction.alpha().op());
            return;
        }
        this.srcRgb = 1280;
        this.dstRgb = 1280;
        this.modeRgb = 1280;
        this.srcAlpha = 1280;
        this.dstAlpha = 1280;
        this.modeAlpha = 1280;
    }

    @Override // com.mojang.renderpearl.backend.api.BackendRenderPipeline
    public boolean isClosed() {
        return this.closed;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        if (this.closed) {
            return;
        }
        this.closed = true;
        this.device.ensureCurrent();
        this.program.close();
        this.vertexArray.close();
        this.device.markAmdShaderCompilerAngry();
    }

    public GlProgram program() {
        return this.program;
    }

    public VertexArray vertexArray() {
        return this.vertexArray;
    }

    private static void setupStencilState(final int face, final StencilTest.PerFace values) {
        GL33C.glStencilFuncSeparate(face, GlConst.toGl(values.compare()), values.reference(), values.compareMask());
        GL33C.glStencilOpSeparate(face, GlConst.toGl(values.fail()), GlConst.toGl(values.depthFail()), GlConst.toGl(values.pass()));
        GL33C.glStencilMaskSeparate(face, values.writeMask());
    }

    public void bind() {
        GL33C.glUseProgram(this.program.getProgramId());
        GlStateManager stateManager = this.device.stateManager();
        if (this.depthEnabled) {
            stateManager._enableDepthTest();
            stateManager._depthFunc(this.depthFunc);
            stateManager._depthMask(this.writeDepth);
            if (this.depthBiasConstant != 0.0f || this.depthBiasScaleFactor != 0.0f) {
                stateManager._polygonOffset(this.depthBiasScaleFactor, this.depthBiasConstant);
                stateManager._enablePolygonOffset();
            } else {
                stateManager._disablePolygonOffset();
            }
            if (this.stencilTest != null) {
                setupStencilState(1028, this.stencilTest.front());
                setupStencilState(LevelEvent.SOUND_ANVIL_BROKEN, this.stencilTest.back());
            }
        } else {
            stateManager._disableDepthTest();
            stateManager._depthMask(false);
            stateManager._disablePolygonOffset();
        }
        if (this.cull) {
            stateManager._enableCull();
        } else {
            stateManager._disableCull();
        }
        for (int i = 0; i < this.writeMasks.length; i++) {
            if (this.writeMasks[i] != -1) {
                stateManager._colorMask(i, this.writeMasks[i]);
            } else {
                stateManager._colorMask(i, 0);
            }
            if (this.blendEnabled[i]) {
                stateManager._enableBlend(i);
            } else {
                stateManager._disableBlend(i);
            }
        }
        if (this.srcRgb != 1280) {
            stateManager._blendFuncSeparate(this.srcRgb, this.dstRgb, this.srcAlpha, this.dstAlpha);
            stateManager._blendEquationSeparate(this.modeRgb, this.modeAlpha);
        }
        GL33C.glPolygonMode(1032, this.polygonMode);
    }

    public int primitiveTopology() {
        return this.primitiveTopology;
    }
}
