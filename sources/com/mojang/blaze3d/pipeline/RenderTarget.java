package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

/* loaded from: client (1).jar:com/mojang/blaze3d/pipeline/RenderTarget.class */
public abstract class RenderTarget {
    private static int UNNAMED_RENDER_TARGETS = 0;
    public int width;
    public int height;
    protected final String label;
    protected final GpuFormat colorFormat;
    protected final GpuFormat depthFormat;
    protected GpuTexture colorTexture;
    protected GpuTextureView colorTextureView;
    protected GpuTexture depthTexture;
    protected GpuTextureView depthTextureView;

    public RenderTarget(final String label, final GpuFormat colorFormat, final GpuFormat depthFormat) {
        String str;
        if (label == null) {
            int i = UNNAMED_RENDER_TARGETS;
            UNNAMED_RENDER_TARGETS = i + 1;
            str = "FBO " + i;
        } else {
            str = label;
        }
        this.label = str;
        this.colorFormat = colorFormat;
        this.depthFormat = depthFormat;
    }

    public void resize(final int width, final int height) {
        RenderSystem.assertOnRenderThread();
        destroyBuffers();
        createBuffers(width, height);
    }

    public void destroyBuffers() {
        RenderSystem.assertOnRenderThread();
        if (this.depthTexture != null) {
            this.depthTexture.close();
            this.depthTexture = null;
        }
        if (this.depthTextureView != null) {
            this.depthTextureView.close();
            this.depthTextureView = null;
        }
        if (this.colorTexture != null) {
            this.colorTexture.close();
            this.colorTexture = null;
        }
        if (this.colorTextureView != null) {
            this.colorTextureView.close();
            this.colorTextureView = null;
        }
    }

    public void copyDepthFrom(final RenderTarget source) {
        RenderSystem.assertOnRenderThread();
        if (this.depthTexture == null) {
            throw new IllegalStateException("Trying to copy depth texture to a RenderTarget without a depth texture");
        }
        if (source.depthTexture == null) {
            throw new IllegalStateException("Trying to copy depth texture from a RenderTarget without a depth texture");
        }
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(source.depthTexture, this.depthTexture, 0, 0, 0, 0, 0, this.width, this.height);
    }

    public void copyColorFrom(final RenderTarget source) {
        RenderSystem.assertOnRenderThread();
        if (this.colorTexture == null) {
            throw new IllegalStateException("Trying to copy color texture to a RenderTarget without a color texture");
        }
        if (source.colorTexture == null) {
            throw new IllegalStateException("Trying to copy color texture from a RenderTarget without a color texture");
        }
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(source.colorTexture, this.colorTexture, 0, 0, 0, 0, 0, this.width, this.height);
    }

    public void createBuffers(final int width, final int height) {
        RenderSystem.assertOnRenderThread();
        GpuDevice device = RenderSystem.getDevice();
        int maxTextureSize = device.getDeviceInfo().limits().maxTextureSize();
        if (width <= 0 || width > maxTextureSize || height <= 0 || height > maxTextureSize) {
            throw new IllegalArgumentException("Window " + width + "x" + height + " size out of bounds (max. size: " + maxTextureSize + ")");
        }
        this.width = width;
        this.height = height;
        if (this.depthFormat != null) {
            this.depthTexture = device.createTexture(() -> {
                return this.label + " / Depth";
            }, 15, this.depthFormat, width, height, 1, 1);
            this.depthTextureView = device.createTextureView(this.depthTexture);
        }
        if (this.colorFormat != null) {
            this.colorTexture = device.createTexture(() -> {
                return this.label + " / Color";
            }, 15, this.colorFormat, width, height, 1, 1);
            this.colorTextureView = device.createTextureView(this.colorTexture);
        }
    }

    public void blitAndBlendToTexture(final GpuTextureView output) {
        RenderSystem.assertOnRenderThread();
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
            return "Blit render target";
        }, RenderPassLayouts.COLOR_ONLY, output, new GpuTextureView[0]);
        try {
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.ENTITY_OUTLINE_BLIT, renderPass.activeSubpass()));
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("InSampler", this.colorTextureView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            renderPass.draw(3, 1, 0, 0);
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

    public GpuTexture getColorTexture() {
        return this.colorTexture;
    }

    public GpuTextureView getColorTextureView() {
        return this.colorTextureView;
    }

    public GpuTexture getDepthTexture() {
        return this.depthTexture;
    }

    public GpuTextureView getDepthTextureView() {
        return this.depthTextureView;
    }

    public boolean hasDepth() {
        return this.depthFormat != null;
    }
}
