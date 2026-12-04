package net.minecraft.client.renderer;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.texture.CubemapTextureProvider;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/CubeMap.class */
public class CubeMap implements AutoCloseable {
    private static final int SIDES = 6;
    private static final float PROJECTION_Z_NEAR = 0.05f;
    private static final float PROJECTION_Z_FAR = 10.0f;
    private static final float PROJECTION_FOV = 85.0f;
    private final Identifier location;
    private final Projection projection = new Projection();
    private final ProjectionMatrixBuffer projectionMatrixUbo = new ProjectionMatrixBuffer("cubemap");
    private final GpuBuffer vertexBuffer = initializeVertices();

    public CubeMap(final Identifier base) {
        this.location = base;
    }

    public void render(final float rotXInDegrees, final float rotYInDegrees) {
        Minecraft minecraft = Minecraft.getInstance();
        WindowRenderState windowState = minecraft.gameRenderer.gameRenderState().windowRenderState;
        this.projection.setupPerspective(0.05f, 10.0f, PROJECTION_FOV, windowState.width, windowState.height);
        RenderSystem.setProjectionMatrix(this.projectionMatrixUbo.getBuffer(this.projection), ProjectionType.PERSPECTIVE);
        RenderPipeline renderPipeline = RenderPipelines.PANORAMA;
        RenderTarget mainRenderTarget = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        GpuTextureView colorTexture = mainRenderTarget.getColorTextureView();
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        GpuBuffer indexBuffer = indices.getBuffer(36);
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.rotationX(3.1415927f);
        modelViewStack.rotateX(rotXInDegrees * 0.017453292f);
        modelViewStack.rotateY(rotYInDegrees * 0.017453292f);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(modelViewStack));
        modelViewStack.popMatrix();
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
            return "Cubemap";
        }, RenderPassLayouts.COLOR_ONLY, colorTexture, new GpuTextureView[0]);
        try {
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline, renderPass.activeSubpass()));
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setVertexBuffer(0, this.vertexBuffer.slice());
            renderPass.setIndexBuffer(indexBuffer, indices.type());
            renderPass.setUniform("DynamicTransforms", dynamicTransforms);
            TextureHandle texture = minecraft.getTextureManager().getTexture(this.location);
            renderPass.setUniform("Sampler0", texture.textureView(), texture.sampler());
            renderPass.drawIndexed(36, 1, 0, 0, 0);
            if (renderPass != null) {
                renderPass.close();
            }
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

    private static GpuBuffer initializeVertices() {
        ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION.getVertexSize() * 4 * 6);
        try {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION);
            bufferBuilder.addVertex(-1.0f, -1.0f, 1.0f);
            bufferBuilder.addVertex(-1.0f, 1.0f, 1.0f);
            bufferBuilder.addVertex(1.0f, 1.0f, 1.0f);
            bufferBuilder.addVertex(1.0f, -1.0f, 1.0f);
            bufferBuilder.addVertex(1.0f, -1.0f, 1.0f);
            bufferBuilder.addVertex(1.0f, 1.0f, 1.0f);
            bufferBuilder.addVertex(1.0f, 1.0f, -1.0f);
            bufferBuilder.addVertex(1.0f, -1.0f, -1.0f);
            bufferBuilder.addVertex(1.0f, -1.0f, -1.0f);
            bufferBuilder.addVertex(1.0f, 1.0f, -1.0f);
            bufferBuilder.addVertex(-1.0f, 1.0f, -1.0f);
            bufferBuilder.addVertex(-1.0f, -1.0f, -1.0f);
            bufferBuilder.addVertex(-1.0f, -1.0f, -1.0f);
            bufferBuilder.addVertex(-1.0f, 1.0f, -1.0f);
            bufferBuilder.addVertex(-1.0f, 1.0f, 1.0f);
            bufferBuilder.addVertex(-1.0f, -1.0f, 1.0f);
            bufferBuilder.addVertex(-1.0f, -1.0f, -1.0f);
            bufferBuilder.addVertex(-1.0f, -1.0f, 1.0f);
            bufferBuilder.addVertex(1.0f, -1.0f, 1.0f);
            bufferBuilder.addVertex(1.0f, -1.0f, -1.0f);
            bufferBuilder.addVertex(-1.0f, 1.0f, 1.0f);
            bufferBuilder.addVertex(-1.0f, 1.0f, -1.0f);
            bufferBuilder.addVertex(1.0f, 1.0f, -1.0f);
            bufferBuilder.addVertex(1.0f, 1.0f, 1.0f);
            MeshData meshData = bufferBuilder.buildOrThrow();
            GpuBuffer createBuffer = RenderSystem.getDevice().createBuffer(() -> {
                return "Cube map vertex buffer";
            }, 32, meshData.vertexBuffer());
            if (meshData != null) {
                meshData.close();
            }
            if (byteBufferBuilder != null) {
                byteBufferBuilder.close();
            }
            return createBuffer;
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

    public void registerTextures(final TextureManager textureManager) {
        textureManager.registerProvider(this.location, new CubemapTextureProvider());
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.vertexBuffer.close();
        this.projectionMatrixUbo.close();
    }
}
