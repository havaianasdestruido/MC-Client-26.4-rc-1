package net.minecraft.client.gui.font;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import org.joml.Matrix4fc;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/PlayerGlyphProvider.class */
public class PlayerGlyphProvider {
    private static final GlyphInfo GLYPH_INFO = GlyphInfo.simple(8.0f);
    private final PlayerSkinRenderCache playerSkinRenderCache;
    private final LoadingCache<FontDescription.PlayerSprite, GlyphSource> wrapperCache = CacheBuilder.newBuilder().expireAfterAccess(PlayerSkinRenderCache.CACHE_DURATION).build(new CacheLoader<FontDescription.PlayerSprite, GlyphSource>(this) { // from class: net.minecraft.client.gui.font.PlayerGlyphProvider.1
        final /* synthetic */ PlayerGlyphProvider this$0;

        {
            Objects.requireNonNull(this);
            this.this$0 = this;
        }

        public GlyphSource load(final FontDescription.PlayerSprite playerInfo) {
            final Supplier<PlayerSkinRenderCache.RenderInfo> skin = this.this$0.playerSkinRenderCache.createLookup(playerInfo.profile());
            final boolean hat = playerInfo.hat();
            return new SingleSpriteSource(new BakedGlyph(this) { // from class: net.minecraft.client.gui.font.PlayerGlyphProvider.1.1
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.client.gui.font.glyphs.BakedGlyph
                public GlyphInfo info() {
                    return PlayerGlyphProvider.GLYPH_INFO;
                }

                @Override // net.minecraft.client.gui.font.glyphs.BakedGlyph
                public TextRenderable.Styled createGlyph(final float x, final float y, final int color, final int shadowColor, final Style style, final float boldOffset, final float shadowOffset) {
                    return new Instance(skin, hat, x, y, color, shadowColor, shadowOffset, style);
                }
            });
        }
    });

    public PlayerGlyphProvider(final PlayerSkinRenderCache playerSkinRenderCache) {
        this.playerSkinRenderCache = playerSkinRenderCache;
    }

    public GlyphSource sourceForPlayer(final FontDescription.PlayerSprite playerInfo) {
        return (GlyphSource) this.wrapperCache.getUnchecked(playerInfo);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/font/PlayerGlyphProvider$Instance.class */
    private static final class Instance extends Record implements PlainTextRenderable {
        private final Supplier<PlayerSkinRenderCache.RenderInfo> skin;
        private final boolean hat;
        private final float x;
        private final float y;
        private final int color;
        private final int shadowColor;
        private final float shadowOffset;
        private final Style style;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.font.PlayerGlyphProvider.Instance.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:110)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.font.PlayerGlyphProvider.Instance.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.font.PlayerGlyphProvider.Instance.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:110)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.font.PlayerGlyphProvider.Instance.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.font.PlayerGlyphProvider.Instance.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:110)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.font.PlayerGlyphProvider.Instance.equals(java.lang.Object):boolean");
        }

        private Instance(Supplier<PlayerSkinRenderCache.RenderInfo> skin, boolean hat, float x, float y, int color, int shadowColor, float shadowOffset, Style style) {
            this.skin = skin;
            this.hat = hat;
            this.x = x;
            this.y = y;
            this.color = color;
            this.shadowColor = shadowColor;
            this.shadowOffset = shadowOffset;
            this.style = style;
        }

        public Supplier<PlayerSkinRenderCache.RenderInfo> skin() {
            return this.skin;
        }

        public boolean hat() {
            return this.hat;
        }

        @Override // net.minecraft.client.gui.font.PlainTextRenderable
        public float x() {
            return this.x;
        }

        @Override // net.minecraft.client.gui.font.PlainTextRenderable
        public float y() {
            return this.y;
        }

        @Override // net.minecraft.client.gui.font.PlainTextRenderable
        public int color() {
            return this.color;
        }

        @Override // net.minecraft.client.gui.font.PlainTextRenderable
        public int shadowColor() {
            return this.shadowColor;
        }

        @Override // net.minecraft.client.gui.font.PlainTextRenderable
        public float shadowOffset() {
            return this.shadowOffset;
        }

        @Override // net.minecraft.client.gui.font.ActiveArea
        public Style style() {
            return this.style;
        }

        @Override // net.minecraft.client.gui.font.PlainTextRenderable
        public void renderSprite(final Matrix4fc pose, final VertexConsumer buffer, final int packedLightCoords, final float offsetX, final float offsetY, final float z, final int color) {
            float x0 = offsetX + left();
            float x1 = offsetX + right();
            float y0 = offsetY + top();
            float y1 = offsetY + bottom();
            renderQuad(pose, buffer, packedLightCoords, x0, x1, y0, y1, z, color, 8.0f, 8.0f, 8, 8, 64, 64);
            if (this.hat) {
                renderQuad(pose, buffer, packedLightCoords, x0, x1, y0, y1, z, color, 40.0f, 8.0f, 8, 8, 64, 64);
            }
        }

        private static void renderQuad(final Matrix4fc pose, final VertexConsumer buffer, final int packedLightCoords, final float x0, final float x1, final float y0, final float y1, final float z, final int color, final float u, final float v, final int srcWidth, final int srcHeight, final int textureWidth, final int textureHeight) {
            float u0 = (u + 0.0f) / textureWidth;
            float u1 = (u + srcWidth) / textureWidth;
            float v0 = (v + 0.0f) / textureHeight;
            float v1 = (v + srcHeight) / textureHeight;
            buffer.addVertex(pose, x0, y0, z).setUv(u0, v0).setColor(color).setLight(packedLightCoords);
            buffer.addVertex(pose, x0, y1, z).setUv(u0, v1).setColor(color).setLight(packedLightCoords);
            buffer.addVertex(pose, x1, y1, z).setUv(u1, v1).setColor(color).setLight(packedLightCoords);
            buffer.addVertex(pose, x1, y0, z).setUv(u1, v0).setColor(color).setLight(packedLightCoords);
        }

        @Override // net.minecraft.client.gui.font.TextRenderable
        public RenderType renderType(final Font.DisplayMode displayMode) {
            return this.skin.get().glyphRenderTypes().select(displayMode);
        }

        @Override // net.minecraft.client.gui.font.TextRenderable
        public GuiPipeline guiPipeline() {
            return this.skin.get().glyphRenderTypes().guiPipeline();
        }

        @Override // net.minecraft.client.gui.font.TextRenderable
        public GpuTextureView textureView() {
            return this.skin.get().textureView();
        }
    }
}
