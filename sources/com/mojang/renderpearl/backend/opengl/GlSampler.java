package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import java.util.OptionalDouble;
import org.lwjgl.opengl.GL33C;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlSampler.class */
class GlSampler implements GpuSampler {
    private final GlDevice device;
    private final int id = GL33C.glGenSamplers();
    private final AddressMode addressModeU;
    private final AddressMode addressModeV;
    private final FilterMode minFilter;
    private final FilterMode magFilter;
    private final int maxAnisotropy;
    private final OptionalDouble maxLod;
    private boolean closed;

    public GlSampler(final GlDevice device, final AddressMode addressModeU, final AddressMode addressModeV, final FilterMode minFilter, final FilterMode magFilter, final int maxAnisotropy, final OptionalDouble maxLod) {
        this.device = device;
        this.addressModeU = addressModeU;
        this.addressModeV = addressModeV;
        this.minFilter = minFilter;
        this.magFilter = magFilter;
        this.maxAnisotropy = maxAnisotropy;
        this.maxLod = maxLod;
        GL33C.glSamplerParameteri(this.id, (int) GlConst.GL_TEXTURE_WRAP_S, GlConst.toGl(addressModeU));
        GL33C.glSamplerParameteri(this.id, (int) GlConst.GL_TEXTURE_WRAP_T, GlConst.toGl(addressModeV));
        if (maxAnisotropy > 1) {
            GL33C.glSamplerParameterf(this.id, 34046, maxAnisotropy);
        }
        switch (minFilter) {
            case NEAREST:
                GL33C.glSamplerParameteri(this.id, (int) GlConst.GL_TEXTURE_MIN_FILTER, (int) GlConst.GL_NEAREST_MIPMAP_LINEAR);
                break;
            case LINEAR:
                GL33C.glSamplerParameteri(this.id, (int) GlConst.GL_TEXTURE_MIN_FILTER, (int) GlConst.GL_LINEAR_MIPMAP_LINEAR);
                break;
        }
        switch (magFilter) {
            case NEAREST:
                GL33C.glSamplerParameteri(this.id, (int) GlConst.GL_TEXTURE_MAG_FILTER, (int) GlConst.GL_NEAREST);
                break;
            case LINEAR:
                GL33C.glSamplerParameteri(this.id, (int) GlConst.GL_TEXTURE_MAG_FILTER, (int) GlConst.GL_LINEAR);
                break;
        }
        if (maxLod.isPresent()) {
            GL33C.glSamplerParameterf(this.id, 33083, (float) maxLod.getAsDouble());
        }
    }

    public int getId() {
        return this.id;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public AddressMode getAddressModeU() {
        return this.addressModeU;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public AddressMode getAddressModeV() {
        return this.addressModeV;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public FilterMode getMinFilter() {
        return this.minFilter;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public FilterMode getMagFilter() {
        return this.magFilter;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public int getMaxAnisotropy() {
        return this.maxAnisotropy;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public OptionalDouble getMaxLod() {
        return this.maxLod;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.device.ensureCurrent();
            GL33C.glDeleteSamplers(this.id);
        }
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public boolean isClosed() {
        return this.closed;
    }
}
