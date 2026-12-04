package com.mojang.blaze3d.systems;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import java.util.OptionalDouble;

/* loaded from: client (1).jar:com/mojang/blaze3d/systems/SamplerCache.class */
public class SamplerCache {
    private final GpuSampler[] samplers = new GpuSampler[32];

    public void initialize() {
        AddressMode[] values;
        AddressMode[] values2;
        FilterMode[] values3;
        FilterMode[] values4;
        GpuDevice device = RenderSystem.getDevice();
        if (AddressMode.values().length != 2 || FilterMode.values().length != 2) {
            throw new IllegalStateException("AddressMode and FilterMode enum sizes must be 2 - if you expanded them, please update SamplerCache");
        }
        for (AddressMode addressModeU : AddressMode.values()) {
            for (AddressMode addressModeV : AddressMode.values()) {
                for (FilterMode minFilter : FilterMode.values()) {
                    for (FilterMode magFilter : FilterMode.values()) {
                        boolean[] zArr = {true, false};
                        int length = zArr.length;
                        for (int i = 0; i < length; i++) {
                            boolean useMipmaps = zArr[i];
                            this.samplers[encode(addressModeU, addressModeV, minFilter, magFilter, useMipmaps)] = device.createSampler(addressModeU, addressModeV, minFilter, magFilter, 1, useMipmaps ? OptionalDouble.empty() : OptionalDouble.of(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
                        }
                    }
                }
            }
        }
    }

    public GpuSampler getSampler(final AddressMode addressModeU, final AddressMode addressModeV, final FilterMode minFilter, final FilterMode magFilter, final boolean useMipmaps) {
        return this.samplers[encode(addressModeU, addressModeV, minFilter, magFilter, useMipmaps)];
    }

    public GpuSampler getClampToEdge(final FilterMode minMag) {
        return getSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, minMag, minMag, false);
    }

    public GpuSampler getClampToEdge(final FilterMode minMag, final boolean mipmaps) {
        return getSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, minMag, minMag, mipmaps);
    }

    public GpuSampler getRepeat(final FilterMode minMag) {
        return getSampler(AddressMode.REPEAT, AddressMode.REPEAT, minMag, minMag, false);
    }

    public GpuSampler getRepeat(final FilterMode minMag, final boolean mipmaps) {
        return getSampler(AddressMode.REPEAT, AddressMode.REPEAT, minMag, minMag, mipmaps);
    }

    public void close() {
        GpuSampler[] gpuSamplerArr;
        for (GpuSampler sampler : this.samplers) {
            sampler.close();
        }
    }

    @VisibleForTesting
    static int encode(final AddressMode addressModeU, final AddressMode addressModeV, final FilterMode minFilter, final FilterMode magFilter, final boolean useMipmaps) {
        int result = 0 | (addressModeU.ordinal() & 1) | ((addressModeV.ordinal() & 1) << 1) | ((minFilter.ordinal() & 1) << 2) | ((magFilter.ordinal() & 1) << 3);
        if (useMipmaps) {
            result |= 16;
        }
        return result;
    }
}
