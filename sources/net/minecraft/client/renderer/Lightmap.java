package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector4fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/Lightmap.class */
public class Lightmap implements AutoCloseable {
    public static final int TEXTURE_SIZE = 16;
    private static final Vector4fc CLEAR_COLOR = ARGB.vector4fFromARGB32(-1);
    private static final int LIGHTMAP_UBO_SIZE = new Std140SizeCalculator().putFloat().putFloat().putFloat().putFloat().putFloat().putFloat().putVec3().putVec3().putVec3().putVec3().get();
    private final GpuTexture texture;
    private final GpuTextureView textureView;
    private final MappableRingBuffer ubo;

    public Lightmap() {
        GpuDevice device = RenderSystem.getDevice();
        this.texture = device.createTexture("Lightmap", 13, GpuFormat.RGBA8_UNORM, 16, 16, 1, 1);
        this.textureView = device.createTextureView(this.texture);
        device.createCommandEncoder().clearColorTexture(this.texture, CLEAR_COLOR);
        this.ubo = new MappableRingBuffer(() -> {
            return "Lightmap UBO";
        }, 130, LIGHTMAP_UBO_SIZE);
    }

    public GpuTextureView getTextureView() {
        return this.textureView;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.texture.close();
        this.textureView.close();
        this.ubo.close();
    }

    public void render(final LightmapRenderState renderState) {
        if (!renderState.needsUpdate) {
            return;
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("lightmap");
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuBufferSlice.MappedView view = this.ubo.currentBuffer().map(false, true);
        try {
            Std140Builder.intoBuffer(view.data()).putFloat(renderState.skyFactor).putFloat(renderState.blockFactor).putFloat(renderState.nightVisionEffectIntensity).putFloat(renderState.darknessEffectScale).putFloat(renderState.bossOverlayWorldDarkening).putFloat(renderState.brightness).putVec3(renderState.blockLightTint).putVec3(renderState.skyLightColor).putVec3(renderState.ambientColor).putVec3(renderState.nightVisionColor);
            if (view != null) {
                view.close();
            }
            RenderPass renderPass = commandEncoder.createRenderPass(() -> {
                return "Update light";
            }, RenderPassLayouts.COLOR_ONLY, this.textureView, new GpuTextureView[0]);
            try {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.LIGHTMAP, renderPass.activeSubpass()));
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("LightmapInfo", this.ubo.currentBuffer());
                renderPass.draw(3, 1, 0, 0);
                if (renderPass != null) {
                    renderPass.close();
                }
                this.ubo.rotate();
                profiler.pop();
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
        } catch (Throwable th3) {
            if (view != null) {
                try {
                    view.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
            }
            throw th3;
        }
    }

    public static float getBrightness(final DimensionType dimensionType, final int level) {
        float v = level / 15.0f;
        float curvedV = v / (4.0f - (3.0f * v));
        return Mth.lerp(dimensionType.ambientLight(), curvedV, 1.0f);
    }
}
