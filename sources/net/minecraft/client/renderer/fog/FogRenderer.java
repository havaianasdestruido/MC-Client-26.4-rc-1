package net.minecraft.client.renderer.fog;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.device.GpuDevice;
import java.nio.ByteBuffer;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.client.renderer.fog.environment.BlindnessFogEnvironment;
import net.minecraft.client.renderer.fog.environment.DarknessFogEnvironment;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.client.renderer.fog.environment.PowderedSnowFogEnvironment;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

/* loaded from: client (1).jar:net/minecraft/client/renderer/fog/FogRenderer.class */
public class FogRenderer implements AutoCloseable {
    public static final int FOG_UBO_SIZE = new Std140SizeCalculator().putVec4().putFloat().putFloat().putFloat().putFloat().putFloat().putFloat().get();
    private static final List<FogEnvironment> FOG_ENVIRONMENTS = List.of(new LavaFogEnvironment(), new PowderedSnowFogEnvironment(), new BlindnessFogEnvironment(), new DarknessFogEnvironment(), new WaterFogEnvironment(), new AtmosphericFogEnvironment());
    private static boolean fogEnabled = true;
    private final GpuBuffer emptyBuffer;
    private final MappableRingBuffer regularBuffer;

    /* loaded from: client (1).jar:net/minecraft/client/renderer/fog/FogRenderer$FogMode.class */
    public enum FogMode {
        NONE,
        WORLD
    }

    public FogRenderer() {
        GpuDevice device = RenderSystem.getDevice();
        this.regularBuffer = new MappableRingBuffer(() -> {
            return "Fog UBO";
        }, 130, FOG_UBO_SIZE);
        MemoryStack stack = MemoryStack.stackPush();
        try {
            ByteBuffer buffer = stack.malloc(FOG_UBO_SIZE);
            updateBuffer(buffer, 0, new Vector4f(0.0f), Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE);
            this.emptyBuffer = device.createBuffer(() -> {
                return "Empty fog";
            }, 128, buffer.flip());
            if (stack != null) {
                stack.close();
            }
            RenderSystem.setShaderFog(getBuffer(FogMode.NONE));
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
        this.emptyBuffer.close();
        this.regularBuffer.close();
    }

    public void endFrame() {
        this.regularBuffer.rotate();
    }

    public GpuBufferSlice getBuffer(final FogMode mode) {
        if (!fogEnabled) {
            return this.emptyBuffer.slice(0L, FOG_UBO_SIZE);
        }
        switch (mode.ordinal()) {
            case 0:
                return this.emptyBuffer.slice(0L, FOG_UBO_SIZE);
            case 1:
                return this.regularBuffer.currentBuffer().slice(0L, FOG_UBO_SIZE);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    private void computeFogColor(final Camera camera, final float partialTicks, final ClientLevel level, final int renderDistance, final float darkenWorldAmount, final Vector4f dest) {
        float brightenFactor;
        FogType fogType = getFogType(camera);
        Entity entity = camera.entity();
        FogEnvironment colorSourceEnvironment = null;
        FogEnvironment darknessModifyingEnvironment = null;
        for (FogEnvironment fogEnvironment : FOG_ENVIRONMENTS) {
            if (fogEnvironment.isApplicable(fogType, entity)) {
                if (colorSourceEnvironment == null && fogEnvironment.providesColor()) {
                    colorSourceEnvironment = fogEnvironment;
                }
                if (darknessModifyingEnvironment == null && fogEnvironment.modifiesDarkness()) {
                    darknessModifyingEnvironment = fogEnvironment;
                }
            }
        }
        if (colorSourceEnvironment == null) {
            throw new IllegalStateException("No color source environment found");
        }
        Vector3fc color = colorSourceEnvironment.getBaseColor(level, camera, renderDistance, partialTicks);
        float voidDarknessOnsetRange = level.getLevelData().voidDarknessOnsetRange();
        float darkness = Math.clamp(((voidDarknessOnsetRange + level.getMinY()) - ((float) camera.position().y)) / voidDarknessOnsetRange, 0.0f, 1.0f);
        if (darknessModifyingEnvironment != null) {
            darkness = darknessModifyingEnvironment.getModifiedDarkness((LivingEntity) entity, darkness, partialTicks);
        }
        float fogRed = color.x();
        float fogGreen = color.y();
        float fogBlue = color.z();
        if (darkness > 0.0f && fogType != FogType.LAVA && fogType != FogType.POWDER_SNOW) {
            float brightness = Mth.square(1.0f - darkness);
            fogRed *= brightness;
            fogGreen *= brightness;
            fogBlue *= brightness;
        }
        if (darkenWorldAmount > 0.0f) {
            fogRed = Mth.lerp(darkenWorldAmount, fogRed, fogRed * 0.7f);
            fogGreen = Mth.lerp(darkenWorldAmount, fogGreen, fogGreen * 0.6f);
            fogBlue = Mth.lerp(darkenWorldAmount, fogBlue, fogBlue * 0.6f);
        }
        if (fogType == FogType.WATER) {
            if (entity instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer) entity;
                brightenFactor = localPlayer.getWaterVision();
            } else {
                brightenFactor = 1.0f;
            }
        } else {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                if (livingEntity.hasEffect(MobEffects.NIGHT_VISION) && !livingEntity.hasEffect(MobEffects.DARKNESS)) {
                    brightenFactor = GameRenderer.nightVisionScale(livingEntity, partialTicks);
                }
            }
            brightenFactor = 0.0f;
        }
        if (fogRed != 0.0f && fogGreen != 0.0f && fogBlue != 0.0f) {
            float targetScale = 1.0f / Math.max(fogRed, Math.max(fogGreen, fogBlue));
            fogRed = Mth.lerp(brightenFactor, fogRed, fogRed * targetScale);
            fogGreen = Mth.lerp(brightenFactor, fogGreen, fogGreen * targetScale);
            fogBlue = Mth.lerp(brightenFactor, fogBlue, fogBlue * targetScale);
        }
        dest.set(fogRed, fogGreen, fogBlue, 1.0f);
    }

    public static boolean toggleFog() {
        boolean z = !fogEnabled;
        fogEnabled = z;
        return z;
    }

    public FogData setupFog(final Camera camera, final int renderDistanceInChunks, final DeltaTracker deltaTracker, final float darkenWorldAmount, final ClientLevel level, final boolean shouldCreateBossFog) {
        float partialTickTime = deltaTracker.getGameTimeDeltaPartialTick(false);
        float renderDistanceInBlocks = renderDistanceInChunks * 16;
        FogType fogType = getFogType(camera);
        Entity entity = camera.entity();
        FogData fog = new FogData();
        computeFogColor(camera, partialTickTime, level, renderDistanceInChunks, darkenWorldAmount, fog.color);
        Iterator<FogEnvironment> it = FOG_ENVIRONMENTS.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            FogEnvironment fogEnvironment = it.next();
            if (fogEnvironment.isApplicable(fogType, entity)) {
                fogEnvironment.setupFog(fog, camera, level, renderDistanceInBlocks, deltaTracker);
                break;
            }
        }
        float renderDistanceFogSpan = Math.clamp(renderDistanceInBlocks / 10.0f, 4.0f, 64.0f);
        fog.renderDistanceStart = renderDistanceInBlocks - renderDistanceFogSpan;
        fog.renderDistanceEnd = renderDistanceInBlocks;
        fog.shouldCreateBossFog = shouldCreateBossFog;
        return fog;
    }

    public void updateBuffer(final FogData fog) {
        GpuBufferSlice.MappedView view = this.regularBuffer.currentBuffer().map(false, true);
        try {
            updateBuffer(view.data(), 0, fog.color, fog.environmentalStart, fog.environmentalEnd, fog.renderDistanceStart, fog.renderDistanceEnd, fog.skyEnd, fog.cloudEnd);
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

    private FogType getFogType(final Camera camera) {
        FogType blockFogType = camera.getFogType();
        if (blockFogType == FogType.NONE) {
            return FogType.ATMOSPHERIC;
        }
        return blockFogType;
    }

    private void updateBuffer(final ByteBuffer byteBuffer, final int offset, final Vector4f fogColor, final float environmentalStart, final float environmentalEnd, final float renderDistanceStart, final float renderDistanceEnd, final float skyEnd, final float endClouds) {
        byteBuffer.position(offset);
        Std140Builder.intoBuffer(byteBuffer).putVec4(fogColor).putFloat(environmentalStart).putFloat(environmentalEnd).putFloat(renderDistanceStart).putFloat(renderDistanceEnd).putFloat(skyEnd).putFloat(endClouds);
    }
}
