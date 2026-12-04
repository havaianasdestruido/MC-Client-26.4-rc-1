package net.minecraft.client.gui.render;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.pip.OversizedItemRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GlyphRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.OversizedItemRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/render/GuiRenderer.class */
public class GuiRenderer implements AutoCloseable {
    private static final float MAX_GUI_Z = 10000.0f;
    public static final float MIN_GUI_Z = 0.0f;
    private static final float GUI_Z_NEAR = 1000.0f;
    public static final int GUI_3D_Z_FAR = 1000;
    public static final int GUI_3D_Z_NEAR = -1000;
    public static final int DEFAULT_ITEM_SIZE = 16;
    private final GuiRenderState renderState;
    private final FeatureRenderDispatcher featureRenderDispatcher;
    private final Map<Class<? extends PictureInPictureRenderState>, PictureInPictureRenderer<?>> pictureInPictureRenderers;
    private GuiItemAtlas itemAtlas;
    private int cachedGuiScale;
    private StagedVertexBuffer.Draw previousDraw;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Vector4fc CLEAR_COLOR = new Vector4f(0.0f);
    private static final Comparator<ScreenRectangle> SCISSOR_COMPARATOR = Comparator.nullsFirst(Comparator.comparing((v0) -> {
        return v0.top();
    }).thenComparing((v0) -> {
        return v0.bottom();
    }).thenComparing((v0) -> {
        return v0.left();
    }).thenComparing((v0) -> {
        return v0.right();
    }));
    private static final Comparator<TextureSetup> TEXTURE_COMPARATOR = Comparator.nullsFirst(Comparator.comparing((v0) -> {
        return v0.getSortKey();
    }));
    private static final Comparator<GuiElementRenderState> ELEMENT_SORT_COMPARATOR = Comparator.comparing((v0) -> {
        return v0.scissorArea();
    }, SCISSOR_COMPARATOR).thenComparing((v0) -> {
        return v0.pipeline();
    }, Comparator.comparing((v0) -> {
        return v0.getSortKey();
    })).thenComparing((v0) -> {
        return v0.textureSetup();
    }, TEXTURE_COMPARATOR);
    private final Map<Object, OversizedItemRenderer> oversizedItemRenderers = new Object2ObjectOpenHashMap();
    private final List<Draw> draws = new ArrayList();
    private final StagedVertexBuffer vertexBuffer = new StagedVertexBuffer(() -> {
        return "GUI Vertex Buffer";
    }, RenderType.SMALL_BUFFER_SIZE);
    private int firstDrawIndexAfterBlur = Integer.MAX_VALUE;
    private final Projection guiProjection = new Projection();
    private final ProjectionMatrixBuffer guiProjectionMatrixBuffer = new ProjectionMatrixBuffer("gui");
    private final CubeMap cubeMap = new CubeMap(Identifier.withDefaultNamespace("textures/gui/title/background/panorama"));
    private ScreenRectangle previousScissorArea = null;
    private RenderPipeline previousPipeline = null;
    private TextureSetup previousTextureSetup = null;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/render/GuiRenderer$Draw.class */
    public static final class Draw extends Record {
        private final StagedVertexBuffer.Draw draw;
        private final RenderPipeline pipeline;
        private final TextureSetup textureSetup;
        private final ScreenRectangle scissorArea;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.render.GuiRenderer.Draw.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.render.GuiRenderer.Draw.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.render.GuiRenderer.Draw.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.render.GuiRenderer.Draw.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.render.GuiRenderer.Draw.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.render.GuiRenderer.Draw.equals(java.lang.Object):boolean");
        }

        private Draw(StagedVertexBuffer.Draw draw, RenderPipeline pipeline, TextureSetup textureSetup, ScreenRectangle scissorArea) {
            this.draw = draw;
            this.pipeline = pipeline;
            this.textureSetup = textureSetup;
            this.scissorArea = scissorArea;
        }

        public StagedVertexBuffer.Draw draw() {
            return this.draw;
        }

        public RenderPipeline pipeline() {
            return this.pipeline;
        }

        public TextureSetup textureSetup() {
            return this.textureSetup;
        }

        public ScreenRectangle scissorArea() {
            return this.scissorArea;
        }
    }

    public GuiRenderer(final GuiRenderState renderState, final FeatureRenderDispatcher featureRenderDispatcher, final List<PictureInPictureRenderer<?>> pictureInPictureRenderers) {
        this.renderState = renderState;
        this.featureRenderDispatcher = featureRenderDispatcher;
        ImmutableMap.Builder<Class<? extends PictureInPictureRenderState>, PictureInPictureRenderer<?>> builder = ImmutableMap.builder();
        for (PictureInPictureRenderer<?> pictureInPictureRenderer : pictureInPictureRenderers) {
            builder.put(pictureInPictureRenderer.getRenderStateClass(), pictureInPictureRenderer);
        }
        this.pictureInPictureRenderers = builder.buildOrThrow();
    }

    public void endFrame() {
        if (this.itemAtlas != null) {
            this.itemAtlas.endFrame();
        }
    }

    public void render() {
        ProfilerFiller profiler = Profiler.get();
        if (this.renderState.panoramaRenderState != null) {
            this.cubeMap.render(10.0f, this.renderState.panoramaRenderState.spin());
        }
        profiler.push("prepare");
        prepare();
        profiler.popPush("upload");
        this.vertexBuffer.upload();
        RenderSystem.resizeAllAutoStorageIndexBuffers();
        profiler.popPush("draw");
        draw();
        profiler.popPush("endFrame");
        this.vertexBuffer.endDraw();
        this.vertexBuffer.endFrame();
        this.draws.clear();
        this.renderState.reset();
        this.firstDrawIndexAfterBlur = Integer.MAX_VALUE;
        clearUnusedOversizedItemRenderers();
        if (SharedConstants.DEBUG_SHUFFLE_UI_RENDERING_ORDER) {
            GuiPipeline.updateSortKeySeed();
            TextureSetup.updateSortKeySeed();
        }
        profiler.pop();
    }

    private void clearUnusedOversizedItemRenderers() {
        Iterator<Map.Entry<Object, OversizedItemRenderer>> oversizedItemRendererIterator = this.oversizedItemRenderers.entrySet().iterator();
        while (oversizedItemRendererIterator.hasNext()) {
            Map.Entry<Object, OversizedItemRenderer> next = oversizedItemRendererIterator.next();
            OversizedItemRenderer renderer = next.getValue();
            if (!renderer.usedOnThisFrame()) {
                renderer.close();
                oversizedItemRendererIterator.remove();
            } else {
                renderer.resetUsedOnThisFrame();
            }
        }
    }

    private void prepare() {
        preparePictureInPicture();
        prepareItemElements();
        prepareText();
        this.renderState.sortElements(ELEMENT_SORT_COMPARATOR);
        addElementsToMeshes(GuiRenderState.TraverseRange.BEFORE_BLUR);
        this.firstDrawIndexAfterBlur = this.draws.size();
        addElementsToMeshes(GuiRenderState.TraverseRange.AFTER_BLUR);
        for (Draw draw : this.draws) {
            this.vertexBuffer.requestIndexCount(draw.draw);
        }
    }

    private void addElementsToMeshes(final GuiRenderState.TraverseRange range) {
        this.previousScissorArea = null;
        this.previousPipeline = null;
        this.previousTextureSetup = null;
        this.previousDraw = null;
        this.renderState.forEachElement(this::addElementToMesh, range);
    }

    private void draw() {
        if (this.draws.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        WindowRenderState windowState = minecraft.gameRenderer.gameRenderState().windowRenderState;
        this.guiProjection.setupOrtho(GUI_Z_NEAR, 11000.0f, windowState.width / windowState.guiScale, windowState.height / windowState.guiScale, true);
        RenderSystem.setProjectionMatrix(this.guiProjectionMatrixBuffer.getBuffer(this.guiProjection), ProjectionType.ORTHOGRAPHIC);
        RenderTarget mainRenderTarget = minecraft.gameRenderer.mainRenderTarget();
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f().setTranslation(0.0f, 0.0f, -11000.0f));
        if (this.firstDrawIndexAfterBlur > 0) {
            executeDrawRange(() -> {
                return "GUI before blur";
            }, mainRenderTarget, dynamicTransforms, 0, Math.min(this.firstDrawIndexAfterBlur, this.draws.size()));
        }
        if (this.draws.size() <= this.firstDrawIndexAfterBlur) {
            return;
        }
        RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(mainRenderTarget.getDepthTexture(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        minecraft.gameRenderer.processBlurEffect();
        executeDrawRange(() -> {
            return "GUI after blur";
        }, mainRenderTarget, dynamicTransforms, this.firstDrawIndexAfterBlur, this.draws.size());
    }

    private void executeDrawRange(final Supplier<String> label, final RenderTarget mainRenderTarget, final GpuBufferSlice dynamicTransforms, final int startIndex, final int endIndex) {
        RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(label, RenderPassLayouts.COLOR_ONLY, mainRenderTarget.getColorTextureView(), new GpuTextureView[0]);
        try {
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", dynamicTransforms);
            for (int i = startIndex; i < endIndex; i++) {
                Draw draw = this.draws.get(i);
                executeDraw(draw, renderPass);
            }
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

    private void addElementToMesh(final GuiElementRenderState elementState) {
        RenderPipeline pipeline = elementState.pipeline().pipeline();
        TextureSetup textureSetup = elementState.textureSetup();
        ScreenRectangle scissorArea = elementState.scissorArea();
        if (this.previousDraw == null || pipeline != this.previousPipeline || scissorChanged(scissorArea, this.previousScissorArea) || !textureSetup.equals(this.previousTextureSetup)) {
            this.previousPipeline = pipeline;
            this.previousTextureSetup = textureSetup;
            this.previousScissorArea = scissorArea;
            this.previousDraw = this.vertexBuffer.appendDraw(pipeline.getVertexFormatBinding(0), pipeline.getPrimitiveTopology());
            this.draws.add(new Draw(this.previousDraw, pipeline, textureSetup, scissorArea));
        }
        elementState.buildVertices(this.vertexBuffer.getVertexBuilder((StagedVertexBuffer.Draw) Objects.requireNonNull(this.previousDraw)));
    }

    private void prepareText() {
        this.renderState.forEachText(text -> {
            final Matrix3x2fc pose = text.pose;
            final ScreenRectangle scissor = text.scissor;
            text.ensurePrepared().visit(new Font.GlyphVisitor(this) { // from class: net.minecraft.client.gui.render.GuiRenderer.1
                final /* synthetic */ GuiRenderer this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.client.gui.Font.GlyphVisitor
                public void acceptRenderable(final TextRenderable renderable) {
                    this.this$0.renderState.addGlyphToCurrentLayer(new GlyphRenderState(pose, renderable, scissor));
                }
            });
        });
    }

    private void prepareItemElements() {
        Set<Object> itemsInFrame = this.renderState.getItemModelIdentities();
        if (itemsInFrame.isEmpty()) {
            return;
        }
        int guiScale = getGuiScaleInvalidatingItemAtlasIfChanged();
        GuiItemAtlas itemAtlas = prepareItemAtlas(itemsInFrame, 16 * guiScale);
        MutableBoolean hasOversizedItems = new MutableBoolean(false);
        this.renderState.forEachItem(itemState -> {
            if (itemState.oversizedItemBounds() != null) {
                hasOversizedItems.setTrue();
                return;
            }
            GuiItemAtlas.SlotView slotView = itemAtlas.getOrUpdate(itemState.itemStackRenderState());
            if (slotView != null) {
                submitBlitFromItemAtlas(itemState, slotView);
            }
        });
        if (hasOversizedItems.booleanValue()) {
            this.renderState.forEachItem(itemState2 -> {
                if (itemState2.oversizedItemBounds() != null) {
                    TrackingItemStackRenderState itemStackRenderState = itemState2.itemStackRenderState();
                    OversizedItemRenderer oversizedItemRenderer = this.oversizedItemRenderers.computeIfAbsent(itemStackRenderState.getModelIdentity(), obj -> {
                        return new OversizedItemRenderer();
                    });
                    ScreenRectangle actualItemBounds = itemState2.oversizedItemBounds();
                    OversizedItemRenderState oversizedItemRenderState = new OversizedItemRenderState(itemState2, actualItemBounds.left(), actualItemBounds.top(), actualItemBounds.right(), actualItemBounds.bottom());
                    oversizedItemRenderer.prepare(oversizedItemRenderState, this.renderState, this.featureRenderDispatcher, guiScale);
                }
            });
        }
    }

    private void preparePictureInPicture() {
        int guiScale = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.guiScale;
        this.renderState.forEachPictureInPicture(pictureInPictureState -> {
            preparePictureInPictureState(pictureInPictureState, guiScale);
        });
    }

    private <T extends PictureInPictureRenderState> void preparePictureInPictureState(final T picturesInPictureState, final int guiScale) {
        PictureInPictureRenderer<?> pictureInPictureRenderer = this.pictureInPictureRenderers.get(picturesInPictureState.getClass());
        if (pictureInPictureRenderer != null) {
            pictureInPictureRenderer.prepare(picturesInPictureState, this.renderState, this.featureRenderDispatcher, guiScale);
        }
    }

    private void submitBlitFromItemAtlas(final GuiItemRenderState itemState, final GuiItemAtlas.SlotView slotView) {
        this.renderState.addBlitToCurrentLayer(new BlitRenderState(GuiPipeline.TEXTURED_PREMULTIPLIED_ALPHA, TextureSetup.singleTexture(slotView.textureView(), RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)), itemState.pose(), itemState.x(), itemState.y(), itemState.x() + 16, itemState.y() + 16, slotView.u0(), slotView.u1(), slotView.v0(), slotView.v1(), -1, itemState.scissorArea(), null));
    }

    private GuiItemAtlas prepareItemAtlas(final Set<Object> itemsInFrame, final int slotTextureSize) {
        if (this.itemAtlas != null && this.itemAtlas.tryPrepareFor(itemsInFrame)) {
            return this.itemAtlas;
        }
        int newTextureSize = GuiItemAtlas.computeTextureSizeFor(slotTextureSize, itemsInFrame.size());
        if (this.itemAtlas != null && this.itemAtlas.textureSize() == newTextureSize) {
            LOGGER.warn("Too many items ({}) in UI, some will be skipped! (Reached maximum texture size {}x{})", new Object[]{Integer.valueOf(itemsInFrame.size()), Integer.valueOf(newTextureSize), Integer.valueOf(newTextureSize)});
            return this.itemAtlas;
        }
        if (this.itemAtlas != null) {
            this.itemAtlas.close();
        }
        this.itemAtlas = new GuiItemAtlas(this.featureRenderDispatcher, newTextureSize, slotTextureSize);
        return this.itemAtlas;
    }

    private int getGuiScaleInvalidatingItemAtlasIfChanged() {
        int guiScale = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.guiScale;
        if (guiScale != this.cachedGuiScale) {
            invalidateItemAtlas();
            for (OversizedItemRenderer renderer : this.oversizedItemRenderers.values()) {
                renderer.invalidateTexture();
            }
            this.cachedGuiScale = guiScale;
        }
        return guiScale;
    }

    private void invalidateItemAtlas() {
        if (this.itemAtlas != null) {
            this.itemAtlas.close();
            this.itemAtlas = null;
        }
    }

    private void executeDraw(final Draw draw, final RenderPass renderPass) {
        StagedVertexBuffer.ExecuteInfo executeInfo = this.vertexBuffer.getExecuteInfo(draw.draw);
        if (executeInfo == null) {
            return;
        }
        ScreenRectangle scissorArea = draw.scissorArea();
        if (scissorArea != null) {
            if (!tryEnableScissor(scissorArea, renderPass)) {
                return;
            }
        } else {
            renderPass.disableScissor();
        }
        RenderPipeline pipeline = draw.pipeline();
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, renderPass.activeSubpass()));
        renderPass.setVertexBuffer(0, executeInfo.vertexBuffer().slice());
        if (draw.textureSetup.texure0() != null) {
            renderPass.setUniform("Sampler0", draw.textureSetup.texure0(), draw.textureSetup.sampler0());
        }
        if (draw.textureSetup.texure1() != null) {
            renderPass.setUniform("Sampler1", draw.textureSetup.texure1(), draw.textureSetup.sampler1());
        }
        if (draw.textureSetup.texure2() != null) {
            renderPass.setUniform("Sampler2", draw.textureSetup.texure2(), draw.textureSetup.sampler2());
        }
        renderPass.setIndexBuffer(executeInfo.indexBuffer(), executeInfo.indexType());
        renderPass.drawIndexed(executeInfo.indexCount(), 1, executeInfo.firstIndex(), executeInfo.baseVertex(), 0);
    }

    private boolean scissorChanged(final ScreenRectangle newScissor, final ScreenRectangle oldScissor) {
        if (newScissor == oldScissor) {
            return false;
        }
        return newScissor == null || !newScissor.equals(oldScissor);
    }

    private boolean tryEnableScissor(final ScreenRectangle rectangle, final RenderPass renderPass) {
        WindowRenderState window = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState;
        int guiScale = window.guiScale;
        double left = rectangle.left() * guiScale;
        double top = rectangle.top() * guiScale;
        double right = Math.min(rectangle.right() * guiScale, window.width);
        double bottom = Math.min(rectangle.bottom() * guiScale, window.height);
        int width = Math.max(0, (int) (right - left));
        int height = Math.max(0, (int) (bottom - top));
        if (width == 0 || height == 0) {
            return false;
        }
        renderPass.enableScissor((int) left, window.height - ((int) bottom), width, height);
        return true;
    }

    public void registerPanoramaTextures(final TextureManager textureManager) {
        this.cubeMap.registerTextures(textureManager);
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.vertexBuffer.close();
        if (this.itemAtlas != null) {
            this.itemAtlas.close();
            this.itemAtlas = null;
        }
        this.pictureInPictureRenderers.values().forEach((v0) -> {
            v0.close();
        });
        this.guiProjectionMatrixBuffer.close();
        this.oversizedItemRenderers.values().forEach((v0) -> {
            v0.close();
        });
        this.cubeMap.close();
    }
}
