package com.mojang.blaze3d;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.jtracy.TracyClient;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

/* loaded from: client (1).jar:com/mojang/blaze3d/TracyFrameCapture.class */
public class TracyFrameCapture implements AutoCloseable {
    private static final int MAX_WIDTH = 320;
    private static final int MAX_HEIGHT = 180;
    private static final long BYTES_PER_PIXEL = 4;
    private int targetWidth;
    private int targetHeight;
    private GpuTexture frameBuffer;
    private GpuTextureView frameBufferView;
    private GpuBuffer pixelbuffer;
    private int lastCaptureDelay;
    private boolean capturedThisFrame;
    private Status status = Status.WAITING_FOR_CAPTURE;
    private int width = 320;
    private int height = MAX_HEIGHT;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/TracyFrameCapture$Status.class */
    public enum Status {
        WAITING_FOR_CAPTURE,
        WAITING_FOR_COPY,
        WAITING_FOR_UPLOAD
    }

    public TracyFrameCapture() {
        GpuDevice device = RenderSystem.getDevice();
        this.frameBuffer = device.createTexture("Tracy Frame Capture", 10, GpuFormat.RGBA8_UNORM, this.width, this.height, 1, 1);
        this.frameBufferView = device.createTextureView(this.frameBuffer);
        this.pixelbuffer = device.createBuffer(() -> {
            return "Tracy Frame Capture buffer";
        }, 9, this.width * this.height * BYTES_PER_PIXEL);
    }

    private void resize(int width, int height) {
        float aspectRatio = width / height;
        if (width > 320) {
            width = 320;
            height = (int) (320.0f / aspectRatio);
        }
        if (height > MAX_HEIGHT) {
            width = (int) (180.0f * aspectRatio);
            height = MAX_HEIGHT;
        }
        int width2 = (width / 4) * 4;
        int height2 = (height / 4) * 4;
        if (this.width != width2 || this.height != height2) {
            this.width = width2;
            this.height = height2;
            GpuDevice device = RenderSystem.getDevice();
            this.frameBuffer.close();
            this.frameBuffer = device.createTexture("Tracy Frame Capture", 10, GpuFormat.RGBA8_UNORM, width2, height2, 1, 1);
            this.frameBufferView.close();
            this.frameBufferView = device.createTextureView(this.frameBuffer);
            this.pixelbuffer.close();
            this.pixelbuffer = device.createBuffer(() -> {
                return "Tracy Frame Capture buffer";
            }, 9, width2 * height2 * BYTES_PER_PIXEL);
        }
    }

    public void capture(final RenderTarget captureTarget) {
        if (this.status != Status.WAITING_FOR_CAPTURE || this.capturedThisFrame || captureTarget.getColorTexture() == null) {
            return;
        }
        this.capturedThisFrame = true;
        if (captureTarget.width != this.targetWidth || captureTarget.height != this.targetHeight) {
            this.targetWidth = captureTarget.width;
            this.targetHeight = captureTarget.height;
            resize(this.targetWidth, this.targetHeight);
        }
        this.status = Status.WAITING_FOR_COPY;
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
            return "Tracy blit";
        }, RenderPassLayouts.COLOR_ONLY, this.frameBufferView, new GpuTextureView[0]);
        try {
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.TRACY_BLIT, renderPass.activeSubpass()));
            renderPass.setUniform("InSampler", captureTarget.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            renderPass.draw(3, 1, 0, 0);
            if (renderPass != null) {
                renderPass.close();
            }
            commandEncoder.copyTextureToBuffer(this.frameBuffer, this.pixelbuffer, 0L, 0);
            RenderSystem.queueFencedTask(() -> {
                this.status = Status.WAITING_FOR_UPLOAD;
            });
            this.lastCaptureDelay = 0;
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

    public void upload() {
        if (this.status != Status.WAITING_FOR_UPLOAD) {
            return;
        }
        this.status = Status.WAITING_FOR_CAPTURE;
        GpuBufferSlice.MappedView view = this.pixelbuffer.map(true, false);
        try {
            TracyClient.frameImage(view.data(), this.width, this.height, this.lastCaptureDelay, true);
            if (view != null) {
                view.close();
            }
        } catch (Throwable th) {
            if (view != null) {
                try {
                    view.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public void endFrame() {
        this.lastCaptureDelay++;
        this.capturedThisFrame = false;
        TracyClient.markFrame();
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.frameBuffer.close();
        this.frameBufferView.close();
        this.pixelbuffer.close();
    }
}
