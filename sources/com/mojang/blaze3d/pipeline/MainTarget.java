package com.mojang.blaze3d.pipeline;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuOutOfMemoryException;
import com.mojang.renderpearl.api.textures.GpuTexture;
import java.util.List;
import java.util.Objects;

/* loaded from: client (1).jar:com/mojang/blaze3d/pipeline/MainTarget.class */
public class MainTarget extends RenderTarget {
    public static final int DEFAULT_WIDTH = 854;
    public static final int DEFAULT_HEIGHT = 480;
    private static final Dimension DEFAULT_DIMENSIONS = new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT);

    public MainTarget(final int desiredWidth, final int desiredHeight) {
        super("Main", GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
        createFrameBuffer(desiredWidth, desiredHeight);
    }

    private void createFrameBuffer(final int desiredWidth, final int desiredHeight) {
        Dimension allocatedDimensions = allocateAttachments(desiredWidth, desiredHeight);
        if (this.colorTexture == null || this.depthTexture == null) {
            throw new IllegalStateException("Missing color and/or depth textures");
        }
        this.width = allocatedDimensions.width;
        this.height = allocatedDimensions.height;
    }

    private Dimension allocateAttachments(final int width, final int height) {
        RenderSystem.assertOnRenderThread();
        for (Dimension dimension : Dimension.listWithFallback(width, height)) {
            if (this.colorTexture != null) {
                this.colorTexture.close();
                this.colorTexture = null;
            }
            if (this.colorTextureView != null) {
                this.colorTextureView.close();
                this.colorTextureView = null;
            }
            if (this.depthTexture != null) {
                this.depthTexture.close();
                this.depthTexture = null;
            }
            if (this.depthTextureView != null) {
                this.depthTextureView.close();
                this.depthTextureView = null;
            }
            this.colorTexture = allocateColorAttachment(dimension);
            this.depthTexture = allocateDepthAttachment(dimension);
            if (this.colorTexture != null && this.depthTexture != null) {
                this.colorTextureView = RenderSystem.getDevice().createTextureView(this.colorTexture);
                this.depthTextureView = RenderSystem.getDevice().createTextureView(this.depthTexture);
                return dimension;
            }
        }
        throw new RuntimeException("Unrecoverable GL_OUT_OF_MEMORY (" + (this.colorTexture == null ? "missing color" : "have color") + ", " + (this.depthTexture == null ? "missing depth" : "have depth") + ")");
    }

    private GpuTexture allocateColorAttachment(final Dimension dimension) {
        try {
            return RenderSystem.getDevice().createTexture(() -> {
                return this.label + " / Color";
            }, 15, this.colorFormat, dimension.width, dimension.height, 1, 1);
        } catch (GpuOutOfMemoryException e) {
            return null;
        }
    }

    private GpuTexture allocateDepthAttachment(final Dimension dimension) {
        try {
            return RenderSystem.getDevice().createTexture(() -> {
                return this.label + " / Depth";
            }, 15, this.depthFormat, dimension.width, dimension.height, 1, 1);
        } catch (GpuOutOfMemoryException e) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/pipeline/MainTarget$Dimension.class */
    public static class Dimension {
        public final int width;
        public final int height;

        private Dimension(final int width, final int height) {
            this.width = width;
            this.height = height;
        }

        private static List<Dimension> listWithFallback(final int width, final int height) {
            RenderSystem.assertOnRenderThread();
            int maxTextureSize = RenderSystem.getDevice().getDeviceInfo().limits().maxTextureSize();
            if (width <= 0 || width > maxTextureSize || height <= 0 || height > maxTextureSize) {
                return ImmutableList.of(MainTarget.DEFAULT_DIMENSIONS);
            }
            return ImmutableList.of(new Dimension(width, height), MainTarget.DEFAULT_DIMENSIONS);
        }

        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || getClass() != other.getClass()) {
                return false;
            }
            Dimension that = (Dimension) other;
            return this.width == that.width && this.height == that.height;
        }

        public int hashCode() {
            return Objects.hash(Integer.valueOf(this.width), Integer.valueOf(this.height));
        }

        public String toString() {
            return this.width + "x" + this.height;
        }
    }
}
