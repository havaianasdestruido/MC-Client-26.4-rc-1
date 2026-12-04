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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.state.level.WorldBorderRenderState;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureProviderMipped2d;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/* loaded from: client (1).jar:net/minecraft/client/renderer/WorldBorderRenderer.class */
public class WorldBorderRenderer implements AutoCloseable {
    public static final Identifier FORCEFIELD_LOCATION = Identifier.withDefaultNamespace("textures/misc/forcefield.png");
    private static final int FORCEFIELD_MIP_LEVEL = 4;
    private static final double RENDERING_OFFSET = 0.01d;
    private double lastMinX;
    private double lastMinZ;
    private double lastBorderMinX;
    private double lastBorderMaxX;
    private double lastBorderMinZ;
    private double lastBorderMaxZ;
    private TextureHandle texture;
    private final TextureManager textureManager;
    private boolean needsRebuild = true;
    private final GpuBuffer worldBorderBuffer = RenderSystem.getDevice().createBuffer(() -> {
        return "World border vertex buffer";
    }, 40, 16 * DefaultVertexFormat.POSITION_TEX.getVertexSize());
    private final RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);

    public WorldBorderRenderer() {
        Minecraft minecraft = Minecraft.getInstance();
        this.textureManager = minecraft.getTextureManager();
        this.textureManager.registerProvider(FORCEFIELD_LOCATION, new TextureProviderMipped2d(4));
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.worldBorderBuffer.close();
    }

    private void rebuildWorldBorderBuffer(final WorldBorderRenderState state, final double renderDistance, final double cameraZ, final double cameraX, final float halfHeightY, final float v1, final float v0) {
        ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_TEX.getVertexSize() * 4 * 4);
        try {
            double borderMinX = state.minX + RENDERING_OFFSET;
            double borderMaxX = state.maxX - RENDERING_OFFSET;
            double borderMinZ = state.minZ + RENDERING_OFFSET;
            double borderMaxZ = state.maxZ - RENDERING_OFFSET;
            double minZ = Math.max(Mth.floor(cameraZ - renderDistance), borderMinZ);
            double maxZ = Math.min(Mth.ceil(cameraZ + renderDistance), borderMaxZ);
            float u0z = (Mth.floor(minZ) & 1) * 0.5f;
            float u1z = ((float) (maxZ - minZ)) / 2.0f;
            double minX = Math.max(Mth.floor(cameraX - renderDistance), borderMinX);
            double maxX = Math.min(Mth.ceil(cameraX + renderDistance), borderMaxX);
            float u0x = (Mth.floor(minX) & 1) * 0.5f;
            float u1x = ((float) (maxX - minX)) / 2.0f;
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.addVertex(0.0f, -halfHeightY, (float) (borderMaxZ - minZ)).setUv(u0x, v1);
            bufferBuilder.addVertex((float) (maxX - minX), -halfHeightY, (float) (borderMaxZ - minZ)).setUv(u1x + u0x, v1);
            bufferBuilder.addVertex((float) (maxX - minX), halfHeightY, (float) (borderMaxZ - minZ)).setUv(u1x + u0x, v0);
            bufferBuilder.addVertex(0.0f, halfHeightY, (float) (borderMaxZ - minZ)).setUv(u0x, v0);
            bufferBuilder.addVertex(0.0f, -halfHeightY, 0.0f).setUv(u0z, v1);
            bufferBuilder.addVertex(0.0f, -halfHeightY, (float) (maxZ - minZ)).setUv(u1z + u0z, v1);
            bufferBuilder.addVertex(0.0f, halfHeightY, (float) (maxZ - minZ)).setUv(u1z + u0z, v0);
            bufferBuilder.addVertex(0.0f, halfHeightY, 0.0f).setUv(u0z, v0);
            bufferBuilder.addVertex((float) (maxX - minX), -halfHeightY, 0.0f).setUv(u0x, v1);
            bufferBuilder.addVertex(0.0f, -halfHeightY, 0.0f).setUv(u1x + u0x, v1);
            bufferBuilder.addVertex(0.0f, halfHeightY, 0.0f).setUv(u1x + u0x, v0);
            bufferBuilder.addVertex((float) (maxX - minX), halfHeightY, 0.0f).setUv(u0x, v0);
            bufferBuilder.addVertex((float) (borderMaxX - minX), -halfHeightY, (float) (maxZ - minZ)).setUv(u0z, v1);
            bufferBuilder.addVertex((float) (borderMaxX - minX), -halfHeightY, 0.0f).setUv(u1z + u0z, v1);
            bufferBuilder.addVertex((float) (borderMaxX - minX), halfHeightY, 0.0f).setUv(u1z + u0z, v0);
            bufferBuilder.addVertex((float) (borderMaxX - minX), halfHeightY, (float) (maxZ - minZ)).setUv(u0z, v0);
            MeshData meshData = bufferBuilder.buildOrThrow();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.worldBorderBuffer.slice(), meshData.vertexBuffer());
            if (meshData != null) {
                meshData.close();
            }
            this.lastBorderMinX = state.minX;
            this.lastBorderMaxX = state.maxX;
            this.lastBorderMinZ = state.minZ;
            this.lastBorderMaxZ = state.maxZ;
            this.lastMinX = minX;
            this.lastMinZ = minZ;
            this.needsRebuild = false;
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

    public void extract(final WorldBorder border, final float deltaPartialTick, final Vec3 cameraPos, final double renderDistance, final WorldBorderRenderState state) {
        state.minX = border.getMinX(deltaPartialTick);
        state.maxX = border.getMaxX(deltaPartialTick);
        state.minZ = border.getMinZ(deltaPartialTick);
        state.maxZ = border.getMaxZ(deltaPartialTick);
        if ((cameraPos.x < state.maxX - renderDistance && cameraPos.x > state.minX + renderDistance && cameraPos.z < state.maxZ - renderDistance && cameraPos.z > state.minZ + renderDistance) || cameraPos.x < state.minX - renderDistance || cameraPos.x > state.maxX + renderDistance || cameraPos.z < state.minZ - renderDistance || cameraPos.z > state.maxZ + renderDistance) {
            state.alpha = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            return;
        }
        state.alpha = 1.0d - (border.getDistanceToBorder(cameraPos.x, cameraPos.z) / renderDistance);
        state.alpha = Math.pow(state.alpha, 4.0d);
        state.alpha = Math.clamp(state.alpha, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
        state.tint = border.getStatus().getColor();
    }

    public void prepare(final WorldBorderRenderState state, final Vec3 cameraPos, final double renderDistance, final double depthFar) {
        if (state.alpha <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return;
        }
        double cameraX = cameraPos.x;
        double cameraZ = cameraPos.z;
        float halfHeightY = (float) depthFar;
        float v0 = (float) (-Mth.frac(cameraPos.y * 0.5d));
        float v1 = v0 + halfHeightY;
        if (shouldRebuildWorldBorderBuffer(state)) {
            rebuildWorldBorderBuffer(state, renderDistance, cameraZ, cameraX, halfHeightY, v1, v0);
        }
        this.indices.requestIndexCount(6);
        this.texture = this.textureManager.getTexture(FORCEFIELD_LOCATION);
    }

    public void render(final WorldBorderRenderState state, final RenderPass renderPass, final Vec3 cameraPos, final double renderDistance, final OitStage oitStage) {
        if (state.alpha <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || this.texture == null) {
            return;
        }
        List<WorldBorderRenderState.DistancePerDirection> distancesPerDirection = state.closestBorder(cameraPos.x, cameraPos.z);
        RenderPipeline renderPipeline = RenderPipelines.worldBorder(oitStage);
        GpuBuffer indexBuffer = this.indices.getBuffer();
        GpuBufferSlice dynamicTransforms = prepareDynamicTransforms(state, cameraPos);
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipeline, renderPass.activeSubpass()));
        prepareRenderPass(renderPass, dynamicTransforms, indexBuffer, this.texture);
        draw(distancesPerDirection, renderDistance, cameraPos.x, cameraPos.z, indexBuffer, renderPass);
    }

    private GpuBufferSlice prepareDynamicTransforms(final WorldBorderRenderState state, final Vec3 cameraPos) {
        float red = ARGB.red(state.tint) / 255.0f;
        float green = ARGB.green(state.tint) / 255.0f;
        float blue = ARGB.blue(state.tint) / 255.0f;
        float offset = ((float) (Util.getMillis() % 3000)) / 3000.0f;
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), new Vector4f(red, green, blue, (float) state.alpha), new Vector3f((float) (this.lastMinX - cameraPos.x), (float) (-cameraPos.y), (float) (this.lastMinZ - cameraPos.z)), new Matrix4f().translation(offset, offset, 0.0f));
        return dynamicTransforms;
    }

    private void prepareRenderPass(final RenderPass renderPass, final GpuBufferSlice dynamicTransforms, final GpuBuffer indexBuffer, final TextureHandle textureHandle) {
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setIndexBuffer(indexBuffer, this.indices.type());
        renderPass.setUniform("Sampler0", textureHandle.textureView(), textureHandle.sampler());
        renderPass.setVertexBuffer(0, this.worldBorderBuffer.slice());
    }

    private void draw(final List<WorldBorderRenderState.DistancePerDirection> distancesPerDirection, final double renderDistance, final double cameraX, final double cameraZ, final GpuBuffer indexBuffer, final RenderPass renderPass) {
        renderPass.pushDebugGroup(() -> {
            return "World Border";
        });
        ArrayList<RenderPass.Draw<WorldBorderRenderer>> draws = new ArrayList<>();
        for (WorldBorderRenderState.DistancePerDirection distancePerDirection : distancesPerDirection) {
            if (distancePerDirection.distance() < renderDistance) {
                int sideIndex = distancePerDirection.direction().get2DDataValue();
                draws.add(new RenderPass.Draw<>(6 * sideIndex, 6, 0));
            }
        }
        renderPass.setVertexBuffer(0, this.worldBorderBuffer.slice());
        renderPass.setIndexBuffer(indexBuffer, this.indices.type());
        renderPass.drawMultipleIndexed(draws, Collections.emptyList(), this);
        renderPass.popDebugGroup();
    }

    public void invalidate() {
        this.needsRebuild = true;
    }

    private boolean shouldRebuildWorldBorderBuffer(final WorldBorderRenderState state) {
        return (!this.needsRebuild && state.minX == this.lastBorderMinX && state.minZ == this.lastBorderMinZ && state.maxX == this.lastBorderMaxX && state.maxZ == this.lastBorderMaxZ) ? false : true;
    }
}
