package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.PipelineBuilder;
import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.SDLEventHandler;
import com.mojang.blaze3d.platform.SdlDebug;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.GpuFence;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.device.GpuBackend;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import it.unimi.dsi.fastutil.ints.IntConsumer;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.DynamicGpuData;
import net.minecraft.util.ArrayListDeque;
import net.minecraft.util.Mth;
import net.minecraft.util.TimeSource;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.jfr.JfrProfiler;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.Version;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLHints;
import org.lwjgl.sdl.SDLInit;
import org.lwjgl.sdl.SDLTimer;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/systems/RenderSystem.class */
public class RenderSystem {
    public static final double DEFAULT_DEPTH_CLEAR_VALUE = 0.0d;
    private static Thread renderThread;
    private static GpuDevice DEVICE;
    private static GpuBackend BACKEND;
    private static PipelineBuilder PIPELINE_BUILDER;
    private static GpuBufferSlice shaderLightDirections;
    private static GpuBufferSlice projectionMatrixBuffer;
    private static GpuBufferSlice savedProjectionMatrixBuffer;
    private static GpuBuffer globalSettingsUniform;
    private static DynamicGpuData dynamicGpuData;
    private static PipelineCache fallbackPipelineCache;
    private static PipelineCache currentPipelineCache;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int PROJECTION_MATRIX_UBO_SIZE = new Std140SizeCalculator().putMat4f().get();
    private static final AutoStorageIndexBuffer sharedSequential = new AutoStorageIndexBuffer(1, 1, (v0, v1) -> {
        v0.accept(v1);
    });
    private static final AutoStorageIndexBuffer sharedSequentialQuad = new AutoStorageIndexBuffer(4, 6, c, i -> {
        c.accept(i);
        c.accept(i + 1);
        c.accept(i + 2);
        c.accept(i + 2);
        c.accept(i + 3);
        c.accept(i);
    });
    private static final AutoStorageIndexBuffer sharedSequentialLines = new AutoStorageIndexBuffer(4, 6, c, i -> {
        c.accept(i);
        c.accept(i + 1);
        c.accept(i + 2);
        c.accept(i + 3);
        c.accept(i + 2);
        c.accept(i + 1);
    });
    private static ProjectionType projectionType = ProjectionType.PERSPECTIVE;
    private static ProjectionType savedProjectionType = ProjectionType.PERSPECTIVE;
    private static final Matrix4fStack modelViewStack = new Matrix4fStack(16);
    private static GpuBufferSlice shaderFog = null;
    private static final AtomicLong pollEventsWaitStart = new AtomicLong();
    private static final AtomicBoolean pollingEvents = new AtomicBoolean(false);
    private static final ArrayListDeque<GpuAsyncTask> PENDING_FENCES = new ArrayListDeque<>();
    public static boolean isRenderingLevel = false;
    private static final SamplerCache samplerCache = new SamplerCache();

    public static SamplerCache getSamplerCache() {
        return samplerCache;
    }

    public static void setFallbackPipelineCache(final PipelineCache pipelineCache) {
        if (fallbackPipelineCache != null) {
            throw new IllegalStateException("Fallback pipeline cache already set");
        }
        fallbackPipelineCache = pipelineCache;
    }

    public static PipelineCache setCurrentPipelineCache(final PipelineCache pipelineCache) {
        PipelineCache oldCache = currentPipelineCache;
        currentPipelineCache = pipelineCache;
        return oldCache;
    }

    public static CompiledRenderPipeline getCompiledPipelineNullable(final RenderPipeline pipeline, final RenderPassLayout.Subpass subpass) {
        CompiledRenderPipeline cachedPipeline;
        if (currentPipelineCache != null && (cachedPipeline = currentPipelineCache.get(pipeline, subpass)) != null) {
            return cachedPipeline;
        }
        if (fallbackPipelineCache == null) {
            throw new IllegalStateException("Fallback pipeline cache not yet set");
        }
        return fallbackPipelineCache.get(pipeline, subpass);
    }

    public static CompiledRenderPipeline getCompiledPipeline(final RenderPipeline pipeline, final RenderPassLayout.Subpass subpass) {
        CompiledRenderPipeline compiledPipeline = getCompiledPipelineNullable(pipeline, subpass);
        if (compiledPipeline != null) {
            return compiledPipeline;
        }
        throw new IllegalStateException("Failed to find or load pipeline " + String.valueOf(pipeline.getLocation()));
    }

    public static void initRenderThread() {
        if (renderThread != null) {
            throw new IllegalStateException("Could not initialize render thread");
        }
        renderThread = Thread.currentThread();
    }

    public static boolean isOnRenderThread() {
        return Thread.currentThread() == renderThread;
    }

    public static void assertOnRenderThread() {
        if (!isOnRenderThread()) {
            throw constructThreadException();
        }
    }

    private static IllegalStateException constructThreadException() {
        return new IllegalStateException("Rendersystem called from wrong thread");
    }

    public static void pollEvents(final SDLEventHandler eventHandler) {
        pollEventsWaitStart.set(Util.getMillis());
        pollingEvents.set(true);
        eventHandler.pollEvents();
        pollingEvents.set(false);
    }

    public static boolean isFrozenAtPollEvents() {
        return pollingEvents.get() && Util.getMillis() - pollEventsWaitStart.get() > 200;
    }

    public static void pumpEvents(final SDLEventHandler eventHandler) {
        pollEventsWaitStart.set(Util.getMillis());
        pollingEvents.set(true);
        eventHandler.pumpEvents();
        pollingEvents.set(false);
    }

    public static void setShaderFog(final GpuBufferSlice fog) {
        shaderFog = fog;
    }

    public static GpuBufferSlice getShaderFog() {
        return shaderFog;
    }

    public static void setShaderLights(final GpuBufferSlice buffer) {
        shaderLightDirections = buffer;
    }

    public static GpuBufferSlice getShaderLights() {
        return shaderLightDirections;
    }

    public static String getBackendDescription() {
        return String.format(Locale.ROOT, "LWJGL version %s", Version.getVersion());
    }

    public static TimeSource.NanoTimeSource initBackendSystem() {
        SdlDebug.init();
        SDLInit.SDL_SetAppMetadataProperty("SDL.app.metadata.name", JfrProfiler.ROOT_CATEGORY);
        SDLInit.SDL_SetAppMetadataProperty("SDL.app.metadata.version", SharedConstants.getCurrentVersion().name());
        SDLInit.SDL_SetAppMetadataProperty("SDL.app.metadata.identifier", "com.mojang.minecraft");
        SDLInit.SDL_SetAppMetadataProperty("SDL.app.metadata.creator", "Mojang Studios");
        SDLInit.SDL_SetAppMetadataProperty("SDL.app.metadata.copyright", "Copyright Mojang AB.");
        SDLInit.SDL_SetAppMetadataProperty("SDL.app.metadata.url", "https://www.minecraft.net");
        SDLInit.SDL_SetAppMetadataProperty("SDL.app.metadata.type", "game");
        SDLHints.SDL_SetHint("SDL_NO_SIGNAL_HANDLERS", "1");
        SDLHints.SDL_SetHint("SDL_QUIT_ON_LAST_WINDOW_CLOSE", "0");
        SDLHints.SDL_SetHint("SDL_MOUSE_FOCUS_CLICKTHROUGH", "1");
        SDLHints.SDL_SetHint("SDL_ENABLE_SCREEN_KEYBOARD", "0");
        SDLHints.SDL_SetHint("SDL_IME_IMPLEMENTED_UI", "composition");
        if (!SDLInit.SDL_Init(32)) {
            throw new IllegalStateException("Unable to initialize SDL: " + SDLError.SDL_GetError());
        }
        return SDLTimer::SDL_GetTicksNS;
    }

    public static void initRenderer(final GpuDevice device) {
        if (DEVICE != null) {
            throw new IllegalStateException("RenderSystem.DEVICE already initialized");
        }
        DEVICE = device;
        PIPELINE_BUILDER = new PipelineBuilder(DEVICE);
        dynamicGpuData = new DynamicGpuData();
        samplerCache.initialize();
    }

    public static void shutdownRenderer() {
        if (currentPipelineCache != null) {
            currentPipelineCache.close();
        }
        if (fallbackPipelineCache != null) {
            fallbackPipelineCache.close();
        }
        sharedSequential.close();
        sharedSequentialQuad.close();
        sharedSequentialLines.close();
        samplerCache.close();
        if (dynamicGpuData != null) {
            dynamicGpuData.close();
        }
        if (DEVICE != null) {
            DEVICE.close();
        }
        if (PIPELINE_BUILDER != null) {
            PIPELINE_BUILDER.close();
        }
    }

    public static void trackBackendLibraryForShutdown(final GpuBackend backend) {
        BACKEND = backend;
    }

    public static void unloadTrackedBackendLibrary() {
        if (BACKEND == null) {
            return;
        }
        BACKEND.unloadLibrary();
        BACKEND = null;
    }

    public static void setupDefaultState() {
        modelViewStack.clear();
    }

    public static void setProjectionMatrix(final GpuBufferSlice projectionMatrixBuffer2, final ProjectionType type) {
        assertOnRenderThread();
        projectionMatrixBuffer = projectionMatrixBuffer2;
        projectionType = type;
    }

    public static void backupProjectionMatrix() {
        assertOnRenderThread();
        savedProjectionMatrixBuffer = projectionMatrixBuffer;
        savedProjectionType = projectionType;
    }

    public static void restoreProjectionMatrix() {
        assertOnRenderThread();
        projectionMatrixBuffer = savedProjectionMatrixBuffer;
        projectionType = savedProjectionType;
    }

    public static GpuBufferSlice getProjectionMatrixBuffer() {
        assertOnRenderThread();
        return projectionMatrixBuffer;
    }

    public static Matrix4f getModelViewMatrixCopy() {
        assertOnRenderThread();
        return new Matrix4f(modelViewStack);
    }

    public static Matrix4fStack getModelViewStack() {
        assertOnRenderThread();
        return modelViewStack;
    }

    public static AutoStorageIndexBuffer getSequentialBuffer(final PrimitiveTopology primitiveTopology) {
        assertOnRenderThread();
        switch (primitiveTopology) {
            case QUADS:
                return sharedSequentialQuad;
            case LINES:
                return sharedSequentialLines;
            default:
                return sharedSequential;
        }
    }

    public static void setGlobalSettingsUniform(final GpuBuffer buffer) {
        globalSettingsUniform = buffer;
    }

    public static GpuBuffer getGlobalSettingsUniform() {
        return globalSettingsUniform;
    }

    public static ProjectionType getProjectionType() {
        assertOnRenderThread();
        return projectionType;
    }

    public static void queueFencedTask(final Runnable task) {
        PENDING_FENCES.addLast(new GpuAsyncTask(task, getDevice().createCommandEncoder().createFence()));
    }

    public static void executePendingTasks() {
        GpuAsyncTask peekFirst = PENDING_FENCES.peekFirst();
        while (true) {
            GpuAsyncTask task = peekFirst;
            if (task != null && task.fence.awaitCompletion(0L)) {
                try {
                    task.callback.run();
                    PENDING_FENCES.removeFirst();
                    peekFirst = PENDING_FENCES.peekFirst();
                } finally {
                    task.fence.close();
                }
            } else {
                return;
            }
        }
    }

    public static GpuDevice getDevice() {
        if (DEVICE == null) {
            throw new IllegalStateException("Can't getDevice() before it was initialized");
        }
        return DEVICE;
    }

    public static GpuDevice tryGetDevice() {
        return DEVICE;
    }

    public static PipelineBuilder getPipelineBuilder() {
        if (PIPELINE_BUILDER == null) {
            throw new IllegalStateException("Can't getPipelineBuilder() before it was initialized");
        }
        return PIPELINE_BUILDER;
    }

    public static boolean isWireframeAvailable() {
        return getDevice().getDeviceInfo().features().wireframeFillMode();
    }

    public static DynamicGpuData getDynamicUniforms() {
        if (dynamicGpuData == null) {
            throw new IllegalStateException("Can't getDynamicUniforms() before device was initialized");
        }
        return dynamicGpuData;
    }

    public static void bindDefaultUniforms(final RenderPass renderPass) {
        GpuBufferSlice projectionMatrix = getProjectionMatrixBuffer();
        if (projectionMatrix != null) {
            renderPass.setUniform("Projection", projectionMatrix);
        }
        GpuBufferSlice fog = getShaderFog();
        if (fog != null) {
            renderPass.setUniform("Fog", fog);
        }
        GpuBuffer globalUniform = getGlobalSettingsUniform();
        if (globalUniform != null) {
            renderPass.setUniform("Globals", globalUniform);
        }
        GpuBufferSlice shaderLights = getShaderLights();
        if (shaderLights != null) {
            renderPass.setUniform("Lighting", shaderLights);
        }
    }

    public static void resizeAllAutoStorageIndexBuffers() {
        sharedSequential.resizeToRequestedIndexCount();
        sharedSequentialQuad.resizeToRequestedIndexCount();
        sharedSequentialLines.resizeToRequestedIndexCount();
    }

    public static boolean isMultidrawIndirectAvailable() {
        DeviceInfo deviceInfo = getDevice().getDeviceInfo();
        return deviceInfo.limits().maxDrawIndirectDrawCount() > 0 && deviceInfo.features().nonZeroFirstInstance() && !deviceInfo.hintsAndWorkarounds().multiDrawIndirectHasKnownIssues();
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/systems/RenderSystem$AutoStorageIndexBuffer.class */
    public static final class AutoStorageIndexBuffer implements AutoCloseable {
        private final int vertexStride;
        private final int indexStride;
        private final IndexGenerator generator;
        private GpuBuffer buffer;
        private IndexType type = IndexType.SHORT;
        private int indexCount;
        private int maxRequestedIndexCount;

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:com/mojang/blaze3d/systems/RenderSystem$AutoStorageIndexBuffer$IndexGenerator.class */
        public interface IndexGenerator {
            void accept(final IntConsumer consumer, final int start);
        }

        private AutoStorageIndexBuffer(final int vertexStride, final int indexStride, final IndexGenerator generator) {
            this.vertexStride = vertexStride;
            this.indexStride = indexStride;
            this.generator = generator;
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            if (this.buffer != null) {
                this.buffer.close();
            }
        }

        public boolean hasStorage(final int indexCount) {
            return indexCount <= this.indexCount;
        }

        public void requestIndexCount(final int indexCount) {
            this.maxRequestedIndexCount = Math.max(this.maxRequestedIndexCount, indexCount);
        }

        public void resizeToRequestedIndexCount() {
            ensureStorage(this.maxRequestedIndexCount);
        }

        public GpuBuffer getBuffer(final int indexCount) {
            requestIndexCount(indexCount);
            ensureStorage(indexCount);
            return this.buffer;
        }

        public GpuBuffer getBuffer() {
            return this.buffer;
        }

        private void ensureStorage(int indexCount) {
            if (hasStorage(indexCount)) {
                return;
            }
            int indexCount2 = Mth.roundToward(indexCount * 2, this.indexStride);
            RenderSystem.LOGGER.debug("Growing IndexBuffer: Old limit {}, new limit {}.", Integer.valueOf(this.indexCount), Integer.valueOf(indexCount2));
            int primitiveCount = indexCount2 / this.indexStride;
            int vertexCount = primitiveCount * this.vertexStride;
            IndexType type = IndexType.least(vertexCount);
            int bufferSize = Mth.roundToward(indexCount2 * type.bytes, 4);
            ByteBuffer data = MemoryUtil.memAlloc(bufferSize);
            try {
                this.type = type;
                IntConsumer intConsumer = intConsumer(data);
                int ii = 0;
                while (ii < indexCount2) {
                    this.generator.accept(intConsumer, (ii * this.vertexStride) / this.indexStride);
                    ii += this.indexStride;
                }
                data.flip();
                if (this.buffer != null) {
                    this.buffer.close();
                }
                this.buffer = RenderSystem.getDevice().createBuffer(() -> {
                    return "Auto Storage index buffer";
                }, 64, data);
                MemoryUtil.memFree(data);
                this.indexCount = indexCount2;
            } catch (Throwable th) {
                MemoryUtil.memFree(data);
                throw th;
            }
        }

        private IntConsumer intConsumer(final ByteBuffer buffer) {
            switch (this.type) {
                case SHORT:
                    return value -> {
                        buffer.putShort((short) value);
                    };
                case INT:
                default:
                    Objects.requireNonNull(buffer);
                    return this::putInt;
            }
        }

        public IndexType type() {
            return this.type;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/systems/RenderSystem$GpuAsyncTask.class */
    public static final class GpuAsyncTask extends Record {
        private final Runnable callback;
        private final GpuFence fence;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.systems.RenderSystem.GpuAsyncTask.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.systems.RenderSystem.GpuAsyncTask.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.systems.RenderSystem.GpuAsyncTask.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.systems.RenderSystem.GpuAsyncTask.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.blaze3d.systems.RenderSystem.GpuAsyncTask.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.systems.RenderSystem.GpuAsyncTask.equals(java.lang.Object):boolean");
        }

        private GpuAsyncTask(Runnable callback, GpuFence fence) {
            this.callback = callback;
            this.fence = fence;
        }

        public Runnable callback() {
            return this.callback;
        }

        public GpuFence fence() {
            return this.fence;
        }
    }
}
