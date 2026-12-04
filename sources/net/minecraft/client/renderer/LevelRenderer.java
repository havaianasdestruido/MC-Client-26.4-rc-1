package net.minecraft.client.renderer;

import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.SharedConstants;
import net.minecraft.TracingExecutor;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DynamicGpuData;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.chunk.CompiledSectionMesh;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.TranslucencyPointOfView;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SectionUpdateRenderState;
import net.minecraft.client.renderer.state.level.TransientBlockRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/LevelRenderer.class */
public class LevelRenderer implements AutoCloseable {
    public static final int OIT_NUMBER_OF_DEPTH_BINS = 8;
    public static final int OIT_TRANSMITTANCE_TARGET_COUNT = 2;
    private static final int MINIMUM_TRANSPARENT_SORT_COUNT = 15;
    private static final float CHUNK_VISIBILITY_THRESHOLD = 0.3f;
    private final GameRenderer gameRenderer;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
    private final RenderBuffers renderBuffers;
    private final FeatureRenderDispatcher featureRenderDispatcher;
    private final ModelManager modelManager;
    private final TextureManager textureManager;
    private final AtlasManager atlasManager;
    private final ShaderManager shaderManager;
    private final LevelRenderState levelRenderState;
    private final OptionsRenderState optionsRenderState;
    private SkyRenderer skyRenderer;
    private ViewArea viewArea;
    private final RenderTarget entityOutlineTarget;
    private SectionRenderDispatcher sectionRenderDispatcher;
    private BlockPos lastTranslucentSortBlockPos;
    private int translucencyResortIterationIndex;
    private GpuSampler chunkLayerSampler;
    private boolean currentFrameRendersEntityOutline;
    private static final Identifier ENTITY_OUTLINE_POST_CHAIN_ID = Identifier.withDefaultNamespace("entity_outline");
    public static final Vector4fc DEPTH_BOUNDS_CLEAR_COLOR = new Vector4f(-3.4028235E38f, 0.0f, 0.0f, 0.0f);
    public static final Vector4fc ZERO_CLEAR_COLOR = new Vector4f(0.0f);
    private final SubmitNodeStorage submitNodeStorage = new SubmitNodeStorage();
    private final CloudRenderer cloudRenderer = new CloudRenderer();
    private final WorldBorderRenderer worldBorderRenderer = new WorldBorderRenderer();
    private final WeatherEffectRenderer weatherEffectRenderer = new WeatherEffectRenderer();
    private final SectionOcclusionGraph sectionOcclusionGraph = new SectionOcclusionGraph();
    private final ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections = new ObjectArrayList<>(10000);
    private final ObjectArrayList<SectionRenderDispatcher.RenderSection> nearbyVisibleSections = new ObjectArrayList<>(50);
    private final Long2ObjectLinkedOpenHashMap<TransientBlockRenderState> transientBlocks = new Long2ObjectLinkedOpenHashMap<>();
    private final BlockingQueue<TransientBlockRenderState.Removal> transientBlockRemovalQueue = new LinkedBlockingQueue();
    private final LevelTargetBundle targets = new LevelTargetBundle();
    private final SimpleGizmoCollector renderThreadGizmos = new SimpleGizmoCollector();
    private FinalizedGizmos finalizedGizmos = new FinalizedGizmos(new DrawableGizmoPrimitives(), new DrawableGizmoPrimitives());
    private final boolean multiDrawIndirectAvailable = RenderSystem.isMultidrawIndirectAvailable();
    private boolean usingMultiDrawIndirectForTerrain = this.multiDrawIndirectAvailable;

    public LevelRenderer(final EntityRenderDispatcher entityRenderDispatcher, final BlockEntityRenderDispatcher blockEntityRenderDispatcher, final ModelManager modelManager, final TextureManager textureManager, final AtlasManager atlasManager, final ShaderManager shaderManager, final GameRenderer gameRenderer, final int width, final int height) {
        this.gameRenderer = gameRenderer;
        this.entityRenderDispatcher = entityRenderDispatcher;
        this.blockEntityRenderDispatcher = blockEntityRenderDispatcher;
        this.renderBuffers = gameRenderer.renderBuffers();
        this.featureRenderDispatcher = gameRenderer.featureRenderDispatcher();
        this.modelManager = modelManager;
        this.textureManager = textureManager;
        this.atlasManager = atlasManager;
        this.shaderManager = shaderManager;
        this.levelRenderState = gameRenderer.gameRenderState().levelRenderState;
        this.optionsRenderState = gameRenderer.gameRenderState().optionsRenderState;
        this.entityOutlineTarget = new TextureTarget("Entity Outline", width, height, GpuFormat.RGBA8_UNORM, null);
    }

    public void render(final GraphicsResourceAllocator resourceAllocator, final boolean renderOutline, final CameraRenderState cameraState, final GpuBufferSlice fogBuffer, final boolean consistentDepthRequired) {
        ChunkSectionsToRender chunkSectionsToRender;
        PostChain entityOutlineChain;
        RenderSystem.isRenderingLevel = true;
        final ProfilerFiller profiler = Profiler.get();
        boolean improvedTransparency = this.gameRenderer.useImprovedTransparency();
        this.submitNodeStorage.setUseImprovedTransparency(improvedTransparency);
        profiler.push("repositionCamera");
        repositionCamera(cameraState);
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.mul(cameraState.viewRotationMatrix);
        profiler.popPush("submitFeatures");
        submitFeatures(this.levelRenderState, this.submitNodeStorage, renderOutline);
        profiler.popPush("prepareFeatures");
        FeatureRenderDispatcher.PreparedFrame featureFrame = this.featureRenderDispatcher.prepareFrame(this.submitNodeStorage);
        this.currentFrameRendersEntityOutline = featureFrame.hasAnyOutline() && this.levelRenderState.shouldShowEntityOutlines;
        profiler.popPush("setupFrameGraph");
        FrameGraphBuilder frame = new FrameGraphBuilder();
        this.targets.main = frame.importExternal("main", this.gameRenderer.mainRenderTarget());
        int screenWidth = this.gameRenderer.mainRenderTarget().width;
        int screenHeight = this.gameRenderer.mainRenderTarget().height;
        this.targets.waterMask = frame.createInternal("water_mask", new RenderTargetDescriptor(screenWidth, screenHeight, new RenderTargetDescriptor.TextureProperties(new Vector4f(-1.0f), GpuFormat.R32_FLOAT), null));
        RenderTargetDescriptor extraDepthTargetDescriptorCleared = new RenderTargetDescriptor(screenWidth, screenHeight, null, RenderTargetDescriptor.TextureProperties.DEFAULT_DEPTH);
        if (this.optionsRenderState.improvedFog) {
            this.targets.sky = frame.createInternal("sky", new RenderTargetDescriptor(screenWidth, screenHeight, new RenderTargetDescriptor.TextureProperties(null, GpuFormat.RGBA8_UNORM), null));
        }
        if (improvedTransparency) {
            RenderTargetDescriptor depthBoundsTargetDescriptor = new RenderTargetDescriptor(screenWidth, screenHeight, new RenderTargetDescriptor.TextureProperties(null, GpuFormat.RGBA32_FLOAT), null);
            this.targets.depthBounds = frame.createInternal("depth_bounds", depthBoundsTargetDescriptor);
            this.targets.depthBoundsCulled = frame.createInternal("depth_bounds_culled", depthBoundsTargetDescriptor);
            RenderTargetDescriptor transmittanceTargetDescriptor = new RenderTargetDescriptor(screenWidth, screenHeight, new RenderTargetDescriptor.TextureProperties(null, GpuFormat.RGBA16_FLOAT), null);
            for (int i = 0; i < 2; i++) {
                this.targets.transmittance.set(i, frame.createInternal("transmittance", transmittanceTargetDescriptor));
            }
            RenderTargetDescriptor accumulateTargetDescriptor = new RenderTargetDescriptor(screenWidth, screenHeight, new RenderTargetDescriptor.TextureProperties(null, GpuFormat.RGBA16_FLOAT), null);
            this.targets.accumulate = frame.createInternal("accumulate", accumulateTargetDescriptor);
            this.targets.clouds = frame.createInternal("clouds", new RenderTargetDescriptor(screenWidth, screenHeight, new RenderTargetDescriptor.TextureProperties(null, GpuFormat.RGBA8_UNORM), new RenderTargetDescriptor.TextureProperties(null, GpuFormat.D32_FLOAT)));
        }
        if (frameHasAlwaysOnTopGizmos() && consistentDepthRequired) {
            this.targets.alwaysOnTopDepth = frame.createInternal("always_on_top_depth", extraDepthTargetDescriptorCleared);
        }
        this.targets.entityOutline = frame.importExternal("entity_outline", this.entityOutlineTarget);
        if (this.levelRenderState.shouldResetSkyRenderer || this.skyRenderer == null) {
            if (this.skyRenderer != null) {
                this.skyRenderer.close();
            }
            this.skyRenderer = new SkyRenderer(this.textureManager, this.atlasManager);
        }
        if (this.optionsRenderState.improvedFog) {
            addSkyPass(frame, fogBuffer);
        }
        if (improvedTransparency) {
            addCloudsPass(frame, fogBuffer);
        }
        Matrix4f matrix4f = new Matrix4f(this.levelRenderState.cameraRenderState.viewRotationMatrix);
        this.usingMultiDrawIndirectForTerrain = this.multiDrawIndirectAvailable && this.levelRenderState.shouldUseMultiDrawIndirectForTerrain;
        if (this.usingMultiDrawIndirectForTerrain) {
            chunkSectionsToRender = prepareChunkRendersIndirect(matrix4f, !improvedTransparency);
        } else {
            chunkSectionsToRender = prepareChunkRenders(matrix4f, !improvedTransparency);
        }
        addMainPass(frame, featureFrame, fogBuffer, chunkSectionsToRender, consistentDepthRequired);
        if (this.currentFrameRendersEntityOutline && (entityOutlineChain = this.shaderManager.getPostChain(ENTITY_OUTLINE_POST_CHAIN_ID, LevelTargetBundle.OUTLINE_TARGETS)) != null) {
            entityOutlineChain.addToFrame(frame, screenWidth, screenHeight, this.targets);
        }
        profiler.popPush("executeFrameGraph");
        frame.execute(resourceAllocator, new FrameGraphBuilder.Inspector(this) { // from class: net.minecraft.client.renderer.LevelRenderer.1
            {
                Objects.requireNonNull(this);
            }

            @Override // com.mojang.blaze3d.framegraph.FrameGraphBuilder.Inspector
            public void beforeExecutePass(final String name) {
                profiler.push(name);
            }

            @Override // com.mojang.blaze3d.framegraph.FrameGraphBuilder.Inspector
            public void afterExecutePass(final String name) {
                profiler.pop();
            }
        });
        profiler.pop();
        this.targets.clear();
        modelViewStack.popMatrix();
        featureFrame.close();
        profiler.push("compileSections");
        compileSections(cameraState);
        profiler.pop();
        if (this.sectionRenderDispatcher != null) {
            this.sectionRenderDispatcher.lock();
            profiler.push("uploadTerrainBuffers");
            try {
                this.sectionRenderDispatcher.uploadTerrainBuffersToGpu();
                this.sectionRenderDispatcher.unlock();
                profiler.pop();
            } catch (Throwable th) {
                this.sectionRenderDispatcher.unlock();
                throw th;
            }
        }
        profiler.push("updateSectionOcclusion");
        this.sectionOcclusionGraph.update(cameraState, this.optionsRenderState.fov, this.levelRenderState.chunkLoadingRenderState);
        profiler.pop();
        Runnable playerCompiledSectionCallback = this.levelRenderState.playerCompiledSectionCallback;
        if (playerCompiledSectionCallback != null) {
            long chunkFadeDuration = Util.toMillis(this.optionsRenderState.chunkSectionFadeInTime);
            if (isSectionCompiledAndVisible(this.levelRenderState.cameraRenderState.blockPos, chunkFadeDuration)) {
                playerCompiledSectionCallback.run();
            }
        }
        RenderSystem.isRenderingLevel = false;
    }

    private void submitFeatures(final LevelRenderState levelRenderState, final SubmitNodeCollector submitNodeCollector, final boolean renderOutline) {
        PoseStack poseStack = new PoseStack();
        submitEntities(poseStack, levelRenderState, submitNodeCollector);
        levelRenderState.entityRenderStates.clear();
        submitBlockEntities(poseStack, levelRenderState, submitNodeCollector);
        levelRenderState.blockEntityRenderStates.clear();
        submitBlockDestroyAnimation(poseStack, submitNodeCollector, levelRenderState);
        levelRenderState.blockBreakingRenderStates.clear();
        submitTransientBlocks(poseStack, submitNodeCollector, levelRenderState);
        levelRenderState.particlesRenderState.submit(submitNodeCollector, levelRenderState.cameraRenderState);
        if (renderOutline) {
            submitBlockOutline(poseStack, this.submitNodeStorage, levelRenderState);
        }
        finalizeGizmoCollection();
        this.finalizedGizmos.standardPrimitives().submit(submitNodeCollector, levelRenderState.cameraRenderState, false);
        this.finalizedGizmos.alwaysOnTopPrimitives().submit(submitNodeCollector, levelRenderState.cameraRenderState, true);
        if (!levelRenderState.shouldShowEntityOutlines) {
            ObjectIterator it = this.submitNodeStorage.getSubmitsPerOrder().values().iterator();
            while (it.hasNext()) {
                SubmitNodeCollection collection = (SubmitNodeCollection) it.next();
                collection.outline.clear();
            }
        }
        checkPoseStack(poseStack);
    }

    private void repositionCamera(final CameraRenderState camera) {
        Vec3 cameraPos = camera.pos;
        SectionPos cameraSectionPos = SectionPos.of(cameraPos);
        if (this.viewArea.repositionCamera(cameraSectionPos)) {
            this.worldBorderRenderer.invalidate();
        }
        this.sectionRenderDispatcher.setCameraPosition(cameraPos);
    }

    private void addSkyPass(final FrameGraphBuilder frame, final GpuBufferSlice fogBuffer) {
        FramePass pass = frame.addPass("sky");
        this.targets.sky = pass.readsAndWrites(this.targets.sky);
        pass.executes(() -> {
            Vector4fc vector4fc = this.levelRenderState.cameraRenderState.fogData.color;
            if (!shouldRenderSky()) {
                RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.targets.sky.get().getColorTexture(), vector4fc);
                return;
            }
            RenderSystem.setShaderFog(fogBuffer);
            this.skyRenderer.prepare(this.levelRenderState.skyRenderState);
            RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
                return "Sky";
            }, RenderPassLayouts.COLOR_ONLY, this.targets.sky.get().getColorTextureView(), Optional.of(vector4fc));
            try {
                RenderSystem.bindDefaultUniforms(renderPass);
                this.skyRenderer.render(this.levelRenderState.skyRenderState, renderPass, vector4fc);
                if (renderPass != null) {
                    renderPass.close();
                }
            } catch (Throwable t$) {
                if (renderPass != null) {
                    try {
                        renderPass.close();
                    } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                    }
                }
                throw t$;
            }
        });
    }

    private boolean shouldRenderSky() {
        FogType fogType;
        CameraRenderState cameraRenderState = this.levelRenderState.cameraRenderState;
        return (cameraRenderState.fogData.shouldCreateBossFog || (fogType = cameraRenderState.fogType) == FogType.POWDER_SNOW || fogType == FogType.LAVA || cameraRenderState.entityRenderState.doesMobEffectBlockSky || this.levelRenderState.skyRenderState.skybox == DimensionType.Skybox.NONE) ? false : true;
    }

    private boolean shouldRenderClouds() {
        return this.optionsRenderState.cloudStatus != CloudStatus.OFF && ARGB.alpha(this.levelRenderState.cloudColor) > 0;
    }

    private void addCloudsPass(final FrameGraphBuilder frame, final GpuBufferSlice fogBuffer) {
        FramePass pass = frame.addPass("clouds");
        this.targets.clouds = pass.readsAndWrites(this.targets.clouds);
        pass.executes(() -> {
            if (!shouldRenderClouds()) {
                RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.targets.clouds.get().getColorTexture(), ZERO_CLEAR_COLOR, this.targets.clouds.get().getDepthTexture(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                return;
            }
            RenderSystem.setShaderFog(fogBuffer);
            CloudStatus cloudStatus = this.optionsRenderState.cloudStatus;
            this.cloudRenderer.prepare(this.levelRenderState.cloudColor, cloudStatus, this.levelRenderState.cloudHeight, this.optionsRenderState.cloudRange, this.levelRenderState.cameraRenderState.pos, this.levelRenderState.gameTime, this.levelRenderState.worldPartialTicks);
            RenderSystem.resizeAllAutoStorageIndexBuffers();
            RenderTarget cloudsTarget = this.targets.clouds.get();
            RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
                return "Clouds";
            }, RenderPassLayouts.COLOR_DEPTH, cloudsTarget.getColorTextureView(), Optional.of(ZERO_CLEAR_COLOR), cloudsTarget.getDepthTextureView(), OptionalDouble.of(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            try {
                RenderSystem.bindDefaultUniforms(renderPass);
                this.cloudRenderer.render(cloudStatus, renderPass);
                if (renderPass != null) {
                    renderPass.close();
                }
            } catch (Throwable t$) {
                if (renderPass != null) {
                    try {
                        renderPass.close();
                    } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                    }
                }
                throw t$;
            }
        });
    }

    private void addMainPass(final FrameGraphBuilder frame, final FeatureRenderDispatcher.PreparedFrame featureFrame, final GpuBufferSlice fogBuffer, final ChunkSectionsToRender chunkSectionsToRender, final boolean consistentDepthRequired) {
        FramePass pass = frame.addPass("main");
        this.targets.main = pass.readsAndWrites(this.targets.main);
        if (this.optionsRenderState.improvedFog) {
            pass.reads(this.targets.sky);
        }
        boolean useImprovedTransparency = this.gameRenderer.useImprovedTransparency();
        if (useImprovedTransparency) {
            pass.reads(this.targets.clouds);
            this.targets.depthBounds = pass.readsAndWrites(this.targets.depthBounds);
            this.targets.depthBoundsCulled = pass.readsAndWrites(this.targets.depthBoundsCulled);
            for (int i = 0; i < 2; i++) {
                this.targets.transmittance.set(i, pass.readsAndWrites(this.targets.transmittance.get(i)));
            }
            this.targets.accumulate = pass.readsAndWrites(this.targets.accumulate);
        }
        this.targets.waterMask = pass.readsAndWrites(this.targets.waterMask);
        boolean hasAlwaysOnTopGizmos = frameHasAlwaysOnTopGizmos();
        if (hasAlwaysOnTopGizmos && consistentDepthRequired) {
            this.targets.alwaysOnTopDepth = pass.readsAndWrites(this.targets.alwaysOnTopDepth);
        }
        if (this.currentFrameRendersEntityOutline && this.targets.entityOutline != null) {
            this.targets.entityOutline = pass.readsAndWrites(this.targets.entityOutline);
        }
        pass.executes(() -> {
            RenderSystem.setShaderFog(fogBuffer);
            if (this.levelRenderState.shouldResetChunkLayerSampler || this.chunkLayerSampler == null) {
                if (this.chunkLayerSampler != null) {
                    this.chunkLayerSampler.close();
                }
                int maxAnisotropy = this.optionsRenderState.textureFiltering == TextureFilteringMethod.ANISOTROPIC ? this.optionsRenderState.maxAnisotropyValue : 1;
                this.chunkLayerSampler = RenderSystem.getDevice().createSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, maxAnisotropy, OptionalDouble.empty());
            }
            prepareTranslucents();
            this.gameRenderer.lighting().setupFor(Lighting.Entry.LEVEL);
            boolean shouldRenderSky = shouldRenderSky();
            boolean shouldRenderSkyInMainPass = !this.optionsRenderState.improvedFog && shouldRenderSky;
            if (shouldRenderSkyInMainPass) {
                this.skyRenderer.prepare(this.levelRenderState.skyRenderState);
            }
            GpuSampler nearestSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            RenderTarget mainTarget = this.targets.main.get();
            Vector4f fogColor = this.levelRenderState.cameraRenderState.fogData.color;
            boolean hasWaterMask = featureFrame.hasAnyWaterMask();
            if (hasWaterMask) {
                executeWaterMask(featureFrame);
            }
            ChunkSectionsToRender.ImprovedFogTextures improvedFogTextures = getImprovedFogTextures();
            RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
                return useImprovedTransparency ? "Solid" : "Main";
            }, RenderPassLayouts.COLOR_DEPTH, mainTarget.getColorTextureView(), Optional.of(fogColor), mainTarget.getDepthTextureView(), OptionalDouble.of(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            try {
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("WaterMaskSampler", this.targets.waterMask.get().getColorTextureView(), nearestSampler);
                if (shouldRenderSkyInMainPass) {
                    this.skyRenderer.render(this.levelRenderState.skyRenderState, renderPass, fogColor);
                }
                executeSolid(chunkSectionsToRender, improvedFogTextures, featureFrame, renderPass, hasWaterMask);
                if (this.optionsRenderState.improvedFog && shouldRenderSky) {
                    blitSky(renderPass, nearestSampler);
                }
                if (!useImprovedTransparency) {
                    executeClassicTransparency(chunkSectionsToRender, improvedFogTextures, featureFrame, renderPass, hasWaterMask);
                }
                if (renderPass != null) {
                    renderPass.close();
                }
                if (useImprovedTransparency) {
                    executeOit(chunkSectionsToRender, featureFrame, hasWaterMask);
                }
                executeOutline(featureFrame);
                if (featureFrame.hasAnySeeThrough()) {
                    executeSeeThrough(featureFrame, mainTarget);
                }
                if (hasAlwaysOnTopGizmos) {
                    executeAlwaysOnTop(featureFrame, mainTarget, consistentDepthRequired);
                }
            } catch (Throwable t$) {
                if (renderPass != null) {
                    try {
                        renderPass.close();
                    } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                    }
                }
                throw t$;
            }
        });
    }

    private void blitSky(final RenderPass renderPass, final GpuSampler nearestSampler) {
        renderPass.pushDebugGroup(() -> {
            return "Blit sky";
        });
        renderPass.setUniform("InSampler", this.targets.sky.get().getColorTextureView(), nearestSampler);
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.BLIT_SKY, renderPass.activeSubpass()));
        renderPass.draw(3, 1, 0, 0);
        renderPass.popDebugGroup();
    }

    private void blitClouds(final OitStage stage, final RenderPass renderPass) {
        GpuSampler nearestSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        RenderTarget cloudTarget = this.targets.clouds.get();
        renderPass.pushDebugGroup(() -> {
            return "Blit clouds";
        });
        renderPass.setUniform("InSampler", cloudTarget.getColorTextureView(), nearestSampler);
        renderPass.setUniform("InDepthSampler", cloudTarget.getDepthTextureView(), nearestSampler);
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.blitClouds(stage), renderPass.activeSubpass()));
        renderPass.draw(3, 1, 0, 0);
        renderPass.popDebugGroup();
    }

    private void executeSeeThrough(final FeatureRenderDispatcher.PreparedFrame featureFrame, final RenderTarget mainTarget) {
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
            return "See through features";
        }, RenderPassLayouts.COLOR_ONLY, mainTarget.getColorTextureView(), new GpuTextureView[0]);
        try {
            RenderSystem.bindDefaultUniforms(renderPass);
            featureFrame.executeSeeThrough(renderPass);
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

    private void executeAlwaysOnTop(final FeatureRenderDispatcher.PreparedFrame featureFrame, final RenderTarget mainTarget, final boolean consistentDepthRequired) {
        GpuTextureView depthTextureView = consistentDepthRequired ? this.targets.alwaysOnTopDepth.get().getDepthTextureView() : mainTarget.getDepthTextureView();
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
            return "Always on top features";
        }, RenderPassLayouts.COLOR_DEPTH, mainTarget.getColorTextureView(), Optional.empty(), depthTextureView, OptionalDouble.of(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        try {
            RenderSystem.bindDefaultUniforms(renderPass);
            featureFrame.executeAlwaysOnTop(renderPass);
            if (renderPass != null) {
                renderPass.close();
            }
            if (consistentDepthRequired) {
                GpuSampler nearestSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
                renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
                    return "Integrate always on top depth";
                }, RenderPassLayouts.DEPTH_ONLY, mainTarget.getDepthTextureView(), new GpuTextureView[0]);
                try {
                    renderPass.setUniform("InSampler", depthTextureView, nearestSampler);
                    renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.INTEGRATE_DEPTH, renderPass.activeSubpass()));
                    renderPass.draw(3, 1, 0, 0);
                    if (renderPass != null) {
                        renderPass.close();
                    }
                } finally {
                }
            }
        } finally {
        }
    }

    private boolean frameHasAlwaysOnTopGizmos() {
        return !this.finalizedGizmos.alwaysOnTopPrimitives().isEmpty();
    }

    private void executeSolid(final ChunkSectionsToRender chunkSectionsToRender, final ChunkSectionsToRender.ImprovedFogTextures improvedFogTextures, final FeatureRenderDispatcher.PreparedFrame featureFrame, final RenderPass renderPass, final boolean hasWaterMask) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("solidTerrain");
        GpuTextureView blockAtlas = this.textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS).textureView();
        chunkSectionsToRender.renderGroup(ChunkSectionLayerGroup.OPAQUE, renderPass, this.chunkLayerSampler, blockAtlas, improvedFogTextures, this.levelRenderState.renderWireframeTerrain, hasWaterMask);
        profiler.popPush("renderSolidFeatures");
        featureFrame.executeSolid(renderPass);
        profiler.pop();
    }

    private ChunkSectionsToRender.ImprovedFogTextures getImprovedFogTextures() {
        ChunkSectionsToRender.ImprovedFogTextures improvedFogTextures;
        boolean improvedTransparency = this.gameRenderer.useImprovedTransparency();
        if (this.optionsRenderState.improvedFog) {
            improvedFogTextures = new ChunkSectionsToRender.ImprovedFogTextures(this.targets.sky.get().getColorTextureView(), improvedTransparency ? this.targets.clouds.get().getColorTextureView() : null, improvedTransparency ? this.targets.clouds.get().getDepthTextureView() : null);
        } else {
            improvedFogTextures = null;
        }
        ChunkSectionsToRender.ImprovedFogTextures improvedFogTextures2 = improvedFogTextures;
        return improvedFogTextures2;
    }

    private void prepareTranslucents() {
        if (!this.gameRenderer.useImprovedTransparency() && shouldRenderClouds()) {
            this.cloudRenderer.prepare(this.levelRenderState.cloudColor, this.optionsRenderState.cloudStatus, this.levelRenderState.cloudHeight, this.optionsRenderState.cloudRange, this.levelRenderState.cameraRenderState.pos, this.levelRenderState.gameTime, this.levelRenderState.worldPartialTicks);
        }
        int renderDistance = this.optionsRenderState.renderDistance * 16;
        CameraRenderState cameraState = this.levelRenderState.cameraRenderState;
        this.worldBorderRenderer.prepare(this.levelRenderState.worldBorderRenderState, cameraState.pos, renderDistance, this.levelRenderState.cameraRenderState.depthFar);
        this.weatherEffectRenderer.prepare(cameraState.pos, this.levelRenderState.weatherRenderState);
        RenderSystem.resizeAllAutoStorageIndexBuffers();
    }

    private void executeOit(final ChunkSectionsToRender chunkSectionsToRender, final FeatureRenderDispatcher.PreparedFrame featureFrame, final boolean hasWaterMask) {
        OitStage[] values;
        boolean shouldRenderClouds = shouldRenderClouds();
        int renderDistance = this.optionsRenderState.renderDistance * 16;
        CameraRenderState cameraState = this.levelRenderState.cameraRenderState;
        RenderPassDescriptor.Builder oitRenderPassBuilder = RenderPassDescriptor.builder(RenderPassLayouts.OIT);
        oitRenderPassBuilder.withAttachment(this.gameRenderer.mainRenderTarget().getColorTextureView());
        oitRenderPassBuilder.withAttachment(this.gameRenderer.mainRenderTarget().getDepthTextureView());
        GpuTextureView depthBoundsTargetView = oitRenderPassBuilder.withAttachmentDontStore(this.targets.depthBounds.get().getColorTextureView(), DEPTH_BOUNDS_CLEAR_COLOR);
        GpuTextureView depthBoundsCulledTargetView = oitRenderPassBuilder.withAttachmentDontLoadDontStore(this.targets.depthBoundsCulled.get().getColorTextureView());
        GpuTextureView[] transmittanceTargetViews = new GpuTextureView[2];
        for (int i = 0; i < 2; i++) {
            transmittanceTargetViews[i] = oitRenderPassBuilder.withAttachmentDontStore(this.targets.transmittance.get(i).get().getColorTextureView(), ZERO_CLEAR_COLOR);
        }
        GpuTextureView accumulateTargetView = oitRenderPassBuilder.withAttachmentDontStore(this.targets.accumulate.get().getColorTextureView(), ZERO_CLEAR_COLOR);
        GpuSampler nearestSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        GpuTextureView blockAtlas = this.textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS).textureView();
        GpuTextureView lightmap = this.gameRenderer.lightmap();
        ChunkSectionsToRender.ImprovedFogTextures improvedFogTextures = getImprovedFogTextures();
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(oitRenderPassBuilder.build());
        try {
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DepthBoundsSampler", depthBoundsTargetView);
            renderPass.setUniform("WaterMaskSampler", this.targets.waterMask.get().getColorTextureView(), nearestSampler);
            for (int i2 = 0; i2 < 2; i2++) {
                renderPass.setUniform("Bins" + i2, transmittanceTargetViews[i2]);
            }
            for (OitStage stage : OitStage.values()) {
                renderPass.pushDebugGroup(() -> {
                    return "Terrain";
                });
                chunkSectionsToRender.renderLayers(ChunkSectionLayerGroup.TRANSLUCENT.layers(), this.chunkLayerSampler, renderPass, blockAtlas, lightmap, improvedFogTextures, this.levelRenderState.renderWireframeTerrain, stage, hasWaterMask);
                renderPass.popDebugGroup();
                featureFrame.executeOit(stage, renderPass);
                this.worldBorderRenderer.render(this.levelRenderState.worldBorderRenderState, renderPass, cameraState.pos, renderDistance, stage);
                this.weatherEffectRenderer.render(this.levelRenderState.weatherRenderState, renderPass, stage);
                if (shouldRenderClouds) {
                    blitClouds(stage, renderPass);
                }
                if (stage == OitStage.DEPTH_BOUNDS) {
                    renderPass.nextSubpass();
                    renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.BLIT_DEPTH_BOUNDS, renderPass.activeSubpass()));
                    renderPass.draw(3, 1, 0, 0);
                    renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.OIT_DEPTH_BOUNDS_CULL, renderPass.activeSubpass()));
                    renderPass.draw(3, 1, 0, 0);
                    renderPass.setUniform("DepthBoundsSampler", depthBoundsCulledTargetView);
                }
                renderPass.nextSubpass();
            }
            renderPass.setUniform("AccumulateSampler", accumulateTargetView);
            for (int i3 = 0; i3 < 2; i3++) {
                renderPass.setUniform("Bins" + i3, this.targets.transmittance.get(i3).get().getColorTextureView());
            }
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.OIT_COMPOSITE, renderPass.activeSubpass()));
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

    private void executeWaterMask(final FeatureRenderDispatcher.PreparedFrame featureFrame) {
        RenderTarget waterMaskDepth = this.targets.waterMask.get();
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
            return "Water mask";
        }, RenderPassLayouts.WATER_MASK, waterMaskDepth.getColorTextureView(), new GpuTextureView[0]);
        try {
            RenderSystem.bindDefaultUniforms(renderPass);
            featureFrame.executeWaterMask(renderPass);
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

    private void executeClassicTransparency(final ChunkSectionsToRender chunkSectionsToRender, final ChunkSectionsToRender.ImprovedFogTextures improvedFogTextures, final FeatureRenderDispatcher.PreparedFrame featureFrame, final RenderPass renderPass, final boolean hasWaterMask) {
        ProfilerFiller profiler = Profiler.get();
        boolean shouldRenderClouds = shouldRenderClouds();
        int renderDistance = this.optionsRenderState.renderDistance * 16;
        profiler.push("renderTranslucentFeatures");
        featureFrame.executeTranslucent(renderPass);
        profiler.pop();
        GpuTextureView blockAtlas = this.textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS).textureView();
        profiler.push("translucentTerrain");
        chunkSectionsToRender.renderGroup(ChunkSectionLayerGroup.TRANSLUCENT, renderPass, this.chunkLayerSampler, blockAtlas, improvedFogTextures, this.levelRenderState.renderWireframeTerrain, hasWaterMask);
        profiler.pop();
        featureFrame.executeTranslucentAfterTerrain(renderPass);
        if (shouldRenderClouds) {
            this.cloudRenderer.render(this.optionsRenderState.cloudStatus, renderPass);
        }
        Vec3 cameraPos = this.levelRenderState.cameraRenderState.pos;
        this.weatherEffectRenderer.render(this.levelRenderState.weatherRenderState, renderPass, null);
        this.worldBorderRenderer.render(this.levelRenderState.worldBorderRenderState, renderPass, cameraPos, renderDistance, null);
    }

    private void executeOutline(final FeatureRenderDispatcher.PreparedFrame featureFrame) {
        if (this.currentFrameRendersEntityOutline) {
            RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
                return "Outline";
            }, RenderPassLayouts.COLOR_ONLY, this.entityOutlineTarget.getColorTextureView(), Optional.of(ZERO_CLEAR_COLOR));
            try {
                RenderSystem.bindDefaultUniforms(renderPass);
                featureFrame.executeOutline(renderPass);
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
    }

    private int extractSectionDrawGroups(final boolean respectTranslucentOrder, final List<DynamicGpuData.ChunkSectionInfo> sectionInfos, final Map<ChunkSectionLayer, List<ChunkDrawGroup>> drawGroups) {
        ChunkSectionLayer[] values;
        GpuBuffer indexBuffer;
        IndexType indexType;
        int largestIndexCount = 0;
        Int2ObjectOpenHashMap<ChunkDrawGroup> drawGroupCache = new Int2ObjectOpenHashMap<>();
        if (this.sectionRenderDispatcher != null) {
            this.sectionRenderDispatcher.lock();
            long fadeDuration = Util.toMillis(this.optionsRenderState.chunkSectionFadeInTime);
            long now = Util.getMillis();
            int lastTransparentGroupHash = 0;
            int formatSizeBytes = BindGroupLayouts.TERRAIN_VERTEX_TEXEL_FORMAT.blockSize();
            try {
                ObjectListIterator it = this.visibleSections.iterator();
                while (it.hasNext()) {
                    SectionRenderDispatcher.RenderSection section = (SectionRenderDispatcher.RenderSection) it.next();
                    SectionMesh sectionMesh = section.getSectionMesh();
                    BlockPos renderOffset = section.getRenderOrigin();
                    for (ChunkSectionLayer layer : ChunkSectionLayer.values()) {
                        SectionMesh.SectionDraw draw = sectionMesh.getSectionDraw(layer);
                        SectionRenderDispatcher.RenderSectionBufferSlice slice = this.sectionRenderDispatcher.getRenderSectionSlice(sectionMesh, layer);
                        if (slice != null && draw != null && (!draw.hasCustomIndexBuffer() || slice.indexBuffer() != null)) {
                            GpuBuffer vertexBuffer = slice.vertexBuffer();
                            int combinedHash = (31 * 173) + vertexBuffer.hashCode();
                            int firstIndex = 0;
                            if (!draw.hasCustomIndexBuffer()) {
                                if (draw.indexCount() > largestIndexCount) {
                                    largestIndexCount = draw.indexCount();
                                }
                                indexBuffer = null;
                                indexType = null;
                            } else {
                                indexBuffer = slice.indexBuffer();
                                indexType = draw.indexType();
                                combinedHash = (31 * ((31 * combinedHash) + indexBuffer.hashCode())) + indexType.hashCode();
                                firstIndex = (int) (slice.indexBufferOffset() / indexType.bytes);
                            }
                            long faceCount = Long.divideUnsigned(draw.indexCount(), 6L);
                            long bakedFaceStartOffset = slice.vertexBufferOffset() + (faceCount * layer.vertexBufferFaceSize());
                            int vertexStartIndex = (int) Long.divideUnsigned(slice.vertexBufferOffset(), formatSizeBytes);
                            int bakedFaceStartIndex = (int) Long.divideUnsigned(bakedFaceStartOffset, formatSizeBytes);
                            int sectionInfoDataIndex = sectionInfos.size();
                            sectionInfos.add(new DynamicGpuData.ChunkSectionInfo(renderOffset.getX(), renderOffset.getY(), renderOffset.getZ(), section.getVisibility(now, fadeDuration), vertexStartIndex, bakedFaceStartIndex));
                            ChunkDrawGroup drawGroup = null;
                            if (layer.translucent() && respectTranslucentOrder) {
                                if (combinedHash == lastTransparentGroupHash) {
                                    drawGroup = (ChunkDrawGroup) drawGroups.get(layer).getLast();
                                }
                                lastTransparentGroupHash = combinedHash;
                            } else {
                                drawGroup = (ChunkDrawGroup) drawGroupCache.getOrDefault(combinedHash, (Object) null);
                            }
                            if (drawGroup == null) {
                                drawGroup = new ChunkDrawGroup(vertexBuffer.slice(), indexBuffer != null ? indexBuffer.slice() : null, indexType, new ArrayList());
                                drawGroupCache.put(combinedHash, drawGroup);
                                drawGroups.get(layer).add(drawGroup);
                            }
                            drawGroup.draws.add(new DynamicGpuData.IndexedDraw(draw.indexCount(), 1, firstIndex, 0, sectionInfoDataIndex));
                        }
                    }
                }
            } finally {
                this.sectionRenderDispatcher.unlock();
            }
        }
        return largestIndexCount;
    }

    public ChunkSectionsToRender prepareChunkRenders(final Matrix4fc modelViewMatrix, final boolean respectTranslucentOrder) {
        ChunkSectionLayer[] values;
        Map<ChunkSectionLayer, List<ChunkDrawGroup>> drawGroups = Util.makeEnumMap(ChunkSectionLayer.class, chunkSectionLayer -> {
            return new ReferenceArrayList();
        });
        List<DynamicGpuData.ChunkSectionInfo> sectionInfos = new ArrayList<>();
        GpuTextureView blockAtlas = this.textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS).textureView();
        int textureAtlasWidth = blockAtlas.getWidth(0);
        int textureAtlasHeight = blockAtlas.getHeight(0);
        int largestIndexCount = extractSectionDrawGroups(respectTranslucentOrder, sectionInfos, drawGroups);
        Map<ChunkSectionLayer, List<ChunkSectionsToRender.DrawSeparateDrawGroup>> destDrawGroups = Util.makeEnumMap(ChunkSectionLayer.class, layer -> {
            return new ReferenceArrayList();
        });
        for (ChunkSectionLayer layer2 : ChunkSectionLayer.values()) {
            List<ChunkDrawGroup> sortedDrawGroups = drawGroups.get(layer2);
            if (layer2.translucent() && respectTranslucentOrder) {
                sortedDrawGroups = sortedDrawGroups.reversed();
            }
            for (ChunkDrawGroup drawGroup : sortedDrawGroups) {
                List<DynamicGpuData.IndexedDraw> sortedDraws = drawGroup.draws;
                if (layer2.translucent() && respectTranslucentOrder) {
                    sortedDraws = sortedDraws.reversed();
                }
                List<RenderPass.Draw<GpuBufferSlice[]>> destDraws = new ArrayList<>(sortedDraws.size());
                for (DynamicGpuData.IndexedDraw draw : sortedDraws) {
                    int sectionInfoDataIndex = draw.baseInstance();
                    destDraws.add(new RenderPass.Draw<>(draw.firstIndex(), draw.indexCount(), draw.baseVertex(), sectionUbos, uploader -> {
                        uploader.setUniform("ChunkSection", sectionUbos[sectionInfoDataIndex]);
                    }));
                }
                destDrawGroups.get(layer2).add(new ChunkSectionsToRender.DrawSeparateDrawGroup(drawGroup.vertexBuffer, drawGroup.indexBuffer, drawGroup.indexType, destDraws));
            }
        }
        GpuBufferSlice terrainTransformUbo = RenderSystem.getDynamicUniforms().writeTerrainTransform(modelViewMatrix, textureAtlasWidth, textureAtlasHeight);
        GpuBufferSlice[] chunkSectionInfos = RenderSystem.getDynamicUniforms().writeChunkSections((DynamicGpuData.ChunkSectionInfo[]) sectionInfos.toArray(new DynamicGpuData.ChunkSectionInfo[0]));
        RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        if (largestIndexCount != 0) {
            autoIndices.requestIndexCount(largestIndexCount);
        }
        return new ChunkSectionsToRender.DrawSeparate(terrainTransformUbo, destDrawGroups, largestIndexCount, chunkSectionInfos);
    }

    public void addTransientBlock(final long blockNode, final TransientBlockRenderState state) {
        this.transientBlocks.put(blockNode, state);
    }

    public void removeTransientBlocksInSection(final long sectionNode, final long compileTaskStartTimeNs) {
        this.transientBlockRemovalQueue.add(new TransientBlockRenderState.Removal(sectionNode, compileTaskStartTimeNs));
    }

    private void performTransientBlockRemovals() {
        while (true) {
            TransientBlockRenderState.Removal removal = this.transientBlockRemovalQueue.poll();
            if (removal != null) {
                ObjectBidirectionalIterator<Long2ObjectMap.Entry<TransientBlockRenderState>> iterator = Minecraft.getInstance().levelRenderer.transientBlocks.long2ObjectEntrySet().fastIterator();
                while (iterator.hasNext()) {
                    Long2ObjectMap.Entry<TransientBlockRenderState> entry = (Long2ObjectMap.Entry) iterator.next();
                    TransientBlockRenderState state = (TransientBlockRenderState) entry.getValue();
                    if (state.createTimeNs > removal.compileTaskStartTimeNs()) {
                        break;
                    } else if (SectionPos.blockToSection(entry.getLongKey()) == removal.sectionNode()) {
                        iterator.remove();
                    }
                }
            } else {
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/LevelRenderer$ChunkDrawGroup.class */
    public static final class ChunkDrawGroup extends Record {
        private final GpuBufferSlice vertexBuffer;
        private final GpuBufferSlice indexBuffer;
        private final IndexType indexType;
        private final List<DynamicGpuData.IndexedDraw> draws;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.LevelRenderer.ChunkDrawGroup.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.LevelRenderer.ChunkDrawGroup.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.LevelRenderer.ChunkDrawGroup.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.LevelRenderer.ChunkDrawGroup.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.LevelRenderer.ChunkDrawGroup.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.LevelRenderer.ChunkDrawGroup.equals(java.lang.Object):boolean");
        }

        private ChunkDrawGroup(GpuBufferSlice vertexBuffer, GpuBufferSlice indexBuffer, IndexType indexType, List<DynamicGpuData.IndexedDraw> draws) {
            this.vertexBuffer = vertexBuffer;
            this.indexBuffer = indexBuffer;
            this.indexType = indexType;
            this.draws = draws;
        }

        public GpuBufferSlice vertexBuffer() {
            return this.vertexBuffer;
        }

        public GpuBufferSlice indexBuffer() {
            return this.indexBuffer;
        }

        public IndexType indexType() {
            return this.indexType;
        }

        public List<DynamicGpuData.IndexedDraw> draws() {
            return this.draws;
        }
    }

    public ChunkSectionsToRender prepareChunkRendersIndirect(final Matrix4fc modelViewMatrix, final boolean respectTranslucentOrder) {
        ChunkSectionLayer[] values;
        ChunkSectionLayer[] values2;
        EnumMap<ChunkSectionLayer, List<ChunkDrawGroup>> drawGroups = new EnumMap<>(ChunkSectionLayer.class);
        for (ChunkSectionLayer layer : ChunkSectionLayer.values()) {
            drawGroups.put((EnumMap<ChunkSectionLayer, List<ChunkDrawGroup>>) layer, (ChunkSectionLayer) new ReferenceArrayList());
        }
        List<DynamicGpuData.ChunkSectionInfo> sectionInfos = new ArrayList<>();
        GpuTextureView blockAtlas = this.textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS).textureView();
        int textureAtlasWidth = blockAtlas.getWidth(0);
        int textureAtlasHeight = blockAtlas.getHeight(0);
        int largestIndexCount = extractSectionDrawGroups(respectTranslucentOrder, sectionInfos, drawGroups);
        EnumMap<ChunkSectionLayer, List<ChunkSectionsToRender.GpuMultiDrawIndexedIndirect>> indirectDraws = new EnumMap<>(ChunkSectionLayer.class);
        for (ChunkSectionLayer layer2 : ChunkSectionLayer.values()) {
            indirectDraws.put((EnumMap<ChunkSectionLayer, List<ChunkSectionsToRender.GpuMultiDrawIndexedIndirect>>) layer2, (ChunkSectionLayer) new ArrayList<>());
        }
        List<List<DynamicGpuData.IndexedDraw>> batchedDraws = new ArrayList<>();
        for (ChunkSectionLayer layer3 : ChunkSectionLayer.values()) {
            List<ChunkDrawGroup> sortedDrawGroups = drawGroups.get(layer3);
            if (layer3.translucent() && respectTranslucentOrder) {
                sortedDrawGroups = sortedDrawGroups.reversed();
            }
            for (ChunkDrawGroup chunkDrawGroup : sortedDrawGroups) {
                List<DynamicGpuData.IndexedDraw> sortedDraws = chunkDrawGroup.draws;
                if (layer3.translucent() && respectTranslucentOrder) {
                    sortedDraws = sortedDraws.reversed();
                }
                batchedDraws.add(sortedDraws);
            }
        }
        GpuBufferSlice[] indirectBufferSlices = RenderSystem.getDynamicUniforms().writeChunkSectionCommands(batchedDraws);
        int index = 0;
        for (ChunkSectionLayer layer4 : ChunkSectionLayer.values()) {
            List<ChunkDrawGroup> sortedDrawGroups2 = drawGroups.get(layer4);
            if (layer4.translucent() && respectTranslucentOrder) {
                sortedDrawGroups2 = sortedDrawGroups2.reversed();
            }
            for (ChunkDrawGroup chunkDrawGroup2 : sortedDrawGroups2) {
                List<DynamicGpuData.IndexedDraw> draws = chunkDrawGroup2.draws;
                int i = index;
                index++;
                GpuBufferSlice indirectBuffer = indirectBufferSlices[i];
                indirectDraws.get(layer4).add(new ChunkSectionsToRender.GpuMultiDrawIndexedIndirect(chunkDrawGroup2.vertexBuffer, chunkDrawGroup2.indexBuffer, chunkDrawGroup2.indexType, indirectBuffer, draws.size()));
            }
        }
        GpuBufferSlice terrainTransformUbo = RenderSystem.getDynamicUniforms().writeTerrainTransform(modelViewMatrix, textureAtlasWidth, textureAtlasHeight);
        GpuBufferSlice chunkSectionInfos = RenderSystem.getDynamicUniforms().writeChunkSectionsInstanced(sectionInfos);
        RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        if (largestIndexCount != 0) {
            autoIndices.requestIndexCount(largestIndexCount);
        }
        return new ChunkSectionsToRender.DrawIndirect(terrainTransformUbo, indirectDraws, largestIndexCount, chunkSectionInfos);
    }

    private void compileSections(final CameraRenderState camera) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("populateSectionsToCompile");
        BlockPos cameraPosition = camera.blockPos;
        for (SectionUpdateRenderState state : this.levelRenderState.sectionUpdateRenderStates) {
            BlockPos center = SectionPos.of(state.sectionNode()).center();
            double distSqr = center.distSqr(cameraPosition);
            boolean isNearby = distSqr < 768.0d;
            boolean rebuildSync = false;
            if (this.optionsRenderState.prioritizeChunkUpdates == PrioritizeChunkUpdates.NEARBY) {
                rebuildSync = isNearby || state.playerChanged();
            } else if (this.optionsRenderState.prioritizeChunkUpdates == PrioritizeChunkUpdates.PLAYER_AFFECTED) {
                rebuildSync = state.playerChanged();
            }
            SectionRenderDispatcher.RenderSection section = this.viewArea.getRenderSection(state.sectionNode());
            if (rebuildSync) {
                profiler.push("compileSectionSynchronously");
                section.compileSync(state.region());
                profiler.pop();
            } else {
                section.compileAsync(state.region());
            }
        }
        profiler.popPush("scheduleTranslucentResort");
        scheduleTranslucentSectionResort(camera.pos);
        profiler.pop();
    }

    private void checkPoseStack(final PoseStack poseStack) {
        if (!poseStack.isEmpty()) {
            throw new IllegalStateException("Pose stack not empty");
        }
    }

    private void submitEntities(final PoseStack poseStack, final LevelRenderState levelRenderState, final SubmitNodeCollector output) {
        Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
        double camX = cameraPos.x();
        double camY = cameraPos.y();
        double camZ = cameraPos.z();
        for (EntityRenderState state : levelRenderState.entityRenderStates) {
            this.entityRenderDispatcher.submit(state, levelRenderState.cameraRenderState, state.x - camX, state.y - camY, state.z - camZ, poseStack, output);
        }
    }

    private void submitBlockEntities(final PoseStack poseStack, final LevelRenderState levelRenderState, final SubmitNodeCollector submitNodeCollector) {
        Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
        double camX = cameraPos.x();
        double camY = cameraPos.y();
        double camZ = cameraPos.z();
        for (BlockEntityRenderState renderState : levelRenderState.blockEntityRenderStates) {
            BlockPos blockPos = renderState.blockPos;
            poseStack.pushPose();
            poseStack.translate(blockPos.getX() - camX, blockPos.getY() - camY, blockPos.getZ() - camZ);
            this.blockEntityRenderDispatcher.submit(renderState, poseStack, submitNodeCollector, levelRenderState.cameraRenderState);
            poseStack.popPose();
        }
    }

    private void submitBlockDestroyAnimation(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final LevelRenderState levelRenderState) {
        if (levelRenderState.blockBreakingRenderStates.isEmpty()) {
            return;
        }
        Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
        double camX = cameraPos.x();
        double camY = cameraPos.y();
        double camZ = cameraPos.z();
        List<BlockStateModelPart> parts = new ArrayList<>();
        RandomSource random = RandomSource.createThreadLocalInstance();
        for (BlockBreakingRenderState state : levelRenderState.blockBreakingRenderStates) {
            if (state.blockState().getRenderShape() == RenderShape.MODEL) {
                BlockPos pos = state.blockPos();
                poseStack.pushPose();
                poseStack.translate(pos.getX() - camX, pos.getY() - camY, pos.getZ() - camZ);
                poseStack.translate(state.blockState().getOffset(pos));
                BlockStateModel model = this.modelManager.getBlockStateModelSet().get(state.blockState());
                random.setSeed(state.blockState().getSeed(pos));
                model.collectParts(random, parts);
                submitNodeCollector.submitBreakingBlockModel(poseStack, List.copyOf(parts), state.progress(), model.hasMaterialFlag(1));
                parts.clear();
                poseStack.popPose();
            }
        }
    }

    private void submitTransientBlocks(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final LevelRenderState levelRenderState) {
        performTransientBlockRemovals();
        ObjectBidirectionalIterator fastIterator = this.transientBlocks.long2ObjectEntrySet().fastIterator();
        long currentTimeMs = Util.getMillis();
        Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
        double camX = cameraPos.x();
        double camY = cameraPos.y();
        double camZ = cameraPos.z();
        while (fastIterator.hasNext()) {
            Long2ObjectMap.Entry<TransientBlockRenderState> entry = (Long2ObjectMap.Entry) fastIterator.next();
            TransientBlockRenderState state = (TransientBlockRenderState) entry.getValue();
            if (currentTimeMs >= state.liveUntilMs) {
                fastIterator.remove();
            } else {
                poseStack.pushPose();
                BlockPos blockPos = state.movingBlockRenderState.blockPos;
                poseStack.translate(blockPos.getX() - camX, blockPos.getY() - camY, blockPos.getZ() - camZ);
                submitNodeCollector.submitMovingBlock(poseStack, state.movingBlockRenderState, 0);
                poseStack.popPose();
            }
        }
    }

    private void submitBlockOutline(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final LevelRenderState levelRenderState) {
        RenderType blockOutlineRenderType;
        BlockOutlineRenderState state = levelRenderState.blockOutlineRenderState;
        if (state == null) {
            return;
        }
        Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
        BlockPos pos = state.pos();
        poseStack.pushPose();
        poseStack.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);
        if (state.highContrast()) {
            submitHitOutline(poseStack, submitNodeCollector, RenderTypes.lines(), state, -16777216, 7.0f, state.isTranslucent());
        }
        int outlineColor = state.highContrast() ? CommonColors.HIGH_CONTRAST_DIAMOND : ARGB.black(102);
        if (state.highContrast()) {
            blockOutlineRenderType = RenderTypes.linesDepthBias();
        } else if (this.gameRenderer.useImprovedTransparency()) {
            blockOutlineRenderType = RenderTypes.linesTranslucentNoDepthWrite();
        } else {
            blockOutlineRenderType = RenderTypes.linesTranslucent();
        }
        submitHitOutline(poseStack, submitNodeCollector, blockOutlineRenderType, state, outlineColor, this.gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth, state.isTranslucent());
        poseStack.popPose();
    }

    private void submitHitOutline(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final RenderType renderType, final BlockOutlineRenderState state, final int color, final float width, final boolean afterTerrain) {
        if (SharedConstants.DEBUG_SHAPES) {
            submitNodeCollector.submitShapeOutline(poseStack, state.shape(), renderType, -1, width, afterTerrain);
            if (state.collisionShape() != null) {
                submitNodeCollector.submitShapeOutline(poseStack, state.collisionShape(), renderType, ARGB.colorFromFloat(0.4f, 0.0f, 0.0f, 0.0f), width, afterTerrain);
            }
            if (state.occlusionShape() != null) {
                submitNodeCollector.submitShapeOutline(poseStack, state.occlusionShape(), renderType, ARGB.colorFromFloat(0.4f, 0.0f, 1.0f, 0.0f), width, afterTerrain);
            }
            if (state.interactionShape() != null) {
                submitNodeCollector.submitShapeOutline(poseStack, state.interactionShape(), renderType, ARGB.colorFromFloat(0.4f, 0.0f, 0.0f, 1.0f), width, afterTerrain);
                return;
            }
            return;
        }
        submitNodeCollector.submitShapeOutline(poseStack, state.shape(), renderType, color, width, afterTerrain);
    }

    public void resize(final int width, final int height) {
        this.sectionOcclusionGraph.invalidate();
        this.entityOutlineTarget.resize(width, height);
    }

    public void endFrame() {
        this.cloudRenderer.endFrame();
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        resetLevelRenderData();
        this.entityOutlineTarget.destroyBuffers();
        if (this.skyRenderer != null) {
            this.skyRenderer.close();
        }
        if (this.chunkLayerSampler != null) {
            this.chunkLayerSampler.close();
        }
        this.worldBorderRenderer.close();
        this.cloudRenderer.close();
        this.weatherEffectRenderer.close();
    }

    public void blitEntityOutline() {
        if (this.currentFrameRendersEntityOutline) {
            this.entityOutlineTarget.blitAndBlendToTexture(this.gameRenderer.mainRenderTarget().getColorTextureView());
        }
    }

    public void invalidateCompiledGeometry(final ClientLevel level, final Options options, final Camera camera, final BlockColors blockColors) {
        SectionCompiler sectionCompiler = new SectionCompiler(options.ambientOcclusion().get().booleanValue(), options.cutoutLeaves().get().booleanValue(), this.modelManager.getBlockStateModelSet(), this.modelManager.getFluidStateModelSet(), blockColors);
        if (this.sectionRenderDispatcher == null) {
            TracingExecutor backgroundExecutor = Util.backgroundExecutor();
            RenderBuffers renderBuffers = this.renderBuffers;
            SectionOcclusionGraph sectionOcclusionGraph = this.sectionOcclusionGraph;
            Objects.requireNonNull(sectionOcclusionGraph);
            this.sectionRenderDispatcher = new SectionRenderDispatcher(backgroundExecutor, renderBuffers, sectionCompiler, this::schedulePropagationFrom);
        } else {
            this.sectionRenderDispatcher.setCompiler(sectionCompiler);
        }
        cloudRenderer().markForRebuild();
        LeavesBlock.setCutoutLeaves(options.cutoutLeaves().get().booleanValue());
        if (this.viewArea != null) {
            this.viewArea.releaseAllBuffers();
        }
        this.sectionRenderDispatcher.clearCompileQueue();
        this.viewArea = new ViewArea(this.sectionRenderDispatcher, level.getMinY(), level.getMaxY(), level.getMinSectionY(), level.getMaxSectionY(), options.getEffectiveRenderDistance(), this.sectionOcclusionGraph);
        sectionOcclusionGraph().waitAndReset(this.viewArea);
        clearVisibleSections();
        SectionPos cameraSectionPos = SectionPos.of(camera.position());
        this.viewArea.repositionCamera(cameraSectionPos);
    }

    private void scheduleTranslucentSectionResort(final Vec3 cameraPos) {
        if (this.visibleSections.isEmpty()) {
            return;
        }
        BlockPos cameraBlockPos = BlockPos.containing(cameraPos);
        boolean blockPosChanged = !cameraBlockPos.equals(this.lastTranslucentSortBlockPos);
        TranslucencyPointOfView pointOfView = new TranslucencyPointOfView();
        ObjectListIterator it = this.nearbyVisibleSections.iterator();
        while (it.hasNext()) {
            SectionRenderDispatcher.RenderSection section = (SectionRenderDispatcher.RenderSection) it.next();
            scheduleResort(section, pointOfView, cameraPos, blockPosChanged, true);
        }
        this.translucencyResortIterationIndex %= this.visibleSections.size();
        int resortsLeft = Math.max(this.visibleSections.size() / 8, 15);
        while (true) {
            int i = resortsLeft;
            resortsLeft--;
            if (i > 0) {
                int i2 = this.translucencyResortIterationIndex;
                this.translucencyResortIterationIndex = i2 + 1;
                int index = i2 % this.visibleSections.size();
                scheduleResort((SectionRenderDispatcher.RenderSection) this.visibleSections.get(index), pointOfView, cameraPos, blockPosChanged, false);
            } else {
                this.lastTranslucentSortBlockPos = cameraBlockPos;
                return;
            }
        }
    }

    private void scheduleResort(final SectionRenderDispatcher.RenderSection section, final TranslucencyPointOfView pointOfView, final Vec3 cameraPos, final boolean blockPosChanged, final boolean isNearby) {
        pointOfView.set(cameraPos, section.getSectionNode());
        boolean pointOfViewChanged = section.getSectionMesh().isDifferentPointOfView(pointOfView);
        boolean resortBecauseBlockPosChanged = blockPosChanged && (pointOfView.isAxisAligned() || isNearby);
        if ((resortBecauseBlockPosChanged || pointOfViewChanged) && !section.transparencyResortingScheduled() && section.hasTranslucentGeometry() && !this.gameRenderer.useImprovedTransparency()) {
            section.resortTransparency();
        }
    }

    public void clearVisibleSections() {
        this.visibleSections.clear();
        this.nearbyVisibleSections.clear();
    }

    public void resetLevelRenderData() {
        if (this.viewArea != null) {
            this.viewArea.releaseAllBuffers();
            this.viewArea = null;
        }
        if (this.sectionRenderDispatcher != null) {
            this.sectionRenderDispatcher.dispose();
        }
        this.sectionRenderDispatcher = null;
        this.sectionOcclusionGraph.waitAndReset(null);
        clearVisibleSections();
    }

    public boolean hasRenderedAllSections() {
        return this.sectionRenderDispatcher == null || this.sectionRenderDispatcher.isQueueEmpty();
    }

    public boolean isSectionCompiledAndVisible(final BlockPos blockPos, final long chunkFadeDuration) {
        SectionRenderDispatcher.RenderSection renderSection;
        return (this.viewArea == null || (renderSection = this.viewArea.getRenderSectionAt(blockPos)) == null || renderSection.sectionMesh.get() == CompiledSectionMesh.UNCOMPILED || renderSection.getVisibility(Util.getMillis(), chunkFadeDuration) < 0.3f) ? false : true;
    }

    public SectionRenderDispatcher sectionRenderDispatcher() {
        return this.sectionRenderDispatcher;
    }

    public EntityRenderDispatcher entityRenderDispatcher() {
        return this.entityRenderDispatcher;
    }

    public BlockEntityRenderDispatcher blockEntityRenderDispatcher() {
        return this.blockEntityRenderDispatcher;
    }

    public CloudRenderer cloudRenderer() {
        return this.cloudRenderer;
    }

    public SkyRenderer skyRenderer() {
        return this.skyRenderer;
    }

    public WeatherEffectRenderer weatherEffectRenderer() {
        return this.weatherEffectRenderer;
    }

    public WorldBorderRenderer worldBorderRenderer() {
        return this.worldBorderRenderer;
    }

    public ViewArea viewArea() {
        return this.viewArea;
    }

    public ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections() {
        return this.visibleSections;
    }

    public ObjectArrayList<SectionRenderDispatcher.RenderSection> nearbyVisibleSections() {
        return this.nearbyVisibleSections;
    }

    public LongCollection expectedChunks() {
        return this.sectionOcclusionGraph.expectedChunks();
    }

    public SectionOcclusionGraph sectionOcclusionGraph() {
        return this.sectionOcclusionGraph;
    }

    public Gizmos.TemporaryCollection collectPerFrameRenderThreadGizmos() {
        return Gizmos.withCollector(this.renderThreadGizmos);
    }

    public boolean isChunkRenderingUsingMultiDrawIndirect() {
        return this.usingMultiDrawIndirectForTerrain;
    }

    private void finalizeGizmoCollection() {
        DrawableGizmoPrimitives standardPrimitives = new DrawableGizmoPrimitives();
        DrawableGizmoPrimitives alwaysOnTopPrimitives = new DrawableGizmoPrimitives();
        long currentMillis = Util.getMillis();
        for (SimpleGizmoCollector.GizmoInstance instance : this.renderThreadGizmos.drainGizmos()) {
            instance.gizmo().emit(instance.isAlwaysOnTop() ? alwaysOnTopPrimitives : standardPrimitives, instance.getAlphaMultiplier(currentMillis));
        }
        this.finalizedGizmos = new FinalizedGizmos(standardPrimitives, alwaysOnTopPrimitives);
    }

    public void addMainThreadGizmos(final List<SimpleGizmoCollector.GizmoInstance> mainThreadGizmos) {
        this.renderThreadGizmos.addTemporaryGizmos(mainThreadGizmos);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/LevelRenderer$FinalizedGizmos.class */
    public static final class FinalizedGizmos extends Record {
        private final DrawableGizmoPrimitives standardPrimitives;
        private final DrawableGizmoPrimitives alwaysOnTopPrimitives;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.LevelRenderer.FinalizedGizmos.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.LevelRenderer.FinalizedGizmos.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.LevelRenderer.FinalizedGizmos.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.LevelRenderer.FinalizedGizmos.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.LevelRenderer.FinalizedGizmos.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.LevelRenderer.FinalizedGizmos.equals(java.lang.Object):boolean");
        }

        private FinalizedGizmos(DrawableGizmoPrimitives standardPrimitives, DrawableGizmoPrimitives alwaysOnTopPrimitives) {
            this.standardPrimitives = standardPrimitives;
            this.alwaysOnTopPrimitives = alwaysOnTopPrimitives;
        }

        public DrawableGizmoPrimitives standardPrimitives() {
            return this.standardPrimitives;
        }

        public DrawableGizmoPrimitives alwaysOnTopPrimitives() {
            return this.alwaysOnTopPrimitives;
        }
    }
}
