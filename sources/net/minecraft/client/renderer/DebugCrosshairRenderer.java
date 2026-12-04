package net.minecraft.client.renderer;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.CommonColors;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/DebugCrosshairRenderer.class */
public class DebugCrosshairRenderer implements AutoCloseable {
    private static final float CROSSHAIR_SCALE = 0.01f;
    private static final int CROSSHAIR_INDEX_COUNT = 36;
    private final GpuBuffer crosshairBuffer;
    private final RenderSystem.AutoStorageIndexBuffer crosshairIndicies = RenderSystem.getSequentialBuffer(PrimitiveTopology.LINES);

    public DebugCrosshairRenderer() {
        ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH.getVertexSize() * 12 * 2);
        try {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH);
            bufferBuilder.addVertex(0.0f, 0.0f, 0.0f).setColor(-16777216).setNormal(1.0f, 0.0f, 0.0f).setLineWidth(4.0f);
            bufferBuilder.addVertex(1.0f, 0.0f, 0.0f).setColor(-16777216).setNormal(1.0f, 0.0f, 0.0f).setLineWidth(4.0f);
            bufferBuilder.addVertex(0.0f, 0.0f, 0.0f).setColor(-16777216).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(4.0f);
            bufferBuilder.addVertex(0.0f, 1.0f, 0.0f).setColor(-16777216).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(4.0f);
            bufferBuilder.addVertex(0.0f, 0.0f, 0.0f).setColor(-16777216).setNormal(0.0f, 0.0f, 1.0f).setLineWidth(4.0f);
            bufferBuilder.addVertex(0.0f, 0.0f, 1.0f).setColor(-16777216).setNormal(0.0f, 0.0f, 1.0f).setLineWidth(4.0f);
            bufferBuilder.addVertex(0.0f, 0.0f, 0.0f).setColor(CommonColors.RED).setNormal(1.0f, 0.0f, 0.0f).setLineWidth(2.0f);
            bufferBuilder.addVertex(1.0f, 0.0f, 0.0f).setColor(CommonColors.RED).setNormal(1.0f, 0.0f, 0.0f).setLineWidth(2.0f);
            bufferBuilder.addVertex(0.0f, 0.0f, 0.0f).setColor(CommonColors.GREEN).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(2.0f);
            bufferBuilder.addVertex(0.0f, 1.0f, 0.0f).setColor(CommonColors.GREEN).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(2.0f);
            bufferBuilder.addVertex(0.0f, 0.0f, 0.0f).setColor(-8421377).setNormal(0.0f, 0.0f, 1.0f).setLineWidth(2.0f);
            bufferBuilder.addVertex(0.0f, 0.0f, 1.0f).setColor(-8421377).setNormal(0.0f, 0.0f, 1.0f).setLineWidth(2.0f);
            MeshData meshData = bufferBuilder.buildOrThrow();
            this.crosshairBuffer = RenderSystem.getDevice().createBuffer(() -> {
                return "Crosshair vertex buffer";
            }, 32, meshData.vertexBuffer());
            if (meshData != null) {
                meshData.close();
            }
            if (byteBufferBuilder != null) {
                byteBufferBuilder.close();
            }
        } catch (Throwable th) {
            if (byteBufferBuilder != null) {
                try {
                    byteBufferBuilder.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.crosshairBuffer.close();
    }

    public void render(final CameraRenderState cameraState, final int guiScale, final GpuTextureView colorTexture, final GpuTextureView depthTexture) {
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.translate(0.0f, 0.0f, -1.0f);
        modelViewStack.rotateX(cameraState.xRot * 0.017453292f);
        modelViewStack.rotateY(cameraState.yRot * 0.017453292f);
        float crosshairScale = 0.01f * guiScale;
        modelViewStack.scale(-crosshairScale, crosshairScale, -crosshairScale);
        RenderPipeline renderPipelineOutline = RenderPipelines.lines(new RenderPipelines.LinesParameters(LineRenderPipelineVariant.SOLID, null));
        RenderPipeline renderPipelineFill = RenderPipelines.lines(new RenderPipelines.LinesParameters(LineRenderPipelineVariant.SOLID_WITH_DEPTH_BIAS, null));
        GpuBuffer indexBuffer = this.crosshairIndicies.getBuffer(36);
        GpuBufferSlice dynamicTransform = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(modelViewStack));
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
            return "3d crosshair";
        }, RenderPassLayouts.COLOR_DEPTH, colorTexture, depthTexture);
        try {
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipelineOutline, renderPass.activeSubpass()));
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setVertexBuffer(0, this.crosshairBuffer.slice());
            renderPass.setIndexBuffer(indexBuffer, this.crosshairIndicies.type());
            renderPass.setUniform("DynamicTransforms", dynamicTransform);
            renderPass.drawIndexed(18, 1, 0, 0, 0);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipelineFill, renderPass.activeSubpass()));
            renderPass.drawIndexed(18, 1, 18, 0, 0);
            if (renderPass != null) {
                renderPass.close();
            }
            modelViewStack.popMatrix();
        } catch (Throwable th) {
            if (renderPass != null) {
                try {
                    renderPass.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }
}
