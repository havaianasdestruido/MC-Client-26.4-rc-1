package net.minecraft.client.gui;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.client.renderer.state.gui.TiledBlitRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiBannerResultRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiBookModelRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiProfilerChartRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiSkinRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.metadata.gui.GuiMetadataSection;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.AtlasIds;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.ResultField;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionfc;
import org.joml.Vector2ic;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/gui/GuiGraphicsExtractor.class */
public class GuiGraphicsExtractor {
    private static final int EXTRA_SPACE_AFTER_FIRST_TOOLTIP_LINE = 2;
    private static final int MOUSE_OFF_SCREEN = -1;
    private final Minecraft minecraft;
    private final ScissorStack scissorStack;
    private final SpriteGetter sprites;
    private final TextureAtlas guiSprites;
    private final GuiRenderState guiRenderState;
    private final int mouseX;
    private final int mouseY;
    private boolean mouseSuppressed;
    private Runnable deferredTooltip;
    private Style hoveredTextStyle;
    private Style clickableTextStyle;
    private Renderable preeditOverlay;
    private CursorType pendingCursor = CursorType.DEFAULT;
    private final Matrix3x2fStack pose = new Matrix3x2fStack(16);

    /*  JADX ERROR: Dependency scan failed at insn: 0x0021: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x0021: INVOKE_CUSTOM, method: net.minecraft.client.gui.GuiGraphicsExtractor.blitSprite(net.minecraft.client.gui.GuiPipeline, net.minecraft.resources.Identifier, int, int, int, int, int):void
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
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public void blitSprite(net.minecraft.client.gui.GuiPipeline r16, net.minecraft.resources.Identifier r17, int r18, int r19, int r20, int r21, int r22) {
        /*
            r15 = this;
            r0 = r15
            net.minecraft.client.renderer.texture.TextureAtlas r0 = r0.guiSprites
            r1 = r17
            net.minecraft.client.renderer.texture.TextureAtlasSprite r0 = r0.getSprite(r1)
            r23 = r0
            r0 = r23
            net.minecraft.client.resources.metadata.gui.GuiSpriteScaling r0 = getSpriteScaling(r0)
            r24 = r0
            r0 = r24
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r25 = r0
            r0 = 0
            r26 = r0
            r0 = r25
            r1 = r26
            // decode failed: Can't encode constant CLASS as encoded value
            r0 = r0 | r1
            r1 = -1
            r2 = r15
            char r1 = r1[r2]
            int r0 = r0 - r1
            r1 = r25
            net.minecraft.client.resources.metadata.gui.GuiSpriteScaling$Stretch r1 = (net.minecraft.client.resources.metadata.gui.GuiSpriteScaling.Stretch) r1
            r27 = r1
            r1 = r15
            r2 = r16
            r3 = r23
            r4 = r18
            r5 = r19
            r6 = r20
            r7 = r21
            r8 = r22
            r1.blitSprite(r2, r3, r4, r5, r6, r7, r8)
            goto La2
            r1 = r25
            net.minecraft.client.resources.metadata.gui.GuiSpriteScaling$Tile r1 = (net.minecraft.client.resources.metadata.gui.GuiSpriteScaling.Tile) r1
            r28 = r1
            r1 = r15
            r2 = r16
            r3 = r23
            r4 = r18
            r5 = r19
            r6 = r20
            r7 = r21
            r8 = 0
            r9 = 0
            r10 = r28
            int r10 = r10.width()
            r11 = r28
            int r11 = r11.height()
            r12 = r28
            int r12 = r12.width()
            r13 = r28
            int r13 = r13.height()
            r14 = r22
            r1.blitTiledSprite(r2, r3, r4, r5, r6, r7, r8, r9, r10, r11, r12, r13, r14)
            goto La2
            r1 = r25
            net.minecraft.client.resources.metadata.gui.GuiSpriteScaling$NineSlice r1 = (net.minecraft.client.resources.metadata.gui.GuiSpriteScaling.NineSlice) r1
            r29 = r1
            r1 = r15
            r2 = r16
            r3 = r23
            r4 = r29
            r5 = r18
            r6 = r19
            r7 = r20
            r8 = r21
            r9 = r22
            r1.blitNineSlicedSprite(r2, r3, r4, r5, r6, r7, r8, r9)
            goto La2
            return
            r1 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.GuiGraphicsExtractor.blitSprite(net.minecraft.client.gui.GuiPipeline, net.minecraft.resources.Identifier, int, int, int, int, int):void");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0019: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x0019: INVOKE_CUSTOM, method: net.minecraft.client.gui.GuiGraphicsExtractor.componentHoverEffect(net.minecraft.client.gui.Font, net.minecraft.network.chat.Style, int, int):void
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
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    private void componentHoverEffect(net.minecraft.client.gui.Font r8, net.minecraft.network.chat.Style r9, int r10, int r11) {
        /*
            r7 = this;
            r0 = r9
            net.minecraft.network.chat.HoverEvent r0 = r0.getHoverEvent()
            if (r0 == 0) goto Lcc
            r0 = r9
            net.minecraft.network.chat.HoverEvent r0 = r0.getHoverEvent()
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r12 = r0
            r0 = 0
            r13 = r0
            r0 = r12
            r1 = r13
            // decode failed: Can't encode constant CLASS as encoded value
            if (r1 != 0) goto L1f
            r1 = -1
            r2 = r7
            r8 = r2
            double r0 = r0 * r1
            r1 = r12
            net.minecraft.network.chat.HoverEvent$ShowItem r1 = (net.minecraft.network.chat.HoverEvent.ShowItem) r1
            r14 = r1
            r1 = r14
            net.minecraft.world.item.ItemStackTemplate r1 = r1.item()
            r16 = r1
            r1 = r16
            r15 = r1
            r1 = r7
            r2 = r8
            r3 = r15
            net.minecraft.world.item.ItemStack r3 = r3.create()
            r4 = r10
            r5 = r11
            r1.setTooltipForNextFrame(r2, r3, r4, r5)
            goto Lb4
            r1 = r12
            net.minecraft.network.chat.HoverEvent$ShowEntity r1 = (net.minecraft.network.chat.HoverEvent.ShowEntity) r1
            r16 = r1
            r1 = r16
            net.minecraft.network.chat.HoverEvent$EntityTooltipInfo r1 = r1.entity()
            r18 = r1
            r1 = r18
            r17 = r1
            r1 = r7
            net.minecraft.client.Minecraft r1 = r1.minecraft
            net.minecraft.client.Options r1 = r1.options
            boolean r1 = r1.advancedItemTooltips
            if (r1 == 0) goto Lb4
            r1 = r7
            r2 = r8
            r3 = r17
            java.util.List r3 = r3.getTooltipLines()
            r4 = r10
            r5 = r11
            r1.setComponentTooltipForNextFrame(r2, r3, r4, r5)
            goto Lb4
            r1 = r12
            net.minecraft.network.chat.HoverEvent$ShowText r1 = (net.minecraft.network.chat.HoverEvent.ShowText) r1
            r18 = r1
            r1 = r18
            net.minecraft.network.chat.Component r1 = r1.value()
            r20 = r1
            r1 = r20
            r19 = r1
            r1 = r7
            r2 = r8
            r3 = r8
            r4 = r19
            r5 = r7
            int r5 = r5.guiWidth()
            r6 = 2
            int r5 = r5 / r6
            r6 = 200(0xc8, float:2.8E-43)
            int r5 = java.lang.Math.max(r5, r6)
            java.util.List r3 = r3.split(r4, r5)
            r4 = r10
            r5 = r11
            r1.setTooltipForNextFrame(r2, r3, r4, r5)
            goto Lb4
            goto Lc8
            r12 = r0
            java.lang.MatchException r0 = new java.lang.MatchException
            r1 = r0
            r2 = r12
            java.lang.String r2 = r2.toString()
            r3 = r12
            r1.<init>(r2, r3)
            throw r0
            return
            r1 = 0
            r9 = r-1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.GuiGraphicsExtractor.componentHoverEffect(net.minecraft.client.gui.Font, net.minecraft.network.chat.Style, int, int):void");
    }

    public GuiGraphicsExtractor(final Minecraft minecraft, final GuiRenderState guiRenderState, final int mouseX, final int mouseY) {
        this.minecraft = minecraft;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        AtlasManager atlasManager = minecraft.getAtlasManager();
        this.sprites = atlasManager;
        this.guiSprites = atlasManager.getAtlasOrThrow(AtlasIds.GUI);
        this.guiRenderState = guiRenderState;
        this.scissorStack = new ScissorStack(new ScreenRectangle(0, 0, guiWidth(), guiHeight()));
    }

    public DeltaTracker deltaTracker() {
        return this.minecraft.getDeltaTracker();
    }

    public int mouseX() {
        if (this.mouseSuppressed) {
            return -1;
        }
        return this.mouseX;
    }

    public int mouseY() {
        if (this.mouseSuppressed) {
            return -1;
        }
        return this.mouseY;
    }

    public void extractWithoutMouse(final Runnable extraction) {
        boolean wasSuppressed = this.mouseSuppressed;
        this.mouseSuppressed = true;
        try {
            extraction.run();
        } finally {
            this.mouseSuppressed = wasSuppressed;
        }
    }

    public float partialTicks() {
        return this.minecraft.getDeltaTracker().getGameTimeDeltaTicks();
    }

    public void requestCursor(final CursorType cursorType) {
        this.pendingCursor = cursorType;
    }

    public void applyCursor(final Window window) {
        window.selectCursor(this.pendingCursor);
    }

    public int guiWidth() {
        return this.minecraft.getWindow().getGuiScaledWidth();
    }

    public int guiHeight() {
        return this.minecraft.getWindow().getGuiScaledHeight();
    }

    public Matrix3x2fStack pose() {
        return this.pose;
    }

    public void nextStratum() {
        this.guiRenderState.nextStratum();
    }

    public void blurBeforeThisStratum() {
        this.guiRenderState.blurBeforeThisStratum();
    }

    public void enableScissor(final int x0, final int y0, final int x1, final int y1) {
        ScreenRectangle rectangle = new ScreenRectangle(x0, y0, x1 - x0, y1 - y0).transformAxisAligned(this.pose);
        this.scissorStack.push(rectangle);
    }

    public void disableScissor() {
        this.scissorStack.pop();
    }

    public boolean containsPointInScissor(final int x, final int y) {
        return this.scissorStack.containsPoint(x, y);
    }

    public void horizontalLine(int x0, int x1, final int y, final int col) {
        if (x1 < x0) {
            x0 = x1;
            x1 = x0;
        }
        fill(x0, y, x1 + 1, y + 1, col);
    }

    public void verticalLine(final int x, int y0, int y1, final int col) {
        if (y1 < y0) {
            y0 = y1;
            y1 = y0;
        }
        fill(x, y0 + 1, x + 1, y1, col);
    }

    public void fill(final int x0, final int y0, final int x1, final int y1, final int col) {
        fill(GuiPipeline.DEFAULT, x0, y0, x1, y1, col);
    }

    public void fill(final GuiPipeline pipeline, int x0, int y0, int x1, int y1, final int col) {
        if (x0 < x1) {
            x0 = x1;
            x1 = x0;
        }
        if (y0 < y1) {
            y0 = y1;
            y1 = y0;
        }
        innerFill(pipeline, TextureSetup.noTexture(), x0, y0, x1, y1, col, null);
    }

    public void fillGradient(final int x0, final int y0, final int x1, final int y1, final int col1, final int col2) {
        innerFill(GuiPipeline.DEFAULT, TextureSetup.noTexture(), x0, y0, x1, y1, col1, Integer.valueOf(col2));
    }

    public void fill(final GuiPipeline guiPipeline, final TextureSetup textureSetup, final int x0, final int y0, final int x1, final int y1) {
        innerFill(guiPipeline, textureSetup, x0, y0, x1, y1, -1, null);
    }

    public void outline(final int x, final int y, final int width, final int height, final int color) {
        fill(x, y, x + width, y + 1, color);
        fill(x, (y + height) - 1, x + width, y + height, color);
        fill(x, y + 1, x + 1, (y + height) - 1, color);
        fill((x + width) - 1, y + 1, x + width, (y + height) - 1, color);
    }

    private void innerFill(final GuiPipeline guiPipeline, final TextureSetup textureSetup, final int x0, final int y0, final int x1, final int y1, final int color1, final Integer color2) {
        this.guiRenderState.addGuiElement(new ColoredRectangleRenderState(guiPipeline, textureSetup, new Matrix3x2f(this.pose), x0, y0, x1, y1, color1, color2 != null ? color2.intValue() : color1, this.scissorStack.peek()));
    }

    public void textHighlight(final int x0, final int y0, final int x1, final int y1, final boolean invertText) {
        if (invertText) {
            fill(GuiPipeline.INVERT, x0, y0, x1, y1, -1);
        }
        fill(GuiPipeline.TEXT_HIGHLIGHT, x0, y0, x1, y1, CommonColors.BLUE);
    }

    public void text(final Font font, final String str, final int x, final int y, final int color) {
        text(font, str, x, y, color, true);
    }

    public void text(final Font font, final String str, final int x, final int y, final int color, final boolean dropShadow) {
        if (str == null) {
            return;
        }
        text(font, Language.getInstance().getVisualOrder(FormattedText.of(str)), x, y, color, dropShadow);
    }

    public void text(final Font font, final FormattedCharSequence str, final int x, final int y, final int color) {
        text(font, str, x, y, color, true);
    }

    public void text(final Font font, final FormattedCharSequence str, final int x, final int y, final int color, final boolean dropShadow) {
        if (ARGB.alpha(color) == 0) {
            return;
        }
        this.guiRenderState.addText(new GuiTextRenderState(font, str, new Matrix3x2f(this.pose), x, y, color, 0, dropShadow, false, this.scissorStack.peek()));
    }

    public void text(final Font font, final Component str, final int x, final int y, final int color) {
        text(font, str, x, y, color, true);
    }

    public void text(final Font font, final Component str, final int x, final int y, final int color, final boolean dropShadow) {
        text(font, str.getVisualOrderText(), x, y, color, dropShadow);
    }

    public void centeredText(final Font font, final String str, final int x, final int y, final int color) {
        text(font, str, x - (font.width(str) / 2), y, color);
    }

    public void centeredText(final Font font, final Component text, final int x, final int y, final int color) {
        FormattedCharSequence toRender = text.getVisualOrderText();
        text(font, toRender, x - (font.width(toRender) / 2), y, color);
    }

    public void centeredText(final Font font, final FormattedCharSequence text, final int x, final int y, final int color) {
        text(font, text, x - (font.width(text) / 2), y, color);
    }

    public int textWithWordWrap(final Font font, final FormattedText string, final int x, final int y, final int width, final int col) {
        return textWithWordWrap(font, string, x, y, width, col, true);
    }

    public int textWithWordWrap(final Font font, final FormattedText string, final int x, int y, final int width, final int col, final boolean dropShadow) {
        for (FormattedCharSequence line : font.split(string, width)) {
            text(font, line, x, y, col, dropShadow);
            Objects.requireNonNull(font);
            y += 9;
        }
        return y;
    }

    public void textWithBackdrop(final Font font, final Component str, final int textX, final int textY, final int textWidth, final int textColor) {
        int backgroundColor = this.minecraft.options.getBackgroundColor(0.0f);
        if (backgroundColor != 0) {
            Objects.requireNonNull(font);
            fill(textX - 2, textY - 2, textX + textWidth + 2, textY + 9 + 2, ARGB.multiply(backgroundColor, textColor));
        }
        text(font, str, textX, textY, textColor, true);
    }

    public void blit(final GuiPipeline guiPipeline, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int textureWidth, final int textureHeight, final int color) {
        blit(guiPipeline, texture, x, y, u, v, width, height, width, height, textureWidth, textureHeight, color);
    }

    public void blit(final GuiPipeline guiPipeline, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int textureWidth, final int textureHeight) {
        blit(guiPipeline, texture, x, y, u, v, width, height, width, height, textureWidth, textureHeight);
    }

    public void blit(final GuiPipeline guiPipeline, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int srcWidth, final int srcHeight, final int textureWidth, final int textureHeight) {
        blit(guiPipeline, texture, x, y, u, v, width, height, srcWidth, srcHeight, textureWidth, textureHeight, -1);
    }

    public void blit(final GuiPipeline guiPipeline, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int srcWidth, final int srcHeight, final int textureWidth, final int textureHeight, final int color) {
        innerBlit(guiPipeline, texture, x, x + width, y, y + height, (u + 0.0f) / textureWidth, (u + srcWidth) / textureWidth, (v + 0.0f) / textureHeight, (v + srcHeight) / textureHeight, color);
    }

    public void blit(final Identifier location, final int x0, final int y0, final int x1, final int y1, final float u0, final float u1, final float v0, final float v1) {
        innerBlit(GuiPipeline.TEXTURED, location, x0, x1, y0, y1, u0, u1, v0, v1, -1);
    }

    public void blit(final GpuTextureView textureView, final GpuSampler sampler, final int x0, final int y0, final int x1, final int y1, final float u0, final float u1, final float v0, final float v1) {
        innerBlit(GuiPipeline.TEXTURED, textureView, sampler, x0, y0, x1, y1, u0, u1, v0, v1, -1);
    }

    public void blitSprite(final GuiPipeline guiPipeline, final Identifier location, final int x, final int y, final int width, final int height) {
        blitSprite(guiPipeline, location, x, y, width, height, -1);
    }

    public void blitSprite(final GuiPipeline guiPipeline, final Identifier location, final int x, final int y, final int width, final int height, final float alpha) {
        blitSprite(guiPipeline, location, x, y, width, height, ARGB.white(alpha));
    }

    public void blitSprite(final GuiPipeline guiPipeline, final Identifier location, final int spriteWidth, final int spriteHeight, final int textureX, final int textureY, final int x, final int y, final int width, final int height) {
        blitSprite(guiPipeline, location, spriteWidth, spriteHeight, textureX, textureY, x, y, width, height, -1);
    }

    public void blitSprite(final GuiPipeline guiPipeline, final Identifier location, final int spriteWidth, final int spriteHeight, final int textureX, final int textureY, final int x, final int y, final int width, final int height, final int color) {
        TextureAtlasSprite sprite = this.guiSprites.getSprite(location);
        GuiSpriteScaling scaling = getSpriteScaling(sprite);
        if (scaling instanceof GuiSpriteScaling.Stretch) {
            blitSprite(guiPipeline, sprite, spriteWidth, spriteHeight, textureX, textureY, x, y, width, height, color);
            return;
        }
        enableScissor(x, y, x + width, y + height);
        blitSprite(guiPipeline, location, x - textureX, y - textureY, spriteWidth, spriteHeight, color);
        disableScissor();
    }

    public void blitSprite(final GuiPipeline guiPipeline, final TextureAtlasSprite sprite, final int x, final int y, final int width, final int height) {
        blitSprite(guiPipeline, sprite, x, y, width, height, -1);
    }

    public void blitSprite(final GuiPipeline guiPipeline, final TextureAtlasSprite sprite, final int x, final int y, final int width, final int height, final int color) {
        if (width == 0 || height == 0) {
            return;
        }
        innerBlit(guiPipeline, sprite.atlasLocation(), x, x + width, y, y + height, sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1(), color);
    }

    private void blitSprite(final GuiPipeline guiPipeline, final TextureAtlasSprite sprite, final int spriteWidth, final int spriteHeight, final int textureX, final int textureY, final int x, final int y, final int width, final int height, final int color) {
        if (width == 0 || height == 0) {
            return;
        }
        innerBlit(guiPipeline, sprite.atlasLocation(), x, x + width, y, y + height, sprite.getU(textureX / spriteWidth), sprite.getU((textureX + width) / spriteWidth), sprite.getV(textureY / spriteHeight), sprite.getV((textureY + height) / spriteHeight), color);
    }

    private void blitNineSlicedSprite(final GuiPipeline guiPipeline, final TextureAtlasSprite sprite, final GuiSpriteScaling.NineSlice nineSlice, final int x, final int y, final int width, final int height, final int color) {
        GuiSpriteScaling.NineSlice.Border border = nineSlice.border();
        int borderLeft = Math.min(border.left(), width / 2);
        int borderRight = Math.min(border.right(), width / 2);
        int borderTop = Math.min(border.top(), height / 2);
        int borderBottom = Math.min(border.bottom(), height / 2);
        if (width == nineSlice.width() && height == nineSlice.height()) {
            blitSprite(guiPipeline, sprite, nineSlice.width(), nineSlice.height(), 0, 0, x, y, width, height, color);
        } else if (height == nineSlice.height()) {
            blitSprite(guiPipeline, sprite, nineSlice.width(), nineSlice.height(), 0, 0, x, y, borderLeft, height, color);
            blitNineSliceInnerSegment(guiPipeline, nineSlice, sprite, x + borderLeft, y, (width - borderRight) - borderLeft, height, borderLeft, 0, (nineSlice.width() - borderRight) - borderLeft, nineSlice.height(), nineSlice.width(), nineSlice.height(), color);
            blitSprite(guiPipeline, sprite, nineSlice.width(), nineSlice.height(), nineSlice.width() - borderRight, 0, (x + width) - borderRight, y, borderRight, height, color);
        } else if (width == nineSlice.width()) {
            blitSprite(guiPipeline, sprite, nineSlice.width(), nineSlice.height(), 0, 0, x, y, width, borderTop, color);
            blitNineSliceInnerSegment(guiPipeline, nineSlice, sprite, x, y + borderTop, width, (height - borderBottom) - borderTop, 0, borderTop, nineSlice.width(), (nineSlice.height() - borderBottom) - borderTop, nineSlice.width(), nineSlice.height(), color);
            blitSprite(guiPipeline, sprite, nineSlice.width(), nineSlice.height(), 0, nineSlice.height() - borderBottom, x, (y + height) - borderBottom, width, borderBottom, color);
        } else {
            blitSprite(guiPipeline, sprite, nineSlice.width(), nineSlice.height(), 0, 0, x, y, borderLeft, borderTop, color);
            blitNineSliceInnerSegment(guiPipeline, nineSlice, sprite, x + borderLeft, y, (width - borderRight) - borderLeft, borderTop, borderLeft, 0, (nineSlice.width() - borderRight) - borderLeft, borderTop, nineSlice.width(), nineSlice.height(), color);
            blitSprite(guiPipeline, sprite, nineSlice.width(), nineSlice.height(), nineSlice.width() - borderRight, 0, (x + width) - borderRight, y, borderRight, borderTop, color);
            blitSprite(guiPipeline, sprite, nineSlice.width(), nineSlice.height(), 0, nineSlice.height() - borderBottom, x, (y + height) - borderBottom, borderLeft, borderBottom, color);
            blitNineSliceInnerSegment(guiPipeline, nineSlice, sprite, x + borderLeft, (y + height) - borderBottom, (width - borderRight) - borderLeft, borderBottom, borderLeft, nineSlice.height() - borderBottom, (nineSlice.width() - borderRight) - borderLeft, borderBottom, nineSlice.width(), nineSlice.height(), color);
            blitSprite(guiPipeline, sprite, nineSlice.width(), nineSlice.height(), nineSlice.width() - borderRight, nineSlice.height() - borderBottom, (x + width) - borderRight, (y + height) - borderBottom, borderRight, borderBottom, color);
            blitNineSliceInnerSegment(guiPipeline, nineSlice, sprite, x, y + borderTop, borderLeft, (height - borderBottom) - borderTop, 0, borderTop, borderLeft, (nineSlice.height() - borderBottom) - borderTop, nineSlice.width(), nineSlice.height(), color);
            blitNineSliceInnerSegment(guiPipeline, nineSlice, sprite, x + borderLeft, y + borderTop, (width - borderRight) - borderLeft, (height - borderBottom) - borderTop, borderLeft, borderTop, (nineSlice.width() - borderRight) - borderLeft, (nineSlice.height() - borderBottom) - borderTop, nineSlice.width(), nineSlice.height(), color);
            blitNineSliceInnerSegment(guiPipeline, nineSlice, sprite, (x + width) - borderRight, y + borderTop, borderRight, (height - borderBottom) - borderTop, nineSlice.width() - borderRight, borderTop, borderRight, (nineSlice.height() - borderBottom) - borderTop, nineSlice.width(), nineSlice.height(), color);
        }
    }

    private void blitNineSliceInnerSegment(final GuiPipeline guiPipeline, final GuiSpriteScaling.NineSlice nineSlice, final TextureAtlasSprite sprite, final int x, final int y, final int width, final int height, final int textureX, final int textureY, final int textureWidth, final int textureHeight, final int spriteWidth, final int spriteHeight, final int color) {
        if (width <= 0 || height <= 0) {
            return;
        }
        if (nineSlice.stretchInner()) {
            innerBlit(guiPipeline, sprite.atlasLocation(), x, x + width, y, y + height, sprite.getU(textureX / spriteWidth), sprite.getU((textureX + textureWidth) / spriteWidth), sprite.getV(textureY / spriteHeight), sprite.getV((textureY + textureHeight) / spriteHeight), color);
        } else {
            blitTiledSprite(guiPipeline, sprite, x, y, width, height, textureX, textureY, textureWidth, textureHeight, spriteWidth, spriteHeight, color);
        }
    }

    private void blitTiledSprite(final GuiPipeline guiPipeline, final TextureAtlasSprite sprite, final int x, final int y, final int width, final int height, final int textureX, final int textureY, final int tileWidth, final int tileHeight, final int spriteWidth, final int spriteHeight, final int color) {
        if (width <= 0 || height <= 0) {
            return;
        }
        if (tileWidth <= 0 || tileHeight <= 0) {
            throw new IllegalArgumentException("Tile size must be positive, got " + tileWidth + "x" + tileHeight);
        }
        TextureHandle spriteTexture = this.minecraft.getTextureManager().getTexture(sprite.atlasLocation());
        GpuTextureView texture = spriteTexture.textureView();
        innerTiledBlit(guiPipeline, texture, spriteTexture.sampler(), tileWidth, tileHeight, x, y, x + width, y + height, sprite.getU(textureX / spriteWidth), sprite.getU((textureX + tileWidth) / spriteWidth), sprite.getV(textureY / spriteHeight), sprite.getV((textureY + tileHeight) / spriteHeight), color);
    }

    private void innerBlit(final GuiPipeline guiPipeline, final Identifier location, final int x0, final int x1, final int y0, final int y1, final float u0, final float u1, final float v0, final float v1, final int color) {
        TextureHandle texture = this.minecraft.getTextureManager().getTexture(location);
        innerBlit(guiPipeline, texture.textureView(), texture.sampler(), x0, y0, x1, y1, u0, u1, v0, v1, color);
    }

    private void innerBlit(final GuiPipeline guiPipeline, final GpuTextureView textureView, final GpuSampler sampler, final int x0, final int y0, final int x1, final int y1, final float u0, final float u1, final float v0, final float v1, final int color) {
        this.guiRenderState.addGuiElement(new BlitRenderState(guiPipeline, TextureSetup.singleTexture(textureView, sampler), new Matrix3x2f(this.pose), x0, y0, x1, y1, u0, u1, v0, v1, color, this.scissorStack.peek()));
    }

    private void innerTiledBlit(final GuiPipeline guiPipeline, final GpuTextureView textureView, final GpuSampler sampler, final int tileWidth, final int tileHeight, final int x0, final int y0, final int x1, final int y1, final float u0, final float u1, final float v0, final float v1, final int color) {
        this.guiRenderState.addGuiElement(new TiledBlitRenderState(guiPipeline, TextureSetup.singleTexture(textureView, sampler), new Matrix3x2f(this.pose), tileWidth, tileHeight, x0, y0, x1, y1, u0, u1, v0, v1, color, this.scissorStack.peek()));
    }

    private static GuiSpriteScaling getSpriteScaling(final TextureAtlasSprite sprite) {
        return ((GuiMetadataSection) sprite.contents().getAdditionalMetadata(GuiMetadataSection.TYPE).orElse(GuiMetadataSection.DEFAULT)).scaling();
    }

    public void item(final ItemStack itemStack, final int x, final int y) {
        item(this.minecraft.player, this.minecraft.level, itemStack, x, y, 0);
    }

    public void item(final ItemStack itemStack, final int x, final int y, final int seed) {
        item(this.minecraft.player, this.minecraft.level, itemStack, x, y, seed);
    }

    public void item(final LivingEntity owner, final ItemStack itemStack, final int x, final int y, final int seed) {
        item(owner, owner.level(), itemStack, x, y, seed);
    }

    private void item(final LivingEntity owner, final Level level, final ItemStack itemStack, final int x, final int y, final int seed) {
        if (itemStack.isEmpty()) {
            return;
        }
        TrackingItemStackRenderState itemStackRenderState = new TrackingItemStackRenderState();
        this.minecraft.getItemModelResolver().updateForTopItem(itemStackRenderState, itemStack, ItemDisplayContext.GUI, level, owner, seed);
        try {
            this.guiRenderState.addItem(new GuiItemRenderState(new Matrix3x2f(this.pose), itemStackRenderState, x, y, this.scissorStack.peek()));
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Rendering item");
            CrashReportCategory category = report.addCategory("Item being rendered");
            category.setDetail("Item Type", () -> {
                return String.valueOf(itemStack.getItem());
            });
            category.setDetail("Item Components", () -> {
                return String.valueOf(itemStack.getComponents());
            });
            category.setDetail("Item Foil", () -> {
                return String.valueOf(itemStack.hasFoil());
            });
            throw new ReportedException(report);
        }
    }

    public void fakeItem(final ItemStack itemStack, final int x, final int y) {
        fakeItem(itemStack, x, y, 0);
    }

    public void fakeItem(final ItemStack itemStack, final int x, final int y, final int seed) {
        item(null, this.minecraft.level, itemStack, x, y, seed);
    }

    public void itemDecorations(final Font font, final ItemStack itemStack, final int x, final int y) {
        itemDecorations(font, itemStack, x, y, null);
    }

    public void itemDecorations(final Font font, final ItemStack itemStack, final int x, final int y, final String overrideItemCount) {
        if (itemStack.isEmpty()) {
            return;
        }
        this.pose.pushMatrix();
        itemBar(itemStack, x, y);
        itemCooldown(itemStack, x, y);
        itemCount(font, itemStack, x, y, overrideItemCount);
        this.pose.popMatrix();
    }

    private void itemBar(final ItemStack itemStack, final int x, final int y) {
        if (itemStack.isBarVisible()) {
            int left = x + 2;
            int top = y + 13;
            fill(GuiPipeline.DEFAULT, left, top, left + 13, top + 2, -16777216);
            fill(GuiPipeline.DEFAULT, left, top, left + itemStack.getBarWidth(), top + 1, ARGB.opaque(itemStack.getBarColor()));
        }
    }

    private void itemCount(final Font font, final ItemStack itemStack, final int x, final int y, final String overrideItemCount) {
        if (itemStack.getCount() != 1 || overrideItemCount != null) {
            String amount = overrideItemCount == null ? String.valueOf(itemStack.getCount()) : overrideItemCount;
            text(font, amount, ((x + 19) - 2) - font.width(amount), y + 6 + 3, -1, true);
        }
    }

    private void itemCooldown(final ItemStack itemStack, final int x, final int y) {
        LocalPlayer player = this.minecraft.player;
        float cooldown = player == null ? 0.0f : player.getCooldowns().getCooldownPercent(itemStack, this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        if (cooldown > 0.0f) {
            int top = y + Mth.floor(16.0f * (1.0f - cooldown));
            int bottom = top + Mth.ceil(16.0f * cooldown);
            fill(GuiPipeline.DEFAULT, x, top, x + 16, bottom, Integer.MAX_VALUE);
        }
    }

    public void map(final MapRenderState mapRenderState) {
        Minecraft minecraft = Minecraft.getInstance();
        TextureManager textureManager = minecraft.getTextureManager();
        TextureHandle texture = textureManager.getTexture(mapRenderState.texture);
        innerBlit(GuiPipeline.TEXTURED, texture.textureView(), texture.sampler(), 0, 0, 128, 128, 0.0f, 1.0f, 0.0f, 1.0f, -1);
        for (MapRenderState.MapDecorationRenderState decoration : mapRenderState.decorations) {
            if (decoration.renderOnFrame) {
                this.pose.pushMatrix();
                this.pose.translate((decoration.x / 2.0f) + 64.0f, (decoration.y / 2.0f) + 64.0f);
                this.pose.rotate(((0.017453292f * decoration.rot) * 360.0f) / 16.0f);
                this.pose.scale(4.0f, 4.0f);
                this.pose.translate(-0.125f, 0.125f);
                TextureAtlasSprite atlasSprite = decoration.atlasSprite;
                if (atlasSprite != null) {
                    TextureHandle decorationTexture = textureManager.getTexture(atlasSprite.atlasLocation());
                    innerBlit(GuiPipeline.TEXTURED, decorationTexture.textureView(), decorationTexture.sampler(), -1, -1, 1, 1, atlasSprite.getU0(), atlasSprite.getU1(), atlasSprite.getV1(), atlasSprite.getV0(), -1);
                }
                this.pose.popMatrix();
                if (decoration.name != null) {
                    Font font = minecraft.font;
                    float width = font.width(decoration.name);
                    Objects.requireNonNull(font);
                    float scale = Math.clamp(25.0f / width, 0.0f, 6.0f / 9.0f);
                    this.pose.pushMatrix();
                    this.pose.translate(((decoration.x / 2.0f) + 64.0f) - ((width * scale) / 2.0f), (decoration.y / 2.0f) + 64.0f + 4.0f);
                    this.pose.scale(scale, scale);
                    this.guiRenderState.addText(new GuiTextRenderState(font, decoration.name.getVisualOrderText(), new Matrix3x2f(this.pose), 0, 0, -1, ChunkSkyLightSources.NEGATIVE_INFINITY, false, false, this.scissorStack.peek()));
                    this.pose.popMatrix();
                }
            }
        }
    }

    public void entity(final EntityRenderState renderState, final float scale, final Vector3fc translation, final Quaternionfc rotation, final Quaternionfc overrideCameraAngle, final int x0, final int y0, final int x1, final int y1) {
        renderState.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        this.guiRenderState.addPicturesInPictureState(new GuiEntityRenderState(renderState, translation, rotation, overrideCameraAngle, x0, y0, x1, y1, scale, this.scissorStack.peek()));
    }

    public void skin(final Model.Simple playerModel, final Identifier texture, final float scale, final float rotationX, final float rotationY, final float pivotY, final int x0, final int y0, final int x1, final int y1) {
        this.guiRenderState.addPicturesInPictureState(new GuiSkinRenderState(playerModel, texture, rotationX, rotationY, pivotY, x0, y0, x1, y1, scale, this.scissorStack.peek()));
    }

    public void book(final BookModel bookModel, final Identifier texture, final float scale, final float open, final float flip, final int x0, final int y0, final int x1, final int y1) {
        this.guiRenderState.addPicturesInPictureState(new GuiBookModelRenderState(bookModel, texture, open, flip, x0, y0, x1, y1, scale, this.scissorStack.peek()));
    }

    public void bannerPattern(final BannerFlagModel flag, final DyeColor baseColor, final BannerPatternLayers resultBannerPatterns, final int x0, final int y0, final int x1, final int y1) {
        this.guiRenderState.addPicturesInPictureState(new GuiBannerResultRenderState(flag, baseColor, resultBannerPatterns, x0, y0, x1, y1, this.scissorStack.peek()));
    }

    public void profilerChart(final List<ResultField> chartData, final int x0, final int y0, final int x1, final int y1) {
        this.guiRenderState.addPicturesInPictureState(new GuiProfilerChartRenderState(new Matrix3x2f(this.pose), chartData, x0, y0, x1, y1, this.scissorStack.peek()));
    }

    public void setTooltipForNextFrame(final Component component, final int x, final int y) {
        setTooltipForNextFrame(List.of(component.getVisualOrderText()), x, y);
    }

    public void setTooltipForNextFrame(final List<FormattedCharSequence> formattedCharSequences, final int x, final int y) {
        setTooltipForNextFrame(this.minecraft.font, formattedCharSequences, DefaultTooltipPositioner.INSTANCE, x, y, false);
    }

    public void setTooltipForNextFrame(final Font font, final ItemStack itemStack, final int xo, final int yo) {
        setTooltipForNextFrameInternal(font, createTooltipComponents(Screen.getTooltipFromItem(this.minecraft, itemStack), itemStack.getTooltipImage()), xo, yo, DefaultTooltipPositioner.INSTANCE, (Identifier) itemStack.get(DataComponents.TOOLTIP_STYLE), false, 1);
    }

    public void setTooltipForNextFrame(final Font font, final ItemStack itemStack, final ClientTooltipPositioner positioner, final int xo, final int yo) {
        setTooltipForNextFrameInternal(font, createTooltipComponents(Screen.getTooltipFromItem(this.minecraft, itemStack), itemStack.getTooltipImage()), xo, yo, positioner, (Identifier) itemStack.get(DataComponents.TOOLTIP_STYLE), false, 1);
    }

    public void setTooltipForNextFrame(final Font font, final List<Component> texts, final Optional<TooltipComponent> optionalImage, final int xo, final int yo) {
        setTooltipForNextFrame(font, texts, optionalImage, xo, yo, (Identifier) null);
    }

    public void setTooltipForNextFrame(final Font font, final List<Component> texts, final Optional<TooltipComponent> optionalImage, final int xo, final int yo, final Identifier style) {
        setTooltipForNextFrameInternal(font, createTooltipComponents(texts, optionalImage), xo, yo, DefaultTooltipPositioner.INSTANCE, style, false, 0);
    }

    private static List<ClientTooltipComponent> createTooltipComponents(final List<Component> texts, final Optional<TooltipComponent> optionalImage) {
        List<ClientTooltipComponent> components = (List) texts.stream().map((v0) -> {
            return v0.getVisualOrderText();
        }).map(ClientTooltipComponent::create).collect(Util.toMutableList());
        optionalImage.ifPresent(image -> {
            components.add(components.isEmpty() ? 0 : 1, ClientTooltipComponent.create(image));
        });
        return components;
    }

    public void setTooltipForNextFrame(final Font font, final List<FormattedCharSequence> tooltip, final Optional<TooltipComponent> component, final ClientTooltipPositioner positioner, final int xo, final int yo, final boolean replaceExisting, final Identifier style) {
        setTooltipForNextFrame(font, tooltip, component, positioner, xo, yo, replaceExisting, style, 0);
    }

    public void setTooltipForNextFrame(final Font font, final List<FormattedCharSequence> tooltip, final Optional<TooltipComponent> component, final ClientTooltipPositioner positioner, final int xo, final int yo, final boolean replaceExisting, final Identifier style, final int linesBeforeExtraSpace) {
        List<ClientTooltipComponent> components = (List) tooltip.stream().map(ClientTooltipComponent::create).collect(Collectors.toList());
        component.ifPresent(tooltipComponent -> {
            components.add(components.isEmpty() ? 0 : Math.clamp(linesBeforeExtraSpace, 1, components.size()), ClientTooltipComponent.create(tooltipComponent));
        });
        setTooltipForNextFrameInternal(font, components, xo, yo, positioner, style, replaceExisting, linesBeforeExtraSpace);
    }

    public void setTooltipForNextFrame(final Font font, final Component text, final int xo, final int yo) {
        setTooltipForNextFrame(font, text, xo, yo, (Identifier) null);
    }

    public void setTooltipForNextFrame(final Font font, final Component text, final int xo, final int yo, final Identifier style) {
        setTooltipForNextFrame(font, List.of(text.getVisualOrderText()), xo, yo, style);
    }

    public void setComponentTooltipForNextFrame(final Font font, final List<Component> lines, final int xo, final int yo) {
        setComponentTooltipForNextFrame(font, lines, xo, yo, null);
    }

    public void setComponentTooltipForNextFrame(final Font font, final List<Component> lines, final int xo, final int yo, final Identifier style) {
        setTooltipForNextFrameInternal(font, lines.stream().map((v0) -> {
            return v0.getVisualOrderText();
        }).map(ClientTooltipComponent::create).toList(), xo, yo, DefaultTooltipPositioner.INSTANCE, style, false);
    }

    public void setTooltipForNextFrame(final Font font, final List<? extends FormattedCharSequence> lines, final int xo, final int yo) {
        setTooltipForNextFrame(font, lines, xo, yo, (Identifier) null);
    }

    public void setTooltipForNextFrame(final Font font, final List<? extends FormattedCharSequence> lines, final int xo, final int yo, final Identifier style) {
        setTooltipForNextFrameInternal(font, (List) lines.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()), xo, yo, DefaultTooltipPositioner.INSTANCE, style, false);
    }

    public void setTooltipForNextFrame(final Font font, final List<FormattedCharSequence> tooltip, final ClientTooltipPositioner positioner, final int xo, final int yo, final boolean replaceExisting) {
        setTooltipForNextFrameInternal(font, (List) tooltip.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()), xo, yo, positioner, null, replaceExisting);
    }

    private void setTooltipForNextFrameInternal(final Font font, final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, final Identifier style, final boolean replaceExisting) {
        setTooltipForNextFrameInternal(font, lines, xo, yo, positioner, style, replaceExisting, 0);
    }

    private void setTooltipForNextFrameInternal(final Font font, final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, final Identifier style, final boolean replaceExisting, final int linesBeforeExtraSpace) {
        if (lines.isEmpty()) {
            return;
        }
        if (this.deferredTooltip == null || replaceExisting) {
            this.deferredTooltip = () -> {
                tooltip(font, lines, xo, yo, positioner, style, linesBeforeExtraSpace);
            };
        }
    }

    public void tooltip(final Font font, final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, final Identifier style, final int linesBeforeExtraSpace) {
        boolean hasExtraSpace = linesBeforeExtraSpace > 0 && linesBeforeExtraSpace < lines.size();
        int lastLineBeforeExtraSpace = linesBeforeExtraSpace - 1;
        int textWidth = 0;
        int tempHeight = hasExtraSpace ? 0 : -2;
        for (ClientTooltipComponent line : lines) {
            int lineWidth = line.getWidth(font);
            if (lineWidth > textWidth) {
                textWidth = lineWidth;
            }
            tempHeight += line.getHeight(font);
        }
        int w = textWidth;
        int h = tempHeight;
        Vector2ic positionedTooltip = positioner.positionTooltip(guiWidth(), guiHeight(), xo, yo, w, h);
        int x = positionedTooltip.x();
        int y = positionedTooltip.y();
        this.pose.pushMatrix();
        TooltipRenderUtil.extractTooltipBackground(this, x, y, w, h, style);
        int localY = y;
        int i = 0;
        while (i < lines.size()) {
            ClientTooltipComponent line2 = lines.get(i);
            line2.extractText(this, font, x, localY);
            localY += line2.getHeight(font) + ((hasExtraSpace && i == lastLineBeforeExtraSpace) ? 2 : 0);
            i++;
        }
        int localY2 = y;
        int i2 = 0;
        while (i2 < lines.size()) {
            ClientTooltipComponent line3 = lines.get(i2);
            line3.extractImage(font, x, localY2, w, h, this);
            localY2 += line3.getHeight(font) + ((hasExtraSpace && i2 == lastLineBeforeExtraSpace) ? 2 : 0);
            i2++;
        }
        this.pose.popMatrix();
    }

    public void setPreeditOverlay(final Renderable preeditOverlay) {
        this.preeditOverlay = preeditOverlay;
    }

    public void extractDeferredElements() {
        if (this.hoveredTextStyle != null) {
            componentHoverEffect(this.minecraft.font, this.hoveredTextStyle, mouseX(), mouseY());
        }
        if (this.clickableTextStyle != null && this.clickableTextStyle.getClickEvent() != null) {
            requestCursor(CursorTypes.POINTING_HAND);
        }
        if (this.preeditOverlay != null) {
            nextStratum();
            this.preeditOverlay.extractRenderState(this);
        }
        if (this.deferredTooltip != null) {
            nextStratum();
            this.deferredTooltip.run();
            this.deferredTooltip = null;
        }
    }

    public TextureAtlasSprite getSprite(final SpriteId sprite) {
        return this.sprites.get(sprite);
    }

    public ActiveTextCollector textRendererForWidget(final AbstractWidget owner, final HoveredTextEffects hoveredTextEffects) {
        return new RenderingTextCollector(this, createDefaultTextParameters(owner.getAlpha()), hoveredTextEffects, null);
    }

    public ActiveTextCollector textRenderer() {
        return textRenderer(HoveredTextEffects.TOOLTIP_ONLY);
    }

    public ActiveTextCollector textRenderer(final HoveredTextEffects hoveredTextEffects) {
        return textRenderer(hoveredTextEffects, null);
    }

    public ActiveTextCollector textRenderer(final HoveredTextEffects hoveredTextEffects, final Consumer<Style> additionalHoverStyleConsumer) {
        return new RenderingTextCollector(this, createDefaultTextParameters(1.0f), hoveredTextEffects, additionalHoverStyleConsumer);
    }

    private ActiveTextCollector.Parameters createDefaultTextParameters(final float opacity) {
        return new ActiveTextCollector.Parameters(new Matrix3x2f(this.pose), opacity, this.scissorStack.peek());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/GuiGraphicsExtractor$ScissorStack.class */
    public static class ScissorStack {
        private final ScreenRectangle screenSize;
        private final Deque<ScreenRectangle> stack = new ArrayDeque();

        private ScissorStack(final ScreenRectangle screenSize) {
            this.screenSize = screenSize;
        }

        public void push(final ScreenRectangle rectangle) {
            ScreenRectangle lastRectangle = (ScreenRectangle) Objects.requireNonNullElse(this.stack.peekLast(), this.screenSize);
            ScreenRectangle intersection = (ScreenRectangle) Objects.requireNonNullElse(rectangle.intersection(lastRectangle), ScreenRectangle.empty());
            this.stack.addLast(intersection);
        }

        public void pop() {
            if (this.stack.isEmpty()) {
                throw new IllegalStateException("Scissor stack underflow");
            }
            this.stack.removeLast();
        }

        public ScreenRectangle peek() {
            return this.stack.peekLast();
        }

        public boolean containsPoint(final int x, final int y) {
            if (this.stack.isEmpty()) {
                return true;
            }
            return this.stack.peek().containsPoint(x, y);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/GuiGraphicsExtractor$HoveredTextEffects.class */
    public enum HoveredTextEffects {
        NONE(false, false),
        TOOLTIP_ONLY(true, false),
        TOOLTIP_AND_CURSOR(true, true);
        
        public final boolean allowTooltip;
        public final boolean allowCursorChanges;

        HoveredTextEffects(final boolean allowTooltip, final boolean allowCursorChanges) {
            this.allowTooltip = allowTooltip;
            this.allowCursorChanges = allowCursorChanges;
        }

        public static HoveredTextEffects notClickable(final boolean canTooltip) {
            return canTooltip ? TOOLTIP_ONLY : NONE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/GuiGraphicsExtractor$RenderingTextCollector.class */
    public class RenderingTextCollector implements ActiveTextCollector, Consumer<Style> {
        private ActiveTextCollector.Parameters defaultParameters;
        private final HoveredTextEffects hoveredTextEffects;
        private final Consumer<Style> additionalConsumer;
        final /* synthetic */ GuiGraphicsExtractor this$0;

        private RenderingTextCollector(final GuiGraphicsExtractor this$0, final ActiveTextCollector.Parameters initialParameters, final HoveredTextEffects hoveredTextEffects, final Consumer<Style> additonalConsumer) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.defaultParameters = initialParameters;
            this.hoveredTextEffects = hoveredTextEffects;
            this.additionalConsumer = additonalConsumer;
        }

        @Override // net.minecraft.client.gui.ActiveTextCollector
        public ActiveTextCollector.Parameters defaultParameters() {
            return this.defaultParameters;
        }

        @Override // net.minecraft.client.gui.ActiveTextCollector
        public void defaultParameters(final ActiveTextCollector.Parameters newParameters) {
            this.defaultParameters = newParameters;
        }

        @Override // java.util.function.Consumer
        public void accept(final Style style) {
            if (this.hoveredTextEffects.allowTooltip && style.getHoverEvent() != null) {
                this.this$0.hoveredTextStyle = style;
            }
            if (this.hoveredTextEffects.allowCursorChanges && style.getClickEvent() != null) {
                this.this$0.clickableTextStyle = style;
            }
            if (this.additionalConsumer != null) {
                this.additionalConsumer.accept(style);
            }
        }

        @Override // net.minecraft.client.gui.ActiveTextCollector
        public void accept(final TextAlignment alignment, final int anchorX, final int y, final ActiveTextCollector.Parameters parameters, final FormattedCharSequence text) {
            boolean needsFullStyleScan = this.hoveredTextEffects.allowCursorChanges || this.hoveredTextEffects.allowTooltip || this.additionalConsumer != null;
            int leftX = alignment.calculateLeft(anchorX, this.this$0.minecraft.font, text);
            GuiTextRenderState renderState = new GuiTextRenderState(this.this$0.minecraft.font, text, parameters.pose(), leftX, y, ARGB.white(parameters.opacity()), 0, true, needsFullStyleScan, parameters.scissor());
            if (ARGB.as8BitChannel(parameters.opacity()) != 0) {
                this.this$0.guiRenderState.addText(renderState);
            }
            if (needsFullStyleScan) {
                ActiveTextCollector.findElementUnderCursor(renderState, this.this$0.mouseX(), this.this$0.mouseY(), this);
            }
        }

        @Override // net.minecraft.client.gui.ActiveTextCollector
        public void acceptScrolling(final Component message, final int centerX, final int left, final int right, final int top, final int bottom, final ActiveTextCollector.Parameters parameters) {
            int lineWidth = this.this$0.minecraft.font.width(message);
            Objects.requireNonNull(this.this$0.minecraft.font);
            defaultScrollingHelper(message, centerX, left, right, top, bottom, lineWidth, 9, parameters);
        }
    }
}
