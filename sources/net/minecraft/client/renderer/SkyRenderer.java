package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.function.Supplier;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/SkyRenderer.class */
public class SkyRenderer implements AutoCloseable {
    private static final float DEFAULT_OCCLUSION_START_ANGLE = -1.0f;
    private static final float DEFAULT_OCCLUSION_END_ANGLE = -8.0f;
    private static final float UNDER_MIN_Y_OCCLUSION_START_ANGLE = 15.0f;
    private static final float UNDER_MIN_Y_OCCLUSION_END_ANGLE = 10.0f;
    private static final float UNDERWATER_OCCLUSION_START_ANGLE = 40.0f;
    private static final float UNDERWATER_OCCLUSION_END_ANGLE = 20.0f;
    private static final float SKY_DISC_RADIUS = 512.0f;
    private static final int SKY_VERTICES = 10;
    private static final int STAR_COUNT = 1500;
    private static final float SUN_SIZE = 30.0f;
    private static final float SUN_HEIGHT = 100.0f;
    private static final float MOON_SIZE = 20.0f;
    private static final float MOON_HEIGHT = 100.0f;
    private static final int SUNRISE_STEPS = 16;
    private static final int END_SKY_QUAD_COUNT = 6;
    private static final float END_FLASH_HEIGHT = 100.0f;
    private static final float END_FLASH_SCALE = 60.0f;
    private final TextureAtlas celestialsAtlas;
    private final GpuBuffer topSkyBuffer;
    private final MappableRingBuffer skyOccluderUbo;
    private final GpuBuffer sunBuffer;
    private final GpuBuffer moonBuffer;
    private final GpuBuffer endFlashBuffer;
    private final TextureHandle endSkyTexture;
    private int starIndexCount;
    private static final Identifier SUN_SPRITE = Identifier.withDefaultNamespace("sun");
    private static final Identifier END_FLASH_SPRITE = Identifier.withDefaultNamespace("end_flash");
    private static final Identifier END_SKY_LOCATION = Identifier.withDefaultNamespace("textures/environment/end_sky.png");
    private static final int SKY_OCCLUDER_UBO_SIZE = new Std140SizeCalculator().putFloat().putFloat().get();
    private final RenderSystem.AutoStorageIndexBuffer quadIndices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
    private float lastOccluderStartAngle = Float.MAX_VALUE;
    private float lastOccluderEndAngle = Float.MAX_VALUE;
    private final GpuBuffer starBuffer = buildStars();
    private final GpuBuffer endSkyBuffer = buildEndSky();
    private final GpuBuffer sunriseBuffer = buildSunriseFan();

    /* loaded from: client (1).jar:net/minecraft/client/renderer/SkyRenderer$SkyElement.class */
    public enum SkyElement {
        SKY_DISC,
        SKY_OCCLUDER,
        SUNRISE_SUNSET,
        CELESTIAL,
        STARS,
        END_SKY
    }

    public SkyRenderer(final TextureManager textureManager, final AtlasManager atlasManager) {
        this.celestialsAtlas = atlasManager.getAtlasOrThrow(AtlasIds.CELESTIALS);
        this.endSkyTexture = getTexture(textureManager, END_SKY_LOCATION);
        this.endFlashBuffer = buildEndFlashQuad(this.celestialsAtlas);
        this.sunBuffer = buildSunQuad(this.celestialsAtlas);
        this.moonBuffer = buildMoonPhases(this.celestialsAtlas);
        ByteBufferBuilder builder = ByteBufferBuilder.exactlySized(10 * DefaultVertexFormat.POSITION.getVertexSize());
        try {
            BufferBuilder bufferBuilder = new BufferBuilder(builder, PrimitiveTopology.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
            buildSkyDisc(bufferBuilder, 16.0f);
            MeshData meshData = bufferBuilder.buildOrThrow();
            this.topSkyBuffer = RenderSystem.getDevice().createBuffer(() -> {
                return "Top sky vertex buffer";
            }, 32, meshData.vertexBuffer());
            if (meshData != null) {
                meshData.close();
            }
            if (builder != null) {
                builder.close();
            }
            this.skyOccluderUbo = new MappableRingBuffer(() -> {
                return "Sky occluder UBO";
            }, 130, SKY_OCCLUDER_UBO_SIZE);
        } catch (Throwable th) {
            if (builder != null) {
                try {
                    builder.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public void extractRenderState(final ClientLevel level, final float partialTicks, final Camera camera, final SkyRenderState state) {
        state.skybox = level.dimensionType().skybox();
        if (state.skybox == DimensionType.Skybox.NONE) {
            return;
        }
        if (state.skybox == DimensionType.Skybox.END) {
            EndFlashState endFlashState = level.endFlashState();
            if (endFlashState == null) {
                return;
            }
            state.endFlashIntensity = endFlashState.getIntensity(partialTicks);
            state.endFlashXAngle = endFlashState.getXAngle();
            state.endFlashYAngle = endFlashState.getYAngle();
            return;
        }
        EnvironmentAttributeProbe attributeProbe = camera.attributeProbe();
        state.sunAngle = ((Float) attributeProbe.getValue(EnvironmentAttributes.SUN_ANGLE, partialTicks)).floatValue() * 0.017453292f;
        state.moonAngle = ((Float) attributeProbe.getValue(EnvironmentAttributes.MOON_ANGLE, partialTicks)).floatValue() * 0.017453292f;
        state.starAngle = ((Float) attributeProbe.getValue(EnvironmentAttributes.STAR_ANGLE, partialTicks)).floatValue() * 0.017453292f;
        state.rainBrightness = 1.0f - level.getRainLevel(partialTicks);
        state.starBrightness = ((Float) attributeProbe.getValue(EnvironmentAttributes.STAR_BRIGHTNESS, partialTicks)).floatValue();
        state.sunriseAndSunsetColor = (Vector4fc) camera.attributeProbe().getValue(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, partialTicks);
        state.moonPhase = (MoonPhase) attributeProbe.getValue(EnvironmentAttributes.MOON_PHASE, partialTicks);
        state.skyColor = (Vector3fc) attributeProbe.getValue(EnvironmentAttributes.SKY_COLOR, partialTicks);
        state.hasSkyOccluder = ((Boolean) attributeProbe.getValue(EnvironmentAttributes.HAS_SKY_OCCLUDER, partialTicks)).booleanValue();
        if (!state.hasSkyOccluder) {
            return;
        }
        if (isBelowMinY(partialTicks, level)) {
            state.occluderStartAngle = 15.0f;
            state.occluderEndAngle = 10.0f;
        } else if (isUnderwater(camera)) {
            state.occluderStartAngle = UNDERWATER_OCCLUSION_START_ANGLE;
            state.occluderEndAngle = 20.0f;
        } else {
            state.occluderStartAngle = -1.0f;
            state.occluderEndAngle = DEFAULT_OCCLUSION_END_ANGLE;
        }
    }

    public void prepare(final SkyRenderState state) {
        if (state.skybox != DimensionType.Skybox.OVERWORLD || !state.hasSkyOccluder) {
            return;
        }
        if (this.lastOccluderStartAngle == state.occluderStartAngle && this.lastOccluderEndAngle == state.occluderEndAngle) {
            return;
        }
        this.skyOccluderUbo.rotate();
        GpuBufferSlice.MappedView view = this.skyOccluderUbo.currentBuffer().map(false, true);
        try {
            Std140Builder.intoBuffer(view.data()).putFloat(state.occluderStartAngle).putFloat(state.occluderEndAngle);
            if (view != null) {
                view.close();
            }
            this.lastOccluderEndAngle = state.occluderEndAngle;
            this.lastOccluderStartAngle = state.occluderStartAngle;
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

    public void render(final SkyRenderState state, final RenderPass renderPass, final Vector4f fogColor) {
        renderPass.pushDebugGroup(() -> {
            return "Sky";
        });
        if (state.skybox == DimensionType.Skybox.END) {
            renderEndSky(renderPass);
            if (state.endFlashIntensity > 1.0E-5f) {
                renderEndFlash(renderPass, new PoseStack(), state.endFlashIntensity, state.endFlashXAngle, state.endFlashYAngle);
            }
            renderPass.popDebugGroup();
            return;
        }
        PoseStack poseStack = new PoseStack();
        renderSkyDisc(renderPass, state.skyColor);
        renderSunriseAndSunset(renderPass, poseStack, state.sunAngle, state.sunriseAndSunsetColor);
        renderSunMoonAndStars(renderPass, poseStack, state.sunAngle, state.moonAngle, state.starAngle, state.moonPhase, state.rainBrightness, state.starBrightness);
        if (state.hasSkyOccluder) {
            renderSkyOccluder(renderPass, fogColor);
        }
        renderPass.popDebugGroup();
    }

    private void renderSkyDisc(final RenderPass renderPass, final Vector3fc skyColor) {
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), new Vector4f(skyColor, 1.0f));
        renderPass.pushDebugGroup(() -> {
            return "Sky disc";
        });
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyElement.SKY_DISC)), renderPass.activeSubpass()));
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setVertexBuffer(0, this.topSkyBuffer.slice());
        renderPass.draw(10, 1, 0, 0);
        renderPass.popDebugGroup();
    }

    private void renderSkyOccluder(final RenderPass renderPass, final Vector4f color) {
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), color);
        renderPass.pushDebugGroup(() -> {
            return "Sky occluder";
        });
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyElement.SKY_OCCLUDER)), renderPass.activeSubpass()));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setUniform("SkyOccluderInfo", this.skyOccluderUbo.currentBuffer());
        renderPass.draw(3, 1, 0, 0);
        renderPass.popDebugGroup();
    }

    private void renderSunMoonAndStars(final RenderPass renderPass, final PoseStack poseStack, final float sunAngle, final float moonAngle, final float starAngle, final MoonPhase moonPhase, final float rainBrightness, final float starBrightness) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, -90.0f);
        poseStack.pushPose();
        poseStack.rotate(Axis.XP, sunAngle);
        renderSun(renderPass, rainBrightness, poseStack);
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.rotate(Axis.XP, moonAngle);
        renderMoon(renderPass, moonPhase, rainBrightness, poseStack);
        poseStack.popPose();
        if (starBrightness > 0.0f) {
            poseStack.pushPose();
            poseStack.rotate(Axis.XP, starAngle);
            renderStars(renderPass, starBrightness, poseStack);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private void renderSun(final RenderPass renderPass, final float rainBrightness, final PoseStack poseStack) {
        Matrix4f modelViewMatrix = applyCelestialBodyTransform(poseStack, 100.0f, 30.0f);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(modelViewMatrix, new Vector4f(1.0f, 1.0f, 1.0f, rainBrightness));
        drawCelestialBody(() -> {
            return "Sun";
        }, renderPass, dynamicTransforms, this.quadIndices.getBuffer(6), this.sunBuffer, 0);
    }

    private void renderMoon(final RenderPass renderPass, final MoonPhase moonPhase, final float rainBrightness, final PoseStack poseStack) {
        int baseVertex = moonPhase.index() * 4;
        Matrix4f modelViewMatrix = applyCelestialBodyTransform(poseStack, 100.0f, 20.0f);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(modelViewMatrix, new Vector4f(1.0f, 1.0f, 1.0f, rainBrightness));
        drawCelestialBody(() -> {
            return "Moon";
        }, renderPass, dynamicTransforms, this.quadIndices.getBuffer(6), this.moonBuffer, baseVertex);
    }

    private void renderEndFlash(final RenderPass renderPass, final PoseStack poseStack, final float intensity, final float xAngle, final float yAngle) {
        poseStack.rotateDegrees(Axis.YP, 180.0f - yAngle);
        poseStack.rotateDegrees(Axis.XP, (-90.0f) - xAngle);
        Matrix4f modelViewMatrix = applyCelestialBodyTransform(poseStack, 100.0f, END_FLASH_SCALE);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(modelViewMatrix, new Vector4f(intensity, intensity, intensity, intensity));
        drawCelestialBody(() -> {
            return "End flash";
        }, renderPass, dynamicTransforms, this.quadIndices.getBuffer(6), this.endFlashBuffer, 0);
    }

    private Matrix4f applyCelestialBodyTransform(final PoseStack poseStack, final float height, final float scale) {
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.mul(poseStack.last().pose());
        modelViewStack.translate(0.0f, height, 0.0f);
        modelViewStack.scale(scale, 1.0f, scale);
        Matrix4f modelViewMatrix = new Matrix4f(modelViewStack);
        modelViewStack.popMatrix();
        return modelViewMatrix;
    }

    private void drawCelestialBody(final Supplier<String> label, final RenderPass renderPass, final GpuBufferSlice dynamicTransforms, final GpuBuffer indexBuffer, final GpuBuffer vertexBuffer, final int baseVertex) {
        renderPass.pushDebugGroup(label);
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyElement.CELESTIAL)), renderPass.activeSubpass()));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        TextureResources texture = this.celestialsAtlas.getTexture();
        renderPass.setUniform("Sampler0", texture.textureView(), texture.sampler());
        renderPass.setVertexBuffer(0, vertexBuffer.slice());
        renderPass.setIndexBuffer(indexBuffer, this.quadIndices.type());
        renderPass.drawIndexed(6, 1, 0, baseVertex, 0);
        renderPass.popDebugGroup();
    }

    private void renderStars(final RenderPass renderPass, final float starBrightness, final PoseStack poseStack) {
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.mul(poseStack.last().pose());
        GpuBuffer indexBuffer = this.quadIndices.getBuffer(this.starIndexCount);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(modelViewStack), new Vector4f(starBrightness, starBrightness, starBrightness, starBrightness));
        renderPass.pushDebugGroup(() -> {
            return "Stars";
        });
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyElement.STARS)), renderPass.activeSubpass()));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setVertexBuffer(0, this.starBuffer.slice());
        renderPass.setIndexBuffer(indexBuffer, this.quadIndices.type());
        renderPass.drawIndexed(this.starIndexCount, 1, 0, 0, 0);
        renderPass.popDebugGroup();
        modelViewStack.popMatrix();
    }

    private void renderSunriseAndSunset(final RenderPass renderPass, final PoseStack poseStack, final float sunAngle, final Vector4fc sunriseAndSunsetColor) {
        float alpha = sunriseAndSunsetColor.w();
        if (alpha <= 0.001f) {
            return;
        }
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.XP, 90.0f);
        float angle = Mth.sin((double) sunAngle) < 0.0f ? 180.0f : 0.0f;
        poseStack.rotateDegrees(Axis.ZP, angle + 90.0f);
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.mul(poseStack.last().pose());
        modelViewStack.scale(1.0f, 1.0f, alpha);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(modelViewStack), new Vector4f(sunriseAndSunsetColor));
        renderPass.pushDebugGroup(() -> {
            return "Sunrise sunset";
        });
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyElement.SUNRISE_SUNSET)), renderPass.activeSubpass()));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setVertexBuffer(0, this.sunriseBuffer.slice());
        renderPass.draw(18, 1, 0, 0);
        renderPass.popDebugGroup();
        modelViewStack.popMatrix();
        poseStack.popPose();
    }

    private void renderEndSky(final RenderPass renderPass) {
        RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        GpuBuffer indexBuffer = autoIndices.getBuffer(36);
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());
        renderPass.pushDebugGroup(() -> {
            return "End sky";
        });
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyElement.END_SKY)), renderPass.activeSubpass()));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setUniform("Sampler0", this.endSkyTexture.textureView(), this.endSkyTexture.sampler());
        renderPass.setVertexBuffer(0, this.endSkyBuffer.slice());
        renderPass.setIndexBuffer(indexBuffer, autoIndices.type());
        renderPass.drawIndexed(36, 1, 0, 0, 0);
        renderPass.popDebugGroup();
    }

    private boolean isBelowMinY(final float deltaPartialTick, final ClientLevel level) {
        return Minecraft.getInstance().player.getEyePosition(deltaPartialTick).y < ((double) level.getMinY());
    }

    private boolean isUnderwater(final Camera camera) {
        return camera.getFogType() == FogType.WATER;
    }

    private TextureHandle getTexture(final TextureManager textureManager, final Identifier location) {
        return textureManager.getTexture(location);
    }

    private GpuBuffer buildSunriseFan() {
        int vtxSize = DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(18 * vtxSize);
        try {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
            int centerColor = ARGB.white(1.0f);
            int ringColor = ARGB.white(0.0f);
            bufferBuilder.addVertex(0.0f, 100.0f, 0.0f).setColor(centerColor);
            for (int i = 0; i <= 16; i++) {
                float angle = (i * 6.2831855f) / 16.0f;
                float sinAngle = Mth.sin(angle);
                float cosAngle = Mth.cos(angle);
                bufferBuilder.addVertex(sinAngle * 120.0f, cosAngle * 120.0f, (-cosAngle) * UNDERWATER_OCCLUSION_START_ANGLE).setColor(ringColor);
            }
            MeshData mesh = bufferBuilder.buildOrThrow();
            GpuBuffer createBuffer = RenderSystem.getDevice().createBuffer(() -> {
                return "Sunrise/Sunset fan";
            }, 32, mesh.vertexBuffer());
            if (mesh != null) {
                mesh.close();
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

    private static GpuBuffer buildSunQuad(final TextureAtlas atlas) {
        return buildCelestialQuad("Sun quad", atlas.getSprite(SUN_SPRITE));
    }

    private static GpuBuffer buildEndFlashQuad(final TextureAtlas atlas) {
        return buildCelestialQuad("End flash quad", atlas.getSprite(END_FLASH_SPRITE));
    }

    private static GpuBuffer buildCelestialQuad(final String name, final TextureAtlasSprite sprite) {
        VertexFormat format = DefaultVertexFormat.POSITION_TEX;
        ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(4 * format.getVertexSize());
        try {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, format);
            bufferBuilder.addVertex(-1.0f, 0.0f, -1.0f).setUv(sprite.getU0(), sprite.getV0());
            bufferBuilder.addVertex(1.0f, 0.0f, -1.0f).setUv(sprite.getU1(), sprite.getV0());
            bufferBuilder.addVertex(1.0f, 0.0f, 1.0f).setUv(sprite.getU1(), sprite.getV1());
            bufferBuilder.addVertex(-1.0f, 0.0f, 1.0f).setUv(sprite.getU0(), sprite.getV1());
            MeshData mesh = bufferBuilder.buildOrThrow();
            GpuBuffer createBuffer = RenderSystem.getDevice().createBuffer(() -> {
                return name;
            }, 32, mesh.vertexBuffer());
            if (mesh != null) {
                mesh.close();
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

    private static GpuBuffer buildMoonPhases(final TextureAtlas atlas) {
        MoonPhase[] phases = MoonPhase.values();
        VertexFormat format = DefaultVertexFormat.POSITION_TEX;
        ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(phases.length * 4 * format.getVertexSize());
        try {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, format);
            for (MoonPhase phase : phases) {
                TextureAtlasSprite sprite = atlas.getSprite(Identifier.withDefaultNamespace("moon/" + phase.getSerializedName()));
                bufferBuilder.addVertex(-1.0f, 0.0f, -1.0f).setUv(sprite.getU1(), sprite.getV1());
                bufferBuilder.addVertex(1.0f, 0.0f, -1.0f).setUv(sprite.getU0(), sprite.getV1());
                bufferBuilder.addVertex(1.0f, 0.0f, 1.0f).setUv(sprite.getU0(), sprite.getV0());
                bufferBuilder.addVertex(-1.0f, 0.0f, 1.0f).setUv(sprite.getU1(), sprite.getV0());
            }
            MeshData mesh = bufferBuilder.buildOrThrow();
            GpuBuffer createBuffer = RenderSystem.getDevice().createBuffer(() -> {
                return "Moon phases";
            }, 32, mesh.vertexBuffer());
            if (mesh != null) {
                mesh.close();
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

    private GpuBuffer buildStars() {
        RandomSource random = RandomSource.createThreadLocalInstance(10842L);
        ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION.getVertexSize() * 1500 * 4);
        try {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION);
            for (int i = 0; i < 1500; i++) {
                float x = (random.nextFloat() * 2.0f) - 1.0f;
                float y = (random.nextFloat() * 2.0f) - 1.0f;
                float z = (random.nextFloat() * 2.0f) - 1.0f;
                float starSize = 0.15f + (random.nextFloat() * 0.1f);
                float lengthSq = Mth.lengthSquared(x, y, z);
                if (lengthSq > 0.010000001f && lengthSq < 1.0f) {
                    Vector3f starCenter = new Vector3f(x, y, z).normalize(100.0f);
                    float zRot = (float) (random.nextDouble() * 3.1415927410125732d * 2.0d);
                    Matrix3f rotation = new Matrix3f().rotateTowards(new Vector3f(starCenter).negate(), new Vector3f(0.0f, 1.0f, 0.0f)).rotateZ(-zRot);
                    bufferBuilder.addVertex(new Vector3f(starSize, -starSize, 0.0f).mul(rotation).add(starCenter));
                    bufferBuilder.addVertex(new Vector3f(starSize, starSize, 0.0f).mul(rotation).add(starCenter));
                    bufferBuilder.addVertex(new Vector3f(-starSize, starSize, 0.0f).mul(rotation).add(starCenter));
                    bufferBuilder.addVertex(new Vector3f(-starSize, -starSize, 0.0f).mul(rotation).add(starCenter));
                }
            }
            MeshData mesh = bufferBuilder.buildOrThrow();
            this.starIndexCount = mesh.drawState().indexCount();
            GpuBuffer createBuffer = RenderSystem.getDevice().createBuffer(() -> {
                return "Stars vertex buffer";
            }, 40, mesh.vertexBuffer());
            if (mesh != null) {
                mesh.close();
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

    private void buildSkyDisc(final VertexConsumer builder, final float yy) {
        float x = Math.signum(yy) * SKY_DISC_RADIUS;
        builder.addVertex(0.0f, yy, 0.0f);
        for (int i = -180; i <= 180; i += 45) {
            builder.addVertex(x * Mth.cos(i * 0.017453292f), yy, SKY_DISC_RADIUS * Mth.sin(i * 0.017453292f));
        }
    }

    private static GpuBuffer buildEndSky() {
        ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(24 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize());
        try {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            for (int i = 0; i < 6; i++) {
                Matrix4f pose = new Matrix4f();
                switch (i) {
                    case 1:
                        pose.rotationX(1.5707964f);
                        break;
                    case 2:
                        pose.rotationX(-1.5707964f);
                        break;
                    case 3:
                        pose.rotationX(3.1415927f);
                        break;
                    case 4:
                        pose.rotationZ(1.5707964f);
                        break;
                    case 5:
                        pose.rotationZ(-1.5707964f);
                        break;
                }
                bufferBuilder.addVertex((Matrix4fc) pose, -100.0f, -100.0f, -100.0f).setUv(0.0f, 0.0f).setColor(-14145496);
                bufferBuilder.addVertex((Matrix4fc) pose, -100.0f, -100.0f, 100.0f).setUv(0.0f, 16.0f).setColor(-14145496);
                bufferBuilder.addVertex((Matrix4fc) pose, 100.0f, -100.0f, 100.0f).setUv(16.0f, 16.0f).setColor(-14145496);
                bufferBuilder.addVertex((Matrix4fc) pose, 100.0f, -100.0f, -100.0f).setUv(16.0f, 0.0f).setColor(-14145496);
            }
            MeshData meshData = bufferBuilder.buildOrThrow();
            GpuBuffer createBuffer = RenderSystem.getDevice().createBuffer(() -> {
                return "End sky vertex buffer";
            }, 40, meshData.vertexBuffer());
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

    @Override // java.lang.AutoCloseable
    public void close() {
        this.sunBuffer.close();
        this.moonBuffer.close();
        this.starBuffer.close();
        this.topSkyBuffer.close();
        this.skyOccluderUbo.close();
        this.endSkyBuffer.close();
        this.sunriseBuffer.close();
        this.endFlashBuffer.close();
    }
}
