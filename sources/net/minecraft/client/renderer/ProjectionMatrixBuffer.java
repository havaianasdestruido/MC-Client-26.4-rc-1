package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.device.GpuDevice;
import java.nio.ByteBuffer;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/ProjectionMatrixBuffer.class */
public class ProjectionMatrixBuffer implements AutoCloseable {
    private final GpuBuffer buffer;
    private final GpuBufferSlice bufferSlice;
    static final /* synthetic */ boolean $assertionsDisabled;
    private final Matrix4f tempMatrix = new Matrix4f();
    private Projection lastUploadedProjection = null;
    private long projectionMatrixVersion = -1;

    static {
        $assertionsDisabled = !ProjectionMatrixBuffer.class.desiredAssertionStatus();
    }

    public ProjectionMatrixBuffer(final String name) {
        GpuDevice device = RenderSystem.getDevice();
        this.buffer = device.createBuffer(() -> {
            return "Camera projection matrix UBO " + name;
        }, 136, RenderSystem.PROJECTION_MATRIX_UBO_SIZE);
        this.bufferSlice = this.buffer.slice(0L, RenderSystem.PROJECTION_MATRIX_UBO_SIZE);
    }

    public GpuBufferSlice getBuffer(final Projection projection) {
        if ($assertionsDisabled || projection.getMatrixVersion() != -1) {
            if (this.lastUploadedProjection != projection || projection.getMatrixVersion() != this.projectionMatrixVersion) {
                this.lastUploadedProjection = projection;
                this.projectionMatrixVersion = projection.getMatrixVersion();
                return writeBuffer(projection.getMatrix(this.tempMatrix));
            }
            return this.bufferSlice;
        }
        throw new AssertionError();
    }

    public GpuBufferSlice getBuffer(final Matrix4f projectionMatrix) {
        this.lastUploadedProjection = null;
        this.projectionMatrixVersion = -1L;
        return writeBuffer(projectionMatrix);
    }

    private GpuBufferSlice writeBuffer(final Matrix4f projectionMatrix) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            ByteBuffer byteBuffer = Std140Builder.onStack(stack, RenderSystem.PROJECTION_MATRIX_UBO_SIZE).putMat4f(projectionMatrix).get();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.buffer.slice(), byteBuffer);
            if (stack != null) {
                stack.close();
            }
            return this.bufferSlice;
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.buffer.close();
    }
}
